#!/usr/bin/env python3
"""
Replaces star imports (checkstyle's AvoidStarImport) with the classes each file uses, looked up in: this source tree,
the JDK's java.base module and the given jars.
Usage: python3 scripts/expand_star_imports.py <jdk java.base.jmod> <jar>... -- <file.java>...
"""
import os
import re
import sys
import zipfile

args = sys.argv[1:]
sep = args.index('--')
archives, files = args[:sep], args[sep + 1:]

packages = {}


def add(cls_path):
    if not cls_path.endswith('.class') or '$' in cls_path:
        return
    p = cls_path[:-6]
    if p.startswith('classes/'):
        p = p[len('classes/'):]
    pkg, _, name = p.rpartition('/')
    packages.setdefault(pkg.replace('/', '.'), set()).add(name)


for a in archives:
    with zipfile.ZipFile(a) as z:
        for n in z.namelist():
            add(n)

for root in ['src/main/java', 'src/test/java']:
    for dp, _, fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'):
                rel = os.path.relpath(os.path.join(dp, f), root)
                add(rel[:-5] + '.class')

for path in files:
    src = open(path, encoding='utf-8').read()
    stars = re.findall(r'^import ([\w.]+)\.\*;\n', src, re.M)
    if not stars:
        continue
    body = re.sub(r'^import .*;\n', '', src, flags=re.M)
    # char literals first (a quote in one must not open a "string"), then comments and strings in one pass
    body = re.sub(r"'(?:\\.|[^'\\])'", "''", body)
    body = re.sub(r'"(?:\\.|[^"\\\n])*"|//[^\n]*|/\*.*?\*/', ' ', body, flags=re.S)
    words = set(re.findall(r'\b[A-Z]\w*\b', body))
    explicit = set(re.findall(r'^import [\w.]+\.(\w+);', src, re.M))
    for pkg in stars:
        names = sorted(n for n in packages.get(pkg, ()) if n in words and n not in explicit)
        repl = ''.join(f'import {pkg}.{n};\n' for n in names)
        if pkg not in packages:
            print(f'{path}: unknown package {pkg}, left as is', file=sys.stderr)
            continue
        src = src.replace(f'import {pkg}.*;\n', repl, 1)
        explicit |= set(names)
    open(path, 'w', encoding='utf-8').write(src)
    print('expanded', path)
