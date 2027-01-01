// Lutador em meio-termo: 30 poses em quadros de 40x40 (completa.py) e 8 armaduras (armaduras.py), um bloco de 200 linhas cada. Teste, fora do jogo.
// Os mesmos golpes estão em james/BigArt.java: ao mudar um, mudar o outro.
const GW = 40, GH = 40, GCHAO = 37, GQUADRIL = [20, 20, 20, 21, 20, 21, 20, 20, 20, 21, 19, 19, 19, 18, 19, 20, 21, 20, 20, 21, 20, 21, 20, 20, 20, 20, 20, 20, 20, 20];
const GARMADURAS = ['Sem armadura', 'Tecido', 'Couro', 'Malha', 'Escamas', 'Placas', 'Do herói', 'Dourada'];
const GPOSES = ['Guarda', 'Punhos baixos', 'De pé', 'Passo à frente', 'Guarda avançada', 'Bloqueio', 'Preparar o soco', 'Jab', 'Direto', 'Cruzado', 'Gancho', 'Soco no corpo',
  'Joelhada', 'Joelho erguido', 'Chute frontal', 'Chute giratório', 'Palma', 'Corrida 1', 'Corrida 2', 'Corrida 3', 'Corrida 4', 'Levar golpe', 'Vitória',
  'Respirar 1', 'Respirar 2', 'Pegar o pergaminho', 'Ler', 'Pegar um item', 'Caveirinha caindo', 'Caveirinha'];
/** golpe: nome, pose de preparar, pose do contato, pose de voltar, quanto avança (em pontos do desenho) */
const GGOLPES = {
  fighter: [['jab', 4, 7, 0, 5], ['direto', 6, 8, 4, 5], ['joelhada', 3, 12, 0, 7], ['cruzado', 6, 9, 4, 5], ['gancho', 11, 10, 0, 6]],
  pugilist: [['jab', 5, 7, 5, 5], ['soco no corpo', 5, 11, 5, 5], ['cruzado', 6, 9, 5, 5], ['direto', 5, 8, 5, 5], ['gancho', 11, 10, 0, 6]],
  martial: [['palma', 4, 16, 0, 4], ['chute frontal', 13, 14, 13, 2], ['joelhada', 3, 12, 13, 7], ['soco baixo', 5, 11, 0, 5], ['chute giratório', 13, 15, 13, 3]]
};
/** cada quadro: [pose, tempo em 1/24 s, avanço, subida, acerta] */
function gRoteiro(tipo, escola) {
  const Q = [];
  if (tipo == 'combo') {
    for (const [, a, b, c, d] of GGOLPES[escola]) Q.push([a, 3, 0, 0], [b, 1, d >> 1, 0], [b, 2, d, 0, 1], [b, 3, d, 0], [c, 3, d >> 1, 0]);
    Q.push([0, 9, 0, 0], [23, 3, 0, 0], [24, 9, 0, 0], [23, 3, 0, 0]);
  } else if (tipo == 'guarda') Q.push([0, 9, 0, 0], [23, 3, 0, 0], [24, 9, 0, 0], [23, 3, 0, 0]);
  else if (tipo == 'correr') for (const p of [17, 18, 19, 20]) Q.push([p, 2, 0, 0]);
  else if (tipo == 'bloquear') Q.push([0, 8, 0, 0], [5, 14, 0, 0], [5, 3, -2, 0], [5, 6, -1, 0]);
  else if (tipo == 'cair') Q.push([0, 10, 0, 0], [21, 4, -1, 0], [28, 2, 0, 14], [28, 2, 0, 11], [28, 1, 0, 5], [28, 2, 0, 0], [29, 3, 0, 3], [29, 30, 0, 0]);
  else if (tipo == 'ler') Q.push([2, 8, 0, 0], [25, 4, 0, 0], [26, 26, 0, 0], [25, 4, 0, 0]);
  else if (tipo == 'mexer') Q.push([1, 3, 0, 0], [27, 3, 0, 0]);
  else if (tipo == 'vencer') Q.push([1, 8, 0, 0], [22, 24, 0, 0], [2, 14, 0, 0]);
  return Q;
}
