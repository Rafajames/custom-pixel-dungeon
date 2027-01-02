# Regras de trabalho

## Regras do James
- Responder em **português simples**. Ele não é programador: explicar o resultado, não o código.
- **Toda mudança nova precisa de prévia** (imagem ou GIF) aprovada por ele **antes do `main`**.
  - Ele não quer ficar baixando APK de teste: mande imagens/GIF.
  - Quando não há tela para ver (ex.: atualização automática, documentação), pode ir direto ao
    `main` e melhorar depois (só ele joga por enquanto).
- Se ele pediu a coisa ou disse "pode liberar"/"aprovo"/"perfeito", isso é a aprovação.
- **Não existem saves antigos**: não escrever código de compatibilidade de save.
- O Clérigo **não é dele**: regras iguais às do Shattered, não mexer. O desenho segue os outros heróis desde a 1.20.
- Mudar o pacote `com.qsr.customspd` (instalado como `com.qsr.customspd.indev`), a chave de assinatura ou o nome
  `pixel-james.apk` quebra a atualização: perguntar antes.
- Código: ler [regras-tecnicas.md](regras-tecnicas.md) antes de mexer; achar o arquivo em [indice-james.md](indice-james.md).
- Arte: ver [arte.md](arte.md). Nunca criar coisa com pouca referência.

## Como as prévias são feitas
- `teste.yml` (Actions → Run workflow) com o campo `vitrine=<nome>` monta uma cena no jogo e
  grava quadros no branch `relatorio`; o GIF é montado com Python/PIL.
- Imagens enviadas ao James ficam em `/mnt/project-files/<assunto>/`.
- Downloads de artefatos do Actions são bloqueados no Claude: usar o branch `relatorio` ou o release.

## Fluxo
- Trabalhar num branch `claude/...`, a partir do `main`. Publicar com `tools/ciclo.sh rapido publicar`
  depois do ok. Anotar no `docs/CHANGELOG.md`. Detalhes em [publicacao-ci.md](publicacao-ci.md).
- Atualizar a nota do assunto em `docs/notas/` quando algo for decidido ou publicado.
