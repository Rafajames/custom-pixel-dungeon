"""Junta os jogador_<classe>.csv do jogador de testes: resumo.txt, tudo.csv e graficos.png."""
import csv, glob, os, sys

src, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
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
lines = ["Jogador de testes: um personagem por linha", ""]
lines.append(f"{'personagem':<12} {'andar':>5} {'nível':>5} {'mortes':>6} {'sem comida':>10} {'1a morte':>8} {'travou':>6} {'mortos':>6} {'dano dado':>9} {'tomado':>7} {'itens':>5}")
for c, rs in sorted(by.items()):
    last = rs[-1]
    deaths = sum(int(r["mortes"]) for r in rs)
    first = next((r["andar"] for r in rs if int(r["mortes"]) > 0), "-")
    stuck = sum(1 for r in rs if "TRAVOU" in r.get("eventos", ""))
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
    fig, ax = plt.subplots(1, 2, figsize=(14, 5))
    for c, rs in sorted(by.items()):
        x = [int(r["andar"]) for r in rs]
        ax[0].plot(x, [int(r["nivel"]) for r in rs], label=c)
        acc, d = 0, []
        for r in rs:
            acc += int(r["mortes"]); d.append(acc)
        ax[1].plot(x, d, label=c)
    ax[0].set_title("Nível do herói por andar"); ax[0].set_xlabel("andar")
    ax[1].set_title("Mortes acumuladas por andar"); ax[1].set_xlabel("andar")
    for a in ax:
        a.grid(alpha=.3); a.spines[["top", "right"]].set_visible(False)
    ax[1].legend(fontsize=7, frameon=False)
    fig.tight_layout(); fig.savefig(os.path.join(out, "graficos.png"), dpi=110)
except Exception as e:
    print("sem gráfico:", e)
