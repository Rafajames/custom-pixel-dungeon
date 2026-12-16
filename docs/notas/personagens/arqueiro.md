# Arqueiro Arcano

## Pronto (main, 15/12)
- **Arco Espiritual** inicial evolui por faixa (propriedade + poder novo por faixa); os 4 arcos de
  drop saíram. Tocar no arco abre o menu de poderes ("Tiro comum" em cima). `ArcaneBow.java`, `WndBowPowers.java`.
- **Flechas** = um item só (pacote de 5, começa com 10). Para o Arqueiro, metade das varinhas que
  cairiam vira flechas. Cada poder gasta 1 flecha; os mais fortes gastam também energia.
- **Aljava** não ataca: guarda flechas (10 +5 por nível, sobe a cada 8 gastas), puxa as da mochila
  sozinha; poderes só usam as da aljava. Ícone muda por faixa.
- Flecha com cor do elemento: Perfurante verde com redemoinho, Gelo azul (congela de verdade),
  Dragão laranja, Chuva dourada (flechas espalhadas que cravam no chão), Marca vermelha, Salto roxo.
- Flecha cravada no inimigo (máx. 3, some quando ele morre).
- Tocar num inimigo longe atira com o arco (mesmo na mochila, `Hero.archerShotAt`); colado, usa a arma da mão.
- Chuva de Flechas: o turno só acaba quando a última flecha cai (antes travava às vezes).

## Preferências do James
- Não gostou de cortes (`Fx.slash`) na Perfurante. Flechas especiais (explosiva etc.) não combinavam: saíram.

## Falta
- Ícones repetidos das subclasses e habilidades de armadura (talvez via Gemini).
