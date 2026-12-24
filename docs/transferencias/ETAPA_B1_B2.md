# Transferência: Conversa 05, etapas B1 e B2 (publicar só com tudo verde e proteger o main)

| Campo | Resposta |
|---|---|
| ETAPA | B1 e B2 |
| STATUS | B1 pronta e ensaiada no GitHub. B2 **dispensada pelo James em 24/12**: não propor de novo |
| PROBLEMA ORIGINAL | A versão saía mesmo com o teste dos andares vermelho, ninguém conferia o APK, e um envio que falhasse deixava o release sem arquivo |
| SOLUÇÃO IMPLEMENTADA | Um job final espera tudo verde, confere o APK contra o que está no ar e troca os arquivos sem apagar o antigo antes |
| ARQUIVOS ALTERADOS | `.github/workflows/apk.yml` e `teste.yml`, `tools/ciclo.sh`, `scripts/check.sh`. Novos: `tools/publicar.py`, `tools/repete-download.sh`, `tools/ensaio_publicacao.sh`, `docs/protecao-main.json` |
| O QUE MUDA PARA QUEM JOGA | Nada |
| BRANCH | `claude/project-thread-co70gi`, a partir do `main` `63fc9cd` |
| COMMITS | "B1: ..." |
| REGRESSÕES IDENTIFICADAS | Nenhuma |
| VALIDAÇÃO EM CELULAR | Pendente: ver se o botão de atualizar traz a versão nova |
| PRÓXIMA ETAPA | Conversa 06, C1 |

## B1: o que a versão precisa passar

1. Textos, links e scripts (`scripts/check.sh`, que agora roda no GitHub) e testes de regra.
2. APK montado, com pacote `com.qsr.customspd.indev` e a assinatura de sempre. Isso roda em todo branch.
3. Versão de PC montada.
4. Teste dos andares verde **no mesmo commit**.
5. Assinatura igual à do APK que está no ar e número maior.
6. Os dois arquivos sobem com nome provisório e são conferidos. Só então trocam de lugar com os antigos. O número da versão muda por último.
7. No fim, os dois são baixados pelo endereço que o app usa e comparados com o que foi enviado.

- No `main` uma publicação não é interrompida por outra.
- Só o job que publica pode escrever no repositório (`apk.yml`). O `teste.yml` continua podendo escrever, por causa das prévias e do aviso no PR.
- A exceção manual pula só o item 4 e exige o motivo escrito. **Não foi ensaiada**: ensaiar publicaria de verdade.

## Ensaios

| Situação | Onde | Resultado |
|---|---|---|
| Assinatura errada | GitHub, release separado | Barrada, arquivo atual no ar |
| Pacote errado | GitHub, release separado | Barrado, arquivo atual no ar |
| Teste vermelho (commit real `368760b`) | GitHub | Barrado |
| Envio que falha sempre | GitHub, release separado | Barrado, arquivo atual no ar |
| Troca que falha no meio | GitHub, release separado | Voltou a versão anterior |
| Versão boa, depois das falhas | GitHub, release separado | Passou; repetir não mudou nada |
| Queda em cada chamada ao GitHub | `publicar.py --teste`, sem rede | 307 casos certos |
| Download recusado, erro de compilação, teste vermelho | Comando de mentira | Só o primeiro repete |

O release de ensaio foi apagado. O `latest` ficou igual durante o ensaio.

**Limite:** a troca de nome deixa cerca de 1 segundo sem arquivo. Se o GitHub cair nesse instante, um passo final repõe o anterior, ou a próxima publicação repõe.

## B2: como ligar a proteção (dispensada pelo James em 24/12)

O James não quis ligar. Os passos ficam só como registro. A B1 continua valendo.

1. Baixe o arquivo [protecao-main.json](https://github.com/Rafajames/custom-pixel-dungeon/blob/main/docs/protecao-main.json) (botão de download, no canto direito).
2. Abra [Settings → Rules → Rulesets](https://github.com/Rafajames/custom-pixel-dungeon/settings/rules).
3. Clique em **New ruleset** e depois em **Import a ruleset**, e escolha o arquivo.
4. Confira: nome "Proteger o main", "Active", lista de exceções (bypass) vazia, e os testes `build` e `teste`.
5. Clique em **Create**.

O que passa a valer: o `main` recusa envio sem `build` e `teste` verdes, recusa ser apagado e recusa ter o histórico reescrito. Vale também para o dono. Não pede revisão de outra pessoa.
Para desligar: a mesma página, abrir a regra e trocar "Active" por "Disabled".

- `tools/ciclo.sh` já espera os dois verdes antes de enviar, então continua servindo com ou sem a proteção.
- **Não testado:** a importação e a recusa de um envio. Depois de ligar, conferir com `gh api repos/Rafajames/custom-pixel-dungeon/rules/branches/main`, e que a próxima publicação pelo `ciclo.sh` passa.
- A documentação do GitHub diz que, com os testes verdes, o commit pode ir direto ao branch protegido. Ela não fala em teste feito em outro branch; é o nosso caso, e a primeira publicação vai confirmar.
