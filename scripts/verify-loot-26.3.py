"""Compare packaged 26.3 drop counts with source tables for every property combination.

Models non-explosion drops; does not replace in-game loot codec/gameplay tests.
Usage: python scripts/verify-loot-26.3.py path/to/release.jar
"""
import itertools
import json
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'reconstructed/src/main/resources/data/copycats/loot_table'


def matches(condition, state):
    kind = condition.get('type', condition.get('condition'))
    if kind == 'minecraft:survives_explosion':
        return True
    if kind == 'minecraft:all_of':
        return all(matches(term, state) for term in condition['terms'])
    if kind in ('minecraft:match_block', 'minecraft:block_state_property'):
        return all(state.get(k) == v for k, v in condition.get('state', condition.get('properties', {})).items())
    raise AssertionError(f'Unsupported condition: {condition}')


def passes(node, state, modern):
    if modern:
        return 'condition' not in node or matches(node['condition'], state)
    return all(matches(c, state) for c in node.get('conditions', []))


def drops(table, state, modern):
    result = {}
    for pool in table['pools']:
        if not passes(pool, state, modern):
            continue
        assert pool['rolls'] == 1
        for entry in pool['entries']:
            assert entry['type'] == 'minecraft:item'
            if not passes(entry, state, modern):
                continue
            count = 1
            modifiers = entry.get('modifier', []) if modern else entry.get('functions', [])
            if isinstance(modifiers, dict):
                modifiers = [modifiers]
            for modifier in modifiers:
                if not passes(modifier, state, modern):
                    continue
                kind = modifier.get('type', modifier.get('function'))
                if kind == 'minecraft:set_count':
                    count = modifier['count'] + (count if modifier.get('add', False) else 0)
                else:
                    assert kind == 'minecraft:explosion_decay'
            result[entry['name']] = result.get(entry['name'], 0) + count
    return result


def states(table):
    properties = {}
    def walk(node):
        if isinstance(node, dict):
            for k, v in node.get('properties', {}).items():
                properties.setdefault(k, set()).add(v)
            for v in node.values():
                walk(v)
        elif isinstance(node, list):
            for v in node:
                walk(v)
    walk(table)
    for values in properties.values():
        values.add('0' if all(v.isdigit() for v in values) else ('false' if values <= {'true', 'false'} else '__other__'))
    for values in itertools.product(*properties.values()):
        yield dict(zip(properties, values))


with zipfile.ZipFile(sys.argv[1]) as jar:
    cases = tables = 0
    for path in SOURCE.rglob('*.json'):
        source = json.loads(path.read_text())
        built = json.loads(jar.read('data/copycats/loot_table/' + path.relative_to(SOURCE).as_posix()))
        for state in states(source):
            expected, actual = drops(source, state, False), drops(built, state, True)
            assert expected == actual, f'{path.name} {state}: expected {expected}, got {actual}'
            cases += 1
        tables += 1
    print(f'PASS: {cases} property combinations across {tables} loot tables')
