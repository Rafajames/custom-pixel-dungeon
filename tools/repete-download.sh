#!/usr/bin/env bash
# Roda um comando e só repete quando o servidor das bibliotecas recusou o download (erro 429 e parecidos).
# Erro de compilação ou de teste NUNCA repete: sai vermelho na primeira.
# Uso: bash tools/repete-download.sh REGISTRO comando...
# VEZES (padrão 5) e ESPERA (segundos, padrão 45, cresce a cada vez) servem para o ensaio.
set -u
LOG=$1; shift
VEZES=${VEZES:-5}; ESPERA=${ESPERA:-45}
RECUSADO='Received status code (429|403|5[0-9][0-9])|Too Many Requests|Could not (GET|HEAD|download)|Server returned HTTP response code: (429|5[0-9][0-9])|([Rr]ead|[Cc]onnect) timed out|UnknownHostException|Connection reset'
# sinais de que chegou a compilar ou a testar: aí o vermelho é de verdade
DEFEITO='error: |^e: |Compilation (error|failed)|There were failing tests|Nenhum teste do core|AUTOTESTE'
for vez in $(seq 1 "$VEZES"); do
  "$@" > "$LOG" 2>&1 && saida=0 || saida=$?
  tail -40 "$LOG"
  [ "$saida" = 0 ] && exit 0
  grep -qE "$DEFEITO" "$LOG" && exit "$saida"
  grep -qE "$RECUSADO" "$LOG" || exit "$saida"
  [ "$vez" = "$VEZES" ] && break
  echo "::warning::download recusado pelo servidor; tentando de novo ($vez de $VEZES)"
  sleep $(( ESPERA * vez ))
done
echo "::error::o servidor recusou o download $VEZES vezes. Não é defeito do jogo: rode de novo mais tarde"
exit "$saida"
