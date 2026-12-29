# Notas para o Claude

Projeto: Custom Pixel Dungeon, jogo Android do James (repo `Rafajames/custom-pixel-dungeon`).

- **Responda em português simples, sem código.** O James não é programador; ele precisa entender o resultado.
- **Comece por `docs/notas/README.md`** e leia só o arquivo do assunto da conversa. Ele tem o que está pronto,
  o que o James prefere e o que falta. Atualize esse arquivo quando algo for decidido ou publicado, para a
  próxima conversa não precisar reler o histórico.
- **Toda mudança nova precisa de prévia (imagem ou GIF) aprovada pelo James antes de ir ao `main`.** Ele
  decide pelo visual; sem prévia ele não consegue dizer se o resultado está certo.
- **Arte só no estilo exato do Shattered Pixel Dungeon, com referência real antes de desenhar.** Arte sem
  referência sai com cara de outro jogo e ele já rejeitou isso.
- **Para criar um personagem novo** ("crie o personagem X"), siga o molde em `docs/personagens/MOLDE.md`: ele usa o Besteiro e o Lutador como modelo.
- **Antes de mexer nos personagens novos** (Lutador, Besteiro, Espectral, Invocador,
  Elemental), leia também `docs/personagens/CRITICA.md`: as decisões de equilíbrio estão lá.
- **Só o `main` publica o APK** (release `latest`, que o botão de atualizar do app usa). Não mude o nome do
  release nem de `pixel-james.apk`, nem o pacote `com.qsr.customspd` (no celular ele aparece como `com.qsr.customspd.indev`), nem a chave de
  assinatura: isso quebra a atualização. Pergunte antes.
- **Não existem saves antigos.** Não escreva código de compatibilidade de save.
- **Texto do jogo: base em inglês + tradução em português**, sempre os dois. Como fazer: `docs/notas/idiomas.md`.
- **Antes de mexer no código**, leia `docs/notas/regras-tecnicas.md` (o que quebra a partida, os mods ou a atualização) e
  ache o arquivo em `docs/notas/indice-james.md`. Arquivo novo em `james/` ganha uma linha nesse índice.
- **O Clérigo não é do James:** desenho e regras ficam iguais aos do Shattered. Só os golpes por arma e o combo são os mesmos dos outros heróis (pedido dele, 29/12).
- **Antes de encerrar, rode `bash scripts/check.sh`** (um hook também roda sozinho). É rápido e pega erro de
  script, JSON, link quebrado, idioma e arquivo fora do índice. Os testes do jogo rodam no GitHub a cada envio; também dá
  para montar e testar aqui (`docs/TESTES.md`).
- **Publicar no `main` (`tools/ciclo.sh ... publicar`) só com o ok do James na conversa.**
- Documentação geral: `docs/README.md`. Fluxo de branch e PR: `docs/FLUXO.md`.
