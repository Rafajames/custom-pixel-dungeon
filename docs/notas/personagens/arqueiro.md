# Besteiro (antigo Arqueiro Arcano; classe `ARCHER` no código)

## Pronto (main, 19/12)
- **Visual:** repintura do Ladino de couro do Shattered, com o sombreamento dele: cabelo preto (tons do Duelista)
  com franja, olhos pretos, gibão de couro, calça verde escura, bota marrom. Sem arma no sprite. Gerador:
  `tools/make_besteiro.py` (`make_hero_sprites.py` pula o `archer`). Arte da tela de escolha: arte conceitual do Gemini.
- **Besta de Anão** = o Arco Espiritual com outro nome e ícone, só para o Besteiro (`SpiritBow.besteiro()`); a
  Caçadora continua com o arco. Sem recarga. Evolui por faixa (`ArcaneBow.java`), menu `WndBowPowers.java`.
- **Virotes** = item `Arrows` (pacote de 5, começa com 10). **Aljava de Virotes** guarda (10 +5 por nível).
- Poderes: Tiro Perfurante, Virote de Gelo, Chuva de Virotes, Virote do Dragão, Marca do Caçador, Salto Arcano;
  cada um com a cor do seu elemento. Virote cravado no inimigo (máx. 3).

## Preferências do James
- Nome **Besteiro**. "Atirador" fica para um personagem futuro com arma de fogo, vindo do futuro.
- Jogo medieval: nada de pólvora. Sem recarga (os poderes já gastam energia).
- Sprite do herói: só o personagem, de lado, repintando um herói do Shattered pixel a pixel (desenho "do zero"
  sem sombreamento e olho azul foram rejeitados).

## Falta
- Etapa 2: subclasses novas e talentos próprios da besta; ícones dos poderes ainda mostram flechas.
