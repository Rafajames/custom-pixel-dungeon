# Varinhas

## Pronto (main)
- **Terra**: pedra mágica (desenho do James), tamanho pela força; especial derruba pedra grande em
  cada inimigo. Lama sem nenhum efeito contínuo.
- **Vento** (`WindWand.java`): nuvem grossa lenta que atravessa um inimigo, sem empurrar nem cortar;
  especial vira neblina que tapa a visão.
- **Vazio**: buraco preto no chão que puxa (2 turnos), implosão no especial, apaga efeitos bons;
  no +10 o extra engole tranca (porta vira chão, baú vira itens).
  Suga todo gás venenoso à vista (`VoidHole.swallowGas`: tóxico, corrosivo, paralisante, confusão, fedor); fumaça e
  vapor ficam. Dano +2% por casa de gás sugada, até +30% (limite do James), sem mostrar aviso nem número ao jogador (`VoidHole.feed`), no comum e no especial. As fontes de gás do andar param uns turnos, como na explosão. Aprovado pelo James (28/12) para a próxima versão.
- **Especial de área** (3 ou 4 cargas) sai direto, com carga curta, em toda varinha e todo herói.
- **Ataque extra** (10 cargas, varinha cheia): só para o que muda o ambiente; abre janelinha de
  escolha e tem carga longa (anel arco-íris). Desintegração +10: desintegrar parede (o tiro já
  atravessa paredes).

- **Efeitos próprios do Cajado do Mago** (`StaffArt.java`, `StaffFx.java`): jatos desenhados ponto a ponto para fogo,
  gelo, vento (o "giratório"), corrosão e desintegração. **Só o cajado**; a varinha solta fica com o tiro de sempre,
  para diferenciar. Fogo do cajado sem cone (queima em volta do alvo). Cores = as que cada ataque já usava.

- **Chuva de Meteoros**: ataque de 10 cargas do Cajado do Mago com fogo +10 (`StaffSpecial.meteors`, `StaffFx.rain`): cai do céu,
  área do especial, dobro do dano. As varinhas do meteoro e da tempestade seguem fora do sorteio (repetiam fogo e raio).

## Ataque do Mago (aprovado pelo James em 28/12, publicado na 1.10)
- **Ataque do Mago como no vídeo dele** (`MageCast`, `StormArt`, `MeteorStorm`; branch `claude/project-thread-i2alja`): só o Cajado do Mago.
  Tiro comum: gira o cajado e o tiro sai da ponta. Especial e Chuva de Meteoros: abre um círculo nos pés, sempre na cor do ataque da
  varinha. O cajado na mão é o desenho do item, com o brilho da varinha na ponta (pedidos do James, 28/12). Chuva: miras no chão, um meteoro por inimigo e o maior por último. Dano igual. Ver com a vitrine `golpe`.
  Comparação de hoje com o novo: `/mnt/project-files/ataque-mago/`.

## Preferências do James
- Não gosta de brilho em raios, órbitas e muitas partículas. Cone de cargas como o fogo ficou estranho.

- **Raio e corrupção: ficam com o visual de sempre.** O raio novo está GUARDADO para uso futuro (`StaffFx.chain`,
  estilo `StaffArt.LIGHTNING`); a nuvem da corrupção também (`StaffArt.SHADOW`).

## Falta
- **+15: "transformar a sala"** (10 cargas, ~30 turnos) para cada varinha: gelo neve, fogo lava,
  vento nuvem, raio tempestade, terra lama e pedras, corrosão pântano ácido etc. (lista na memória
  do projeto). James ainda não disse por qual começar. Prévias em GIF, em grupos.
- Interação com água (borrifo apaga fogo, alvo molhado) sem resposta.
- **Míssil Mágico** (2/1/2027, PR 17, versão 1.21): especial em rajada, um disparo depois do outro em cada inimigo da área, mais 2 extras no alvo. Dano igual; só o visual. James dispensou prévia.
