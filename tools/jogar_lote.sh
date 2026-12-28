#!/bin/bash
# Várias partidas do robô de testes na mesma máquina, sem desenhar a tela. Monta o jogo uma vez por regra.
# Uso: bash tools/jogar_lote.sh SAIDA TRECHO CLASSES SEMENTES [nome=tabela ...]
#   bash tools/jogar_lote.sh /tmp/lote 71-100 todas "1 2 3"
#   bash tools/jogar_lote.sh /tmp/lote 71-100 "FIGHTER MAGE" 1 neutra= "b=70:.84:.68 100:.84:.68"
# TRECHO "" = o jogo todo. A tabela da regra é a do tools/alivio.py (vazia = o jogo como está no código).
# MINUTOS=limite por partida (120). JUNTAS=partidas ao mesmo tempo (uma por processador).
# HEROIS=pasta: o trecho começa com um herói guardado (heroi_ANDAR_CLASSE_SEMENTE.dat), e não com o montado. A partida longa guarda
#   os heróis ao chegar no 28, 53, 79 e 106 (a que começa com um guardado também, menos no primeiro andar), na pasta de cada partida. Com menos heróis que sementes, eles se repetem em mapas novos.
# JAMES_SUBCLASSE=1: joga com a segunda subclasse (no Invocador, o Doppelgänger); sem ela, com a primeira.
# Resultado: SAIDA/jogador-<regra>-<semente>-<CLASSE>/ (csv, relatorio, log e situacao).
set -u
raiz=$(cd "$(dirname "$0")/.." && pwd)

if [ "${1:-}" = --uma ]; then # uma partida: --uma MONTAGEM PASTA CLASSE TRECHO SEMENTE
	W=$2; D=$3; mkdir -p "$D/casa"
	export JAMES_AUTOTEST=$D JAMES_VITRINE=jogador JAMES_CLASSE=$4 JAMES_TRECHO=$5 JAMES_SEMENTE=$6 JAMES_TEMPO=${MINUTOS:-120}
	export HOME=$D/casa XDG_DATA_HOME=$D/casa LIBGL_ALWAYS_SOFTWARE=1 LP_NUM_THREADS=1
	if [ -n "${HEROIS:-}" ]; then
		guardados=("$HEROIS"/heroi_"${5%%-*}"_"$4"_*.dat)
		[ -f "${guardados[0]}" ] || { echo "$(basename "$D"): sem herói guardado de $4 no andar ${5%%-*} em $HEROIS"; exit 1; }
		export JAMES_HEROI=${guardados[$(( $6 % ${#guardados[@]} ))]}
	fi
	unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
	cd "$W/desktop" || exit 1
	for vez in 1 2 3; do
		rm -f "$D"/relatorio.txt "$D"/jogador_*.csv
		timeout $(( JAMES_TEMPO * 60 + 600 )) xvfb-run -a -s "-screen 0 720x400x24" java -Dstdout.encoding=UTF-8 -Xmx2g -XX:+ExitOnOutOfMemoryError \
			"-DSpecification-Title=Abyss Pixel Dungeon" -DImplementation-Title=com.qsr.customspd \
			-DSpecification-Version=2.1.0-1.0-INDEV -DImplementation-Version=10 \
			-cp "$(cat "$W/pecas.txt")" com.qsr.customspd.desktop.DesktopLauncher > "$D/log.txt" 2>&1
		echo "SAIDA $?" >> "$D/log.txt"
		python3 "$raiz/tools/jogador_situacao.py" "$D/log.txt" "$4" "$D" > "$D/frase.txt"; fim=$?
		[ $fim = 75 ] || break # só repete quando a partida nem começou
	done
	mv "$D/relatorio.txt" "$D/relatorio_$4.txt" 2>/dev/null; mv "$D/log.txt" "$D/log_$4.txt"; rm -rf "$D/casa"
	echo "$(basename "$D"): $(tail -1 "$D/frase.txt")"
	[ $fim = 0 ]; exit
fi

[ $# -ge 4 ] || { sed -n 2,12p "$0"; exit 1; }
mkdir -p "$1"; saida=$(cd "$1" && pwd); trecho=$2; classes=$3; sementes=$4; shift 4
[ "$classes" = todas ] && classes="FIGHTER ARCHER SPECTRAL SUMMONER DRUID WARRIOR MAGE ROGUE HUNTRESS DUELIST CLERIC ALCHEMIST"
[ $# = 0 ] && set -- "atual="
montagens=$(mktemp -d); trap 'rm -rf "$montagens"' EXIT
# a primeira montagem é uma cópia do código como está; as outras partem dela e só refazem o que a regra muda
base=
for r in "$@"; do
	nome=${r%%=*}; W=$montagens/$nome; mkdir "$W"
	if [ -z "$base" ]; then (cd "$raiz" && git ls-files -z --cached --others --exclude-standard | tar c --null -T - ) | tar x -C "$W"; base=$W
	else cp -a "$base/." "$W/"; (cd "$raiz" && cp core/src/main/java/com/qsr/customspd/james/Scaling.java "$W/core/src/main/java/com/qsr/customspd/james/"); fi
	(cd "$W" && { [ -z "${r#*=}" ] || python3 tools/alivio.py "${r#*=}" > /dev/null; } \
		&& bash gradlew -q -I "$raiz/tools/jogar_lote.init.gradle" desktop:pecas > "$saida/montagem_$nome.txt" 2>&1 && [ -s pecas.txt ]) \
		|| { echo "a regra $nome não montou: $saida/montagem_$nome.txt"; exit 1; }
done
echo "montado em ${SECONDS}s"
for s in $sementes; do for r in "$@"; do for c in $classes; do
	nome=${r%%=*}; printf '%s\0' "$montagens/$nome" "$saida/jogador-$nome-$s-$c" "$c" "$trecho" "$s"
done; done; done | xargs -0 -n 5 -P "${JUNTAS:-$(nproc)}" bash "$raiz/tools/jogar_lote.sh" --uma
fim=$?
echo "acabou em ${SECONDS}s"
[ $fim = 0 ]
