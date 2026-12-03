# Roadmap

Complexidade: P (horas), M (1–2 dias), G (semana+).

## Essencial
| Item | Por quê | Complexidade |
|---|---|---|
| Teste manual das correções de evolução/fragmentos no celular | Ainda não validadas jogando | P |
| Botão da loja voltar de "baixando" quando o download falha | Hoje fica preso até reabrir a janela | P |
| Atualizar `actions/checkout`/`setup-java`/`upload-artifact` para versões com Node 24 | Avisos de descontinuação no CI | P |

## Alta prioridade
| Item | Por quê | Dependências | Complexidade |
|---|---|---|---|
| Testes unitários para `Rarity` e `Evolution` (tabelas, custos, bônus) | Evitar que o próximo ajuste quebre +II/+III de novo | Extrair a lógica pura para métodos testáveis | M |
| Rodar o teste automático dos andares (`teste.yml`) também nesta branch | Pegar travamentos de mapa antes de publicar | Nenhuma | P |
| Mensagem de erro amigável quando um mod é recusado ou falha ao baixar | Hoje só vai para o log | `WndModDownload` | P |
| ~~Encantamentos do SPD 4.0~~ | Feito em 02/12 (4 ajustados + 2 maldições) | — | — |
| Cristal no estilo 4.0 (consertar armas de arremesso) | Depende das armas de arremesso em conjuntos | Item abaixo | M |

## Média prioridade
| Item | Por quê | Complexidade |
|---|---|---|
| Armas de arremesso em conjuntos (SPD 3.2) — **próxima peça** | Melhora a vida do Arqueiro/Caçadora | M |
| Revisar equilíbrio dos 10+ personagens com partidas registradas | Hoje é por sensação | M |
| Busca de forks ativos no GitHub (2025–2026) além da lista da missão | Pesquisa ficou concentrada nos principais | M |

## Experimental
| Item | Por quê | Complexidade |
|---|---|---|
| Missão da cidade do SPD 4.0 | Conteúdo grande e bom, mas depende de sistemas novos do 4.0 | G |
| Rebase do motor para SPD 4.x | Traria tudo, mas quebra mods e saves; só com plano de migração | G |

## Descartado
- **Mods em Lua do Remixed Dungeon:** motor diferente, incompatível com o sistema de mods por JSON/assets.
- **Multiplicar fragmentos por quantidade em pilhas de arremesso:** abriria exploração (dardos baratos → pergaminhos).
