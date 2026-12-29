/* Golpe de cada arma, com o corpo inteiro: os ombros giram, a cabeça e as pernas acompanham.
   O herói olha para a direita da tela, então o braço DIREITO dele é o que aparece à esquerda, perto de quem vê:
   é ele que leva a arma. O golpe sai de trás e passa na frente do corpo. A arma é o desenho do item, girado na mão.
   Quadro: v = giro do corpo (-2 armado para trás, 0 normal, 1 meio giro, 2 ombro direito na frente, 3 de costas),
   a = ângulo da arma (90 em pé, 0 para a frente, 180 para trás, -45 para baixo), n = quadros de 1/24 s,
   m = mão direita, t = mão esquerda, pe = [pé direito, pé esquerdo], dy = abaixado, ox/oy = passo do corpo,
   r = [de, até] rastro em volta do corpo, chato = rastro deitado (golpe de lado), acerta, po = poeira, voa = projétil saiu. */
const q = (v, a, o) => ({v, a, n: 1, ...o});
const TRAS = [[0, 0], [8, 0]], AVANCO = [[-1, 0], [10, 0]], PASSO = [[4, 1], [6, 0]], DIREITO = [[10, 0], [0, 0]], FIRME = [[2, 0], [8, 0]];
// posições que se repetem: uma mão (1) e duas mãos (2)
const armado = o => ({m: [-2, 6], t: [13, 9], pe: TRAS, ...o}), alto = o => ({m: [3, 2], t: [13, 9], pe: PASSO, ...o});
const bate = o => ({m: [15, 9], t: [2, 10], pe: AVANCO, dy: 1, ...o}), baixo = o => ({m: [13, 12], t: [2, 11], pe: AVANCO, dy: 1, ...o});
const volta = o => ({m: [10, 11], t: [12, 10], pe: FIRME, ...o});
const armado2 = o => ({m: [1, 7], pe: TRAS, ...o}), alto2 = o => ({m: [5, 1], pe: PASSO, ...o});
const bate2 = o => ({m: [14, 10], pe: AVANCO, dy: 1, ...o}), baixo2 = o => ({m: [13, 12], pe: AVANCO, dy: 1, ...o}), volta2 = o => ({m: [9, 10], pe: FIRME, ...o});
const ESTILO = {
  corte: ['Corte de cima, girando o ombro', [q(-2, 135, armado({n: 2, ox: -1})), q(-1, 90, alto({ox: 1, r: [135, 90]})), q(2, 0, bate({ox: 3, r: [130, 0], acerta: 1})), q(2, -45, baixo({ox: 3, r: [70, -45], n: 2})), q(1, 45, volta({ox: 1}))]],
  largo: ['Corte de lado, de trás para a frente', [q(-2, 180, armado2({n: 2, ox: -1})), q(-1, -135, {m: [2, 11], pe: TRAS, r: [180, 225], chato: 1}), q(1, -45, {m: [10, 11], pe: AVANCO, dy: 1, ox: 2, r: [180, 315], chato: 1}), q(2, 0, bate2({ox: 3, r: [200, 360], chato: 1, acerta: 1})), q(2, 45, bate2({m: [13, 8], ox: 3, r: [280, 395], chato: 1, n: 2})), q(0, 45, volta2({ox: 1}))]],
  pesado: ['Corte girando o corpo todo', [q(-2, 180, armado2({n: 2, ox: -2})), q(3, 180, {m: [2, 9], pe: PASSO, ox: 0, r: [20, 180], chato: 1}), q(-2, 180, armado2({ox: 1, r: [90, 200], chato: 1})), q(1, -45, {m: [10, 11], pe: AVANCO, dy: 1, ox: 3, r: [180, 315], chato: 1}), q(2, 0, bate2({ox: 4, r: [200, 360], chato: 1, acerta: 1})), q(2, 45, bate2({m: [13, 8], ox: 4, n: 2, r: [290, 395], chato: 1})), q(0, 45, volta2({ox: 2}))]],
  duplo: ['Corte e contracorte', [q(-2, 135, armado({ox: -1})), q(2, 0, bate({ox: 2, r: [135, 0], acerta: 1})), q(2, -45, baixo({ox: 3, r: [60, -45]})), q(3, -45, {m: [12, 12], t: [2, 10], pe: DIREITO, dy: 1, ox: 3}), q(-1, 45, {m: [10, 6], t: [13, 10], pe: DIREITO, ox: 4, r: [-45, 60], acerta: 1}), q(-2, 135, armado({ox: 3, r: [40, 135]})), q(0, 45, volta({ox: 1}))]],
  saque: ['Saque da bainha, girando o quadril', [q(-2, 180, {m: [7, 11], t: [4, 11], pe: TRAS, dy: 1, n: 3, ox: -1}), q(1, -45, {m: [11, 11], t: [3, 11], pe: DIREITO, dy: 1, ox: 3, r: [180, 315], chato: 1}), q(2, 0, {m: [15, 9], t: [1, 10], pe: DIREITO, dy: 1, ox: 5, r: [190, 360], chato: 1, acerta: 1}), q(2, 45, {m: [14, 6], t: [0, 9], pe: DIREITO, ox: 5, n: 2, r: [300, 400], chato: 1}), q(0, 45, volta2({ox: 2}))]],
  estocada: ['Estocada de esgrima', [q(-1, 0, {m: [2, 8], t: [13, 6], pe: TRAS, n: 2, ox: -1}), q(1, 0, {m: [12, 9], t: [3, 8], pe: PASSO, ox: 2}), q(2, 0, {m: [16, 9], t: [-1, 7], pe: DIREITO, dy: 1, ox: 4, risco: 4, acerta: 1, n: 2}), q(1, 0, {m: [11, 9], t: [2, 8], pe: DIREITO, ox: 2}), q(0, 45, volta())]],
  punhalada: ['Punhalada com o ombro', [q(-2, 0, {m: [-1, 10], t: [13, 8], pe: TRAS, ox: -1}), q(2, 0, bate({m: [15, 10], ox: 5, risco: 3, acerta: 1, n: 2})), q(1, 0, {m: [10, 10], t: [12, 9], pe: FIRME, ox: 3}), q(0, 45, volta({ox: 1}))]],
  debaixo: ['Punhalada subindo', [q(-2, -135, {m: [-1, 12], t: [13, 10], pe: TRAS, dy: 1, n: 2, ox: -1}), q(1, -45, {m: [8, 13], t: [12, 10], pe: AVANCO, dy: 1, ox: 2, r: [200, 300]}), q(2, 45, {m: [14, 8], t: [1, 11], pe: AVANCO, ox: 4, r: [-80, 45], acerta: 1}), q(2, 90, {m: [13, 4], t: [1, 11], pe: AVANCO, ox: 4, oy: -1, r: [-20, 80]}), q(0, 45, volta({ox: 2}))]],
  traicao: ['Salto e golpe de cima', [q(-2, 135, armado({m: [0, 3], ox: -1, dy: 1})), q(-1, 90, {m: [6, -1], t: [12, 3], pe: [[3, 2], [7, 1]], oy: -5, ox: 2}), q(1, 0, {m: [13, 6], t: [3, 8], pe: [[3, 2], [8, 1]], oy: -3, ox: 5, r: [110, 0]}), q(2, -45, baixo({ox: 6, r: [80, -45], acerta: 1, n: 2})), q(0, 45, volta({ox: 2}))]],
  duas: ['Direita e esquerda, girando', [q(-2, 0, {m: [-1, 9], t: [9, 10], pe: TRAS}), q(2, 0, bate({ox: 3, t: [4, 11], risco: 3, acerta: 1})), q(0, 0, {m: [6, 10], t: [10, 9], pe: FIRME, ox: 3}), q(-2, 0, {m: [1, 10], t: [16, 9], pe: DIREITO, dy: 1, ox: 5, acerta: 1, n: 2}), q(0, 45, {m: [6, 11], t: [12, 10], pe: FIRME, ox: 2})]],
  lanca: ['Estocada longa com os dois braços', [q(-2, 0, {m: [1, 9], pe: TRAS, n: 2, ox: -2}), q(1, 0, {m: [9, 9], pe: PASSO, ox: 1}), q(2, 0, {m: [13, 9], pe: AVANCO, dy: 1, ox: 4, risco: 6, acerta: 1, n: 2}), q(1, 0, {m: [8, 9], pe: FIRME, ox: 2}), q(0, 45, volta2())]],
  glaive: ['Varrida de lado e estocada', [q(-2, 180, armado2({n: 2, ox: -1})), q(1, -45, {m: [9, 11], pe: AVANCO, dy: 1, ox: 1, r: [180, 315], chato: 1}), q(2, 0, bate2({m: [12, 10], ox: 2, r: [200, 360], chato: 1, acerta: 1})), q(-1, 0, {m: [3, 9], pe: TRAS, ox: 1}), q(2, 0, {m: [13, 9], pe: AVANCO, dy: 1, ox: 4, risco: 5, acerta: 1, n: 2}), q(0, 45, volta2({ox: 1}))]],
  machado: ['Machadada com o corpo', [q(-2, 135, armado2({m: [0, 6], n: 2, ox: -1})), q(-1, 90, alto2({ox: 1, r: [135, 90]})), q(2, 0, bate2({ox: 3, r: [130, 0], acerta: 1})), q(2, -45, baixo2({ox: 3, r: [60, -45], n: 2})), q(0, 45, volta2({ox: 1}))]],
  machadao: ['Salto com giro e machadada', [q(-2, 180, armado2({n: 2, ox: -2, dy: 1})), q(3, 135, {m: [3, 4], pe: [[3, 2], [7, 1]], oy: -4, ox: 1}), q(-1, 90, {m: [6, 0], pe: [[2, 2], [8, 1]], oy: -5, ox: 3, r: [180, 90]}), q(2, 0, bate2({ox: 5, r: [130, 0], acerta: 1})), q(2, -45, baixo2({ox: 5, r: [60, -45], po: 1})), q(2, -45, baixo2({ox: 5, po: 2})), q(0, 45, volta2({ox: 2}))]],
  porrada: ['Porrada de lado', [q(-2, 135, armado({n: 2, ox: -1})), q(-1, 180, {m: [-2, 9], t: [13, 9], pe: TRAS}), q(1, -45, {m: [11, 11], t: [4, 10], pe: AVANCO, dy: 1, ox: 2, r: [180, 315], chato: 1}), q(2, 0, bate({ox: 4, r: [200, 360], chato: 1, acerta: 1})), q(2, 45, bate({m: [14, 7], ox: 4})), q(0, 45, volta({ox: 1}))]],
  martelo: ['Martelada no chão, com impulso', [q(-2, 180, armado2({n: 2, ox: -2, dy: 1})), q(-2, 135, armado2({m: [0, 4], ox: 0})), q(-1, 90, alto2({ox: 2, oy: -2, r: [170, 90]})), q(2, 0, bate2({ox: 4, r: [130, 0], acerta: 1})), q(2, -45, baixo2({ox: 4, r: [50, -45], po: 1})), q(2, -45, baixo2({ox: 4, po: 2})), q(0, 45, volta2({ox: 1, po: 3}))]],
  gancho: ['Gancha e puxa com o corpo', [q(-2, 135, armado({n: 2, ox: -1})), q(2, 0, bate({ox: 4, r: [150, 0], acerta: 1})), q(1, 0, {m: [10, 10], t: [13, 8], pe: FIRME, dy: 1, ox: 3}), q(-1, 0, {m: [3, 11], t: [13, 8], pe: TRAS, dy: 1, ox: 0, n: 2}), q(0, 45, volta())]],
  ceifa: ['Ceifada girando o corpo todo', [q(-2, 180, armado2({n: 2, ox: -1})), q(-1, -135, {m: [3, 11], pe: TRAS, dy: 1, r: [170, 225], chato: 1}), q(1, -45, {m: [10, 11], pe: AVANCO, dy: 1, ox: 2, r: [180, 315], chato: 1}), q(2, 0, bate2({ox: 3, r: [180, 360], chato: 1, acerta: 1})), q(3, 45, {m: [11, 8], pe: PASSO, ox: 3, r: [270, 420], chato: 1}), q(3, 135, {m: [4, 7], pe: PASSO, ox: 2, r: [0, 130], chato: 1}), q(0, 45, volta2({ox: 1}))]],
  giro: ['Bastão: bate dos dois lados', [q(-2, 135, {m: [4, 8], pe: TRAS, ox: -1}), q(1, 45, {m: [9, 7], pe: PASSO, ox: 1, r: [135, 45]}), q(2, 0, {m: [12, 9], pe: AVANCO, dy: 1, ox: 3, r: [120, 0], acerta: 1}), q(3, -45, {m: [10, 10], pe: PASSO, ox: 3, r: [30, -45]}), q(-2, 45, {m: [7, 10], pe: DIREITO, dy: 1, ox: 3}), q(-1, 0, {m: [12, 10], pe: DIREITO, dy: 1, ox: 5, r: [-80, 0], acerta: 1, n: 2}), q(0, 45, volta2({ox: 2}))]],
  cajado: ['Giro do cajado (o do Mago já existe)', [q(-2, 90, {m: [0, 8], t: [13, 9], pe: TRAS, n: 2}), q(-1, 45, {m: [6, 7], t: [13, 9], pe: FIRME, r: [90, 45]}), q(2, 0, bate({ox: 1, r: [90, 0], acerta: 1, n: 3})), q(0, 45, volta())]],
  mangual: ['Gira a bola e solta o braço', [q(-1, 90, {m: [2, 4], t: [13, 9], pe: TRAS, b: 180}), q(-2, 90, {m: [1, 3], t: [13, 9], pe: TRAS, b: 45, ox: -1}), q(-1, 90, {m: [2, 3], t: [13, 9], pe: TRAS, b: 0}), q(-2, 135, armado({b: 180, ox: -1})), q(2, 0, bate({ox: 3, b: 10, r: [150, 5], acerta: 1})), q(2, 0, baixo({ox: 3, b: -60, n: 2})), q(0, 45, volta({b: -90, ox: 1}))]],
  chicote: ['Chicotada do ombro', [q(-2, 135, armado({n: 2, b: 'atras', ox: -1})), q(-1, 90, alto({b: 'alto', ox: 1})), q(2, 0, bate({ox: 2, b: 'reto', acerta: 1, n: 2})), q(2, 0, baixo({ox: 2, b: 'cai'})), q(0, 45, volta({b: 'fim'}))]],
  socos: ['Esquerda e direita', [q(0, 0, {m: [6, 9], t: [12, 8], pe: TRAS}), q(-2, 0, {m: [3, 9], t: [17, 8], pe: AVANCO, ox: 2, risco: -3, acerta: 1}), q(0, 0, {m: [5, 9], t: [12, 9], pe: AVANCO, ox: 2}), q(2, 0, {m: [16, 9], t: [6, 10], pe: AVANCO, dy: 1, ox: 4, risco: 3, acerta: 1, n: 2}), q(0, 0, {m: [6, 9], t: [12, 8], pe: FIRME, ox: 1})]],
  sequencia: ['Direto, cruzado e gancho', [q(-2, 0, {m: [3, 9], t: [17, 8], pe: AVANCO, ox: 1, risco: -3, acerta: 1}), q(0, 0, {m: [2, 10], t: [11, 9], pe: AVANCO, ox: 2}), q(2, 0, {m: [16, 9], t: [6, 9], pe: AVANCO, dy: 1, ox: 4, risco: 3, acerta: 1}), q(-2, 0, {m: [0, 13], t: [12, 8], pe: DIREITO, dy: 1, ox: 4}), q(2, 0, {m: [14, 4], t: [5, 10], pe: DIREITO, oy: -3, ox: 5, r: [-80, 40], acerta: 1, n: 2}), q(0, 0, {m: [6, 9], t: [12, 8], pe: FIRME, ox: 2})]],
  murro: ['Murro com o corpo todo', [q(-2, 0, {m: [-3, 9], t: [13, 8], pe: TRAS, dy: 1, n: 3, ox: -2}), q(1, 0, {m: [10, 9], t: [10, 9], pe: PASSO, ox: 2}), q(2, 0, {m: [16, 9], t: [1, 10], pe: AVANCO, dy: 1, ox: 5, risco: 5, acerta: 1, n: 3}), q(0, 0, {m: [5, 10], t: [12, 9], pe: FIRME, ox: 2})]],
  escudada: ['Trombada com o escudo', [q(1, 0, {m: [6, 10], t: [9, 9], pe: TRAS, dy: 1, n: 2, ox: -2}), q(-1, 0, {m: [2, 10], t: [12, 9], pe: PASSO, ox: 2}), q(-2, 0, {m: [0, 9], t: [14, 9], pe: AVANCO, dy: 1, L: 2, ox: 5, risco: -4, acerta: 1, n: 2}), q(0, 0, {m: [3, 10], t: [12, 10], pe: FIRME, ox: 2})]],
  arco: ['Vira de lado, puxa e solta', [q(0, 0, {puxa: 1, t: [13, 9], m: [10, 9], pe: FIRME}), q(-1, 0, {puxa: 1, t: [15, 8], m: [7, 8], pe: AVANCO}), q(-2, 0, {puxa: 1, t: [16, 8], m: [2, 8], pe: AVANCO, n: 3}), q(-2, 0, {voa: 4, t: [16, 8], m: [-2, 7], pe: AVANCO}), q(-2, 0, {voa: 12, t: [16, 8], m: [-3, 9], pe: AVANCO, acerta: 1}), q(0, 0, {t: [13, 10], m: [3, 10], pe: FIRME})]],
  besta: ['Apoia no ombro e atira', [q(0, 0, {m: [6, 10], t: [11, 11], pe: FIRME, puxa: 1}), q(1, 0, {m: [8, 8], t: [13, 9], pe: AVANCO, dy: 0, puxa: 1, n: 3}), q(-1, 0, {m: [6, 8], t: [11, 8], pe: AVANCO, ox: -2, voa: 4}), q(-1, 0, {m: [6, 8], t: [11, 8], pe: AVANCO, ox: -2, voa: 12, acerta: 1}), q(0, 0, {m: [6, 10], t: [11, 11], pe: FIRME, ox: -1})]],
  estilingue: ['Vira de lado, estica e solta', [q(0, 45, {puxa: 1, t: [12, 11], m: [13, 6], pe: FIRME}), q(-2, 45, {puxa: 6, t: [14, 11], m: [5, 6], pe: AVANCO, n: 4}), q(-2, 45, {voa: 6, t: [14, 11], m: [1, 7], pe: AVANCO}), q(-2, 45, {voa: 13, t: [14, 11], m: [0, 9], pe: AVANCO, acerta: 1}), q(0, 45, {t: [12, 11], m: [3, 10], pe: FIRME})]],
  arremesso: ['Arremesso com o corpo', [q(-2, 135, armado({m: [-2, 5], n: 2, ox: -1})), q(-1, 90, alto({ox: 1})), q(2, null, bate({ox: 3, voa: 1})), q(2, null, baixo({ox: 3, voa: 8, acerta: 1})), q(1, null, {m: [10, 11], t: [4, 10], pe: FIRME, ox: 1})]],
};
/** ombro direito (perto) e esquerdo (longe) em cada giro */
const OMBRO = {'-2': [2, 11], '-1': [2, 11], 0: [3, 11], 1: [6, 11], 2: [10, 7], 3: [9, 4]}, INCLINA = {'-2': -1, '-1': 0, 0: 0, 1: 1, 2: 2, 3: 0};
/** o corpo sem os braços, com o tronco inclinado e girado. Devolve pontos soltos (podem passar da borda do quadro) */
function corpoGolpe(k, o) {
  const dy = k.dy || 0, L = k.L ?? INCLINA[k.v], pose = {dy, capa: k.v >= 1 ? 3 : 1, perto: k.pe[0], longe: k.pe[1], me: [0, 0], md: [0, 0], st: 'solto', g: 0};
  const pecas = montar(pose, {...o, semBracos: true, livre: true}), tras = [], corpo = [];
  // de costas: cada linha repete o lado da nuca (sem rosto nem abotoadura)
  const costas = (pts, pele) => { const l = {}; for (const p of pts) (l[p[1]] ??= []).push(p); return Object.values(l).flatMap(v => { v.sort((a, b) => a[0] - b[0]);
    const n = Math.ceil(v.length / 2); let bom = v[0][2]; const c = v.slice(0, n).map(p => pele.has(p[2]) ? bom : (bom = p[2])); return v.map((p, i) => [p[0], p[1], c[Math.min(i, v.length - 1 - i)]]); }); };
  const rosto = new Set(['1', '2', '4'].map(c => o.cabeca.pal[c] || BASE[c]).concat(['000000', 'ffffff', '2b2322']));
  for (const c of 'dcb497 ffdabf be7f59 b89778 d78e59 e0966a eca07d'.split(' ')) rosto.add(c);
  for (const p of pecas) {
    let l = p.pts;
    if (p.nome == 'tronco') { if (k.v >= 2) l = costas(l, new Set); l = l.map(([x, y, c]) => [x + Math.round(L * Math.min(1, (14 + dy - y) / 5)), y, c]); }
    else if (p.nome == 'cabeca') { if (k.v == 3) l = costas(l, rosto); l = l.map(([x, y, c]) => [x + L, y, c]); }
    else if (p.nome == 'capa' && k.v == 3) l = l.map(([x, y, c]) => [x + 3, y, c]);
    else if (p.nome == 'aljava') l = l.map(([x, y, c]) => [x + L, y, c]);
    corpo.push(...l);
  }
  return {corpo, cor: pecas.cor, L, dy};
}
/* id do desenho (sprites/items), nome, estilo, cor do rastro, opções: vira = lâmina do outro lado, esp = cabo do outro lado, g = onde segura,
   gira = gira no ar, d = segura com as duas mãos (distância da segunda, no cabo) */
