---
name: verify
description: Checa uma mudança do Custom Pixel Dungeon antes de encerrar: scripts, JSON, links das notas e testes do CI. Use depois de editar código, ferramentas ou documentação.
---

# Verificar mudança (Custom Pixel Dungeon)

1. Rode `bash scripts/check.sh` (scripts, JSON, links, idiomas e índice). É rápido e não precisa de rede.
   - Se falhar, corrija só o que apareceu e rode de novo.
2. Se mexeu em código Java ou Kotlin, envie o branch (`git push -u origin <branch>`). Todo envio roda o `APK` (testes de
   regra, APK e versão de PC) e o `Teste dos andares`. Veja o resultado dos dois com
   `gh api "repos/Rafajames/custom-pixel-dungeon/actions/runs?branch=<branch>&per_page=5" -q '.workflow_runs[]|.name+" "+.status+" "+(.conclusion//"")'`.
   Também dá para montar e testar aqui: `docs/TESTES.md`.
3. Se mexeu em mapas ou geração de andares, o teste completo é `tools/ciclo.sh completo`
   (sem `publicar`). Não rode `publicar` sem o ok do James. Só saiu se terminar com "PUBLICADO (build=N)".
4. Para mudança visível no jogo, a prévia (imagem ou GIF) precisa do ok dele antes do `main`.

## Relatório
Responda em português simples, sem código: o que foi checado, o que passou, o que falta
e o que depende do James (ex.: "prévia aprovada?", "publicar no main?").
Diga claramente quando algo não foi testado (ex.: "não abri no celular").
