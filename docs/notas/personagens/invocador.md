# Invocador

## Pronto (main)
- Poderes no menu do **Sino dos Pactos**, liberados por nível.
- **Cópia do Pacto** (`PactCopy.java`): cópia do herói com aura verde girando; Invocar Aliado = 1
  (50% da vida), Exército = 3 (30%); máx. 3. Explora sozinha (anda em tempo real), o herói vê o que
  ela vê, luta, pega e usa itens.
- Itens da cópia (James): usa só poção de cura e de velocidade; **nunca** força nem melhoria (vão
  para o herói); equipa arma/armadura melhor; carrega o resto e entrega quando o herói toca nela;
  ao morrer deixa tudo no chão; abre portas e baús com as chaves dela; não faz missões.

## Falta (crítica de 15/12)
- Aliados demais sem ligação (Cópia, Companheiro do Sino com desenho de Gnoll, Legião da armadura).
- Onda de Impacto é um soco; melhor poderes de comandar aliados. Faixas 5 e 6 vazias.
- Ícones de Invocar Aliado/Exército são fantasmas mas aparece a cópia do herói. Arma = cajado do Mago.
- James disse que ia sugerir mais melhorias.

## Subclasse Necromante (James, 23/12, em prévia, fora do main)
- O Necromante deixa de ser personagem e vira subclasse do Invocador, com **todos** os poderes dele. No código ainda
  é classe separada (`HeroClass.NECROMANCER`) e o Invocador ainda tem Comandante e Ocultista: falta trocar.
- **Especial só dela:** erguer o **cavaleiro de osso** (`KnightServant`, desenho em `tools/make_bone_knight.py`). Efeito
  `SoulFx`: almas brotam do chão, giram, mergulham e ele sobe. A outra subclasse usa o mesmo efeito em outra cor (dourado, sugestão).
- Prévia: vitrine `cavaleiro` (`KnightShow`). Falta: ok do James, botão, custo de energia e a troca das subclasses.