const ARMAS = [
  ['worn_shortsword', 'Espada curta desgastada', 'corte'], ['shortsword', 'Espada curta', 'corte'], ['sword', 'Espada', 'corte'],
  ['longsword', 'Espada longa', 'largo', 0, {d: 3, g: 4}], ['greatsword', 'Espada larga', 'pesado', 0, {d: 3, g: 4}], ['scimitar', 'Cimitarra', 'duplo'],
  ['runic_blade', 'Lâmina rúnica', 'corte', '3fe0d8'], ['james_thunder_blade', 'Lâmina do trovão', 'largo', 'ffe14a', {d: 3, g: 4}], ['james_aldric_blade', 'Lâmina de Aldric', 'pesado', 'b98cff', {d: 3, g: 4}],
  ['katana', 'Katana', 'saque', 0, {d: 3, g: 4}], ['james_ice_katana', 'Katana de gelo', 'saque', '7ad8ff', {d: 3, g: 4}],
  ['rapier', 'Florete', 'estocada'], ['dagger', 'Adaga', 'punhalada'], ['dirk', 'Punhal', 'debaixo'], ['assassins_blade', 'Lâmina assassina', 'traicao', '8a76c8'],
  ['james_hunter_dagger', 'Adaga de caça', 'caca'], ['sai', 'Sai', 'duas', 0, {metade: 1}],
  ['spear', 'Lança', 'lanca', 0, {g: 3, d: -5}], ['glaive', 'Gládio', 'glaive', '9fd0dc', {g: 5, d: -4}],
  ['hand_axe', 'Machadinha', 'machadinha', 0, {vira: 1}], ['battle_axe', 'Machado de batalha', 'machado', 0, {d: 4, g: 5}], ['greataxe', 'Machado grande', 'machadao', 0, {vira: 1, d: 4, g: 5}],
  ['mace', 'Clava', 'porrada'], ['james_cudgel', 'Porrete', 'taco'], ['war_hammer', 'Martelo de guerra', 'martelo', 'ffe27a', {d: 4, g: 5}], ['james_seismic_hammer', 'Martelo sísmico', 'marreta', 'ff9a3c', {d: 4, g: 5}],
  ['pickaxe', 'Picareta', 'picareta', 0, {esp: 1, d: 4, g: 5}],
  ['sickle', 'Foice', 'gancho'], ['war_scythe', 'Foice de guerra', 'ceifa', 0, {vira: 1, d: 4, g: 5}], ['james_vampire_scythe', 'Foice vampírica', 'ceifa', 'ff4a6a', {vira: 1, d: 4, g: 5}],
  ['quarterstaff', 'Bastão', 'giro', 'c9a86a', {g: 6, d: -5}], ['mages_staff', 'Cajado do mago', 'cajado', 'ffa62e', {g: 4}],
  ['flail', 'Mangual', 'mangual'], ['whip', 'Chicote', 'chicote'],
  ['gloves', 'Luvas cravejadas', 'socos'], ['james_gloves', 'Luvas de combate', 'sequencia'], ['gauntlets', 'Manopla de pedra', 'murro'],
  ['round_shield', 'Escudo redondo', 'escudada'], ['greatshield', 'Escudo grande', 'muralha'],
  ['spirit_bow', 'Arco espiritual', 'arco', 0, {em: [12, 3]}], ['crossbow', 'Besta', 'besta', 0, {g: 3, d: -5}], ['james_crossbow', 'Besta do Besteiro', 'besta', 0, {g: 3, d: -5}], ['james_slingshot', 'Estilingue', 'estilingue', 0, {g: 3}],
  ['throwing_stone', 'Pedra', 'arremesso', 0, {solto: 1}], ['throwing_knife', 'Faca de arremesso', 'arremesso'], ['throwing_spike', 'Cravo', 'jogaPulso'], ['dart', 'Dardo', 'jogaLanca', 0, {g: 5}],
  ['shuriken', 'Shuriken', 'jogaPulso', 0, {gira: 1, solto: 1}], ['kunai', 'Kunai', 'jogaPulso'], ['throwing_club', 'Porrete de arremesso', 'jogaPeso', 0, {gira: 1}], ['throwing_hammer', 'Martelo de arremesso', 'jogaPeso', 0, {gira: 1}],
  ['tomahawk', 'Tomahawk', 'jogaPeso', 0, {gira: 1}], ['boomerang', 'Bumerangue', 'jogaPulso', 0, {gira: 1, solto: 1}], ['bolas', 'Boleadeira', 'jogaRoda', 'c9a86a', {gira: 1, solto: 1}], ['force_cube', 'Cubo de força', 'jogaPeso', 0, {solto: 1}],
  ['fishing_spear', 'Arpão de pesca', 'jogaLanca', 0, {g: 3}], ['throwing_spear', 'Lança de arremesso', 'jogaLanca', 0, {g: 5}], ['javelin', 'Azagaia', 'jogaLanca', 0, {g: 7}], ['trident', 'Tridente', 'jogaLanca', 0, {g: 7}],
].map(([id, nome, estilo, cor, o]) => ({id, nome, estilo, cor: cor || 'dfe8ee', ...o}));

