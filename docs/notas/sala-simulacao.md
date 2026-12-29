# Sala de simulação

Pedido do James (29/12): uma sala grande e única para testar personagens, inimigos e poderes novos, sem montar outra a cada vez.

## Pronto (no branch, espera o ok do James para o `main`)
- Entrada: tela inicial, Ajustes, Modo James, "Sala de simulação". Fica guardada à parte (posição 100): não aparece nas partidas nem no ranking.
- Botão "Sala" na tela: herói (classe, subclasse, nível, força, melhorias, talentos), itens, inimigos (quantidade, lutando ou
  parados), chefes na arena deles, andar que dá a força e o cenário, repetir, limpar, encher tudo, zerar o contador.
- Opções só da sala: herói não leva dano, cargas infinitas, inimigos não morrem.
- "Pronto para o andar X" monta o herói com o nível, a força e as melhorias esperados naquele andar.
- Se o herói cai, a janela mostra o resumo e oferece repetir, limpar ou seguir.

## Conteúdo novo
- **Herói:** entra sozinho, pela lista de classes.
- **Inimigo:** entra sozinho se estiver no mapa de algum andar; se não, uma linha em `EXTRA` (`james/Sim.java`).
- **Chefe:** entra sozinho se estiver em `Bosses.DEFS`; com andar próprio, precisa de linha em `BOSSES`, `newLevel` e `face`.

## Usar em prévia e teste
- `Sim.enter(classe, subclasse, nível, andar)`, depois `Sim.add(inimigo, quantos)` ou `Sim.setArena(chefe)`. Exemplo: `james/testes/SimShow.java`.
- Vitrine `sala` grava o passeio; `sala_tudo1` a `4` conferem heróis, inimigos e chefes em menos de 2 minutos cada.

## Limite
- O teste abre a arena de Goo, Tengu, DM-300, Rei dos Anões e Yog e joga alguns turnos, mas não luta até o fim.
