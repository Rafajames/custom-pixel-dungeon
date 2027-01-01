// Lutador em meio-termo: 24 poses que o James trouxe do Gemini e 12 que completam o jogo (completa.py), quadros de 40x40. Teste, fora do jogo.
// Os mesmos golpes estão em james/BigArt.java: ao mudar um, mudar o outro.
const GW = 40, GH = 40, GCHAO = 37, GQUADRIL = [20, 20, 20, 21, 20, 21, 20, 20, 20, 21, 19, 19, 19, 18, 19, 20, 18, 21, 20, 21, 21, 18, 20, 20, 20, 21, 20, 20, 20, 20, 18, 18, 18, 20, 20, 21];
const GPOSES = ['Guarda', 'Punhos baixos', 'De pé', 'Passo à frente', 'Guarda avançada', 'Bloqueio', 'Preparar o soco', 'Jab', 'Direto', 'Cruzado', 'Gancho', 'Soco no corpo',
  'Joelhada', 'Joelho erguido', 'Chute frontal', 'Chute giratório', 'Voadora', 'Palma', 'Corrida 1', 'Corrida 4', 'Levar golpe', 'Ajoelhado', 'Caído', 'Vitória',
  'Corrida 2 (nova)', 'Corrida 3 (nova)', 'Corrida 5 (nova)', 'Corrida 6 (nova)', 'Respirar (nova)', 'Faixa ao vento (nova)', 'Pegar o pergaminho (nova)', 'Ler (nova)', 'Mexer no chão (nova)', 'Caindo (nova)', 'Caído de costas (nova)', 'Pular (nova)'];
/** golpe: nome, pose de preparar, pose do contato, pose de voltar, quanto avança (em pontos do desenho) */
const GGOLPES = {
  fighter: [['jab', 4, 7, 0, 5], ['direto', 6, 8, 4, 5], ['joelhada', 3, 12, 0, 7], ['cruzado', 6, 9, 4, 5], ['gancho', 11, 10, 0, 6]],
  pugilist: [['jab', 5, 7, 5, 5], ['soco no corpo', 5, 11, 5, 5], ['cruzado', 6, 9, 5, 5], ['direto', 5, 8, 5, 5], ['gancho', 11, 10, 0, 6]],
  martial: [['palma', 4, 17, 0, 5], ['chute frontal', 13, 14, 13, 2], ['joelhada', 3, 12, 13, 7], ['chute giratório', 13, 15, 13, 3], ['voadora', 13, 16, 17, 5]]
};
/** cada quadro: [pose, tempo em 1/24 s, avanço, subida, acerta] */
function gRoteiro(tipo, escola) {
  const Q = [];
  if (tipo == 'combo') {
    for (const [, a, b, c, d] of GGOLPES[escola]) Q.push([a, 3, 0, 0], [b, 1, d >> 1, b == 16 ? 2 : 0], [b, 2, d, b == 16 ? 3 : 0, 1], [b, 3, d, b == 16 ? 1 : 0], [c, 3, d >> 1, 0]);
    Q.push([0, 10, 0, 0], [28, 10, 0, 0]);
  } else if (tipo == 'guarda') Q.push([0, 9, 0, 0], [29, 5, 0, 0], [28, 9, 0, 0], [0, 5, 0, 0]);
  else if (tipo == 'correr') for (const p of [18, 24, 25, 19, 26, 27]) Q.push([p, 2, 0, 0]);
  else if (tipo == 'bloquear') Q.push([0, 8, 0, 0], [5, 14, 0, 0], [5, 3, -2, 0], [5, 6, -1, 0]);
  else if (tipo == 'cair') Q.push([0, 10, 0, 0], [20, 5, -1, 0], [33, 4, -3, 0], [34, 28, -5, 0]);
  else if (tipo == 'ler') Q.push([2, 8, 0, 0], [30, 4, 0, 0], [31, 26, 0, 0], [30, 4, 0, 0]);
  else if (tipo == 'mexer') Q.push([21, 5, 0, 0], [32, 5, 0, 0]);
  else if (tipo == 'pular') Q.push([11, 4, 0, 0], [35, 3, 0, 6], [35, 3, 0, 11], [35, 4, 0, 13], [35, 3, 0, 10], [35, 2, 0, 5], [11, 4, 0, 0], [0, 10, 0, 0]);
  else if (tipo == 'vencer') Q.push([1, 8, 0, 0], [23, 24, 0, 0], [2, 14, 0, 0]);
  return Q;
}