/* Tamanho na mão (James, 29/12: "diminuir um pouco o tamanho das armas que fazem sentido"): quantos passos saem do comprimento.
   Lâmina encurta no meio da lâmina; o resto encurta no cabo. A grossura não muda. O que não está aqui fica igual. */
const LAMINA = {dagger: 3, dirk: 3, james_hunter_dagger: 3, sai: 2, assassins_blade: 3, worn_shortsword: 3, shortsword: 3, sword: 3, scimitar: 2, runic_blade: 3, rapier: 3, longsword: 2, katana: 2, james_ice_katana: 2,
  james_thunder_blade: 2, greatsword: 1, james_aldric_blade: 2, throwing_knife: 2, throwing_spike: 3, kunai: 3};
const CABO = {hand_axe: 3, battle_axe: 2, greataxe: 1, pickaxe: 2, mace: 3, james_cudgel: 2, war_hammer: 1, james_seismic_hammer: 1, war_scythe: 1, james_vampire_scythe: 1, sickle: 1, spear: 1, glaive: 1, quarterstaff: 2,
  dart: 3, throwing_club: 3, throwing_hammer: 3, tomahawk: 3, fishing_spear: 3, throwing_spear: 3, javelin: 3, trident: 2};
/** tira n passos da diagonal a partir de `de` (0 = ponta do cabo, 1 = ponta da arma) e junta as duas partes */
function encurta(P, n, de) {
  const t = P.map(([x, y]) => x - y), a = Math.min(...t), b = Math.max(...t), c = Math.round(a + (b - a) * de);
  return P.filter((p, i) => t[i] < c || t[i] >= c + 2 * n).map(([x, y, k]) => x - y < c ? [x, y, k] : [x - n, y + n, k]);
}
/** prepara o desenho do item: {w, h, g: cores rrggbbaa} vira pontos em volta do lugar onde a mão segura, com a ponta para cima e para a frente */
function prepara(ar, im) {
  let P = [];
  for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const c = im.g[y * im.w + x]; if (c && parseInt(c.slice(6), 16) > 127) P.push([x, y, c.slice(0, 6) + 'ff']); }   // sem a sombra em volta do item
  if (ar.metade) { const cheio = P.filter(p => p[2].endsWith('ff') && p[0] + p[1] <= 14 && !(p[0] > 8 && p[1] > 7)); P = cheio; }
  if (ar.esp) P = P.map(([x, y, c]) => [im.w - 1 - x, y, c]);
  if (!ar.cheia) { if (LAMINA[ar.id]) P = encurta(P, LAMINA[ar.id], .55); if (CABO[ar.id]) P = encurta(P, CABO[ar.id], .3); }
  const cheio = P.filter(p => p[2].endsWith('ff'));
  const fim = Math.min(...cheio.map(p => p[0] - p[1])), l = cheio.filter(p => p[0] - p[1] <= fim + 1);
  let gx = Math.round(l.reduce((s, p) => s + p[0], 0) / l.length), gy = Math.round(l.reduce((s, p) => s + p[1], 0) / l.length);
  const g = ar.g ?? 2; gx += g; gy -= g;
  if (ar.em) [gx, gy] = ar.em;
  if (ar.solto) { gx = Math.round((Math.min(...cheio.map(p => p[0])) + Math.max(...cheio.map(p => p[0]))) / 2); gy = Math.round((Math.min(...cheio.map(p => p[1])) + Math.max(...cheio.map(p => p[1]))) / 2); }
  P = P.map(([x, y, c]) => [x - gx, y - gy, c]);
  if (ar.vira) P = P.map(([x, y, c]) => [-y, -x, c]);       // espelha no eixo do cabo: a lâmina vai na frente
  let corda = null;
  if (ar.id == 'spirit_bow') corda = '4fd0d8ff';            // a corda do desenho é transparente: aqui ela estica de verdade
  const mapa = new Map(P.map(p => [p[0] + ',' + p[1], p[2]])), alc = Math.max(...P.filter(p => p[2].endsWith('ff')).map(([x, y]) => (x - y) * .7071));
  const luz = c => parseInt(c.slice(0, 2), 16) * .3 + parseInt(c.slice(2, 4), 16) * .59 + parseInt(c.slice(4, 6), 16) * .11;
  const cor = [...new Set(cheio.map(p => p[2]))].sort((a, b) => luz(b) - luz(a));
  return {...ar, P, mapa, alc, cores: cor, cheio: P, fio: corda};
}
/** a arma num ângulo. Nas diagonais é o desenho exato; em pé ou deitada, lê a diagonal do desenho (igual ao cajado do Mago) */
function girada(p, a) {
  a = ((Math.round(a / 45) * 45 + 180) % 360 + 360) % 360 - 180; if (a == -180) a = 180;
  if (a % 90) return p.P.map(([x, y, c]) => a == 45 ? [x, y, c] : a == -45 ? [-y, x, c] : a == 135 ? [y, -x, c] : [-x, -y, c]);
  const r = [];
  for (let y = -26; y <= 26; y++) for (let x = -26; x <= 26; x++) {
    const [al, pe] = a == 0 ? [x, y] : a == 90 ? [-y, x] : a == 180 ? [-x, -y] : [y, -x];
    const m = Math.round(al * 1.4142), n = Math.abs(pe) < 2 ? pe : Math.sign(pe) * Math.round((Math.abs(pe) - 1) * 1.4142 + 1);   // o miolo mantém os dois tons
    const le = m => p.mapa.get((n + m) / 2 + ',' + (n - m) / 2), d = al > 0 ? -1 : 1, c = (m + n) & 1 ? le(m + d) || le(m - d) : le(m); if (c) r.push([x, y, c]);
  }
  return r;
}
const miudo = p => p.P.filter(([x, y]) => !(x & 1) && !(y & 1)).map(([x, y, c]) => [x / 2, y / 2, c]);
const seno = a => [Math.cos(a * Math.PI / 180), -Math.sin(a * Math.PI / 180)];
/** pontos da arma, do rastro, dos braços e dos efeitos. c = o que corpoGolpe devolveu */
function golpe(p, k, c, passo) {
  const est = {muralha: 'escudada'}[p.estilo] || (p.estilo.startsWith('joga') ? 'arremesso' : p.estilo), cor = c.cor, dy = c.dy, r = [], atras = [], soco = ['socos', 'sequencia', 'murro', 'fighter', 'pugilist', 'martial'].includes(est), troca = ['arco', 'estilingue', 'escudada'].includes(est);
  const dir = k.m, [ca, sa] = seno(k.a || 0), esq = p.d && !k.t ? [Math.round(dir[0] - ca * p.d), Math.round(dir[1] - sa * p.d)] : k.t || (k.v >= 1 ? [2, 10] : [13, 9]);
  const [hx, hy] = troca ? esq : dir, tras = troca ? dir : esq, X = hx, Y = hy;       // hx, hy = a mão que segura a arma
  const põe = (l, x, y) => { for (const [a, b, c] of l) r.push([a + x, b + y, c]); };
  const [od, oe] = OMBRO[k.v], L = c.L;
  const braco = (onde, de, ate, c1, c2, pele) => { const [a, b] = de, [x1, y1] = ate, n = Math.max(1, Math.abs(x1 - a), Math.abs(y1 - b));
    for (const [e, k1] of [[1, c2], [0, c1]]) for (let t = 0; t < n; t++) onde.push([Math.round(a + (x1 - a) * t / n), Math.round(b + (y1 - b) * t / n) + e, k1 + 'ff']);
    if (pele) onde.push([x1, y1, pele + 'ff']); };
  const luva = (l, x0, y0) => { if (p.base == 'sai') { for (const [a, b, c] of girada(p, k.sa ?? 180)) l.push([x0 + a, y0 + b, c]); l.push([x0, y0, cor.pele + 'ff'], [x0, y0 + 1, cor.pele2 + 'ff']); return; }
    if (p.nu) { l.push([x0, y0, cor.pele + 'ff'], [x0 - 1, y0, cor.pele + 'ff']); return; } const C = p.cores, g = est == 'murro' || p.base == 'gauntlets' ? 2 : 1, [a, b, c] = [C[C.length > 3 ? 1 : 0], C[C.length >> 1], C[C.length - 2] || C[C.length - 1]];
    for (let y = -g; y <= g; y++) for (let x = -g; x <= g; x++) if (g < 2 || Math.abs(x) + Math.abs(y) < 4) l.push([x0 + x, y0 + y, y == -g ? a : y == g || x == -g ? c : b]); };
  // braço esquerdo: atrás do corpo quando o ombro direito passa para a frente
  const fundo = k.v >= 1 ? atras : r;
  const dobra = (onde, de, cot, ate, ...c) => { if (!cot) return braco(onde, de, ate, ...c); braco(onde, de, cot, c[0], c[1]); braco(onde, cot, ate, ...c); };
  dobra(fundo, [oe + (k.v == 2 ? 0 : L), 9 + dy], k.ct, esq, k.v >= 1 ? cor.sombra : cor.manga, cor.sombra, cor.pele2);
  if (soco) luva(fundo, ...esq);
  if (k.r && est != 'chicote') {                                                      // rastro em volta do corpo: meia-lua que afina para trás
    const [de, ate] = k.r, cx = 7 + L, cy = (k.alto ? -1 : k.chato && k.m[1] < 4 ? 1 : k.chato && k.m[1] > 10 ? 11 : 9) + dy, tx = X + ca * p.alc + (est == 'mangual' ? 5 : 0), ty = Y + sa * p.alc, R = Math.max(9, k.chato ? Math.abs(tx - cx) * (k.a % 90 ? 1.25 : 1) : Math.hypot(tx - cx, ty - cy)), f0 = k.chato ? .42 : 1, tot = Math.abs(ate - de), visto = new Set;
    for (let i = 0; i <= tot; i += 2) { const f = i / tot, g = de + (ate - de) * f, [co, z] = seno(g), esp = f < .35 ? 1 : f < .7 ? 2 : 3;
      for (let e = 0; e < esp; e++) { const x = Math.round(cx + co * (R - e)), y = Math.round(cy + z * (R - e) * f0 + (k.chato ? 1 : 0)), v = x + ',' + y; if (visto.has(v)) continue; visto.add(v);
        (k.chato && z < -.05 ? atras : r).push([x, y, (e == 0 && f > .5 ? 'ffffff' : p.cor) + (f < .35 ? '99' : 'ff')]); } }
  }
  if (k.tr) {                                                                         // rastro do punho ou do pé: do começo, pela curva, até a ponta
    const [[x0, y0], [x1, y1], [x2, y2]] = k.tr, n = 26, visto = new Set, onde = [];
    for (let i = 0; i <= n; i++) { const f = i / n, X1 = Math.round((1 - f) ** 2 * x0 + 2 * f * (1 - f) * x1 + f * f * x2), Y1 = Math.round((1 - f) ** 2 * y0 + 2 * f * (1 - f) * y1 + f * f * y2);
      for (let e = 0; e < (f > .55 ? 2 : 1); e++) { const h = X1 + ',' + (Y1 + e); if (visto.has(h)) continue; visto.add(h); onde.push([X1, Y1 + e, 'ffffff' + (f < .35 ? '55' : f < .7 ? '99' : 'dd')]); } }
    if (Array.isArray(k.pe[0]) && (k.pe[0][1] > 2)) atras.push(...onde); else r.unshift(...onde);                       // sempre por baixo do braço ou da perna que bate
  }
  const linha = (pts) => { for (let i = 0; i + 1 < pts.length; i++) { const [a, b] = pts[i], [c, d] = pts[i + 1], n = Math.max(1, Math.abs(c - a), Math.abs(d - b)); for (let t = 0; t <= n; t++) { const x = Math.round(a + (c - a) * t / n), y = Math.round(b + (d - b) * t / n); r.push([x, y, (x + y) % 3 ? p.corda : p.corda2]); } } };
  const cabo = n => { for (let i = -2; i < n; i++) r.push([Math.round(hx + ca * i), Math.round(hy + sa * i), i % 3 ? 'a4732cff' : '7a5420ff']); return [Math.round(hx + ca * n), Math.round(hy + sa * n)]; };
  const direito = () => dobra(r, [od + (k.v == 2 ? 0 : L), 9 + dy], k.cm, dir, cor.manga, cor.sombra, soco ? null : cor.pele);
  if (!troca) direito();
  if (est == 'mangual') {
    const [tx, ty] = cabo(8), [bc, bs] = seno(k.b ?? (k.a || 0) + (k.acerta ? 10 : k.r ? 40 : -70)), L = 6, bx = Math.round(tx + bc * L), by = Math.round(ty + bs * L);
    for (let i = 1; i < L - 1; i++) r.push([Math.round(tx + bc * i), Math.round(ty + bs * i), i % 2 ? 'dcdcdcff' : '8a8a8aff']);
    põe([[-1,-2,'b4b4b4ff'],[0,-2,'dcdcdcff'],[1,-2,'8a8a8aff'],[-2,-1,'dcdcdcff'],[-1,-1,'ffffffff'],[0,-1,'b4b4b4ff'],[1,-1,'8a8a8aff'],[2,-1,'6a6a6aff'],[-2,0,'b4b4b4ff'],[-1,0,'b4b4b4ff'],[0,0,'8a8a8aff'],[1,0,'6a6a6aff'],[2,0,'505050ff'],[-2,1,'8a8a8aff'],[-1,1,'8a8a8aff'],[0,1,'6a6a6aff'],[1,1,'505050ff'],[-1,2,'6a6a6aff'],[0,2,'505050ff']], bx, by);
  } else if (est == 'chicote') {
    p.corda = '8a5a20ff'; p.corda2 = '5c3a12ff'; const [x, y] = cabo(5);
    linha({atras: [[x, y], [x - 5, y - 1], [x - 9, y + 4], [x - 8, y + 8]], roda: [[x, y], [x + 6, y - 3], [x + 13, y], [x + 8, y + 2]], sobe: [[x, y], [x + 4, y - 2], [x + 9, y + 1], [x + 15, y - 5]], alto: [[x, y], [x - 5, y - 4], [x - 11, y - 1]], reto: [[x, y], [x + 7, y - 1], [x + 15, y], [x + 19, y - 1]], cai: [[x, y], [x + 5, y + 1], [x + 9, y + 5], [x + 13, y + 5]], fim: [[x, y], [x + 2, y + 5], [x - 1, y + 8]]}[k.b || (k.acerta ? 'reto' : k.a >= 135 ? 'atras' : k.a == 90 ? 'alto' : k.a < 0 ? 'cai' : 'fim')]);
    if (k.acerta) põe([[1,-1,'ffffffff'],[2,-2,'ffffffff'],[1,1,'ffffffff'],[2,2,'ffffffff'],[2,0,'ffe27aff']], k.b == 'sobe' ? x + 15 : x + 19, k.b == 'sobe' ? y - 5 : y - 1);
  } else if (soco) { luva(r, hx, hy);
  } else if (est == 'escudada') {                                   // escudo menor, preso no braço
    const xs = p.cheio.map(q => q[0]), ys = p.cheio.map(q => q[1]), x0 = Math.min(...xs), y0 = Math.min(...ys), w = Math.max(...xs) - x0 + 1, h = Math.max(...ys) - y0 + 1, H = p.id == 'greatshield' ? 11 : 9, W1 = Math.max(4, Math.round(w * H / h * .7));
    for (let y = -1; y <= H; y++) for (let x = -1; x <= W1; x++) { const c = x >= 0 && y >= 0 && x < W1 && y < H && p.mapa.get((x0 + Math.floor((x + .5) * w / W1)) + ',' + (y0 + Math.floor((y + .5) * h / H))); if (c && c.endsWith('ff')) r.push([hx - 1 + x, hy - (H >> 1) + y, c]); }
  } else if (est == 'besta') {                                      // deitada: o arco da besta fica de lado, quase sem altura
    const eixo = i => { for (const [a, b] of [[i, -i], [i, 1 - i], [i + 1, -i]]) { const c = p.mapa.get(a + ',' + b); if (c) return c; } return p.cores[2]; };
    const m = eixo(-1), e = m.slice(0, 6).replace(/../g, h => Math.round(parseInt(h, 16) * .62).toString(16).padStart(2, '0')) + 'ff';     // madeira e a sombra dela
    for (const [x, y, c] of [[8, -2, '6a6a6eff'], [9, -1, '8e8e92ff'], [6, -3, '6a6a6eff'], [7, -3, '6a6a6eff']]) r.push([X + x, Y + y, c]);   // a asa de lá
    for (let i = -4; i <= 9; i++) { r.push([X + i, Y, i == 9 ? 'e4e4e4ff' : m]); if (i < 7 && i > -4) r.push([X + i, Y + 1, e]); }
    r.push([X - 4, Y + 1, m], [X - 4, Y + 2, e], [X - 3, Y + 2, e], [X + 1, Y + 2, e]);                                                       // coronha e gatilho
    const fim = [X + 4, Y + 5]; p.corda = p.corda2 = 'e0cfa8ff'; linha([fim, k.puxa ? [X + 1, Y] : [X + 5, Y + 1]]);
    for (const [x, y, c] of [[9, 1, 'ffffffff'], [8, 1, 'e4e4e4ff'], [8, 2, 'ffffffff'], [7, 2, 'ccccccff'], [7, 3, 'ffffffff'], [6, 3, 'b0b0b4ff'], [6, 4, 'e4e4e4ff'], [5, 4, 'b0b0b4ff'], [5, 5, 'ccccccff'], [4, 5, '8e8e92ff']]) r.push([X + x, Y + y, c]);   // a asa de cá, deitada
  } else if (k.a !== null) {
    if (est == 'duas') { const l = girada(p, k.a); for (const [a, b, c] of l) fundo.push([a + tras[0], b + tras[1], c]); }
    const l = est == 'estilingue' ? [] : p.solto ? miudo(p) : girada(p, k.a).map(([x, y, c]) => p.fio ? [Math.round(x * .6), y, c] : [x, y, c]);       // pedra e afins: menores na mão
    const atrasDoCorpo = k.a >= 135 && k.v != 3 || k.v == 3 && (k.a >= 90);
    if (atrasDoCorpo && !p.solto) for (const [a, b, c] of l) atras.push([a + X, b + Y, c]); else põe(l, X, Y);
    if (p.fio) { const v = l.map(q => q[1]), topo = l.filter(q => q[1] == Math.min(...v)), pe = l.filter(q => q[1] == Math.max(...v)), m = t => [X + Math.min(...t.map(q => q[0])), Y + t[0][1]];
      p.corda = p.corda2 = p.fio; const meio = [k.puxa ? tras[0] : m(topo)[0], hy]; linha([m(topo), meio, m(pe)]); } }
  if (k.risco) for (const d of [-2, 2]) for (let i = 0; i < Math.abs(k.risco); i++) r.push([(k.risco < 0 ? esq : dir)[0] - 5 + i - (d > 0 ? 1 : 0), (k.risco < 0 ? esq : dir)[1] + d + (d > 0 ? 1 : -1), 'ffffff' + (i < 2 ? '88' : 'dd')]);
  // projéteis
  const reta = {arco: 'e8c98a', besta: 'c8ccd4'}[est];
  if (reta && !(p.semTiro && k.voa) && (k.puxa !== undefined || k.voa)) { const o = k.voa ? (est == 'besta' ? 10 : 4) + k.voa : est == 'arco' ? tras[0] - hx + 4 : 5; for (let i = -4; i <= 4; i++) r.push([hx + o + i, hy - (est == 'besta' ? 1 : 0), i == 4 ? 'ffffffff' : i < -2 ? 'd83028ff' : reta + 'ff']); }
  if (est == 'estilingue') { const [x, y] = tras, m = p.cores[p.cores.length >> 1], e = p.cores[p.cores.length - 3] || m;   // do tamanho da mão, nas cores do item
    if (k.puxa) { p.corda = p.corda2 = 'e0cfa8ff'; linha([[hx - 1, hy - 6], [x + 1, y]]); linha([[hx + 3, hy - 6], [x + 1, y]]); põe([[0, -1, 'c8c8c8ff'], [1, -1, '9a9a9aff'], [1, 0, '6a6a6aff']], x + 1, y); }
    else if (k.voa && !p.semTiro) põe([[0, 0, 'c8c8c8ff'], [1, 0, '9a9a9aff'], [0, 1, '9a9a9aff'], [1, 1, '6a6a6aff']], hx + k.voa, hy - 5 + (k.voa >> 2));
    põe([[0, 1, e], [1, 1, e], [0, 0, m], [1, 0, e], [0, -1, m], [1, -1, e], [0, -2, m], [1, -2, e], [-1, -3, m], [0, -3, e], [2, -3, e], [1, -3, e], [-2, -4, m], [-1, -4, e], [2, -4, m], [3, -4, e], [-2, -5, m], [3, -5, m], [-2, -6, m], [3, -6, m]], hx, hy); }
  if (est == 'arremesso' && k.voa && !p.semTiro) põe(p.solto ? miudo(p) : girada(p, p.gira ? 45 - 90 * (passo % 4) : 0), hx + 3 + k.voa, hy);
  // poeira no chão
  if (k.po) { const cx = hx + Math.round(p.alc * .7), cy = 14 - (k.oy || 0), c = p.id == 'james_seismic_hammer' ? 'ff9a3c' : 'b9ae98';
    for (const d of [-1, 1]) for (let i = 0; i < 3; i++) { r.push([cx + d * (k.po * 3 + i * 2 - 1), cy - (i + k.po) % 3, c + (k.po > 2 ? '88' : 'ff')]); } }
  // chão rachado: riscos escuros que se abrem a partir da pancada
  if (k.racha) { const cx = hx + Math.round(p.alc * .7), cy = 15 - (k.oy || 0), n = 2 + k.racha * 2;
    for (const [dx, dy1] of [[-1, .34], [1, .34], [.7, .8], [-.6, .75]]) for (let i = 1; i <= n; i++) r.push([Math.round(cx + dx * i), Math.round(cy + dy1 * i + (i % 3 == 1 ? 1 : 0)), i % 4 == 3 && p.id == 'james_seismic_hammer' ? 'ff9a3cff' : '1c1a18dd']); }
  // as mãos por cima do cabo
  if (troca) { direito(); if (est != 'escudada') r.push([...esq, cor.pele2 + 'ff']); }
  else if (!soco && k.a !== null) { r.push([...dir, cor.pele + 'ff']); if (p.d && k.v != 3) r.push([...esq, cor.pele2 + 'ff']); }
  return {atras, frente: r};
}
/* Combos de 3 a 5 golpes. Cada pedaço é um golpe curto; o último é sempre o mais forte. Servem para uma ou duas mãos:
   quando a mão esquerda não é dita, golpe() a põe no cabo (duas mãos) ou solta para equilibrar (uma mão). */
