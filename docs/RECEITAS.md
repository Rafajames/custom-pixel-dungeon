# Receitas: como pôr coisa nova no jogo

## Item novo (arma, cajado, item de usar)

```
python3 tools/novo-item.py arma   LaminaDeFogo "Lâmina de Fogo" "Queima o alvo a cada golpe."
python3 tools/novo-item.py cajado CajadoDeGelo "Cajado de Gelo" "Congela o alvo atingido."
python3 tools/novo-item.py uso    PocaoDeSorte "Poção de Sorte" "Aumenta a sorte por um tempo."
```

O comando cria o item já ligado ao jogo:

| O quê | Onde |
|---|---|
| Código do item (com os números e um `TODO` para o efeito) | `core/src/main/java/com/qsr/customspd/james/<Classe>.java` |
| Desenho provisório (cópia de um parecido) | `core/src/main/assets/sprites/items/james_<nome>.png` |
| Registro do desenho | `GeneralAsset.kt` |
| À venda no Mercador Errante (para pegar e testar) | `Merchant.java` (use `--sem-mercador` para não pôr) |
| Anotação | `docs/CHANGELOG.md` |

Depois: troque o desenho pela arte de verdade (mesmo tamanho), ajuste os números e escreva o efeito no `TODO`.
Exemplos prontos de efeitos: `Weapons.java` (armas), `Staves.java` (cajados), `SharpenRune.java` (item de usar).

## O que acontece sozinho quando você envia o branch

1. **Testes e APK de teste** (workflow APK).
2. **Teste dos andares** (rápido) com a **conferência de todos os itens**: nome, descrição, desenho,
   salvar/carregar, ações, equipar. Item novo já entra sem escrever teste.
3. **Prévia**: a ficha de cada item mudado no branch aparece no comentário do PR, para aprovar.
4. **Tabela de equilíbrio** (`equilibrio.md`, no resumo da execução): dano/defesa de todas as armas, cajados e
   armaduras no +3, marcando com ⚠ quem ficou fora da curva do seu grupo.

O resultado sai num comentário no PR, que é atualizado a cada envio. Vermelho = algo travou ou falhou.

Pelo botão (Actions → Teste dos andares → Run workflow) dá para rodar o teste completo ou pedir a
prévia de qualquer item (campo "fichas": nomes das classes separados por vírgula).
