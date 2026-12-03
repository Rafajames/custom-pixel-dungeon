# Changelog

## 02/12/2026 — `feature/complete-game-evolution`

Base: `ccr-315be71a-4dd36l` (contém `stage`, `apk` e `teste-andares`). Formato de save inalterado.

### Correções de jogabilidade
- **Evolução +II e +III voltaram a ser possíveis.** Os fragmentos da bancada eram trocados sozinhos por
  Pergaminho de Melhoria a cada 10, então nunca dava para juntar os 10/20 que as evoluções pedem.
  Agora os fragmentos se acumulam e o item ganha a ação **TROCAR** (10 → 1 Pergaminho de Melhoria),
  usada só quando o jogador quiser. Fragmentos de saves antigos continuam valendo.
- **Evolução não dá mais encantamento/glifo de graça.** Peças sem encantamento ganhavam um aleatório
  a cada nível somado na evolução. Agora o encantamento existente é mantido e nenhum novo é sorteado.

### Sistema de mods
- **Segurança:** zips da loja com caminhos que saem da pasta (`../`) são recusados (proteção contra Zip Slip).
- **Atualização segura:** o mod novo é extraído em `MODS_TMP` e só então substitui o antigo; se o
  download falhar, a versão instalada continua lá.
- `mod_info.json` quebrado ou com tipo errado faz só aquele mod ser ignorado, sem travar a lista.
- Falha ao ler a loja não deixa mais a pasta `Summary` perdida dentro de `MODS/`.

### Técnico
- Primeiros testes automatizados (JUnit 4.13.2) em `core/src/test`: 5 testes do descompactador de mods.
- CI (`.github/workflows/apk.yml`) agora roda `core:test`, gera o APK como artefato (o .jar do Desktop foi retirado: o foco é só o celular). A publicação no release `latest` continua acontecendo só na branch `apk`.
