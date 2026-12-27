#!/usr/bin/env bash
# Ciclo rápido: testa e (se passar) publica, conferindo o resultado a cada 15 s.
# Só leva ao main um commit com "build" e "teste" verdes no GitHub, e espera a versão sair de verdade.
# Uso: tools/ciclo.sh [rapido|completo] [publicar]
set -u
MODE=${1:-rapido}; PUB=${2:-}
REPO=Rafajames/custom-pixel-dungeon
BR=$(git rev-parse --abbrev-ref HEAD); SHA=$(git rev-parse HEAD)
V=core/src/main/java/com/qsr/customspd/james/Version.java
if [ "$PUB" = publicar ]; then
  # o número que o James vê (1.0, 1.1...) sobe a cada publicação
  git fetch -q origin main
  if git diff --quiet origin/main HEAD -- "$V"; then echo "NAO PUBLICADO: suba o número em $V (mudança comum 1.1, grande 2.0)"; exit 1; fi
fi
git push -q origin "$BR" 2>/dev/null || git push -qu origin "$BR"
if [ "$MODE" = rapido ]; then gh workflow run teste.yml --ref "$BR" -f rapido=1; else gh workflow run teste.yml --ref "$BR"; fi
# acha a execução deste commit
for i in $(seq 1 40); do
  RUN=$(gh api "repos/$REPO/actions/workflows/teste.yml/runs?branch=$BR&event=workflow_dispatch&per_page=5" -q ".workflow_runs[]|select(.head_sha==\"$SHA\")|.id" | head -1)
  [ -n "$RUN" ] && break; sleep 3
done
[ -n "$RUN" ] || { echo "O TESTE NAO COMECOU"; exit 1; }
echo "teste: run $RUN"
# espera uma execução terminar, com limite (minutos); escreve a conclusão
espera_run() {
  local fim=$(( $(date +%s) + $2 * 60 )) st
  while [ "$(date +%s)" -lt "$fim" ]; do
    st=$(gh api "repos/$REPO/actions/runs/$1" -q '.status+" "+(.conclusion//"")' 2>/dev/null)
    case "$st" in completed*) echo "${st#completed }"; return 0;; esac
    sleep 15
  done
  echo "sem fim em $2 min"; return 1
}
espera_run "$RUN" 60 >/dev/null || { echo "O TESTE NAO TERMINOU EM 60 MIN"; exit 1; }
for i in $(seq 1 20); do
  git fetch -q --depth=1 origin relatorio
  git log -1 --format=%s FETCH_HEAD | grep -q "$SHA" && break; sleep 5
done
if ! git show FETCH_HEAD:relatorio.txt > /tmp/relatorio.txt 2>/dev/null; then
  echo "COMPILACAO FALHOU"; git show FETCH_HEAD:log.txt | grep -B2 -A4 "error:" | head -40; exit 1
fi
echo "andares OK: $(grep -c 'OK andar' /tmp/relatorio.txt)"
grep "FALHA\|FIM" /tmp/relatorio.txt
grep -q FALHA /tmp/relatorio.txt && exit 1
grep -q FIM /tmp/relatorio.txt || { echo "TESTE NAO TERMINOU"; tail -20 /tmp/relatorio.txt; exit 1; }
# acha a execução do envio (push) deste commit num branch: acha_run WORKFLOW BRANCH
acha_run() {
  local r
  for _ in $(seq 1 40); do
    r=$(gh api "repos/$REPO/actions/workflows/$1/runs?branch=$2&event=push&head_sha=$SHA" -q '.workflow_runs[0].id // empty' 2>/dev/null)
    [ -n "$r" ] && { echo "$r"; return 0; }; sleep 3
  done
  return 1
}
if [ "$PUB" = publicar ]; then
  # o main só aceita commit com "build" (apk.yml) e "teste" (teste.yml) verdes: confere antes de enviar
  for w in apk.yml teste.yml; do
    R=$(acha_run "$w" "$BR") || { echo "NAO PUBLICADO: $w nao rodou neste commit"; exit 1; }
    C=$(espera_run "$R" 60)
    [ "$C" = success ] || { echo "NAO PUBLICADO: $w terminou como '$C' (https://github.com/$REPO/actions/runs/$R)"; exit 1; }
  done
  # publicar = levar o branch para o main (só avança, nunca reescreve); o CI confere de novo e publica
  git fetch -q origin main
  if git merge-base --is-ancestor origin/main HEAD; then
    git -c push.negotiate=true push -q origin "$BR":main || { echo "NAO PUBLICADO: o main recusou o envio"; exit 1; }
    echo "No main. Esperando a versão sair (uns 5 min)"
    R=$(acha_run apk.yml main) || { echo "O main avancou, mas a publicacao nao comecou"; exit 1; }
    C=$(espera_run "$R" 90)
    if [ "$C" = success ]; then echo "PUBLICADO ($(gh api "repos/$REPO/releases/tags/latest" -q .body))"
    else echo "O main avancou, mas a versao NAO SAIU ('$C'): https://github.com/$REPO/actions/runs/$R"; exit 1; fi
  else
    echo "MAIN MUDOU POR OUTRA CONVERSA: fazer rebase em origin/main antes de publicar"; exit 1
  fi
fi