const FIM = q(0, 45, {m: [9, 10], pe: FIRME, ox: 1});
const LANCE = {
  cima: [q(-2, 135, {m: [-1, 6], pe: TRAS}), q(-1, 90, {m: [4, 2], pe: PASSO, ox: 1, r: [135, 90]}), q(2, 0, {m: [15, 9], pe: AVANCO, dy: 1, ox: 3, r: [130, 0], acerta: 1, n: 2}), q(2, -45, {m: [13, 12], pe: AVANCO, dy: 1, ox: 3, r: [60, -45]})],
  subida: [q(3, -45, {m: [11, 12], pe: PASSO, dy: 1, ox: 3}), q(1, 0, {m: [14, 10], pe: DIREITO, ox: 4, r: [-80, 0], acerta: 1}), q(-1, 45, {m: [11, 5], pe: DIREITO, ox: 4, r: [-45, 60], acerta: 1}), q(-2, 135, {m: [0, 5], pe: DIREITO, ox: 3, r: [40, 135]})],
  lado: [q(-2, 180, {m: [0, 8], pe: TRAS, ox: 1}), q(1, -45, {m: [10, 11], pe: AVANCO, dy: 1, ox: 2, r: [180, 315], chato: 1}), q(2, 0, {m: [14, 9], pe: AVANCO, dy: 1, ox: 3, r: [200, 360], chato: 1, acerta: 1, n: 2}), q(2, 45, {m: [13, 7], pe: AVANCO, ox: 3, r: [290, 400], chato: 1})],
  giro: [q(3, 180, {m: [2, 9], pe: PASSO, ox: 3, r: [20, 180], chato: 1}), q(-2, 180, {m: [0, 9], pe: TRAS, ox: 3, r: [90, 200], chato: 1}), q(1, -45, {m: [10, 11], pe: AVANCO, dy: 1, ox: 4, r: [180, 315], chato: 1}), q(2, 0, {m: [14, 9], pe: AVANCO, dy: 1, ox: 4, r: [180, 360], chato: 1, acerta: 1, n: 2})],
  fura: [q(-2, 0, {m: [-1, 9], pe: TRAS, ox: 1}), q(1, 0, {m: [10, 9], pe: PASSO, ox: 3}), q(2, 0, {m: [16, 9], pe: DIREITO, dy: 1, ox: 4, risco: 4, acerta: 1, n: 2})],
  fura2: [q(-1, 0, {m: [5, 8], pe: FIRME, ox: 3}), q(2, 0, {m: [16, 7], pe: DIREITO, ox: 4, risco: 3, acerta: 1, n: 2})],
  salto: [q(-2, 135, {m: [0, 7], pe: TRAS, dy: 1, ox: 2, n: 2}), q(3, 90, {m: [6, 3], pe: [[3, 2], [7, 1]], oy: -5, ox: 2}), q(-1, 90, {m: [6, 0], pe: [[2, 2], [8, 1]], oy: -6, ox: 3}), q(2, 0, {m: [15, 8], pe: AVANCO, oy: -2, ox: 4, r: [140, 0]}), q(2, -45, {m: [13, 12], pe: AVANCO, dy: 1, ox: 5, r: [90, -45], acerta: 1, n: 3, po: 1}), q(2, -45, {m: [13, 12], pe: AVANCO, dy: 1, ox: 5, po: 2})],
  mergulho: [q(-2, 0, {m: [-2, 9], pe: TRAS, dy: 1, ox: 0, n: 3}), q(1, 0, {m: [9, 8], pe: [[1, 2], [9, 1]], oy: -3, ox: 3}), q(2, 0, {m: [16, 9], pe: AVANCO, dy: 1, ox: 7, risco: 8, acerta: 1, n: 4})],
  // lança: a mão de trás empurra
  lanca1: [q(-2, 0, {m: [1, 9], pe: TRAS}), q(2, 0, {m: [13, 9], pe: AVANCO, dy: 1, ox: 4, risco: 5, acerta: 1, n: 2})],
  lanca2: [q(-1, 0, {m: [5, 7], pe: FIRME, ox: 2}), q(2, 0, {m: [13, 6], pe: AVANCO, ox: 4, risco: 5, acerta: 1, n: 2})],
  lanca3: [q(-2, 0, {m: [0, 9], pe: TRAS, dy: 1, ox: -2, n: 3}), q(1, 0, {m: [8, 8], pe: [[1, 2], [9, 1]], oy: -3, ox: 2}), q(2, 0, {m: [14, 9], pe: AVANCO, dy: 1, ox: 6, risco: 9, acerta: 1, n: 4})],
  ponta: [q(3, -45, {m: [10, 10], pe: PASSO, ox: 3, r: [30, -45]}), q(-1, 0, {m: [12, 10], pe: DIREITO, dy: 1, ox: 4, r: [-80, 0], acerta: 1, n: 2}), q(-1, 45, {m: [9, 7], pe: DIREITO, ox: 4, r: [0, 45]})],
  // duas lâminas e punhos
  jab: [q(0, 0, {m: [5, 9], t: [11, 9], pe: AVANCO, ox: 1}), q(-2, 0, {m: [3, 9], t: [17, 8], pe: AVANCO, ox: 3, risco: -3, acerta: 1, n: 2})],
  direto: [q(-1, 0, {m: [2, 9], t: [12, 9], pe: AVANCO, ox: 2}), q(2, 0, {m: [16, 9], t: [6, 10], pe: AVANCO, dy: 1, ox: 4, risco: 4, acerta: 1, n: 2})],
  cruzado: [q(2, 0, {m: [11, 10], t: [4, 8], pe: DIREITO, ox: 3}), q(-2, 0, {m: [2, 10], t: [16, 7], pe: DIREITO, dy: 1, ox: 4, r: [230, 350], chato: 1, acerta: 1, n: 2})],
  gancho: [q(-2, 0, {m: [1, 13], t: [12, 8], pe: DIREITO, dy: 1, ox: 4}), q(2, 45, {m: [14, 4], t: [5, 10], pe: DIREITO, oy: -3, ox: 5, r: [-80, 40], acerta: 1, n: 2})],
  murrao: [q(-2, 0, {m: [-3, 8], t: [13, 8], pe: TRAS, dy: 1, ox: 1, n: 3}), q(3, 0, {m: [6, 8], t: [10, 8], pe: [[3, 2], [8, 1]], oy: -4, ox: 3}), q(2, 0, {m: [16, 9], t: [1, 10], pe: AVANCO, dy: 1, ox: 6, risco: 7, acerta: 1, n: 4})],
  juntas: [q(-1, 45, {m: [3, 3], t: [11, 2], pe: TRAS, ox: 1, n: 2}), q(3, 45, {m: [6, 4], t: [9, 4], pe: [[3, 2], [7, 1]], oy: -4, ox: 3}), q(1, 0, {m: [14, 10], t: [15, 7], pe: AVANCO, dy: 1, ox: 5, r: [110, 0], acerta: 1, n: 4})],
  // escudo (mão esquerda) e corpo
  empurra: [q(1, 0, {m: [6, 10], t: [9, 9], pe: TRAS, dy: 1}), q(-2, 0, {m: [0, 9], t: [14, 9], pe: AVANCO, dy: 1, L: 2, ox: 4, risco: -4, acerta: 1, n: 2})],
  levanta: [q(1, 0, {m: [6, 11], t: [11, 12], pe: AVANCO, dy: 1, ox: 3}), q(-2, 0, {m: [0, 9], t: [14, 5], pe: AVANCO, ox: 4, oy: -1, r: [-80, 40], acerta: 1, n: 2})],
  revira: [q(3, 0, {m: [9, 9], t: [3, 9], pe: PASSO, ox: 3}), q(-2, 0, {m: [1, 10], t: [15, 8], pe: DIREITO, dy: 1, ox: 4, r: [200, 350], chato: 1, acerta: 1, n: 2})],
  soco: [q(-1, 0, {m: [1, 9], t: [11, 9], pe: TRAS, ox: 3}), q(1, 0, {m: [17, 7], t: [8, 10], pe: AVANCO, ox: 4, risco: 3, acerta: 1, n: 2})],
  esmaga: [q(1, 0, {m: [5, 10], t: [9, 8], pe: TRAS, dy: 1, ox: 1, n: 2}), q(-1, 0, {m: [3, 7], t: [12, 3], pe: [[2, 2], [8, 1]], oy: -6, ox: 3}), q(-2, 0, {m: [0, 9], t: [14, 10], pe: AVANCO, dy: 1, L: 2, ox: 6, risco: -5, acerta: 1, n: 3, po: 1}), q(-2, 0, {m: [0, 9], t: [14, 10], pe: AVANCO, dy: 1, L: 2, ox: 6, po: 2})],
};
/* Golpes próprios de cada família, tirados de referências (docs/notas/visualizador.md): o martelo demora no alto, desce de uma vez,
   bate no chão e volta um pouco; a foice ceifa baixo; o bastão roda na frente do corpo; o machado racha e desentala. */
