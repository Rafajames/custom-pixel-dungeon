#!/usr/bin/env python3
"""python3 -W ignore tools/vilas/montar.py PASTA [carn_dubh caer_rhew camulodun emain_ard]: desenha as prévias das vilas"""
import sys,os,importlib
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import pecas; pecas.__all__=[n for n in dir(pecas) if not n.startswith("__")]
TINT=dict(carn_dubh=(.86,.9,1.0),caer_rhew=(.66,.78,.96),camulodun=None,emain_ard=None)
for n in sys.argv[2:] or list(TINT):
    im=importlib.import_module(n).V.render(TINT[n],.25 if n=='caer_rhew' else .9); im.resize((im.width*2,im.height*2),0).save('%s/%s.png'%(sys.argv[1],n)); print(n,im.size)
