#!/usr/bin/env bash
# Checagem rápida e reproduzível (sem Maven, roda em qualquer sessão).
# Uso: bash scripts/check.sh            -> checagens rápidas (segundos)
#      CHECK_FULL=1 bash scripts/check.sh -> também roda os testes Java (precisa de Maven/Gradle liberados;
#                                            na nuvem do Claude não rodam: o CI faz isso)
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

# 4. Links relativos de docs/notas/README.md e CLAUDE.md existem
python3 -c '
import os, re, sys
bad = 0
for doc in ["docs/notas/README.md", "CLAUDE.md", "docs/README.md"]:
    if not os.path.exists(doc):
        print("FALHA: falta", doc); bad = 1; continue
    base = os.path.dirname(doc)
    for link in re.findall(r"\]\(([^)#\s]+)", open(doc, encoding="utf-8").read()):
        if link.startswith(("http", "mailto:")):
            continue
        if not os.path.exists(os.path.normpath(os.path.join(base, link))):
            print("FALHA: link quebrado em", doc, "->", link); bad = 1
sys.exit(bad)
' && ok "links de CLAUDE.md e docs/notas" || fail "link quebrado nas notas"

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
