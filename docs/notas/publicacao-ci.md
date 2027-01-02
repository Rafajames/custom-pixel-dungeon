# Publicação, CI e testes

## Como funciona
- **PC (Windows) desligado** (James, 02/01/2027: "não quero mais atualizar para PC"). O job `pc` não roda
  (`if: false && ...` em `apk.yml`); o zip `pixel-james-windows.zip` que já está no release é baixado de volta e sobe
  igual, sem mudar. Só o celular é atualizado. Para religar: ver o comentário no job `pc`.
- `main` é o jogo pronto e o **único** que publica: `apk.yml` gera `pixel-james.apk` no release **`latest`**. O app procura atualização ali: **não mudar o nome do release nem do arquivo.**
- **O `main` só publica com tudo verde** (24/12): checagens, testes de regra, APK, teste dos andares
  do mesmo commit; depois confere pacote, assinatura e número. Quem decide é `tools/publicar.py`, no job `publicar`.
  O arquivo antigo só é apagado depois que o novo está no lugar.
- **Avançar o `main` não quer dizer que a versão saiu.** `tools/ciclo.sh` espera e diz "PUBLICADO (build=N)" ou "NAO SAIU".
- **Número que o James vê** (27/12): 1.0, 1.1, 1.2...; mudança comum sobe para 1.1, mudança grande vira 2.0. Está em
  `james/Version.java`, e `tools/ciclo.sh ... publicar` recusa se ele não subiu. O `build=N` continua por dentro: é ele que o
  Android e a atualização automática comparam, não pode voltar. Nas notas do release: `build=N versao=1.0`.
- **Não saiu?** Abrir a execução do APK no `main`. Teste dos andares vermelho por azar: rodar de novo o
  `teste.yml` daquela execução e depois o job `publicar`. Defeito de verdade: consertar e enviar outro commit.
- **Exceção:** Actions → APK → Run workflow, no `main`, com o `motivo` escrito. Pula só o teste dos andares, e o motivo fica
  no resumo da execução. Só com ok do James.
- **Mudou a publicação ou a montagem do APK?** Antes do `main`, rodar no branch com `ensaio` marcado: usa um release
  separado (`ensaio-publicacao`) que some no fim. `python3 tools/publicar.py --teste` ensaia as falhas de envio sem rede.
- Download recusado (429) repete sozinho até 5 vezes (`tools/repete-download.sh`). Erro de compilação ou de teste não repete.
- Proteção do `main` (B2): **dispensada pelo James em 24/12**, não propor de novo. Registro em `docs/transferencias/ETAPA_B1_B2.md`.
- Branches de trabalho `claude/...`. Publicar com `tools/ciclo.sh rapido publicar` (teste dos andares
  no CI e avança o `main`). `completo` joga os 137 andares (para mudanças em mapas).
- `teste.yml` roda teste rápido em todo push; com `vitrine=<nome>` grava prévias no branch `relatorio`.
- Anotar mudanças em `docs/CHANGELOG.md` (vira a tela de Mudanças do jogo).
- Branches antigos viraram etiquetas `arquivo/*`. `original` = jogo sem mudanças do James.
- Detalhes: `docs/FLUXO.md`, `docs/TESTES.md`.
- Ferramentas de teste e cenas de prévia (`AutoTest`, `Explorador`, `*Show`) ficam em `james/testes/`.
- Checagem rápida antes de encerrar: `bash scripts/check.sh` (scripts, JSON, links de todas as páginas, idiomas, índice de `james/`). `CHECK_FULL=1` também roda os testes Java.
- Permissões e segredos do Claude: `.claude/settings.json` (bloqueia ler chaves e `git reset --hard`, força push e apagar branch; pedir ok para `push` no `main`). `.github/CODEOWNERS` marca os arquivos críticos.
- **Mudou custo, dano, cura, duração ou dono de um poder de propósito?** Mude também no teste, no mesmo envio: `PowerTableTest.kt` (custo, nome, dono) e `james/testes/PowerCheck.java` (dano e efeito, também dos especiais de cajado). Sem isso o GitHub fica vermelho.
- `JAMES_PODERES=20` no teste dos andares pula os andares e repete só as medidas dos poderes e o salvar e abrir.
- Zero testes executados é falha, no `core:test` e no teste dos andares.

