# Receitas: como pôr coisa nova no jogo

## Item novo (arma, cajado, item de usar)

```
python3 tools/novo-item.py arma   LaminaDeFogo "Flame Blade" "Burns the target on every hit." "Lâmina de Fogo" "Queima o alvo a cada golpe."
python3 tools/novo-item.py cajado CajadoDeGelo "Frost Staff" "Freezes the target." "Cajado de Gelo" "Congela o alvo atingido."
python3 tools/novo-item.py uso    PocaoDeSorte "Lucky Potion" "Raises your luck for a while." "Poção de Sorte" "Aumenta a sorte por um tempo."
```

Nome e descrição vão nos dois idiomas: primeiro em inglês, depois em português ([notas/idiomas.md](notas/idiomas.md)).

O comando cria o item já ligado ao jogo:

| O quê | Onde |
|---|---|
| Código do item (com os números e um `TODO` para o efeito) | `core/src/main/java/com/qsr/customspd/james/<Classe>.java` |
| Desenho provisório (cópia de um parecido) | `core/src/main/assets/sprites/items/james_<nome>.png` |
| Registro do desenho | `GeneralAsset.kt` |
| À venda no Mercador Errante (para pegar e testar) | `Merchant.java` (use `--sem-mercador` para não pôr) |
| Tradução em português | `core/src/main/assets/messages/custom/custom_pt.properties` |
| Linha no índice | `docs/notas/indice-james.md` |
| Anotação | `docs/CHANGELOG.md` |

Depois: troque o desenho pela arte de verdade (mesmo tamanho), ajuste os números e escreva o efeito no `TODO`.
Mudou o texto em inglês no código? Mude a tradução junto e rode `bash scripts/check.sh`.
Exemplos prontos de efeitos: `Weapons.java` (armas), `Staves.java` (cajados), `SharpenRune.java` (item de usar).

## O que acontece sozinho quando você envia o branch

1. **Textos, links, testes de regra e APK de teste** (workflow APK).
2. **Teste dos andares** (rápido) com a **conferência de todos os itens**: nome, descrição, desenho,
   salvar/carregar, ações, equipar. Item novo já entra sem escrever teste.
3. **Prévia**: a ficha de cada item mudado no branch aparece no comentário do PR, para aprovar.
4. **Tabela de equilíbrio** (`equilibrio.md`, no resumo da execução): dano/defesa de todas as armas, cajados e
   armaduras no +3, marcando com ⚠ quem ficou fora da curva do seu grupo.

O resultado sai num comentário no PR, que é atualizado a cada envio. Vermelho = algo travou ou falhou.

## Personagem novo

Siga [personagens/MOLDE.md](personagens/MOLDE.md).

## Botão de teste no GitHub

Pelo botão (Actions → Teste dos andares → Run workflow) dá para rodar o teste completo ou pedir a
prévia de qualquer item (campo "fichas": nomes das classes separados por vírgula).
