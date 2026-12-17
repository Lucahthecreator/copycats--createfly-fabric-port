package check;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.content.copycat.half_panel.CopycatHalfPanelBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.zurrtum.create.content.contraptions.StructureTransform;
import com.zurrtum.create.content.trains.entity.CarriageContraption;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Dedicated-server regression checks for #20, #21 and #22. Only loaded by check.gradle. */
public final class CopycatServerCheck implements ModInitializer {
    private static final BlockPos POS = new BlockPos(8, 300, 8);
    private int tick;

    @Override
    public void onInitialize() {
        if (!Path.of("").toAbsolutePath().normalize().equals(Path.of(System.getProperty("copycats.serverCheck")))) {
            throw new IllegalStateException("Server checks must use the isolated test directory");
        }
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var level = server.overworld();
            try {
                switch (++tick) {
                    case 1 -> level.setChunkForced(0, 0, true);
                    case 20 -> {
                        // Re-running the test on the same save checks a previously lit board.
                        if (level.getBlockEntity(POS) instanceof IMultiStateCopycatBlockEntity) checkLight(level, 14);
                        checkPanels(level);
                    }
                    case 50 -> {
                        checkLight(level, 14);
                        level.setBlockAndUpdate(POS, Blocks.AIR.defaultBlockState());
                    }
                    case 70 -> {
                        checkLight(level, 0);
                        moveBoard(level);
                    }
                    case 195 -> {
                        checkLight(level, 14);
                        System.out.println("Verified lighting after 40,960 block changes");
                        board(level).setMaterial("down", Blocks.STONE.defaultBlockState());
                    }
                    case 215 -> {
                        checkLight(level, 0);
                        board(level).setMaterial("down", Blocks.OCHRE_FROGLIGHT.defaultBlockState());
                    }
                    case 240 -> {
                        checkLight(level, 14);
                        Files.createFile(Path.of("passed"));
                        server.halt(false);
                    }
                }
                if (tick >= 90 && tick < 170) {
                    // Repeatedly grow and shrink the same chunk's block-entity map during light updates.
                    for (int k = 0; k < 512; k++) {
                        var pos = new BlockPos(k % 16, 305 + k / 256, k / 16 % 16);
                        level.setBlock(pos, (tick % 2 == 0 ? Blocks.BARREL : Blocks.AIR).defaultBlockState(), 2);
                        if (k % 4 == 0) level.getLightEngine().checkBlock(POS);
                    }
                }
            } catch (IOException | RuntimeException | Error failure) {
                failure.printStackTrace();
                server.halt(false);
            }
        });
    }

    private static void checkLight(Level level, int expected) {
        int actual = level.getBrightness(LightLayer.BLOCK, POS.above());
        if (actual != expected) throw new AssertionError("Expected light " + expected + ", got " + actual);
        System.out.println("Verified block light " + actual);
    }

    private static IMultiStateCopycatBlockEntity board(Level level) {
        return (IMultiStateCopycatBlockEntity) level.getBlockEntity(POS);
    }

    private static void moveBoard(Level level) {
        level.setBlockAndUpdate(POS, CCBlocks.COPYCAT_BOARD.get().defaultBlockState()
                .setValue(BlockStateProperties.UP, true).setValue(BlockStateProperties.DOWN, true));
        var board = board(level);
        board.setConsumedItem("down", new ItemStack(Blocks.OCHRE_FROGLIGHT));
        board.setMaterial("down", Blocks.OCHRE_FROGLIGHT.defaultBlockState());
        board.setConsumedItem("up", new ItemStack(Blocks.OAK_PLANKS));
        board.setMaterial("up", Blocks.OAK_PLANKS.defaultBlockState());
        var before = board.getMaterialItemStorage().getMaterialMap();
        new TestCarriage().move(level, Rotation.CLOCKWISE_90);
        if (!before.equals(board(level).getMaterialItemStorage().getMaterialMap())) {
            throw new AssertionError("Board materials changed during disassembly");
        }

        // A Byte Panel property must not become a new face on a Board (#20).
        // Transform this same entity before serialization can discard an invalid key.
        IMultiStateCopycatBlock.getMaterial(level, POS, "bottom_right");
        new StructureTransform(POS, Direction.Axis.Y, Rotation.CLOCKWISE_90, Mirror.NONE)
                .apply(level.getBlockEntity(POS));
        if (!before.equals(board(level).getMaterialItemStorage().getMaterialMap())) {
            throw new AssertionError("Unknown property lookup changed Board storage");
        }
        System.out.println("Verified Board rotation after unknown material lookup");
    }

    private static void checkPanels(Level level) {
        for (boolean filled : new boolean[]{false, true}) {
            for (Rotation rotation : Rotation.values()) {
                for (Direction facing : Direction.values()) {
                    for (Direction offset : Direction.Plane.HORIZONTAL) {
                        checkPanel(level, filled, rotation, facing, offset);
                    }
                }
            }
        }
        System.out.println("Verified 192 Half Panel disassemblies");
    }

    private static void checkPanel(Level level, boolean filled, Rotation rotation, Direction facing, Direction offset) {
        level.setBlockAndUpdate(POS, Blocks.AIR.defaultBlockState());
        var state = CCBlocks.COPYCAT_HALF_PANEL.get().defaultBlockState()
                .setValue(CopycatHalfPanelBlock.FACING, facing).setValue(CopycatHalfPanelBlock.OFFSET, offset);
        level.setBlockAndUpdate(POS, state);
        var panel = (ICopycatBlockEntity) level.getBlockEntity(POS);
        if (filled) {
            panel.setConsumedItem(new ItemStack(Blocks.OCHRE_FROGLIGHT));
            panel.setMaterial(Blocks.OCHRE_FROGLIGHT.defaultBlockState());
        }
        var material = panel.getMaterial();
        new TestCarriage().move(level, rotation);
        var restored = level.getBlockState(POS);
        var expected = rotation.rotate(CopycatHalfPanelBlock.getOffsetFacing(facing, offset));
        var newFacing = restored.getValue(CopycatHalfPanelBlock.FACING);
        var actual = CopycatHalfPanelBlock.getOffsetFacing(newFacing, restored.getValue(CopycatHalfPanelBlock.OFFSET));
        if (actual != expected || newFacing != rotation.rotate(facing)
                || ((ICopycatBlockEntity) level.getBlockEntity(POS)).getMaterial() != material) {
            throw new AssertionError("Failed to restore " + state + " after " + rotation + ", got " + restored);
        }
    }

    private static final class TestCarriage extends CarriageContraption {
        TestCarriage() {
            super(Direction.NORTH);
        }

        void move(Level level, Rotation rotation) {
            anchor = POS;
            bounds = new AABB(BlockPos.ZERO);
            addBlock(level, POS, capture(level, POS));
            storage.initialize();
            removeBlocksFromWorld(level, BlockPos.ZERO);
            addBlocksToWorld(level, new StructureTransform(POS, Direction.Axis.Y, rotation, Mirror.NONE));
        }
    }
}
