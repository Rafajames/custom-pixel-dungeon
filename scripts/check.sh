#!/usr/bin/env bash
# Checagem rápida e reproduzível (não baixa nada, roda em qualquer sessão).
# Uso: bash scripts/check.sh            -> checagens rápidas (segundos)
#      CHECK_FULL=1 bash scripts/check.sh -> também roda os testes Java (precisa das bibliotecas já baixadas;
#                                            o GitHub roda sempre)
set -u
cd "$(dirname "$0")/.." || exit 1
FAIL=0
fail() { echo "FALHA: $*"; FAIL=1; }
ok()   { echo "ok: $*"; }

# 1. Scripts de shell com erro de sintaxe
for f in tools/*.sh scripts/*.sh; do
  [ -f "$f" ] || continue
  bash -n "$f" 2>/dev/null && ok "sintaxe $f" || fail "erro de sintaxe em $f"
done

# 2. Scripts Python (só lê o código; não grava __pycache__)
PY=$(git ls-files 'tools/*.py' 'scripts/*.py')
if [ -n "$PY" ]; then
  # shellcheck disable=SC2086
  python3 -c '
import ast, sys
bad = 0
for f in sys.argv[1:]:
    try:
        ast.parse(open(f, encoding="utf-8").read(), f)
    except SyntaxError as e:
        print("FALHA: erro de sintaxe em", f, e); bad = 1
sys.exit(bad)
' $PY && ok "sintaxe Python ($(echo "$PY" | wc -l) arquivos)" || fail "erro de sintaxe Python"
fi

# 3. JSON de configuração do Claude
for f in .claude/*.json; do
  [ -f "$f" ] || continue
  if command -v jq >/dev/null; then
    jq empty "$f" 2>/dev/null && ok "JSON $f" || fail "JSON inválido em $f"
  fi
done

# 3b. JSON do jogo, dos mods e dos zips da loja (vírgula faltando = o inimigo do mod não nasce)
python3 - <<'PY' && ok "JSON do jogo e dos mods" || fail "JSON com erro de escrita no jogo ou num mod"
import glob, json, sys, zipfile
bad = 0
def confere(nome, dados):
    global bad
    try:
        json.loads(dados.decode("utf-8-sig"))
    except ValueError as e:
        print("FALHA:", nome, e); bad = 1
for raiz in ("core/src/main/assets", "marketplace"):
    for f in glob.glob(raiz + "/**/*.json", recursive=True):
        if "/gdx/" not in f:  # formato próprio do libGDX, não é JSON comum
            confere(f, open(f, "rb").read())
for z in glob.glob("store/*.zip"):
    with zipfile.ZipFile(z) as mod:
        for n in mod.namelist():
            if n.endswith(".json"):
                confere(z + ": " + n, mod.read(n))
sys.exit(bad)
PY

# 4. Links de todas as páginas .md e índice de james/
SAIDA=$(python3 tools/docs_check.py) && ok "documentação ($SAIDA)" || { echo "$SAIDA"; fail "documentação com link quebrado ou arquivo fora do índice"; }

# 4b. O robô de testes sabe dizer como cada partida terminou
SAIDA=$(python3 tools/jogador_situacao.py --teste) && ok "relatório do robô ($SAIDA)" || { echo "$SAIDA"; fail "o relatório do robô não reconhece algum tipo de falha"; }

# 4c. A publicação: cada tipo de falha é barrado e o release nunca fica sem arquivo
SAIDA=$(python3 tools/publicar.py --teste) && ok "publicação ($SAIDA)" || { echo "$SAIDA"; fail "a publicação deixaria passar uma versão errada ou o release sem arquivo"; }

# 5. Idiomas: texto em inglês no código e tradução em português completa
SAIDA=$(python3 tools/idiomas.py) && ok "idiomas" || { echo "$SAIDA" | tail -30; fail "textos sem inglês ou sem português (veja docs/notas/idiomas.md)"; }

# 6. Aviso (não falha): arquivos sensíveis rastreados pelo git
git ls-files | grep -E '\.(jks|keystore|p12|pem|key)$' | sed 's/^/aviso: arquivo de chave no repo: /'

# 7. Testes Java (opcional; o CI roda sempre)
if [ "${CHECK_FULL:-0}" = 1 ]; then
  bash gradlew core:test --no-daemon --offline && ok "testes Java" || fail "testes Java"
fi

if [ $FAIL = 0 ]; then echo "TUDO OK"; else echo "COM FALHAS"; fi
exit $FAIL
