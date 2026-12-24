#!/usr/bin/env bash
# Ensaio da publicação no GitHub de verdade, num release separado que nasce e some aqui.
# Nunca escreve no `latest`. Roda pelo botão: Actions -> APK -> Run workflow -> "ensaio".
# Uso: tools/ensaio_publicacao.sh novo.apk novo.zip   (precisa de GH_TOKEN, GH_REPO e ANDROID_HOME)
set -u
APK=$(realpath "$1"); ZIP=$(realpath "$2")
R=ensaio-publicacao   # fixo de propósito
D=$(mktemp -d); RUIM=0
GH_REAL=$(command -v gh)
BT=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
PLAT=$(ls "$ANDROID_HOME"/platforms/android-*/android.jar | sort -V | tail -1)
foto() { "$GH_REAL" api "repos/$GH_REPO/releases/tags/$1" -q '[.body, ([.assets[]|[.name,.id,.digest]]|sort)]'; }
apaga() { "$GH_REAL" release delete $R --yes --cleanup-tag >/dev/null 2>&1; }
trap 'apaga; rm -rf "$D"' EXIT
diz() { echo "ENSAIO $1: $2"; echo "- $1: **$2**" >> "${GITHUB_STEP_SUMMARY:-/dev/null}"; [ "$2" = certo ] || RUIM=1; }

VERDADEIRO=$(foto latest) || { echo "não li o release latest"; exit 1; }
apaga
mkdir "$D/ar" && "$GH_REAL" release download latest -D "$D/ar" || exit 1
"$GH_REAL" release create $R --prerelease --target "$GITHUB_SHA" --title "Ensaio da publicação (some sozinho)" \
  --notes "$("$GH_REAL" api "repos/$GH_REPO/releases/tags/latest" -q .body)" "$D"/ar/* >/dev/null || exit 1
ANTES=$(foto $R)

# barra NOME TEXTO comando...: tem que falhar com o TEXTO e deixar o release como estava
barra() {
  local nome=$1 texto=$2 saida; shift 2
  "$@" > "$D/log" 2>&1 && saida=0 || saida=$?
  cat "$D/log"
  # os números dos arquivos (id) também têm que ser os mesmos: nada foi apagado nem reenviado
  if [ "$saida" != 0 ] && grep -q "$texto" "$D/log" && [ "$(foto $R)" = "$ANTES" ] \
     && curl -fsSL -o "$D/baixado" "https://github.com/$GH_REPO/releases/download/$R/pixel-james.apk" \
     && cmp -s "$D/baixado" "$D/ar/pixel-james.apk"; then diz "$nome é barrado e a versão atual continua no ar" certo
  else diz "$nome é barrado e a versão atual continua no ar" ERRADO; fi
}

# 1. outra chave
keytool -genkeypair -keystore "$D/k" -storepass descartavel -keypass descartavel -alias a -dname CN=ensaio -keyalg RSA -validity 2 2>/dev/null
cp "$APK" "$D/chave.apk"
"$BT/apksigner" sign --ks "$D/k" --ks-pass pass:descartavel --min-sdk-version 19 "$D/chave.apk"
barra "assinatura errada" "assinatura errada" python3 tools/publicar.py publicar $R "$D/chave.apk" "$ZIP"

# 2. outro pacote
cat > "$D/AndroidManifest.xml" <<'X'
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.outro.jogo" android:versionCode="10" android:versionName="1">
<uses-sdk android:minSdkVersion="19"/><application android:hasCode="false"><meta-data android:name="james_build" android:value="999999"/></application></manifest>
X
"$BT/aapt2" link -o "$D/pacote.apk" -I "$PLAT" --manifest "$D/AndroidManifest.xml"
"$BT/apksigner" sign --ks "$D/k" --ks-pass pass:descartavel "$D/pacote.apk"
barra "pacote errado" "pacote errado" python3 tools/publicar.py publicar $R "$D/pacote.apk" "$ZIP"

# 3. teste dos andares vermelho: um commit de verdade que ficou vermelho
read -r SHA BR < <("$GH_REAL" api "repos/$GH_REPO/actions/workflows/teste.yml/runs?event=push&status=failure&per_page=1" -q '.workflow_runs[0]|[.head_sha,.head_branch]|join(" ")')
barra "teste vermelho" "terminou como 'failure'" python3 tools/publicar.py esperar-teste "$SHA" "$BR"

# 4. envio que falha sempre; 5. troca de nome que falha até desistir
mkdir "$D/bin"
cat > "$D/bin/gh" <<X
#!/usr/bin/env bash
if [ "\$FALHA" = envio ] && [ "\$1 \$2" = "release upload" ]; then echo "envio cortado (ensaio)" >&2; exit 1; fi
if [ "\$FALHA" = troca ] && [[ "\$*" == *"name=pixel-james.apk" ]]; then
  echo x >> "$D/trocas"; [ \$(wc -l < "$D/trocas") -le 5 ] && { echo "troca recusada (ensaio)" >&2; exit 1; }
fi
exec "$GH_REAL" "\$@"
X
chmod +x "$D/bin/gh"
barra "envio que falha" "envio cortado" env FALHA=envio PATH="$D/bin:$PATH" python3 tools/publicar.py publicar $R "$APK" "$ZIP"

env FALHA=troca PATH="$D/bin:$PATH" python3 tools/publicar.py publicar $R "$APK" "$ZIP" && S=0 || S=$?
curl -fsSL -o "$D/baixado" "https://github.com/$GH_REPO/releases/download/$R/pixel-james.apk"
if [ "$S" != 0 ] && cmp -s "$D/baixado" "$D/ar/pixel-james.apk"; then diz "troca que falha no meio devolve a versão anterior" certo
else diz "troca que falha no meio devolve a versão anterior" ERRADO; fi

# 6. a versão boa passa, mesmo depois das falhas acima; e rodar de novo não estraga nada
if python3 tools/publicar.py publicar $R "$APK" "$ZIP"; then diz "a versão boa passa" certo; else diz "a versão boa passa" ERRADO; fi
foto $R
if python3 tools/publicar.py publicar $R "$APK" "$ZIP" | grep "já está no ar"; then diz "repetir não estraga" certo; else diz "repetir não estraga" ERRADO; fi

[ "$(foto latest)" = "$VERDADEIRO" ] && diz "o release de verdade não foi tocado" certo || diz "o release de verdade não foi tocado" ERRADO
exit $RUIM