const G = (v, a, x, y, o = {}) => q(v, a, {m: [x, y], pe: v < 0 ? TRAS : v == 0 ? FIRME : v == 3 ? PASSO : AVANCO, ...o}), AR = [[2, 2], [8, 1]], BAIXO = [[-2, 0], [10, 0]], C = {chato: 1}, HIT = {acerta: 1};
Object.assign(LANCE, {
  // martelo e marreta
  martelada: [G(-2, 180, 0, 11, {dy: 1, n: 2, ox: -1}), G(-2, 135, 1, 4), G(-1, 90, 6, -1, {pe: PASSO, oy: -1, ox: 1, n: 3}), G(2, 45, 12, 3, {ox: 3, r: [100, 45]}), G(2, 0, 15, 8, {dy: 1, ox: 3, r: [110, 0], ...HIT}), G(2, -45, 13, 12, {dy: 2, pe: BAIXO, ox: 3, r: [50, -45], po: 1, racha: 1, treme: 1, n: 2}), G(2, 0, 13, 11, {dy: 1, ox: 3, po: 2, racha: 1}), G(2, -45, 13, 12, {dy: 2, pe: BAIXO, ox: 3, po: 3, racha: 1, n: 3})],
  malha: [G(-1, 90, 6, 0, {pe: PASSO, ox: 1, n: 2}), G(2, 0, 15, 9, {dy: 1, ox: 3, r: [100, 0], ...HIT, treme: 1}), G(2, 45, 13, 6, {ox: 3}), G(1, 90, 8, 1, {ox: 3, n: 2}), G(2, 0, 15, 9, {dy: 1, ox: 3, r: [100, 0], ...HIT}), G(2, -45, 13, 12, {dy: 2, pe: BAIXO, ox: 3, r: [40, -45], po: 1, racha: 1, treme: 1, n: 2})],
  golfe: [G(-2, 180, -1, 12, {dy: 2, pe: BAIXO, ox: 1, n: 3}), G(-1, -135, 3, 13, {dy: 2, pe: BAIXO, ox: 2, po: 2}), G(1, -45, 10, 13, {dy: 1, ox: 3, r: [215, 315]}), G(2, 45, 14, 5, {ox: 4, oy: -1, r: [-90, 45], ...HIT, treme: 1, n: 2}), G(2, 90, 11, 0, {ox: 4, oy: -2, r: [-20, 90]}), G(-1, 135, 5, 0, {ox: 3, r: [50, 135]})],
  arrasta: [G(-2, -135, 1, 13, {dy: 2, pe: BAIXO, ox: -3, n: 2}), G(-1, -135, 3, 12, {dy: 1, pe: PASSO, ox: 0, po: 2}), G(-2, 180, 1, 11, {dy: 1, ox: 2, po: 3}), G(1, 90, 8, 0, {ox: 3, r: [200, 90]}), G(2, 0, 15, 9, {dy: 1, ox: 4, r: [110, 0], ...HIT, treme: 1}), G(2, -45, 13, 12, {dy: 2, pe: BAIXO, ox: 4, r: [40, -45], po: 1, racha: 1, n: 2})],
  piao: [G(-2, 180, 0, 10, {dy: 1, ox: 0, n: 2}), G(2, 0, 14, 9, {ox: 2, r: [180, 360], ...C, ...HIT}), G(3, 180, 2, 9, {ox: 3, r: [0, 180], ...C}), G(-2, 180, 0, 9, {ox: 3, r: [90, 190], ...C}), G(2, 0, 15, 9, {dy: 1, ox: 4, r: [180, 360], ...C, ...HIT, treme: 1, n: 2}), G(3, 45, 10, 8, {ox: 4, r: [270, 400], ...C})],
  terremoto: [G(-2, 180, 0, 12, {dy: 2, pe: BAIXO, ox: 0, n: 4}), G(-2, 135, 2, 3, {pe: AR, oy: -4, ox: 2, r: [180, 135]}), G(-1, 90, 6, -1, {pe: AR, oy: -7, ox: 3, n: 3}), G(1, 45, 11, 3, {pe: AR, oy: -5, ox: 4, r: [100, 45]}), G(2, 0, 15, 8, {oy: -2, ox: 5, r: [120, 0]}), G(2, -45, 13, 12, {dy: 3, pe: BAIXO, ox: 5, r: [90, -45], ...HIT, po: 1, racha: 2, treme: 1, n: 3}), G(2, -45, 13, 12, {dy: 3, pe: BAIXO, ox: 5, po: 2, racha: 3, treme: 1}), G(2, -45, 13, 12, {dy: 3, pe: BAIXO, ox: 5, po: 3, racha: 3, n: 5})],
  // clava e porrete
  cabecada: [G(-1, 90, 3, 3, {n: 2}), G(2, 0, 15, 7, {ox: 3, r: [90, 0], ...HIT, n: 2}), G(2, 45, 14, 6, {ox: 3})],
  reves: [G(3, 180, 7, 9, {ox: 2, n: 2}), G(1, 0, 14, 8, {pe: DIREITO, ox: 4, r: [150, 0], ...C, ...HIT, n: 2}), G(-1, 45, 11, 6, {pe: DIREITO, ox: 4})],
  barriga: [G(-2, -135, 0, 12, {dy: 1, ox: 2}), G(2, 0, 15, 10, {ox: 5, r: [250, 360], ...HIT, n: 2}), G(2, 45, 14, 6, {ox: 5, oy: -1, r: [0, 45]})],
  taco: [G(-2, 135, 1, 5, {t: [3, 6], ox: -1, n: 3}), G(-2, 180, 0, 8, {t: [2, 8], pe: AVANCO, ox: 1}), G(1, -45, 10, 10, {t: [9, 10], ox: 3, r: [180, 315], ...C}), G(2, 0, 15, 8, {t: [13, 9], ox: 3, r: [180, 360], ...C, ...HIT, treme: 1, n: 2}), G(3, 135, 6, 5, {t: [7, 6], ox: 3, r: [0, 135], ...C, n: 2})],
  // machados
  lenha: [G(-1, 90, 6, -1, {pe: PASSO, ox: 0, n: 2}), G(2, 45, 12, 4, {ox: 2, r: [90, 45]}), G(2, -45, 14, 11, {dy: 2, pe: BAIXO, ox: 3, r: [90, -45], ...HIT, n: 3}), G(1, 0, 9, 10, {dy: 1, ox: 2}), G(-1, 45, 6, 8, {ox: 1})],
  tronco: [G(-2, 180, 0, 9, {ox: 1, n: 2}), G(2, 0, 14, 11, {dy: 2, pe: BAIXO, ox: 3, r: [180, 360], ...C, ...HIT, n: 2}), G(3, 0, 10, 10, {dy: 1, ox: 3}), G(3, 180, 5, 8, {ox: 3, r: [0, 150], ...C}), G(-1, 0, 13, 9, {pe: DIREITO, dy: 1, ox: 4, r: [170, 0], ...C, ...HIT, n: 2})],
  oito: [G(-2, 135, 0, 5, {ox: 2}), G(2, -45, 14, 10, {dy: 1, ox: 3, r: [130, -45], ...HIT}), G(3, -135, 6, 11, {ox: 3, r: [-45, -135]}), G(3, 135, 4, 4, {ox: 3, r: [225, 135]}), G(-1, -45, 12, 10, {pe: DIREITO, dy: 1, ox: 4, r: [120, -45], ...HIT}), G(-2, 180, 1, 9, {pe: DIREITO, ox: 4, r: [-60, -170]})],
  execucao: [G(-2, 180, -1, 8, {dy: 1, ox: 0, n: 3}), G(3, 135, 3, 3, {pe: PASSO, ox: 1, r: [180, 135]}), G(-1, 90, 6, -1, {pe: PASSO, oy: -1, ox: 3, n: 3}), G(2, 0, 15, 8, {ox: 5, r: [110, 0], ...HIT, treme: 1}), G(2, -45, 13, 12, {dy: 3, pe: BAIXO, ox: 5, r: [60, -45], po: 1, n: 5})],
  talho: [G(-1, 90, 4, 3, {ox: 1}), G(2, 0, 15, 9, {ox: 3, r: [80, 0], ...HIT}), G(1, 90, 10, 3, {ox: 3}), G(2, -45, 14, 10, {dy: 1, ox: 4, r: [80, -45], ...HIT, n: 2})],
  machadinhaR: [G(3, 135, 5, 5, {ox: 3, n: 2}), G(-1, 0, 14, 8, {pe: DIREITO, ox: 5, r: [150, 0], ...HIT, n: 2}), G(-1, -45, 12, 11, {pe: DIREITO, dy: 1, ox: 5, r: [30, -45]})],
  bica: [G(-1, 90, 5, 1, {pe: PASSO, ox: 1, n: 2}), G(2, -45, 14, 10, {dy: 2, pe: BAIXO, ox: 3, r: [90, -45], ...HIT, po: 1, n: 2})],
  alavanca: [G(2, -45, 14, 11, {dy: 2, pe: BAIXO, ox: 3, n: 2}), G(1, 0, 10, 10, {dy: 1, ox: 2, ...HIT, po: 1}), G(-2, 45, 6, 6, {ox: 1, oy: -1, r: [-30, 45], n: 2})],
  // espadas
  ira: [G(-2, 135, 0, 4, {n: 2, ox: -1}), G(2, 0, 14, 9, {ox: 3, r: [135, 0], ...HIT}), G(2, -45, 12, 12, {dy: 1, ox: 3, r: [50, -45], n: 2})],
  helice: [G(-2, 180, 3, 1, {ox: 1, n: 2}), G(2, 0, 11, 1, {ox: 3, r: [180, 360], ...C, ...HIT}), G(3, 180, 5, 1, {ox: 3, r: [0, 180], ...C}), G(-1, 0, 11, 1, {pe: DIREITO, ox: 4, r: [180, 360], ...C, ...HIT, n: 2})],
  arado: [G(-1, 0, 3, 11, {dy: 1, n: 2, ox: 0}), G(2, 45, 14, 9, {pe: DIREITO, dy: 1, ox: 5, risco: 5, ...HIT, n: 2})],
  topo: [G(-1, 90, 6, 0, {pe: PASSO, ox: 1, n: 3}), G(2, 0, 15, 6, {ox: 4, r: [90, 0], ...HIT, n: 2}), G(2, -45, 13, 12, {dy: 2, pe: BAIXO, ox: 4, r: [30, -45], n: 4})],
  ombrada: [G(-2, 135, 3, 7, {ox: 1, n: 2}), G(2, 135, 6, 7, {dy: 1, ox: 6, risco: 4, ...HIT, n: 2}), G(-1, 135, 3, 5, {ox: 3})],
  tornado: [G(-2, 180, 0, 11, {dy: 2, pe: BAIXO, ox: 0, n: 3}), G(2, 0, 14, 10, {ox: 2, r: [180, 360], ...C, ...HIT}), G(3, 180, 2, 9, {pe: AR, oy: -2, ox: 3, r: [0, 180], ...C}), G(2, 0, 14, 8, {pe: AR, oy: -4, ox: 4, r: [180, 360], ...C, ...HIT}), G(3, 180, 3, 5, {pe: AR, oy: -5, ox: 4, r: [0, 180], ...C}), G(-1, 90, 6, 0, {pe: AR, oy: -5, ox: 5}), G(2, -45, 13, 12, {dy: 3, pe: BAIXO, ox: 5, r: [110, -45], ...HIT, po: 1, treme: 1, n: 5})],
  moinho: [G(-1, 90, 9, 5, {ox: 1}), G(1, -45, 12, 8, {ox: 2, r: [90, -45], ...HIT}), G(1, -135, 11, 8, {ox: 2, r: [-45, -135]}), G(1, 90, 11, 6, {ox: 3, r: [225, 90]}), G(2, -45, 14, 8, {ox: 4, r: [90, -45], ...HIT}), G(2, -135, 12, 9, {ox: 4, r: [-45, -135]})],
  danca: [G(3, 45, 9, 4, {ox: 2}), G(-1, -45, 13, 9, {pe: DIREITO, ox: 4, r: [70, -45], ...HIT}), G(3, 180, 4, 11, {dy: 1, ox: 4, r: [-45, -180]}), G(2, 0, 15, 8, {ox: 5, r: [180, 360], ...C, ...HIT, n: 2})],
  kesa: [G(-1, 90, 6, 1, {pe: PASSO, n: 3, ox: 0}), G(2, -45, 13, 11, {pe: DIREITO, dy: 1, ox: 4, r: [100, -45], ...HIT, n: 3})],
  kiriage: [G(3, -135, 6, 12, {dy: 1, ox: 4, n: 2}), G(1, 45, 13, 5, {pe: DIREITO, ox: 5, r: [-120, 45], ...HIT, n: 2}), G(1, 90, 10, 1, {pe: DIREITO, ox: 5, r: [30, 90]})],
  embainha: [G(-2, 180, 7, 11, {t: [4, 11], dy: 2, pe: BAIXO, ox: -1, n: 5}), G(1, 0, 13, 9, {t: [2, 11], pe: [[10, 1], [0, 2]], ox: 6, r: [180, 360], ...C, ...HIT}), G(2, 0, 16, 9, {t: [1, 11], pe: DIREITO, dy: 2, ox: 9, risco: 9, ...HIT, n: 5}), G(1, -45, 12, 10, {t: [3, 11], pe: DIREITO, ox: 7, n: 2}), G(-1, 180, 8, 10, {t: [4, 11], ox: 4, n: 4})],
  // lâminas curtas
  picada: [G(-1, 0, 5, 8, {ox: 2}), G(2, 0, 15, 8, {ox: 4, risco: 2, ...HIT}), G(0, 0, 7, 8, {ox: 3}), G(2, 0, 15, 10, {dy: 1, ox: 4, risco: 2, ...HIT})],
  gelo: [G(-1, -45, 4, 1, {ox: 2, n: 2}), G(2, -45, 13, 6, {ox: 4, r: [100, 10], ...HIT, n: 2}), G(2, -45, 12, 9, {dy: 1, ox: 4})],
  costas: [G(3, 0, 8, 10, {dy: 1, ox: 5, n: 2}), G(3, 180, 0, 9, {pe: AR, oy: -4, ox: 12}), G(-1, 180, 1, 8, {ox: 17, dy: 1, ...HIT, n: 3}), G(-1, 180, 3, 8, {ox: 16})],
  finta: [G(1, 45, 12, 6, {ox: 2}), G(-1, 0, 6, 11, {dy: 2, pe: BAIXO, ox: 2}), G(2, 45, 14, 10, {dy: 2, pe: BAIXO, ox: 5, risco: 4, ...HIT, n: 2})],
  // lança e gládio
  coice: [G(1, 45, 8, 6, {ox: 2}), G(3, 180, 12, 8, {ox: 4, r: [60, 0], ...C, ...HIT, n: 2}), G(3, 135, 8, 7, {ox: 3})],
  pes: [G(-1, -45, 3, 9, {ox: 1}), G(2, -45, 11, 9, {ox: 3, risco: 4, ...HIT, n: 2})],
  crava: [G(-2, 0, 0, 10, {dy: 2, pe: BAIXO, ox: 0, n: 3}), G(-1, 45, 5, 4, {pe: AR, oy: -5, ox: 2}), G(1, -45, 9, 1, {pe: AR, oy: -8, ox: 5, n: 2}), G(2, -45, 12, 8, {dy: 2, pe: BAIXO, ox: 6, ...HIT, po: 1, treme: 1, n: 5})],
  meiaLua: [G(-2, 135, 1, 5, {ox: 0, n: 2}), G(-1, 90, 6, 2, {ox: 1, r: [135, 90]}), G(2, -45, 12, 10, {dy: 1, ox: 3, r: [120, -45], ...HIT, n: 2})],
  // foice: baixa e larga, e a ponta que crava
  sega: [G(-2, -135, 1, 11, {dy: 2, pe: BAIXO, ox: 0, n: 2}), G(1, -45, 9, 11, {dy: 2, pe: BAIXO, ox: 2, r: [190, 310], ...C}), G(2, 0, 13, 12, {dy: 2, pe: BAIXO, ox: 4, r: [180, 360], ...C, ...HIT, n: 2}), G(3, 45, 9, 9, {dy: 1, ox: 3, r: [300, 410], ...C})],
  bicoFoice: [G(-1, 90, 5, 0, {pe: PASSO, ox: 1, n: 2}), G(2, 0, 13, 5, {ox: 3, r: [100, 0], ...HIT}), G(1, 0, 8, 8, {dy: 1, ox: 2, puxao: 1, n: 2}), G(-2, 0, 3, 10, {dy: 1, ox: 0, puxao: 1, n: 2})],
  colheita: [G(-2, 180, 0, 11, {dy: 2, pe: BAIXO, ox: 0, n: 3}), G(3, 45, 7, 5, {pe: AR, oy: -4, ox: 2, r: [180, 400], ...C}), G(-2, 180, 1, 7, {pe: AR, oy: -6, ox: 3, r: [40, 180], ...C}), G(3, 45, 7, 6, {pe: AR, oy: -4, ox: 4, r: [180, 400], ...C, ...HIT}), G(2, 0, 13, 11, {dy: 3, pe: BAIXO, ox: 5, r: [180, 360], ...C, ...HIT, n: 5})],
  // bastão e cajado
  roda: [G(0, 90, 9, 7, {t: [10, 8], ox: 1}), G(0, 45, 10, 7, {t: [10, 8], ox: 1, r: [90, 45]}), G(0, 0, 10, 8, {t: [10, 8], ox: 2, r: [80, 0], ...HIT}), G(0, -45, 10, 8, {t: [10, 8], ox: 2, r: [30, -45]}), G(0, 90, 10, 7, {t: [10, 8], ox: 3, r: [180, 90]}), G(0, 0, 11, 8, {t: [10, 8], ox: 3, r: [90, 0], ...HIT})],
  cutuca: [G(-2, 0, 0, 9, {ox: 0}), G(2, 0, 12, 9, {ox: 4, risco: 5, ...HIT, n: 2})],
  rasteira: [G(-2, 180, 1, 12, {dy: 3, pe: BAIXO, ox: 1}), G(2, 0, 12, 13, {dy: 3, pe: BAIXO, ox: 3, r: [180, 360], ...C, ...HIT, n: 2}), G(3, 45, 8, 10, {dy: 1, ox: 3})],
  vara: [G(1, -45, 10, 9, {ox: 0, n: 2}), G(1, -45, 9, 4, {pe: [[8, -1], [10, -2]], oy: -5, ox: 2, n: 2}), G(-1, 90, 6, 1, {pe: AR, oy: -7, ox: 5}), G(2, -45, 13, 11, {dy: 2, pe: BAIXO, ox: 5, r: [110, -45], ...HIT, po: 1, treme: 1, n: 5})],
  brasa: [G(-1, 90, 9, 6, {ox: 0, n: 3}), G(2, 45, 14, 6, {ox: 2, r: [90, 45]}), G(2, 0, 16, 7, {ox: 3, risco: 5, ...HIT, n: 4})],
  // mangual e chicote
  zune: [G(-1, 90, 5, 2, {b: 180}), G(-1, 90, 5, 2, {b: 90, ox: 1}), G(-1, 90, 5, 2, {b: 0, ox: 1}), G(-1, 90, 6, 2, {b: 180, ox: 2}), G(2, 0, 14, 7, {b: -10, ox: 3, r: [140, 0], ...HIT, n: 2})],
  bola: [G(-2, 180, 0, 11, {b: 200, dy: 1, ox: 1}), G(2, 0, 13, 11, {b: -5, dy: 1, ox: 3, r: [180, 360], ...C, ...HIT, n: 2}), G(3, 45, 9, 8, {b: 60, ox: 3})],
  cometa: [G(-2, 135, 0, 5, {b: 180, dy: 1, n: 2}), G(-1, 90, 5, 1, {b: 180, pe: AR, oy: -4, ox: 2}), G(-1, 90, 6, 0, {b: 45, pe: AR, oy: -6, ox: 3, n: 2}), G(2, 0, 14, 7, {b: 20, oy: -2, ox: 4, r: [130, 10]}), G(2, -45, 12, 9, {b: -60, dy: 2, pe: BAIXO, ox: 4, r: [60, -50], ...HIT, po: 1, racha: 1, treme: 1, n: 5})],
  estalo: [G(-1, 90, 5, 2, {ox: 1}), G(2, 0, 15, 8, {ox: 2, ...HIT}), G(1, 90, 9, 3, {ox: 2}), G(2, 0, 15, 8, {ox: 2, ...HIT, n: 2})],
  lacada: [G(-1, 90, 6, 1, {b: 'alto', ox: 0}), G(-1, 90, 6, 1, {b: 'roda', ox: 0, n: 2}), G(-1, 90, 6, 1, {b: 'alto', ox: 1}), G(-1, 90, 6, 1, {b: 'roda', ox: 1}), G(2, 0, 15, 8, {b: 'reto', ox: 2, ...HIT, n: 2}), G(-2, 0, 6, 9, {b: 'reto', dy: 1, ox: 0, puxao: 1, n: 4})],
  serpente: [G(-2, -45, 3, 12, {b: 'cai', dy: 1, n: 2}), G(2, 45, 14, 6, {b: 'sobe', ox: 2, ...HIT, n: 2})],
  // manopla e escudo grande
  bigorna: [G(-1, 0, 5, 1, {t: [11, 9], ox: 2, n: 2}), G(2, 0, 14, 10, {t: [4, 9], dy: 2, pe: BAIXO, ox: 4, r: [100, 0], ...HIT, po: 1, n: 2})],
  chao: [G(-1, 45, 4, 2, {t: [11, 1], n: 3, ox: 0}), G(-1, 45, 5, -1, {t: [10, -1], pe: AR, oy: -6, ox: 3, n: 2}), G(1, 0, 14, 13, {t: [15, 11], dy: 3, pe: BAIXO, ox: 5, r: [100, -20], ...HIT, po: 1, racha: 2, treme: 1, n: 3}), G(1, 0, 14, 13, {t: [15, 11], dy: 3, pe: BAIXO, ox: 5, po: 2, racha: 2, n: 4})],
  planta: [G(-1, 0, 3, 8, {t: [13, 5], ox: 1, n: 2}), G(-2, 0, 1, 10, {t: [14, 11], dy: 2, pe: BAIXO, ox: 3, ...HIT, po: 1, treme: 1, n: 3})],
  avanca: [G(1, 0, 6, 10, {t: [10, 9], dy: 1, ox: -2, n: 3}), G(-1, 0, 3, 10, {t: [12, 9], pe: PASSO, dy: 1, ox: 2, po: 3}), G(-2, 0, 0, 9, {t: [14, 9], pe: AVANCO, dy: 1, L: 2, ox: 7, risco: -6, ...HIT, treme: 1, n: 5})],
});
// de longe: puxar, soltar, e o tiro final mais demorado. T(como fica o corpo) monta um tiro
const T = (o, n = 2) => [q(o.v, 0, {...o, m: [o.m[0] + 3, o.m[1]], puxa: 1}), q(o.v, 0, {...o, puxa: 1, n}), q(o.v, 0, {...o, voa: 4}), q(o.v, 0, {...o, voa: 12, acerta: 1})];
const deLado = {v: -2, t: [16, 8], m: [2, 8], pe: AVANCO}, abaixado = {v: -2, t: [16, 9], m: [2, 9], pe: [[-2, 0], [10, 0]], dy: 2}, pulando = {v: -2, t: [16, 8], m: [2, 8], pe: [[2, 2], [9, 1]], oy: -5};
const ombro = {v: 1, m: [8, 8], t: [13, 9], pe: AVANCO}, joelho = {v: 1, m: [8, 9], t: [13, 10], pe: [[-2, 0], [9, 0]], dy: 2}, pulo = {v: 1, m: [8, 8], t: [13, 9], pe: [[2, 2], [9, 1]], oy: -5};
const vira = [q(3, 0, {m: [5, 9], t: [9, 9], pe: PASSO})], joga = (o, a = {}) => [q(-2, 135, {m: [-1, 5], pe: TRAS, ox: 1, ...a}), q(-1, 90, {m: [4, 2], pe: PASSO, ox: 2, ...a}), q(2, null, {m: [15, 9], pe: AVANCO, dy: 1, ox: 3, voa: 1, ...a, ...o}), q(2, null, {m: [13, 11], pe: AVANCO, dy: 1, ox: 3, voa: 8, acerta: 1, ...a, ...o})];
// quatro jeitos de arremessar: lança (corrida e braço esticado), pulso (de lado), peso (de cima, com o corpo) e o que roda sobre a cabeça
const solta = (v, x, y, o = {}) => [G(v, null, x, y, {ox: 3, voa: 1, ...o}), G(v, null, x - 1, y + 2, {ox: 3, voa: 8, ...HIT, ...o})];
Object.assign(LANCE, {
  dardo: [G(-2, 0, -1, 4, {t: [15, 6], ox: -2, n: 2}), G(-2, 0, 0, 3, {t: [15, 7], pe: DIREITO, ox: 0}), ...solta(2, 15, 5, {t: [3, 11], ox: 4})],
  dardoBaixo: [G(-2, 0, -1, 9, {t: [14, 8], dy: 1, ox: 0, n: 2}), ...solta(2, 15, 10, {dy: 1, ox: 4})],
  dardoPulo: [G(-2, 0, -1, 9, {dy: 2, pe: BAIXO, n: 3}), G(-2, 0, -1, 2, {t: [15, 5], pe: AR, oy: -6, ox: 2, n: 2}), ...solta(2, 14, 7, {pe: AR, oy: -5, ox: 4})],
  pulso: [G(3, 45, 9, 8, {ox: 1, n: 2}), ...solta(-1, 15, 8, {pe: DIREITO, r: [150, 0], ...C})],
  pulsoVolta: [G(-2, 0, -1, 10, {dy: 1, ox: 1}), ...solta(2, 15, 9, {dy: 1, r: [180, 360], ...C})],
  pulsoPulo: [G(-2, 45, 1, 9, {dy: 2, pe: BAIXO, n: 2}), G(3, 45, 8, 6, {pe: AR, oy: -5, ox: 2}), G(-2, 45, 1, 6, {pe: AR, oy: -6, ox: 3}), ...solta(2, 15, 7, {pe: AR, oy: -5, ox: 4, r: [180, 360], ...C})],
  peso: [G(-2, 135, -1, 6, {dy: 1, ox: -1, n: 2}), G(-1, 90, 5, 0, {pe: PASSO, ox: 1, n: 2}), ...solta(2, 15, 7, {dy: 1, r: [110, 0]})],
  pesoPulo: [G(-2, 135, -1, 7, {dy: 2, pe: BAIXO, n: 3}), G(-1, 90, 6, -1, {pe: AR, oy: -6, ox: 3, n: 2}), ...solta(2, 14, 8, {pe: AR, oy: -3, ox: 4, r: [120, -10]})],
  rodaCabeca: [G(-1, 90, 6, 0, {ox: 0, r: [180, 360], ...C, alto: 1}), G(-1, 45, 7, 0, {ox: 0, r: [0, 180], ...C, alto: 1}), G(-1, 90, 6, 0, {ox: 1, r: [180, 360], ...C, alto: 1}), ...solta(2, 15, 6)],
});
/** os cinco golpes do combo de cada estilo, na ordem. Combo de 3 = os dois primeiros e o último; de 4 = os três primeiros e o último */
const {cima, subida, lado, giro: gira, fura, fura2, salto, mergulho, lanca1, lanca2, lanca3, ponta, jab, direto, cruzado, gancho: sobe, murrao, juntas, empurra, levanta, revira, soco: comPunho, esmaga} = LANCE, M = LANCE;
const simples = (nome, l, o) => [nome, [...l, q(0, 45, {m: [9, 10], pe: FIRME, ox: 1, ...o})]];
Object.assign(ESTILO, {
  martelo: simples('Do alto na cabeça e no chão', M.martelada), marreta: simples('Arrasta no chão, sobe e esmaga', M.arrasta), machado: simples('Racha de cima e desentala', M.lenha), machadinha: simples('Dois talhos rápidos', M.talho),
  picareta: simples('Bicada e alavanca', [...M.bica, ...M.alavanca.slice(1)]), porrada: simples('Pancada na cabeça', M.cabecada), taco: simples('Tacada de lado, girando', M.taco), largo: simples('Corte alto em hélice', M.helice),
  duplo: simples('Molinete de pulso', M.moinho), lanca: simples('Estocada longa', [G(-2, 0, 0, 9, {ox: -2, n: 3}), ...lanca1.slice(1), G(1, 0, 8, 9, {ox: 2})]), glaive: simples('Meia-lua de cima', M.meiaLua), ceifa: simples('Ceifada rente ao chão', M.sega),
  gancho: simples('Crava a ponta e puxa', M.bicoFoice), giro: simples('Roda o bastão na frente do corpo', M.roda), caca: simples('Facada de cima, ponta para baixo', M.gelo), muralha: simples('Planta o escudo no chão', M.planta),
  jogaLanca: simples('Corre e arremessa', M.dardo, {a: null}), jogaPulso: simples('Arremesso de lado, com o pulso', M.pulso, {a: null}), jogaPeso: simples('Arremesso pesado, de cima', M.peso, {a: null}), jogaRoda: simples('Roda sobre a cabeça e solta', M.rodaCabeca, {a: null}),
});
const COMBO = {
  corte: [cima, subida, fura, gira, salto], largo: [M.ira, M.helice, M.arado, subida, M.topo], pesado: [lado, M.ombrada, gira, M.ira, M.tornado], duplo: [M.moinho, subida, M.danca, cima, M.tornado], saque: [M.kesa, M.kiriage, lado, M.arado, M.embainha],
  estocada: [fura, fura2, M.finta, subida, mergulho], punhalada: [M.picada, M.gelo, fura2, subida, mergulho], debaixo: [subida, M.gelo, M.finta, M.picada, salto], traicao: [M.finta, gira, M.picada, M.gelo, M.costas], caca: [M.gelo, M.talho, M.finta, subida, M.costas],
  duas: [direto, cruzado, sobe, jab, juntas], lanca: [lanca1, M.pes, M.coice, lanca2, M.crava], glaive: [M.meiaLua, M.coice, lado, lanca1, M.tornado],
  machadinha: [M.talho, M.machadinhaR, cima, subida, salto], machado: [M.lenha, M.tronco, M.oito, M.ombrada, M.execucao], machadao: [M.tronco, gira, M.oito, M.lenha, M.execucao], picareta: [M.bica, M.alavanca, M.bica, lado, M.execucao],
  porrada: [M.cabecada, M.reves, M.barriga, M.cabecada, salto], taco: [M.taco, M.barriga, M.cabecada, M.reves, M.taco], martelo: [M.martelada, M.golfe, M.malha, M.piao, M.terremoto], marreta: [M.arrasta, M.golfe, M.martelada, M.piao, M.terremoto],
  gancho: [cima, M.bicoFoice, M.machadinhaR, subida, salto], ceifa: [M.sega, M.bicoFoice, M.sega, gira, M.colheita], giro: [M.roda, M.cutuca, M.rasteira, ponta, M.vara], cajado: [ponta, M.cutuca, M.roda, M.rasteira, M.brasa],
  mangual: [M.zune, M.bola, subida, M.zune, M.cometa], chicote: [M.estalo, M.serpente, cima, M.estalo, M.lacada],
  socos: [jab, direto, cruzado, sobe, murrao], sequencia: [jab, direto, jab, cruzado, sobe], murro: [direto, M.bigorna, cruzado, sobe, M.chao], escudada: [empurra, comPunho, levanta, revira, esmaga], muralha: [empurra, M.planta, levanta, M.planta, M.avanca],
  arco: [T(deLado, 1), T(abaixado, 1), [...vira, ...T(deLado, 1)], T(pulando, 1), T(abaixado, 5)], besta: [T(ombro, 1), T(joelho, 1), [...vira, ...T(ombro, 1)], T(pulo, 1), T(joelho, 5)],
  estilingue: [T({...deLado, t: [14, 11], m: [5, 6]}, 1), T({...abaixado, t: [14, 12], m: [5, 7]}, 1), [...vira, ...T({...deLado, t: [14, 11], m: [5, 6]}, 1)], T({...pulando, t: [14, 11], m: [5, 6]}, 1), T({...abaixado, t: [14, 12], m: [4, 7]}, 5)],
  arremesso: [joga(), joga(), [q(3, 45, {m: [9, 8], pe: PASSO, ox: 2}), ...joga()], joga(), joga({}, {pe: [[2, 2], [8, 1]], oy: -5, dy: 0})],
  jogaLanca: [M.dardo, M.dardo, M.dardoBaixo, M.dardo, M.dardoPulo], jogaPulso: [M.pulso, M.pulsoVolta, M.pulso, M.pulsoVolta, M.pulsoPulo], jogaPeso: [M.peso, M.pulsoVolta, M.peso, M.pulso, M.pesoPulo],
  jogaRoda: [M.rodaCabeca, M.pulso, M.rodaCabeca, M.pulsoVolta, M.pesoPulo],
};
/* Lutador: três escolas (docs/notas/visualizador.md tem as referências). A guarda é no queixo e a mão que não bate volta para ela.
   Lutador = briga (soco, joelho, cruzado, gancho); Pugilista = só punhos, com esquiva; Mestre Marcial = palma, chutes e giro.
   cm/ct = cotovelo da mão direita/esquerda; tr = [começo, curva, ponta] do rastro do punho ou do pé; pé = [x, altura, joelho x, joelho altura]. */
