# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 06: DOCUMENTAÇÃO E ÍNDICE (etapa C1)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. Faça **só a C1**. Não mexa no jogo.

**Estado atual**

- A1 a A6 e B1 estão no `main`. Comece do `main`.
- O `main` só publica com tudo verde. `scripts/check.sh` já roda no GitHub, no job `build` do `apk.yml`.
- B2 (proteção do `main`) depende do James. Confira com `gh api repos/Rafajames/custom-pixel-dungeon/rules/branches/main`: lista vazia quer dizer desligada. Não segura esta conversa.

**Leia antes, nesta ordem**

1. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, principalmente as seções 5, 12, 13 e 15.
2. `docs/transferencias/ETAPA_B1_B2.md`.
3. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: seções 9.4 e a etapa C1. É um Claude Doc: ler com as ferramentas do Claude Docs.
4. `/mnt/project-files/auditoria2/achados/gradle-assinatura-documentacao.md`, seção 12: a lista das páginas que ensinam errado.
5. `docs/README.md`, `docs/notas/README.md`, `CLAUDE.md`.

**O que fazer**

- Corrigir as páginas que ensinam errado. Conferir cada uma no código antes: algumas já mudaram.
  - `CLAUDE.md` e `docs/notas/regras-de-trabalho.md`: o pacote instalado é `com.qsr.customspd.indev`; a nuvem alcança o Maven.
  - `docs/RECEITAS.md` e `tools/novo-item.py`: o item criado pela receita reprova na checagem de idiomas.
  - `docs/TESTES.md`, `docs/ROADMAP.md`, `docs/FLUXO.md` (faltam `jogador.yml` e os branches `jogador-resultados` e `previas`), `docs/personagens/MOLDE.md` e `README.md`, `README.md`, e a habilidade `verify`.
- Pôr aviso de "histórico" no topo de `docs/EVOLUCAO_COMPLETA.md`, `docs/porte/` e dos planos antigos de regiões e água. **Não apagar nem mover.**
- Uma nota curta de regras técnicas em `docs/notas/`: módulos, regra das duas linhas de execução, classes e números gravados na partida, cuidados com mods, Java 17, funções proibidas no Android antigo, regras de teste e de publicação. Apontar para o que já existe em vez de copiar.
- Um índice de `james/`, sem mover nenhuma classe.
- `scripts/check.sh` conferir os links de todos os `.md`, não só de 3 páginas.
- Pronto quando: links de todas as páginas conferidos; item criado pela receita, numa cópia, passa na checagem de idiomas; `scripts/check.sh` verde no GitHub.

**Como o James quer (23/12, por voz)**

- Testes rápidos do mais importante, sem pular. O teste longo é um só, na revisão dele.
- Publicar no `main` quando passar, sem perguntar a cada etapa. Junte o `main` atual antes. Um commit por assunto.
- Consultar se algo ameaçar mods, assinatura ou publicação, ou se só ele puder resolver.
- Resposta em português simples, sem código.

**Limites**

- Não apagar documentos antigos. Não dividir nem mover `james/`. Não mudar textos do jogo: isso é a E1, na Conversa 07.
- Não mudar o nome do release `latest`, dos arquivos, do pacote nem do `apk.yml`. A chave de assinatura fica como está.
- Não religar a rodada da madrugada do `jogador.yml`. Não atualizar Gradle, Kotlin nem bibliotecas.

**Como publicar agora**

- `bash tools/ciclo.sh rapido publicar`, em segundo plano: testa, espera `build` e `teste` verdes, avança o `main` e espera a versão sair (uns 10 minutos ao todo). Só vale como publicado se terminar com "PUBLICADO (build=N)".
- Se disser "a versao NAO SAIU", a versão anterior continua no ar. O que fazer está em `docs/notas/publicacao-ci.md`.

**Ao terminar**

1. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md` e a nota do assunto.
2. Crie `docs/transferencias/ETAPA_C1.md` e `docs/transferencias/PROMPT_CONVERSA_07.md` (D1 e E1, que precisam de prévia aprovada pelo James).
3. Rode `bash scripts/check.sh` e publique.
