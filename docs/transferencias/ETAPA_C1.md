# Transferência: Conversa 06, etapa C1 (documentação e índice)

| Campo | Resposta |
|---|---|
| ETAPA | C1 |
| STATUS | Concluída |
| PROBLEMA ORIGINAL | Páginas ensinavam errado, a regra das duas linhas de execução não estava escrita, a receita de item novo reprovava na checagem de idiomas e só 3 páginas tinham os links conferidos |
| SOLUÇÃO IMPLEMENTADA | Uma nota de regras técnicas, um índice de `james/` arquivo por arquivo, páginas corrigidas, aviso de histórico nas antigas e checagem automática |
| ARQUIVOS NOVOS | `docs/notas/regras-tecnicas.md`, `docs/notas/indice-james.md`, `tools/docs_check.py` |
| ARQUIVOS ALTERADOS | `scripts/check.sh`, `tools/novo-item.py`, `CLAUDE.md`, a habilidade `verify`, `README.md` e páginas de `docs/` |
| O QUE MUDA PARA QUEM JOGA | Nada. Nenhum arquivo do jogo foi tocado |
| BRANCH | `claude/project-thread-a4ehcr`, a partir do `main` `b9621f5` |
| COMMITS | "C1: ..." |
| REGRESSÕES IDENTIFICADAS | Nenhuma |
| VALIDAÇÃO EM CELULAR | Não se aplica |
| PRÓXIMA ETAPA | Conversa 07, D1 e E1 |

## O que a checagem confere agora
`scripts/check.sh` fica vermelho, e o `main` não publica, se:
- um link de qualquer página `.md` estiver quebrado;
- uma página em uso citar um arquivo de `docs/`, `tools/`, `scripts/` ou `.github/` que não existe;
- **um arquivo de `james/` não tiver linha no índice**, ou o índice citar um que saiu.

Quem criar arquivo em `james/` põe a linha no mesmo envio.

## Receita de item novo
`tools/novo-item.py` agora pede nome e descrição em inglês e em português, nessa ordem, guarda a tradução e põe a linha no
índice. Texto em português no lugar do inglês é recusado.

## Testes
| Teste | Resultado |
|---|---|
| `scripts/check.sh` | Verde |
| Link quebrado e arquivo fora do índice, de propósito | Os dois acusados |
| Uma arma, um cajado e um item de usar criados pela receita, numa cópia | `scripts/check.sh` verde e o jogo compila |
| Teste rápido do jogo com os três itens, na cópia | 318 certos, 0 falhas |

## O que não foi feito
- Nenhum documento antigo foi apagado ou movido.
- `docs/notas/personagens/druida.md` continua comprida (18 KB): separar decisão de histórico é possível, mas sem pressa.
- Os 4 `sort` que param o jogo no Android 4.4 a 6 só foram anotados em `regras-tecnicas.md`: mexer neles é mexer no jogo.
- O índice diz o que é cada arquivo. Os números e efeitos de cada item, chefe e poder continuam só no código e nos testes.