const B = (v, m, t, o = {}) => q(v, 0, {m, t, pe: FIRME, ...o}), GD = [6, 8], GE = [12, 7], LARGO = [[0, 0], [10, 0]], FUNDO = [[-1, 0], [10, 0]];
const guarda = (o = {}) => B(0, GD, GE, {ox: 1, ...o});
const SOCO = {
  jab: [B(0, GD, [10, 8], {ox: 1}), B(-2, GD, [18, 7], {pe: LARGO, ox: 3, tr: [[9, 5], [13, 5], [16, 5]], sa: 0, ...HIT, n: 2}), B(-1, GD, [14, 7], {ox: 2})],
  jab2: [B(0, GD, [10, 8], {ox: 1}), B(-2, GD, [18, 7], {pe: LARGO, ox: 3, tr: [[9, 5], [13, 5], [16, 5]], sa: 0, ...HIT}), B(-1, GD, [12, 8], {ox: 3}), B(-2, GD, [18, 5], {pe: LARGO, ox: 5, tr: [[10, 4], [13, 3], [16, 3]], sa: 0, ...HIT, n: 2}), B(-1, GD, [14, 7], {ox: 3})],
  direto: [B(-1, [3, 8], GE, {ox: 1, n: 2}), B(2, [18, 8], [9, 7], {pe: FUNDO, ox: 4, tr: [[9, 6], [13, 6], [16, 6]], sa: 0, ...HIT, n: 3}), B(1, [12, 8], [11, 7], {pe: LARGO, ox: 3})],
  corpo: [B(-1, [4, 9], GE, {dy: 2, L: -2, pe: LARGO, ox: 1, n: 2}), B(-2, [3, 11], [11, 9], {dy: 3, L: 0, pe: BAIXO, ox: 3}), B(2, [18, 11], [9, 8], {dy: 3, pe: BAIXO, ox: 5, tr: [[4, 13], [11, 14], [16, 11]], ...HIT, n: 3}), B(0, GD, GE, {dy: 1, pe: LARGO, ox: 3})],
  joelho: [B(-1, [12, 5], [15, 5], {pe: LARGO, ox: 2, n: 2}), B(1, [11, 9], [14, 9], {pe: [[10, 3, 13, 6], [5, 0]], L: -1, oy: -1, ox: 6, tr: [[4, 12], [9, 13], [12, 9]], ...HIT, n: 3}), B(0, GD, GE, {ox: 3})],
  cruzado: [B(1, GD, [9, 9], {dy: 1, pe: LARGO, ox: 2, n: 2}), B(-2, [4, 8], [16, 6], {ct: [15, 10], pe: DIREITO, ox: 4, tr: [[8, 13], [19, 14], [17, 7]], ...HIT, n: 3}), B(-1, GD, [12, 8], {ox: 3})],
  gancho: [B(-1, [6, 13], GE, {cm: [2, 12], dy: 3, pe: BAIXO, ox: 2, n: 3}), B(1, [13, 9], [10, 8], {cm: [9, 12], dy: 1, pe: LARGO, ox: 4, tr: [[7, 14], [12, 14], [13, 10]]}), B(2, [14, 1], [8, 9], {cm: [14, 8], pe: [[1, 1], [9, 0]], oy: -3, ox: 5, tr: [[9, 13], [18, 11], [15, 2]], sa: -90, ...HIT, treme: 1, n: 4}), B(0, GD, GE, {ox: 3})],
  porCima: [B(-2, [0, 5], GE, {pe: LARGO, L: -2, ox: 1, n: 2}), B(-1, [7, -1], GE, {pe: LARGO, ox: 3, tr: [[0, 4], [2, -1], [6, -1]]}), B(2, [17, 8], [9, 8], {cm: [14, 6], dy: 2, pe: FUNDO, ox: 5, tr: [[7, -1], [17, -2], [17, 6]], ...HIT, n: 3}), B(0, GD, GE, {dy: 1, pe: LARGO, ox: 3})],
  nocaute: [B(0, GD, [11, 7], {dy: 2, L: -2, pe: BAIXO, ox: 1, n: 2}), B(0, GD, [11, 8], {dy: 3, L: 1, pe: BAIXO, ox: 3, n: 2}), B(-1, [5, 13], GE, {cm: [1, 11], dy: 3, pe: BAIXO, ox: 4, n: 3}), B(2, [14, 4], [8, 9], {cm: [13, 9], pe: AVANCO, ox: 5, tr: [[6, 14], [17, 14], [15, 5]], sa: -90, ...HIT, treme: 1}), B(2, [13, -2], [7, 10], {cm: [13, 5], pe: AR, oy: -6, ox: 6, tr: [[15, 9], [16, 4], [14, 0]], sa: -90, n: 5}), B(0, GD, GE, {dy: 2, pe: BAIXO, ox: 4, n: 2})],
  bigorna: [B(-1, [5, -1], [10, -1], {pe: LARGO, ox: 1, n: 3}), B(1, [15, 8], [14, 6], {dy: 2, pe: BAIXO, ox: 4, tr: [[7, -2], [18, -2], [16, 6]], ...HIT, treme: 1, n: 3}), B(0, GD, GE, {dy: 1, ox: 3})],
  chao: [B(-1, [4, 2], [11, 1], {pe: LARGO, n: 3}), B(-1, [5, -1], [10, -1], {pe: AR, oy: -6, ox: 3, n: 2}), B(1, [14, 13], [15, 11], {dy: 3, pe: BAIXO, ox: 5, tr: [[10, -1], [19, 1], [16, 10]], ...HIT, po: 1, racha: 2, treme: 1, n: 3}), B(1, [14, 13], [15, 11], {dy: 3, pe: BAIXO, ox: 5, po: 2, racha: 2, n: 4})],
  // Mestre Marcial
  palma: [B(-1, [3, 11], [14, 7], {dy: 1, pe: LARGO, ox: 1, n: 2}), B(2, [18, 7], [6, 11], {dy: 1, pe: FUNDO, ox: 5, tr: [[5, 11], [11, 10], [16, 7]], ...HIT, n: 3}), B(-1, [4, 11], [14, 8], {dy: 1, pe: LARGO, ox: 3})],
  frontal: [B(1, GD, GE, {pe: [[10, 3, 11, 6], [5, 0]], L: -1, ox: 2, n: 2}), B(1, [4, 10], [11, 8], {pe: [[18, 6], [5, 0]], L: -2, ox: 4, tr: [[9, 13], [15, 13], [18, 9]], ...HIT, n: 3}), B(1, GD, GE, {pe: [[10, 3, 11, 6], [5, 0]], L: -1, ox: 3})],
  costasMao: [B(3, [8, 8], [11, 9], {pe: PASSO, ox: 2, n: 2}), B(-1, [17, 6], [2, 9], {pe: DIREITO, ox: 5, tr: [[-2, 9], [9, 14], [16, 7]], ...HIT, n: 3}), B(0, GD, GE, {dy: 1, ox: 3})],
  giratorio: [B(3, [7, 9], [10, 9], {dy: 1, pe: PASSO, ox: 2, n: 2}), B(-1, [2, 9], [11, 8], {pe: [[8, 4, 10, 7], [5, 0]], L: -1, ox: 3}), B(1, [1, 11], [9, 9], {pe: [[17, 10], [5, 0]], L: -3, ox: 5, tr: [[-1, 10], [9, 17], [18, 5]], ...HIT, treme: 1, n: 3}), B(1, [3, 10], [10, 8], {pe: [[11, 4, 12, 7], [5, 0]], L: -2, ox: 4}), B(0, GD, GE, {dy: 1, ox: 3})],
  voadora: [B(-1, [3, 10], [11, 9], {dy: 3, pe: BAIXO, n: 3}), B(-1, [4, 7], [12, 5], {pe: [[4, 3, 8, 4], [9, 3, 11, 5]], oy: -6, ox: 2, n: 2}), B(1, [2, 8], [10, 6], {pe: [[18, 5], [5, 3, 9, 4]], L: -2, oy: -5, ox: 7, tr: [[1, 5], [8, 7], [15, 7]], ...HIT, treme: 1, n: 5}), B(0, [3, 11], [13, 8], {dy: 3, pe: BAIXO, ox: 5, po: 1, n: 2})],
};
const ESCOLA = {
  fighter: ['Lutador: briga', SOCO.jab, SOCO.direto, SOCO.joelho, SOCO.cruzado, SOCO.gancho],
  pugilist: ['Pugilista: boxe', SOCO.jab2, SOCO.corpo, SOCO.cruzado, SOCO.porCima, SOCO.nocaute],
  martial: ['Mestre Marcial: palma e chutes', SOCO.palma, SOCO.frontal, SOCO.costasMao, SOCO.giratorio, SOCO.voadora],
}, LUVAS = ['punho', 'gloves', 'james_gloves', 'gauntlets', 'sai'];
/** a manopla de pedra pesa: na briga, bate com os dois punhos e termina no chão */
const ESCOLA_MANOPLA = {fighter: ['Lutador: briga', SOCO.direto, SOCO.bigorna, SOCO.cruzado, SOCO.gancho, SOCO.chao]};
for (const [e, [nome, ...l]] of Object.entries(ESCOLA)) { ESTILO[e] = [nome, [...l[0], guarda()]]; COMBO[e] = l; }
/** a luva de um item na mão do Lutador: escola = fighter (sem subclasse), pugilist ou martial */
const daEscola = (p, escola) => ({...p, id: escola + '_' + p.id, base: p.id, estilo: escola, golpes: p.id == 'gauntlets' && ESCOLA_MANOPLA[escola]?.slice(1)});
/** quadros do combo de n golpes; n = 0 é o golpe simples */
const quadrosCombo = (p, n) => { if (!n) return quadrosGolpe(p); const l = p.golpes || COMBO[p.estilo], v = [...l.slice(0, n - 1), l[4]];
  return [...v.flatMap((g, j) => g.map(k => ({...k, golpe: j + 1}))), /^(joga|arrem)/.test(p.estilo) ? {...FIM, a: null} : ESCOLA[p.estilo] ? guarda() : FIM].flatMap((k, i) => Array(k.n).fill({...k, passo: i})); };
/** todos os quadros do golpe, já repetidos no tempo de 1/24 s */
const quadrosGolpe = p => (p.golpes ? [...p.golpes[0], guarda()] : ESTILO[p.estilo][1]).flatMap((k, i) => Array(k.n).fill({...k, passo: i}));
