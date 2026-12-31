# Chefes

## Pronto (main)
- **17 chefes refeitos** (11/12): salas grandes, 3 fases (66%/33%), mecânicas que obrigam a se mover, no estilo do DM-300.
- **Mini chefes por tema**: 1 arena no último andar de cada mini região (21), com o cenário dela (`Bosses.MINI_BOSS`).
- **Nenhum chefe repetido**: Rainha Aranha (Colmeia), Mímico (Castelos), 3 novos (Rasgador Ancestral/Abismo,
  Olho do Vazio/Vazio, Protótipo DM-X/Laboratório). Lorde Demônio, Senhor das Trevas e Máquina viraram inimigos errantes.
- Ao vencer, a saída (escada de descer) fica **em cima** da arena e a entrada **embaixo** (17/12); o teste confere.
- Chefes de região nos andares 27, 52, 78, 105, 136. Ao vencer, abre portal para o povoado.
- **Chefe final: Aldric, o Cavaleiro Caído** (`Guardian.java`), de lado como o herói, vários golpes + onda de corte.
  Deixa a **Lâmina de Aldric** (+3), que vai junto na volta no tempo e sobe com o nível do herói.

- **Fera Ratazana (20/12, publicado):** só sente dano enquanto come a isca (`ArenaStuff.Bait`, item da arena, não é comida);
  isca nova cai na arena se não houver nenhuma. Isca com brilho verde.

- **Voltar à arena no meio da luta (26/12, em branch):** durante a luta a arena não tem escadas, e voltar a ela (pelo mapa,
  ou subindo do andar de baixo) fechava o jogo nos andares de mini chefe. Agora o herói volta para onde a luta
  começou e ela continua. `Level.arrivalCell`; conferido por `testes/ArenaReturn`.

- **Portal de volta (31/12, em branch `claude/project-thread-kz7g83`, sem publicar):** ao vencer cada um dos 21 mini chefes, abre perto do herói um portal para a vila da região. O menu dá também a vila inicial (onde fica a
  Sacerdotisa) e o mapa. O portal fica aberto. Para voltar, o portal da vila leva ao andar mais fundo alcançado. Os chefes
  dos andares 27, 52, 78 e 105 continuam com o portal que já tinham. As salas secretas de missão ficaram sem. Escolhas do Claude.
  `Towns.openHome`, `Portal.WndHome`; conferido por `testes/ArenaReturn` e pela vitrine `portalchefe`. James dispensou a prévia.
- **Volta a pé (James, 31/12, mesmo branch):** depois de pegar o Amuleto de Yendor no 137 nenhum portal funciona (ficam escuros), nem o
  da vila, nem a ida da Runa de Teleporte a uma vila; continua assim se ele escolher "Continuar jogando" no final. Voltar no
  tempo começa um jogo novo, do 1º andar, com os portais fechados até vencer cada chefe. O 136 não abre portal. `Portal.closed`.

## Preferências do James
- Placa (20/12, publicada): não tapa mais a passagem; ao encostar nela, o texto abre sozinho (antes só pela lupa).
- Andares que o robô de testes não consegue sair (7, 12, 17... 27): causa ainda não achada. O teste agora grava o mapa em texto quando trava (publicado junto com a placa).
- Chefes não podem ser fáceis nem iguais. Só arte do próprio jogo.
- Aldric: braços precisam mexer de verdade (nada de só girar a espada), variações de golpe e golpe de longe.

## Falta
- Aldric: ele gostou dos golpes mas acha o desenho fraco (manteve por enquanto). Aguardando ele jogar.
- Confirmar se os 3 chefes novos ficam nas mini regiões (hoje ainda há repetidos na tabela).