## Limites do Claude aqui
- Dá para montar aqui desde 23/12 (Maven e o repositório do Android liberados), com Java 17. Como fazer: `docs/TESTES.md`. O APK que vale é sempre o do GitHub.
- Push de branch funciona; apagar branch/etiqueta e mexer em configurações do repo não.
- Artefatos do Actions bloqueados: usar `relatorio` ou o release.
- `teste.yml` às vezes falha com "textura nao carregou": rodar de novo uma vez (agora isso segura a publicação).
- Classe que parece sem uso pode ser criada pelo nome, por mapa ou mod: `levels/`, `items/`, `actors/mobs/`,
  `plants/`, armadilhas. Por isso `LastShopLevel`, `DeadEndLevel` e `MerchantsBeacon` ficam.
- Regras de código (Java 17, Android antigo, gravação, mods): [regras-tecnicas.md](regras-tecnicas.md).

## Jogador de testes (rodada por personagem)
- `jogador.yml` roda só pelo botão (o James desligou a rodada da madrugada em 23/12; não religar). Resultados no branch `jogador-resultados` (`ultimo/`, `rodadas/`, `conferencia/` para rodadas de outro branch). As cópias para o James ficam em `/mnt/project-files/jogador/noturna_DD-MM/`.
- **Partida rápida** (26/12): o robô não pinta mais a tela (era 95% do tempo; `JAMES_DESENHAR=1` volta a pintar). A luta não muda, só o relógio. `tools/jogar_lote.sh` monta o jogo uma vez e joga 4 partidas ao mesmo tempo, aqui ou no GitHub.
- Para comparar regras de dificuldade não precisa mais mudar o `jogador.yml`: campos `regras` (`atual=; b=70:.84:.68 100:.84:.68`) e `semente` (`1 2 3`). Resultado em `conferencias/regras_<número da rodada>/`, uma pasta por partida. Precisa do `alivio.py` (hoje só nos branches de dificuldade).
- Para rodar só alguns personagens: campo `classes` (ex.: `ARCHER,CLERIC`); `minutos` (padrão 120).
- Elemental (virou Druida) e Necromante (subclasse do Invocador, 23/12) não existem mais como personagens.
- **Como cada partida terminou** (24/12): `resumo.txt` e `situacao.md` abrem com "RODADA COMPLETA" ou "RODADA INCOMPLETA" e um motivo por personagem: concluída, herói morreu de vez, jogo travado, memória cheia, o jogo fechou, erro do robô, download recusado, não abriu, sem resultado. Só "concluída" fica verde. Quem decide é `tools/jogador_situacao.py` (`--teste` confere os casos).
- Os números de uma partida que não terminou bem não servem para equilíbrio. O Lutador de 23/12 (andar 72) é um caso: foi erro do robô.
- O robô só age com os turnos parados e na vez do herói (`Actor.holdTurns` e `Actor.isActing`). Código novo no `Explorador` entra depois desse ponto.
- "PULOU O ANDAR" é o robô que não achou caminho (antes aparecia como "TRAVOU"). Não é jogo travado.
- O Maven Central responde 429 com muitas máquinas juntas: o lote monta pelo espelho do Google (`tools/jogar_lote.init.gradle`).
- Erro de lista no fogo (Burning percorrendo a mochila ao mesmo tempo que outra thread) foi corrigido com uma cópia da lista (21/12).
- Uma rodada só varia muito (Clérigo e Caçadora morreram no 80 e no 56 num dia e chegaram ao 137 no outro): olhar 3 rodadas antes de mexer em equilíbrio.
