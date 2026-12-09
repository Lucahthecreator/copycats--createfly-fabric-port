package com.copycatsplus.copycats.compat.render;

import com.copycatsplus.copycats.foundation.copycat.model.BakedCopycatRenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

import java.util.List;

/** Exercises the actual quad output path with the same local cull hints as byte assembly. */
public final class CopycatBoundaryCullingCheck {
    public static void main(String[] args) throws Exception {
        var add = BakedCopycatRenderContext.class.getDeclaredMethod("add", BakedQuad.class, Direction.class);
        add.setAccessible(true);
        int checked = 0;
        for (Direction face : Direction.values()) {
            for (float plane : new float[]{0, 0.25f, 0.5f, 0.75f, 1}) {
                for (boolean tilted : new boolean[]{false, true}) {
                    Vector3f[] vertices = new Vector3f[4];
                    for (int i = 0; i < 4; i++) {
                        vertices[i] = new Vector3f((i & 1) * 0.5f, (i >> 1) * 0.5f, 0);
                        float coordinate = plane + (tilted && i == 3 ? 0.125f : 0);
                        switch (face.getAxis()) {
                            case X -> vertices[i].x = coordinate;
                            case Y -> vertices[i].y = coordinate;
                            case Z -> vertices[i].z = coordinate;
                        }
                    }
                    int[] data = new int[32];
                    for (int i = 0; i < 4; i++) {
                        data[i * 8] = Float.floatToRawIntBits(vertices[i].x);
                        data[i * 8 + 1] = Float.floatToRawIntBits(vertices[i].y);
                        data[i * 8 + 2] = Float.floatToRawIntBits(vertices[i].z);
                    }
                    BakedQuad quad = new BakedQuad(data, -1, face, null, true, 0);
                    var builder = new QuadCollection.Builder();
                    var context = new BakedCopycatRenderContext(List.of(), builder, "test");
                    add.invoke(context, quad, face);
                    QuadCollection result = builder.build();
                    float boundary = face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0;
                    boolean shouldCull = !tilted && plane == boundary;
                    if (result.getQuads(face).size() != (shouldCull ? 1 : 0)
                            || result.getQuads(null).size() != (shouldCull ? 0 : 1)) {
                        throw new AssertionError("Wrong cull group: " + face + " plane=" + plane + " tilted=" + tilted);
                    }
                    checked++;
                }
            }
        }
        System.out.println("PASS: " + checked + " boundary, inset, and tilted quad culling cases");
    }
}
