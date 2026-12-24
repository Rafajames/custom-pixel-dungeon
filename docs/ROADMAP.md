# Roadmap

O que falta em cada assunto está na seção "Falta" da nota dele, em [notas/README.md](notas/README.md). Aqui ficam só as ideias
grandes e a lista antiga (02/12), conferida em 24/12.

Complexidade: P (horas), M (1–2 dias), G (semana+).

## Essencial
| Item | Por quê | Complexidade |
|---|---|---|
| ~~Teste manual das correções de evolução/fragmentos no celular~~ | Perdeu o sentido: a evolução virou a forja única em 16/12 | — |
| ~~Botão da loja preso em "baixando"~~ | Feito | — |
| ~~Actions v5~~ | Feito | — |

## Alta prioridade
| Item | Por quê | Dependências | Complexidade |
|---|---|---|---|
| Testes de custos da `Forja` | `Rarity` já testado (`RarityTest.kt`); a antiga `Evolution` não existe mais | — | P |
| ~~Teste dos andares nesta branch~~ | Feito (run 47014900794) | — | — |
| ~~Aviso quando o mod falha ao baixar~~ | Feito | — | — |
| ~~Encantamentos do SPD 4.0~~ | Feito em 02/12 (4 ajustados + 2 maldições) | — | — |
| Cristal no estilo 4.0 (consertar armas de arremesso) | Depende das armas de arremesso em conjuntos | Item abaixo | M |

## Média prioridade
| Item | Por quê | Complexidade |
|---|---|---|
| Armas de arremesso em conjuntos (SPD 3.2) — **próxima peça** | Melhora a vida do Arqueiro/Caçadora. Não entrou nesta publicação: mexe em `MissileWeapon`, nas flechas do Arqueiro e nos poderes do Lutador; precisa ser jogada antes de ir para o celular | M |
| Revisar equilíbrio dos 11 personagens com o robô | O robô já existe (`jogador.yml`); falta olhar 3 rodadas completas | M |
| Busca de forks ativos no GitHub (2025–2026) além da lista da missão | Pesquisa ficou concentrada nos principais | M |

## Experimental
| Item | Por quê | Complexidade |
|---|---|---|
| Missão da cidade do SPD 4.0 | Conteúdo grande e bom, mas depende de sistemas novos do 4.0 | G |
| Rebase do motor para SPD 4.x | Traria tudo, mas quebra mods e saves; só com plano de migração | G |

## Descartado
- **Mods em Lua do Remixed Dungeon:** motor diferente, incompatível com o sistema de mods por JSON/assets.
- **Multiplicar fragmentos por quantidade em pilhas de arremesso:** abriria exploração (dardos baratos → pergaminhos).

## Ideias do James (15/12, a validar)
| Item | Por quê | Complexidade |
|---|---|---|
| Ferreiro melhora armas com fragmentos | Sem precisar de duas armas iguais. Ele pede fragmentos para subir a raridade (comum, rara, épica, lendária, divina). **Feito em parte** pela forja única (16/12), que tranca por andar, não por nível do herói. Fica trancado por nível: o herói precisa estar em certo nível para a melhora, e cada ferreiro sobe a raridade até um teto próprio | M |
