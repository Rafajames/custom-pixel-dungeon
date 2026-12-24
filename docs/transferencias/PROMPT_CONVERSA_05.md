# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 05: PUBLICAR SÓ COM TUDO VERDE E PROTEGER O MAIN (etapas B1 e B2)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. Faça **só a B1 primeiro**. A B2 só depois da B1 validada.

**Estado atual**

- A1 a A6 estão prontas e no `main`. Comece do `main`; se o commit "A6: ..." ainda não estiver nele, comece de `claude/project-thread-dchox9`.
- Hoje o `apk.yml` publica no release `latest` depois só do `core:test`. O teste dos andares (`teste.yml`) roda separado: se ficar vermelho, a versão sai do mesmo jeito.
- O `main` não tem proteção. As conversas publicam avançando o `main` com `tools/ciclo.sh`.

**Leia antes, nesta ordem**

1. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, principalmente as seções 5 (critérios), 12 (item 8), 13 e 15.
2. `docs/transferencias/ETAPA_A5_A6.md`.
3. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: as partes de publicação e as etapas B1 e B2 da seção 17. É um Claude Doc: ler com as ferramentas do Claude Docs.
4. `.github/workflows/apk.yml`, `.github/workflows/teste.yml`, `tools/resumo-teste.sh`, `tools/ciclo.sh`, `docs/FLUXO.md` e `docs/notas/publicacao-ci.md`.

**B1: o que fazer**

- O `main` só publica se `core:test` e o teste dos andares do **mesmo commit** passarem.
- Antes de enviar, conferir o APK: pacote `com.qsr.customspd.indev`, número da versão maior que o publicado e a **mesma assinatura** do APK que está no ar.
- Falha no envio não pode deixar o release sem APK: hoje o `--clobber` apaga o antigo antes de pôr o novo.
- O APK e o zip de PC são enviados por trabalhos diferentes: um não pode apagar nem atrapalhar o outro.
- Tentar de novo quando o servidor recusar o download (erro 429), no `apk.yml` e no `teste.yml`. Erro de compilação ou de teste não repete.
- Pronto quando: teste vermelho, pacote errado, assinatura errada e falha de envio são barrados em ensaio, com a versão atual ainda disponível; e uma versão válida passa.
- **Ensaie num release de teste, com outro nome.** Nunca ensaie no `latest`, e apague só o que você criou.

**B2: o que fazer**

- Proteger o `main`: envio direto sem teste verde é recusado, e `tools/ciclo.sh` continua funcionando.
- Mudar configuração do repositório pode não ser possível daqui, e muda como todas as conversas publicam. Pergunte ao James antes de ligar, com o passo a passo se só ele puder fazer.

**Como o James quer (23/12, por voz)**

- Testes rápidos do mais importante, sem pular. O teste longo é um só, na revisão dele.
- Publicar no `main` quando passar, sem perguntar a cada etapa. Junte o `main` atual antes. Um commit por assunto.
- **Consultar se algo ameaçar mods, assinatura ou publicação.** Esta conversa mexe na publicação: explique em poucas palavras o que muda antes de pôr no `main`.
- Resposta em português simples, sem código.

**Limites**

- Não mudar o nome do release `latest`, de `pixel-james.apk`, do zip de PC, do pacote nem do `apk.yml`. O botão de atualizar do jogo depende deles, e das notas do release no formato `build=NÚMERO`.
- A chave de assinatura fica como está (decisão do James). Não repetir segredos em lugar nenhum.
- Não religar a rodada da madrugada do `jogador.yml`. Não atualizar Gradle, Kotlin nem bibliotecas.
- Não esconder falha de teste nem trocar um teste por outro mais fácil de passar.

**Ao terminar**

1. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md` e `docs/notas/publicacao-ci.md`.
2. Crie `docs/transferencias/ETAPA_B1_B2.md` e `docs/transferencias/PROMPT_CONVERSA_06.md` (C1, documentação).
3. Rode `bash scripts/check.sh`, envie o branch, espere o GitHub ficar verde e publique.
