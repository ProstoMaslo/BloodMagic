#!/usr/bin/env bash
# Checks the two halves after ./gradlew assemble: does any class that stayed still name one that was cut out?
# Allowed: BloodMagic names the commands in the client jar, behind ServerPart.present().
set -euo pipefail
cd "$(dirname "$0")/../.."
python3 - build/libs <<'PY'
import glob, subprocess, sys, zipfile
root = 'wayoftime.bloodmagic.'
jars = {h: glob.glob(f'{sys.argv[1]}/*-{h}.jar') for h in ('server', 'client')}
full = [j for j in glob.glob(sys.argv[1] + '/*.jar') if not any(j in v for v in jars.values())]
assert len(full) == 1 and all(len(v) == 1 for v in jars.values()), (full, jars)
def classes(jar): return {n[:-6].replace('/', '.') for n in zipfile.ZipFile(jar).namelist() if n.endswith('.class')}
names = zipfile.ZipFile(jars['server'][0]).namelist()
strays = [n for n in names if n.startswith('assets/') and not n.endswith(('/', 'lang/en_us.json'))]
assert not strays, strays[:5]
assert sum(n.startswith('data/bloodmagic/schematics/') and n.endswith('.json') for n in names) > 50, 'the server needs the dungeon rooms'
everything, bad = classes(full[0]), 0
allowed = {'server': set(), 'client': {(root + 'BloodMagic', root + 'command.CommandBloodMagic')}}
for half, (jar,) in jars.items():
    have = classes(jar); cut = everything - have
    print(f'{half}: {len(have)} classes, {len(cut)} cut out')
    assert cut
    deps = subprocess.run(['jdeps', '-verbose:class', '--multi-release', '21', '--ignore-missing-deps', jar], capture_output=True, text=True).stdout
    seen = 0
    for line in deps.splitlines():
        p = line.split()
        if len(p) >= 3 and p[1] == '->' and p[0].startswith(root):
            seen += 1
            if p[2] in cut and (p[0], p[2]) not in allowed[half] or half == 'server' and p[2].startswith('net.minecraft.client.'):
                print(f'  {p[0]} still names {p[2]}'); bad += 1
    assert seen > 1000, 'jdeps found almost nothing'
sys.exit(1 if bad else 0)
PY
