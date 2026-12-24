# Transferência: Conversa 07, etapas D1 e E1 (talentos escondidos, textos e opções)

| Campo | Resposta |
|---|---|
| ETAPA | D1 e E1 |
| STATUS | Concluídas. Aprovadas pelo James por voz em 23/12; fotos entregues para ele ver na revisão |
| PROBLEMA ORIGINAL | Dois talentos prontos nunca apareciam. Textos com dano e energia errados, uma fala sem texto e opções que não fazem nada |
| SOLUÇÃO IMPLEMENTADA | Os dois talentos foram para a faixa 3. O texto do poder usa a mesma conta do dano. A aba de conexão saiu dos Ajustes |
| ARQUIVOS ALTERADOS | D1: `Talent.java`, `TalentTierTest.kt` (novo). E1: `Fists.java`, `ArcaneBow.java`, `WndSettings.java`, `actors*.properties`, `custom_pt.properties`, `PowerCheck.java`, `AutoTest.java`, `TextShow.java` (novo) |
| BRANCH | `claude/project-thread-ql24nt`, a partir do `main` `3a54066` |
| COMMITS | "D1: ..." e "E1: ...", separados |
| REGRESSÕES IDENTIFICADAS | Nenhuma |
| VALIDAÇÃO EM CELULAR | Pendente. As fotos são da versão de PC |
| PRÓXIMA ETAPA | Conversa 08: avaliar A7, C2, C3 e C4 |

## D1: quanto muda (medido, 2 pontos)

| Talento | Dano dos poderes antes | Depois |
|---|---|---|
| Espírito Vingativo, vida abaixo de 40% | 100 | 150 (com a vida cheia, 100) |
| Mestre dos Pactos, Invocador ou Doppelgänger | 100 | 130 |
| Mestre dos Pactos, Necromante | 125 | 155 |

O jogador continua com os mesmos pontos na faixa 3; agora tem mais uma escolha.

## E1: o que mudou no texto
- **Dano de todos os poderes que batem:** o texto passa pelo mesmo bônus que o inimigo leva. Nenhum dano mudou.
- **Besteiro:** o texto cobre do tiro mais fraco, de perto, ao mais forte, a 8 casas ou mais.
- **Energia:** Tiro Perfurante, Virote de Gelo e Marca do Caçador dizem 1. As formas animais não falam mais em metade, e o descanso já conta o Instinto Selvagem.
- **Espinhos de Lava** mostra o dano. **Guarda Fantasma** tem fala nos dois idiomas.

## Testes
| Teste | Resultado |
|---|---|
| `TalentTierTest` sem e com a D1 | Falha sem, passa com |
| `PowerCheck` com texto comparado ao dano | 77 de 77 |
| `core:test` e `scripts/check.sh` | Verdes |

O teste rápido completo e o APK são conferidos pelo GitHub antes de publicar.

## Aberto
- O bônus dos talentos entra duas vezes nos poderes do Besteiro e no Contra-Ataque. É equilíbrio: decisão do James.
- O texto não diz que Dreno e Ceifa curam pelo dano antes do bônus do Necromante.

## Material
Fotos: `/mnt/project-files/implementacao-auditoria2/previas-d1-e1/`. Para refazer: vitrine `textos`.
