# Besteiro (antigo Arqueiro Arcano; classe `ARCHER` no código)

## Pronto (main, 19/12: visual, nomes e subclasses)
- **Especial: Virote Triplo** (24/12, `ClassSpecial`): três virotes de uma vez no mesmo inimigo. James quis os virotes menores no voo.
- **Visual:** repintura do Ladino de couro do Shattered, com o sombreamento dele: cabelo preto (tons do Duelista)
  com franja, olhos pretos, gibão de couro, calça verde escura, bota marrom. Sem arma no sprite. Gerador:
  `tools/make_besteiro.py` (`make_hero_sprites.py` pula o `archer`). Arte da tela de escolha: arte conceitual do Gemini.
- **Besta de Anão** = o Arco Espiritual com outro nome e ícone, só para o Besteiro (`SpiritBow.besteiro()`); a
  Caçadora continua com o arco. Sem recarga. Evolui por faixa (`ArcaneBow.java`), menu `WndBowPowers.java`.
- **Menu de poderes na aljava** (20/12, publicado): tocar na Aljava de Virotes abre o menu; a besta só dá o tiro comum.
- **Virotes** = item `Arrows` (pacote de 5, começa com 10). **Aljava de Virotes** guarda (10 +5 por nível).
- Poderes: Tiro Perfurante, Virote de Gelo, Chuva de Virotes, Virote do Dragão, Marca do Caçador, Salto Arcano;
  cada um com a cor do seu elemento. Virote cravado no inimigo (máx. 3).
- **Subclasses** (`james/Besteiro.java`; nomes internos MARKSMAN/HUNTER mantidos):
  - **Sentinela**: +4 de visão e vê inimigos a até 6 casas mesmo no escuro/atrás de paredes (James 19/12: o
    forte dela é enxergar, não atirar no escuro); tiro comum +20% em quem está a 4+ casas. Talentos: Posto de
    Vigia (parado: +2/4/6 de visão e de alcance no escuro), Tiro Paciente (+10/20/30% por turno parado, até 3),
    Olho de Falcão (tiro em quem não te viu: +30/60/100%). Poder **Vigília** (47): parado, +4 de visão e de
    alcance no escuro, tiro comum em dobro.
  - **Artífice**: poderes 20% mais baratos. Talentos: Virotes Reaproveitados (15/30/45% de o virote voltar),
    Mecanismo de Repetição (10/20/30% de segundo virote), Placas de Bronze (-10/20/30% de dano de longe).
    Poder **Torre de Besta** (48): besta no chão (até 3 casas) atira sozinha 10 turnos, metade do dano.
  - Ícones: `tools/make_besteiro_icons.py` (ícones do Shattered recoloridos). Prévia: `vitrine=arco` (BowShow).

- **Arma da mão x besta** (24/12, no branch, esperando ok): até onde a arma da mão alcança (chicote 3, lança e gládio 2,
  Projeção) golpeia com ela; mais longe atira. Igual na Caçadora. Prévia e conferência: `vitrine=alcance`.

## Preferências do James
- Nome **Besteiro**. "Atirador" fica para um personagem futuro com arma de fogo, vindo do futuro.
- Jogo medieval: nada de pólvora. Sem recarga (os poderes já gastam energia).
- Sprite do herói: só o personagem, de lado, repintando um herói do Shattered pixel a pixel (desenho "do zero"
  sem sombreamento e olho azul foram rejeitados).

## Falta
- Retorno do James depois de testar no jogo.
- Ícones dos poderes da besta viraram virotes (tools/make_bolt_icons.py) (publicado 19/12).
