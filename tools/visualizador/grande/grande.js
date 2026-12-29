// Lutador grande: folha detalhada que o James trouxe do Gemini (29/12), 24 poses em quadros de 112x104. Teste, ainda fora do jogo.
// Os mesmos golpes estão em james/BigArt.java: ao mudar um, mudar o outro.
const GW = 112, GH = 104, GCHAO = 101;
const GPOSES = ['Guarda', 'Punhos baixos', 'De pé', 'Passo à frente', 'Guarda avançada', 'Bloqueio', 'Preparar o soco', 'Jab', 'Direto', 'Cruzado', 'Gancho', 'Soco no corpo',
  'Joelhada', 'Joelho erguido', 'Chute frontal', 'Chute giratório', 'Voadora', 'Palma', 'Corrida 1', 'Corrida 2', 'Levar golpe', 'Ajoelhado', 'Caído', 'Vitória'];
/** golpe: nome, pose de preparar, pose do contato, pose de voltar, quanto avança (em pontos do desenho) */
const GGOLPES = {
  fighter: [['jab', 4, 7, 0, 14], ['direto', 6, 8, 4, 16], ['joelhada', 3, 12, 0, 22], ['cruzado', 6, 9, 4, 14], ['gancho', 11, 10, 0, 18]],
  pugilist: [['jab', 5, 7, 5, 14], ['soco no corpo', 5, 11, 5, 14], ['cruzado', 6, 9, 5, 14], ['direto', 5, 8, 5, 16], ['gancho', 11, 10, 0, 18]],
  martial: [['palma', 4, 17, 0, 14], ['chute frontal', 13, 14, 13, 6], ['joelhada', 3, 12, 13, 22], ['chute giratório', 13, 15, 13, 8], ['voadora', 13, 16, 17, 14]]
};
/** cada quadro: [pose, tempo em 1/24 s, avanço, subida, acerta, respira] */
function gRoteiro(tipo, escola) {
  const Q = [];
  if (tipo == 'combo') {
    for (const [, a, b, c, d] of GGOLPES[escola]) Q.push([a, 3, 0, 0], [b, 1, d >> 1, b == 16 ? 6 : 0], [b, 2, d, b == 16 ? 8 : 0, 1], [b, 3, d, b == 16 ? 4 : 0], [c, 3, d >> 1, 0]);
    Q.push([0, 10, 0, 0], [0, 10, 0, 0, 0, 1]);
  } else if (tipo == 'guarda') Q.push([0, 11, 0, 0], [0, 11, 0, 0, 0, 1]);
  else if (tipo == 'correr') Q.push([18, 3, 0, 0], [18, 3, 0, 3], [13, 3, 0, 1], [3, 3, 0, 0]);
  else if (tipo == 'bloquear') Q.push([0, 8, 0, 0], [5, 14, 0, 0], [5, 3, -4, 0], [5, 6, -2, 0]);
  else if (tipo == 'cair') Q.push([0, 10, 0, 0], [20, 7, -6, 2], [21, 10, -6, 0], [22, 26, -6, 0]);
  else if (tipo == 'vencer') Q.push([1, 8, 0, 0], [23, 24, 0, 0], [2, 14, 0, 0]);
  return Q;
}
