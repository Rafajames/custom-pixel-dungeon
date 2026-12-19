---
name: verify
description: Checa uma mudança do Custom Pixel Dungeon antes de encerrar: scripts, JSON, links das notas e testes do CI. Use depois de editar código, ferramentas ou documentação.
---

# Verificar mudança (Custom Pixel Dungeon)

1. Rode `bash scripts/check.sh`. É rápido e não precisa de rede.
   - Se falhar, corrija só o que apareceu e rode de novo.
2. Se mexeu em código Java (`core/`, `android/`), o build não roda aqui (sem Maven).
   Confira no CI: envie o branch (`git push -u origin <branch>`) e veja o workflow `APK`
   com `gh run list --branch <branch>`. Ele roda os testes em todo push.
3. Se mexeu em mapas ou geração de andares, o teste completo é `tools/ciclo.sh completo`
   (sem `publicar`). Não rode `publicar` sem o ok do James.
4. Para mudança visível no jogo, a prévia (imagem ou GIF) precisa do ok dele antes do `main`.

## Relatório
Responda em português simples, sem código: o que foi checado, o que passou, o que falta
e o que depende do James (ex.: "prévia aprovada?", "publicar no main?").
Diga claramente quando algo não foi testado (ex.: "o build Java só roda no CI").
