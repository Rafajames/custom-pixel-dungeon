# Povoados e missões

## Pronto (main, 13/12)
- 5 povoados, um por região: vila inicial, **Carn Dubh**, **Caer Rhew**, **Camulodun**, **Emain Ard**
  (`PovoadoLevel.java`, `Towns.java`). Moradores, missões e portal do chefe da região.
- Ficam entre o andar do chefe e a primeira mini região seguinte. Botão "Povoado" no menu da região.
- **Runista** (Mestre Teobaldo) na vila: missão de 2 pedras rúnicas dá a runa.
- **Pergaminho dos Três Mestres** (24/12, `Masters.java`): Dáire, o Taberneiro de Camulodun, pede 3 pedaços. Um eco de
  mestre (Guerreiro, Ladino, Mago) nos andares 85, 91 e 96. Ler o pergaminho dá 3 pontos de talento além dos 50.
- A Sacerdotisa fica só na primeira vila.
- **Portais novos** (publicados em 26/12 com ok do James): arco de pedra com redemoinho roxo
  e o herói sugado para dentro, como no vídeo que ele mandou. Desenho em `tools/make_portal.py`, prévia `vitrine=portais`.
  O portal demoníaco da arena do Lorde Demônio (`boss/Props`) é outra coisa e ficou como estava.

## Preferências do James
- Nomes sem acento no mapa (a fonte mostra "?" no "ú").

## Falta
- História de fundo mais rica de cada povoado (não pedida ainda).

## Revisão das missões (26/12, em branch; o James aprovou as 6 trocas no cartão)
"Chefe da região" é o que abre cada povoado: andares 27, 52, 78 e 105.

| Quem dá | O que pede | O que pagava | Vale a pena? | Como ficou |
|---|---|---|---|---|
| **Aldeia** | | | | |
| Ferreiro | 10 fragmentos | era 1 Pergaminho de Melhoria | Não: a troca direta já dava isso | **Feito:** Runa de Afiar |
| Ferreiro (martelo) | Achar o martelo com o gnoll do primeiro andar da masmorra | Varinha à escolha: raio, fogo ou gelo | Sim, ótima no início | Manter |
| Ferreiro (só Mago, nível 15) | 20 fragmentos e 1 Núcleo Arcano | Grande Cajado | Sim | Manter |
| Padeira | 3 carnes misteriosas | 1 comida e 1 Poção de Cura | Sim | Manter |
| Velho Anselmo | Vencer o mini chefe dos esgotos | 1 anel | Sim | Manter |
| Mestre Teobaldo | 2 pedras rúnicas | Runa de Teleporte | Sim | Manter |
| Sacerdotisa (nova) | 3 velas: andares 8, 11 e 14 | 1 Ankh | Sim | **Feito** |
| Sacerdotisa (amuleto falso) | Libertá-la com o pergaminho do andar 30 | era nada | Não pagava | **Feito:** 1 Ankh abençoado |
| **Carn Dubh (depois do 27)** | | | | |
| Morag | Vencer 25 inimigos | 1 Pergaminho de Melhoria | Sim | Manter |
| Irmão Fergus | 1 Pergaminho de Remover Maldição | 1 anel | Sim | Manter |
| **Caer Rhew (depois do 52)** | | | | |
| Eithne, a ferreira | 15 fragmentos | 1 Pergaminho de Melhoria | Não: 10 fragmentos já dão um | **Feito:** Poção de Força |
| Lorcan | Vencer 40 inimigos | 1 varinha, quase sempre +0 ou +1 | Fraca nesse ponto | **Feito:** Varinha +3 garantida |
| Saoirse | 3 sementes | 2 Poções de Cura | Sim | Manter |
| **Camulodun (depois do 78)** | | | | |
| Capitão Cathal | Vencer 50 inimigos | 1 artefato | Sim | Manter |
| Orla | 3 pergaminhos quaisquer | 1 Pergaminho de Melhoria | Sim | Manter |
| Lady Fionnuala | 600 de ouro | 1 Poção de Força | Barata demais com o ouro novo | **Feito:** Pedir 1500 de ouro |
| Dáire | 3 pedaços do pergaminho dos mestres (85, 91 e 96) | 3 pontos de talento | Sim, a melhor de todas | Manter |
| Anciã do Bosque (só Druida) | Ritual das 3 sementes | Quarta fileira de talentos | Sim | Manter |
| **Emain Ard (depois do 105)** | | | | |
| Rei Conaire | Chegar ao andar 130 | 2 Pergaminhos de Melhoria | Pouco para um pedido tão longe | **Feito:** 4 Pergaminhos de Melhoria |
| Cathbad | 3 poções quaisquer | 1 artefato | Sim | Manter |
| Scáthach | Vencer 60 inimigos | 1 anel, quase sempre +0 ou +1 | Fraca nesse ponto | **Feito:** Anel +4 garantido |
| **Resgates na masmorra** | | | | |
| Eila (10) | Vencer as aranhas | 2 Poções de Cura | Sim | Manter |
| Irmão Cadoc (30) | Tirar a chave do carcereiro | 1 Remover Maldição | Fraca | **Feito:** 1 Pergaminho de Melhoria |
| Ronan (61) | Quebrar o gelo | 15 fragmentos | Sim | Manter |
| Ysolde (87) | Quebrar 3 cristais | 1 Pergaminho de Melhoria | Sim | Manter |
| Tam (119) | Vencer 4 sombras | Diário do Aldric | É história, sem prêmio | Manter |

As quatro missões do Shattered original (Fantasma, Fabricante de Varinhas, Ferreiro das cavernas e Diabrete) já pagam bem e ficam iguais.
