# Alquimista (`ALCHEMIST`, 12º personagem)

**Estado (28/12): publicado na versão 1.7. Mudança nova do frasco (28/12, em branch, prévia pronta, espera o ok para publicar): ver "Frasco surpresa" abaixo.** Proposta aprovada pelo James:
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
- **Não imitar outros personagens** (27/12): ficar invisível e bater forte é só do Ladino; as poções têm uso de
  alquimista. Usos escolhidos pelo Claude: Invisibilidade = preparar escondido gasta metade da essência (sem bônus de dano,
  atacar encerra); Pressa = prepara, bebe e joga na metade do tempo; Levitação = joga 3 casas mais longe;
  Visão Mental = o frasco ácido não erra; Força = +30%, sem empurrão.
- **Os 14 talentos** foram aprovados (27/12, "gostei desses talentos aí"): https://claude.ai/artifact/GyPJc3yCuy4RuXDkdj7oym
  Sem o talento, fogo, gelo, tóxico e paralisante só servem para jogar; Pressa e Levitação dão o efeito normal.
  Força, Cura, Invisibilidade, Visão, Pureza e Experiência não são elemento e fortalecem sem talento, por 15 turnos.

## Pronto
- Classe, kit, arte da tela de escolha, boneco com as 8 armaduras.
- Alambique de bolso (`Alembic`): essência por inimigo morto, até 6 frascos, 2 sementes iguais = 1 poção, frasco ácido sem fim.
- As 12 poções bebidas (`Tonic`) e as 5 de atacar (`Alchemist.burst`), também as achadas no chão.
- Só prepara poção já identificada. Experiência não se prepara; a Força preparada não dá +1 para sempre.
- Subclasses com um efeito simples: Mestre dos Elixires (dura 50% mais, sem passar de 15 turnos no elemento; bebe sem gastar a vez; +15% de dano com poção valendo) e Mestre das Misturas (uma casa a mais).
- Talentos (`Alchemist.OWN` e `Talent.AL_*`), com ícone próprio (`tools/make_alquimista_icons.py`). Faixa 1: Refeição de Ervas,
  Olfato Apurado, Ácido Grudento, Gole de Emergência. Faixa 2: Manifestar Elemento, Colheita de Essência, Mão Firme, Pele
  Curtida. Faixa 3: Alambique Maior; Elixires: Gole Duplo, Bom Trago, Elemento Vivo; Misturas: Mistura Instável, Frasco
  Reforçado, Nada se Perde. As faixas 1 e 2 não têm mais os talentos do Mago.
- As 6 misturas (`Mixtures`), duas por ponto em Mistura Instável: Nuvem Explosiva, Vapor Fervente e Estilhaços de Gelo se jogam;
  Casca Viva, Passo de Sombra e Sangue de Gigante se bebem.
- Armas (`Melting`), mudança de 28/12 pedida pelo James ("Sim" à pergunta: pode equipar as pesadas também): ele equipa
  qualquer arma. As pesadas ganham a opção Derreter, também pelo alambique (antes era só derreter): 10 de essência por tier + 5 por melhoria,
  pergunta antes, e não deixa derreter com o alambique cheio. Arma única (Lâmina de Aldric) e picareta ficam fora da regra.
  A lista e os números são do Claude.
- Especial (botão, `ClassSpecial.chain`): Reação em Cadeia. 5 frascos que acertam carregam; o ácido quebra num inimigo (x1,5) e pula
  para até 3 vizinhos a 3 casas, com corrosão.
- Coroa (`Powers`): Caldeirão Fervente (onda de ácido, 3 casas), Chuva de Frascos (fogo, gelo ou veneno em cada inimigo à
  vista) e Grande Destilação (enche a essência, escudo e cura), cada uma com 3 talentos. O dano parte do frasco ácido.
  Antes ele usava as habilidades do Mago. Armadura "avental do herói" e medalha próprias.
- Mestre das Misturas joga dois frascos no mesmo turno (`Alembic.aimTwo`). Ícones próprios dos dois mestres.
  Desenhos: `tools/make_alquimista_final.py`; prévia e conferência: vitrine `alquimia` (`testes/AlchemyShow.java`).
- O James aprovou o especial, a coroa, os dois frascos e os desenhos (27/12, 23:14, "Perfeito").
- Medido com o robô (28/12, `docs/notas/equilibrio.md`): na média dos outros. Ajustes do Claude: ácido não perde pontaria de perto; Mestre dos
  Elixires bebe sem gastar a vez e causa +15% de dano com uma poção valendo.
- O James aprovou as armas leves e o derreter (27/12, "Perfeito").
- Prévia e conferência: vitrine `pocoes` (`testes/PotionShow.java`).

## Frasco surpresa (28/12, pedido do James)
- James: o frasco comum "só parece que tá jogando uma pedra". Agora cada arremesso sorteia um efeito (`WildFlask`):
  fogo, gelo, perturbado (Vertigo), paralisia (curta, 2 turnos; chefe 1) e choque (raio que pula para até 2 vizinhos).
  O frasco já voa e quebra com a cor do efeito, com rastro e desenho próprio. Sem efeito que o alvo é imune.
- Dano: só o choque soma 30% de um frasco a mais (teto de 30%, regra do James). Nenhum aviso de "%" na tela.
- Segurar o frasco surpresa, ou um frasco preparado, no menu do alambique põe ele no botão de ação (`FlaskQuick`),
  como as sementes da Druida. Um toque joga no alvo mais perto. Sem frascos, o botão volta para o surpresa.
- Botão "i" no menu do alambique abre `WndFlasks`: o que cada poção faz, jogada e bebida, e o desenho do efeito.
  Poção ainda não achada aparece com o frasco vazio, sem a cor.
- Cor do frasco que quebra: `SpecialFx.flask` recebe a cor. Vitrine `frasco` (`testes/WildShow.java`).

## Falta
- Medir com o robô (ver `docs/notas/equilibrio.md`) e o ok do James para publicar. Se ele reclamar de força: ver a medição em `docs/notas/equilibrio.md`.

## Arte
Geradores em `/mnt/project-files/alquimista-personagem/folhas/` (`recortar.py`, `misturar.py`, `armaduras_final.py`).
