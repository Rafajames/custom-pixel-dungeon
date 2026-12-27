# Alquimista (`ALCHEMIST`, 12º personagem)

**Estado (27/12): primeira etapa pronta no branch, não publicada.** Proposta aprovada pelo James:
https://claude.ai/artifact/CnmBEy3iKK4DXX4vJ51a8J

## O que o James decidiu
- Poções são a arma dele: beber fortalece, jogar ataca. Mais poções e menos armas que os outros.
- Visual: homem mais velho e barbudo. Boneco: o desenho dele com olhos menores, lentes azuis e frasco verde ("Mistura").
- Ao beber, **o elemento gira em volta dele**. Não é transformação, para não parecer a Druida Elemental.
- **Dois grupos de poção** (27/12, "não faz sentido jogar algumas"): só dele = Força, Cura, Pressa, Invisibilidade,
  Visão Mental, Pureza e Experiência; dele e de atacar = Fogo, Gelo, Gás Tóxico, Gás Paralisante e Levitação.
  A divisão exata é do Claude (`Alchemist.throwable`).
- **Manifestar o elemento é um talento** (27/12, "não deve ser usou e funcionou"; "um período curto, tipo 15 turnos"):
  com o elemento girando, a varinha do mesmo elemento bate mais forte. Faixa 2, 2 pontos: 10 turnos e
  +15%; 15 turnos e +30%, o máximo ("50% é muito roubado", 27/12). Pares (escolha do Claude): fogo, gelo, corrosão, terra
  viva, relâmpago com Pressa, vento com Levitação. O visual do elemento girando ele aprovou ("gostei").
- **Experiência** (27/12): sobe de nível e ganha mais experiência por uns turnos (+50% por 15 turnos, número do Claude).
- Pela mesma regra o Claude baixou a Força (de dobro para +30%) e o golpe da Invisibilidade (de triplo para dobro).
  Sem o talento, fogo, gelo, tóxico e paralisante só servem para jogar; Pressa e Levitação dão o efeito normal.
  Força, Cura, Invisibilidade, Visão, Pureza e Experiência não são elemento e fortalecem sem talento, por 15 turnos.

## Pronto
- Classe, kit, arte da tela de escolha, boneco com as 8 armaduras.
- Alambique de bolso (`Alembic`): essência por inimigo morto, até 6 frascos, 2 sementes iguais = 1 poção, frasco ácido sem fim.
- As 12 poções bebidas (`Tonic`) e as 5 de atacar (`Alchemist.burst`), também as achadas no chão.
- Só prepara poção já identificada. Experiência não se prepara; a Força preparada não dá +1 para sempre.
- Subclasses com um efeito simples: Mestre dos Elixires (dura 50% mais; o elemento não passa de 15 turnos) e Mestre das Misturas (uma casa a mais).
- Prévia e conferência: vitrine `pocoes` (`testes/PotionShow.java`).

## Falta
- O resto dos talentos próprios (só o Manifestar Elemento é dele; os outros são do Mago) e ícones próprios das subclasses.
- As 6 misturas, os dois efeitos juntos do Mestre dos Elixires e os dois frascos do Mestre das Misturas.
- Limite das armas pesadas (derreter em essência), habilidades da coroa, especial, armadura da coroa e medalha próprias.
- Ensinar o robô a jogar com ele e medir o equilíbrio. Todos os números são do Claude.

## Arte
Geradores em `/mnt/project-files/alquimista-personagem/folhas/` (`recortar.py`, `misturar.py`, `armaduras_final.py`).
