# Besteiro (antigo Arqueiro Arcano; classe `ARCHER` no código)

## Pronto (etapa 1 e 2 no branch `claude/project-thread-ui7bli`, 19/12; ainda não no main)
- **Visual:** repintura do Ladino de couro do Shattered, com o sombreamento dele: cabelo preto (tons do Duelista)
  com franja, olhos pretos, gibão de couro, calça verde escura, bota marrom. Sem arma no sprite. Gerador:
  `tools/make_besteiro.py` (`make_hero_sprites.py` pula o `archer`). Arte da tela de escolha: arte conceitual do Gemini.
- **Besta de Anão** = o Arco Espiritual com outro nome e ícone, só para o Besteiro (`SpiritBow.besteiro()`); a
  Caçadora continua com o arco. Sem recarga. Evolui por faixa (`ArcaneBow.java`), menu `WndBowPowers.java`.
- **Virotes** = item `Arrows` (pacote de 5, começa com 10). **Aljava de Virotes** guarda (10 +5 por nível).
- Poderes: Tiro Perfurante, Virote de Gelo, Chuva de Virotes, Virote do Dragão, Marca do Caçador, Salto Arcano;
  cada um com a cor do seu elemento. Virote cravado no inimigo (máx. 3).
- **Subclasses** (`james/Besteiro.java`; nomes internos MARKSMAN/HUNTER mantidos):
  - **Sentinela**: +2 de visão; tiro comum +20% em quem está a 4+ casas. Talentos: Posto de Vigia (parado:
    +1/2/3 de visão e sente inimigos perto), Tiro Paciente (+10/20/30% por turno parado, até 3), Olho de Falcão
    (tiro em quem não te viu: +30/60/100%). Poder **Vigília** (47): parado, +3 de visão e tiro comum em dobro.
  - **Artífice**: poderes 20% mais baratos. Talentos: Virotes Reaproveitados (15/30/45% de o virote voltar),
    Mecanismo de Repetição (10/20/30% de segundo virote), Placas de Bronze (-10/20/30% de dano de longe).
    Poder **Torre de Besta** (48): besta no chão (até 3 casas) atira sozinha 10 turnos, metade do dano.
  - Ícones: `tools/make_besteiro_icons.py` (ícones do Shattered recoloridos). Prévia: `vitrine=arco` (BowShow).

## Preferências do James
- Nome **Besteiro**. "Atirador" fica para um personagem futuro com arma de fogo, vindo do futuro.
- Jogo medieval: nada de pólvora. Sem recarga (os poderes já gastam energia).
- Sprite do herói: só o personagem, de lado, repintando um herói do Shattered pixel a pixel (desenho "do zero"
  sem sombreamento e olho azul foram rejeitados).

## Falta
- James aprovar a prévia das subclasses e dar o ok para publicar no main.
- Ícones dos poderes antigos ainda mostram flechas.
