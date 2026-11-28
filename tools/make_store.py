#!/usr/bin/env python3
"""Gera a pasta store/ (loja de mods) a partir de marketplace/. Rodar na raiz do repositório."""
import json, os, shutil, zipfile

SRC, OUT = 'marketplace', 'store'
shutil.rmtree(OUT, ignore_errors=True)
os.makedirs(OUT)
names = []
with zipfile.ZipFile(f'{OUT}/Summary.zip', 'w', zipfile.ZIP_DEFLATED) as summary:
    for name in sorted(os.listdir(SRC)):
        folder = os.path.join(SRC, name)
        info = os.path.join(folder, 'mod_info.json')
        icon = os.path.join(folder, 'mod_icon.png')
        if not (os.path.isfile(info) and os.path.isfile(icon)):
            print('ignorado:', name)
            continue
        json.load(open(info, encoding='utf-8-sig'))
        names.append(name)
        summary.write(info, f'Summary/{name}.json')
        summary.write(icon, f'Summary/{name}.png')
        for i in range(1, 6):
            preview = os.path.join(folder, f'mod_preview_{i}.png')
            if os.path.isfile(preview):
                summary.write(preview, f'Summary/{name} {i}.png')
        with zipfile.ZipFile(f'{OUT}/{name}.zip', 'w', zipfile.ZIP_DEFLATED) as mod:
            for root, _, files in os.walk(folder):
                for f in files:
                    path = os.path.join(root, f)
                    mod.write(path, os.path.relpath(path, SRC))
    summary.writestr('Summary/mod_list.json', json.dumps(names))
print(len(names), 'mods')
