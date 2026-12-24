"""Junta os jogador_<classe>.csv do jogador de testes: resumo.txt, situacao.md, tudo.csv e graficos.png.

Uso: python3 tools/jogador_resumo.py partes saida [CLASSE,CLASSE...]   (as classes que deviam ter jogado)
     python3 tools/jogador_resumo.py --conferir saida                  (sai com 1 se a rodada não está completa)
"""
import csv, glob, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jogador_situacao import NOMES as FINAIS, ler

if sys.argv[1] == "--conferir":
    # sem o arquivo, o próprio resumo falhou: também é rodada incompleta
    try:
        primeira = open(os.path.join(sys.argv[2], "situacao.md"), encoding="utf-8").readline().strip()
    except OSError:
        primeira = "RODADA INCOMPLETA: o resumo não foi feito"
    print(primeira)
    if not primeira.startswith("RODADA COMPLETA"):
        print("::error::" + primeira)
        sys.exit(1)
    sys.exit(0)

src, out = sys.argv[1], sys.argv[2]
esperadas = [c.strip().upper() for c in (sys.argv[3] if len(sys.argv) > 3 else "").split(",") if c.strip()]
os.makedirs(out, exist_ok=True)
NOMES = {"FIGHTER": "Lutador", "ARCHER": "Besteiro", "SPECTRAL": "Espectral", "SUMMONER": "Invocador",
         "DRUID": "Druida", "WARRIOR": "Guerreiro", "MAGE": "Mago",
         "ROGUE": "Ladino", "HUNTRESS": "Caçadora", "DUELIST": "Duelista", "CLERIC": "Clérigo"}

# como cada partida terminou; personagem esperado sem registro também aparece
finais = {}
for f in glob.glob(os.path.join(src, "log_*.txt")):
    c = os.path.basename(f)[4:-4]
    finais[c] = ler(f)
for c in esperadas:
    finais.setdefault(c, ("sem_resultado", "sem registro da partida"))
certas = [c for c, (cod, _) in finais.items() if cod == "concluida"]
completa = bool(finais) and len(certas) == len(finais)
titulo = f"RODADA {'COMPLETA' if completa else 'INCOMPLETA'}: {len(certas)} de {len(finais)} partidas concluídas"
situ = [titulo, ""]
for c, (cod, motivo) in sorted(finais.items(), key=lambda x: (x[1][0] == "concluida", x[0])):
    situ.append(f"- {NOMES.get(c, c)}: {FINAIS[cod]} ({' '.join(motivo.split())[:300]})")
if not completa:
    situ += ["", "Os números das partidas que não terminaram bem não servem para medir equilíbrio."]
open(os.path.join(out, "situacao.md"), "w", encoding="utf-8").write("\n".join(situ) + "\n")
rows = []
for f in sorted(glob.glob(os.path.join(src, "jogador_*.csv"))):
    with open(f, encoding="utf-8") as fh:
        rows += list(csv.DictReader(fh))
if rows:
    with open(os.path.join(out, "tudo.csv"), "w", newline="", encoding="utf-8") as fh:
        w = csv.DictWriter(fh, fieldnames=list(rows[0].keys()))
        w.writeheader(); w.writerows(rows)
by = {}
for r in rows:
    by.setdefault(r["classe"], []).append(r)
lines = situ + ["", "Jogador de testes: um personagem por linha", ""]
lines.append(f"{'personagem':<12} {'andar':>5} {'nível':>5} {'mortes':>6} {'sem comida':>10} {'1a morte':>8} {'pulou':>6} {'mortos':>6} {'dano dado':>9} {'tomado':>7} {'itens':>5}")
for c, rs in sorted(by.items()):
    last = max(rs, key=lambda r: int(r["andar"]))
    deaths = sum(int(r["mortes"]) for r in rs)
    first = next((r["andar"] for r in rs if int(r["mortes"]) > 0), "-")
    stuck = sum(1 for r in rs if "PULOU O ANDAR" in (r.get("eventos") or ""))
    nofood = sum(int(r.get("sem_comida") or 0) for r in rs)
    lines.append(f"{c:<12} {last['andar']:>5} {last['nivel']:>5} {deaths:>6} {nofood:>10} {first:>8} {stuck:>6} "
                 f"{sum(int(r['inimigos_mortos']) for r in rs):>6} {sum(int(r['dano_dado']) for r in rs):>9} "
                 f"{sum(int(r['dano_tomado']) for r in rs):>7} {sum(int(r['itens']) for r in rs):>5}")
for f in sorted(glob.glob(os.path.join(src, "relatorio_*.txt"))):
    for l in open(f, encoding="utf-8"):
        if "JOGADOR fim" in l:
            lines.append(l.strip())
open(os.path.join(out, "resumo.txt"), "w", encoding="utf-8").write("\n".join(lines) + "\n")
print("\n".join(lines))
try:
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    cores = plt.get_cmap("tab20").colors[::2] + plt.get_cmap("tab20").colors[1::2]
    fig, ax = plt.subplots(1, 3, figsize=(18, 6))
    for i, (c, rs) in enumerate(sorted(by.items())):
        cor = cores[i % len(cores)]
        nome = NOMES.get(c, c)
        rs = [r for r in rs if int(r["andar"]) > 0]  # povoados (andar 0) ficam fora do gráfico
        if not rs:
            continue
        x = [int(r["andar"]) for r in rs]
        series = [[int(r["nivel"]) for r in rs]]
        for col in ("mortes", "sem_comida"):
            acc, d = 0, []
            for r in rs:
                acc += int(r.get(col) or 0); d.append(acc)
            series.append(d)
        for a, y in zip(ax, series):
            a.plot(x, y, color=cor, lw=1.6)
            a.annotate(nome, (x[-1], y[-1]), xytext=(4, 0), textcoords="offset points", fontsize=8, color=cor, va="center")
    ax[0].set_title("Nível do herói em cada andar")
    ax[1].set_title("Mortes somadas (sem contar fome)")
    ax[2].set_title("Vezes que faltou comida (somadas)")
    for a in ax:
        a.set_xlabel("andar"); a.set_xlim(0, 160)
        a.grid(alpha=.3); a.spines[["top", "right"]].set_visible(False)
    fig.tight_layout(); fig.savefig(os.path.join(out, "graficos.png"), dpi=110)
except Exception as e:
    print("sem gráfico:", e)
