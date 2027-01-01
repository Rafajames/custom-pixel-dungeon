/* Esqueleto dos heróis: peças, articulações e poses. Sem tela: só devolve pontos (x, y, cor).
   Roupa (roupas.json) = cabeça + tronco + cores. Pose = onde ficam as mãos, os pés e a capa.
   Uma pose serve para todas as roupas. O quadro do jogo tem 16 x 15 pontos. */
const W = 16, H = 15;
const BASE = {s:'f6f2ea',S:'b9b6b4',b:'4a2816',B:'1c1a20',t:'b89a6c',T:'86683f','1':'ffdabf','2':'dcb497','4':'be7f59',W:'ffffff',
  a:'ccd8e4',A:'8fa0b4',k:'5a6878',e:'2a9a48',V:'5d4a3c',v:'8a7360',F:'d6ffd0',f:'5cf07a',j:'22b04c',c:'c8f4ff',C:'5cc8ff',
  L:'c5bc9f',l:'988b63',O:'d83028',X:'ffa62e',y:'d9a02c',Y:'ffe27a',m:'5a6878',r:'8aa',D:'3a4048'};
const CORPO_A_CORPO = ['espada', 'florete', 'katana', 'adaga'];
/** arredonda como o gerador das folhas (meio vai para o par) */
const rint = v => { const f = Math.floor(v), d = v - f; return d < .5 ? f : d > .5 ? f + 1 : f % 2 ? f + 1 : f; };

// ---------- poses. perto/longe = [x do pé, altura do pé]; me/md = mão de trás e mão da frente; dy = corpo abaixado
const PE = {perto: [3, 0], longe: [7, 0]};
const base = o => ({dy: 0, capa: 0, ...PE, me: [0, 10], md: [11, 10], st: 'solto', g: 0, ...o});
const GOLPE = {perto: [2, 0], longe: [8, 0]};
const POSES = [];
POSES[0] = base({}); POSES[1] = base({me: [0, 9], g: 1});
POSES[2] = base({dy: 1, me: [0, 11], md: [11, 11], g: 2}); POSES[3] = base({dy: 1, me: [0, 11], md: [11, 11], g: 1});
[[[9,0],[2,0],0,2],[[8,0],[1,2],1,1],[[6,0],[3,2],0,1],[[4,0],[7,1],0,0],[[2,0],[9,0],0,0],[[1,2],[8,0],1,0],[[3,2],[6,0],0,1],[[7,1],[4,0],0,1]]
  .forEach(([perto, longe, dy, s], i) => {
    const mg = [[[9,0],[2,1]],[[8,0],[2,2]],[[6,0],[4,2]],[[4,0],[7,1]],[[2,1],[9,0]],[[2,2],[8,0]],[[4,2],[6,0]],[[7,1],[4,0]]][i];
    POSES[4 + i] = base({dy, perto, longe, capa: i % 4 < 2 ? 2 : 1, me: [s, 10 + dy], md: [11 + (i == 3 || i == 4), 10 + dy - (i == 3 || i == 7)], g: i,
      mago: {perto: mg[0], longe: mg[1], md: [11, 10 + dy]}});
  });
for (let k = 12; k < 17; k++) POSES[k] = {pronto: k};            // caveira: desenho pronto do jogo, não tem peças
POSES[17] = base({me: [0, 9], md: [11, 8], st: 'erguido', mago: {me: [0, 10], md: [11, 9], st: 'solto'}});
POSES[18] = base({me: [0, 9], md: [11, 8], st: 'erguido', g: 1, corpo: {md: [11, 7]}, mago: {md: [12, 8], st: 'solto'}});
POSES[19] = base({me: [0, 9], md: [11, 9], st: 'golpe', g: 2, ...GOLPE, corpo: {md: [12, 7], st: 'erguido'}, mago: {st: 'erguido'}});
POSES[20] = base({dy: 1, capa: 2, md: [12, 10], st: 'golpe', g: 3, ...GOLPE, corpo: {md: [10, 10]}});
POSES[21] = base({dy: 1, capa: 2, md: [12, 10], st: 'fim', g: 4, ...GOLPE, corpo: {md: [11, 11]}});
POSES[22] = base({capa: 1, g: 5, mago: {capa: 0}});
[[4,11],[5,12],[4,11],[4,12]].forEach((me, k) => POSES[23 + k] = base({dy: k % 2, me}));
POSES[27] = base({capa: 3, perto: [2, 2], longe: [7, 1], me: [0, 9], g: 1});
POSES[28] = base({capa: 2, perto: [2, 2], longe: [6, 1], me: [0, 8], g: 2});
[0, 1, 3].forEach((n, k) => POSES[29 + k] = base({me: [3, 10], papel: n}));

// mãos fechadas junto do corpo (1/1/2027): junto = [passo da mão de trás, passo da mão da frente (null = a do golpe)]
[0, 1, 2, 3, 22].forEach(f => POSES[f].junto = [0, 0]);
for (let i = 0; i < 8; i++) POSES[4 + i].junto = [[1,1,1,0,0,0,1,1][i], [0,0,0,-1,-1,-1,0,0][i]];
for (let f = 17; f < 22; f++) POSES[f].junto = [0, null];

const jogo = l => l.map(f => ({...POSES[f], f}));
const arco = (n, alt) => Array.from({length: n}, (_, i) => -Math.round(alt * Math.sin(Math.PI * (i + .5) / n)));
const ANIM = [
  // as que já existem no jogo (quadros e velocidade de HeroArt e HeroSprite)
  {id: 'parado', nome: 'Parado', jogo: 1, fps: 4, q: jogo([0,0,1,1,0,0,2,2,0,0,1,1,0,3,2,2])},
  {id: 'correr', nome: 'Correr', jogo: 1, fps: 26, q: jogo([4,5,6,7,8,9,10,11])},
  {id: 'atacar', nome: 'Atacar', jogo: 1, fps: 24, pausa: .4, q: jogo([17,18,19,20,21,22,0])},
  {id: 'pular', nome: 'Pular', jogo: 1, fps: 20, pausa: .3, ar: 1, q: arco(10, 9).map((oy, i) => ({...POSES[i < 5 ? 27 : 28], f: i < 5 ? 27 : 28, oy}))},
  {id: 'conjurar', nome: 'Conjurar', jogo: 1, fps: 3, q: jogo([19, 20])},
  {id: 'usar', nome: 'Usar item', jogo: 1, fps: 8, q: jogo([23,24,25,26])},
  {id: 'ler', nome: 'Ler', jogo: 1, fps: 20, pausa: .4, q: jogo([29,30,31,31,31,31,31,31,30,29])},
  {id: 'morrer', nome: 'Morrer', jogo: 1, fps: 20, pausa: .8, ar: 1, q: jogo([12,13,14,15,16,15])},
  // as que só existem aqui, montadas com as mesmas peças
  {id: 'andar', nome: 'Andar', fps: 10, q: [[[7,0],[3,0],1],[[6,0],[3,1],0],[[5,0],[5,1],0],[[4,0],[6,1],0],[[3,0],[7,0],1],[[3,1],[6,0],0],[[5,1],[5,0],0],[[6,1],[4,0],0]]
    .map(([perto, longe, dy], i) => base({perto, longe, dy, capa: 1, me: [i > 1 && i < 6 ? 0 : 1, 10 + dy], md: [i > 1 && i < 6 ? 12 : 11, 10 + dy], g: i}))},
  {id: 'rolar', nome: 'Rolar', fps: 14, pausa: .25, q: [
    base({dy: 1, capa: 1, me: [0, 11], md: [11, 11]}),
    ...[0, 1, 2, 3, 0].map((giro, i) => base({dy: 1, capa: 1, perto: [3, 1], longe: [6, 1], me: [2, 11], md: [10, 11], giro, chao: 1, ox: [-2, 0, 2, 4, 5][i]})),
    base({dy: 1, capa: 2, ox: 5, me: [0, 11], md: [11, 11]}), base({ox: 5})]},
  {id: 'escalar', nome: 'Escalar', fps: 7, ar: 1, escada: 1, q: [0, 1, 2, 3].map(i => base({
    perto: [[4,0],[4,1],[5,2],[4,1]][i], longe: [[7,2],[7,1],[7,0],[7,1]][i], me: [[1,11],[0,10],[0,8],[0,9]][i],
    md: [12, [4, 6, 8, 6][i]], st: 'erguido', livre: 1, oy: [-2, -3, -4, -3][i]}))},
  {id: 'atirar', nome: 'Atirar', fps: 10, pausa: .3, q: [base({md: [11, 8], st: 'erguido'}), base({st: 'golpe', ...GOLPE}), base({st: 'golpe', ...GOLPE, me: [1, 9]}),
    base({st: 'golpe', ...GOLPE, me: [0, 9], capa: 2, ox: -1, tiro: 1}), base({st: 'golpe', ...GOLPE, capa: 1, ox: -1}), base({st: 'fim', ...GOLPE}), base({})]},
  {id: 'defender', nome: 'Defender', fps: 8, pausa: .3, q: [base({}), base({dy: 1, st: 'guarda', ...GOLPE, me: [0, 11]}), base({dy: 1, st: 'guarda', ...GOLPE, me: [0, 11]}),
    base({dy: 1, st: 'guarda', ...GOLPE, me: [0, 11], capa: 2, ox: -1}), base({dy: 1, st: 'guarda', ...GOLPE, me: [0, 11], capa: 1}), base({})]},
];

// ---------- armas (o jogo usa os heróis de mão vazia; servem para testar o encaixe)
function arma(tipo, st, x, y, g, px, art, lin) {
  if (st == 'guarda') st = 'erguido';
  if (tipo == 'espada' || tipo == 'florete' || tipo == 'katana') {
    const [gd, lam] = {espada: ['y', 'aWaWa'], florete: ['Y', 'aAaWa'], katana: ['b', g % 2 ? 'CcCcW' : 'cCcCc']}[tipo];
    if (st == 'solto') {
      if (tipo == 'espada') { lin(x + 1, y - 1, 0, -1, lam.slice(0, 4) + 'W'); px(x, y, gd); px(x + 1, y, gd); px(x + 2, y, gd); }
      else { lin(x + 1, y + 1, 1, 1, lam.slice(0, 3)); px(x + 1, y, gd); px(x, y + 1, gd); }
    } else if (st == 'erguido') { lin(x + 1, y - 1, 0, -1, lam); px(x + 1, y, gd); px(x + 2, y, gd); }
    else if (st == 'golpe') { lin(x + 2, y, 1, 0, lam); px(x + 1, y - 1, gd); px(x + 1, y + 1, gd); px(x + 1, y, gd); }
    else { lin(x + 2, y + 1, 1, 1, lam.slice(0, 3)); px(x + 1, y, gd); }
  } else if (tipo == 'adaga') {
    if (st == 'solto' || st == 'erguido') { lin(x + 1, y - 1, 0, -1, 'aW'); px(x + 1, y, 'y'); }
    else { lin(x + 2, y, 1, 0, st == 'golpe' ? 'aWW' : 'aW'); px(x + 1, y, 'y'); }
  } else if (tipo == 'arco') {
    const X = x + 1 + (st == 'golpe' || st == 'fim');
    [[0,'V'],[1,'v'],[2,'V'],[2,'v'],[2,'V'],[1,'v'],[0,'V']].forEach(([a, c], k) => px(Math.min(15, X + a), y - 3 + k, c));
    for (let k = -2; k < 3; k++) if (st != 'erguido' || k) px(X - (st == 'erguido' && Math.abs(k) < 2 ? 1 : 0), y + k, 'A');
    if (st == 'erguido') lin(x - 2, y, 1, 0, 'OSSSSW');
  } else if (tipo == 'besta') {
    const X = st == 'solto' ? x - 1 : x - 2, Y = st == 'solto' ? y + 1 : y;
    lin(X, Y, 1, 0, 'VvVvk');
    [[-2,'k'],[-1,'A'],[1,'A'],[2,'k']].forEach(([k, c]) => px(X + (Math.abs(k) == 2 ? 3 : 4), Y + k, c));
    if (st == 'erguido') { px(X + 2, Y - 1, 'O'); px(X + 3, Y - 1, 'W'); }
  } else if (tipo == 'alma') {
    if (st == 'golpe') art(['.jf.', 'jfFf', 'fFWF', 'jfFf', '.jf.'], x + 1, y - 2);
    else if (st == 'fim') art(['.f', 'jF', '.j'], x + 2, y - 1);
    else art([['.f.', 'fFj', '.jf'], ['..f', '.Ff', 'jfj'], ['f..', 'fF.', 'jfj']][g % 3], x, y - 4);
  } else if (tipo == 'estilingue') { art(['v.v', 'VvV', '.V.'], x, y - 3); }
  else if (tipo == 'cajado') {
    const sol = (a, b) => { px(a, b - 1, 'X'); px(a - 1, b, 'X'); px(a, b, 'W'); px(a + 1, b, 'X'); px(a, b + 1, 'O'); };
    if (st == 'erguido') { for (let k = 3; k < 10; k++) px(14, k, 'v'); sol(14, 1); }
    else if (st == 'golpe') { px(12, 11, 'v'); px(13, 10, 'v'); sol(14, 9); }
    else if (st == 'fim') { px(12, 12, 'v'); px(13, 11, 'v'); px(14, 10, 'X'); px(15, 10, 'O'); }
    else { const t = y - 9; for (let k = t + 3; k <= Math.min(14, t + 13); k++) px(13, k, k % 4 ? 'v' : 'V'); art(['.v.', 'vX.', '.Ov'], 12, t); }
  }
}

/** Monta um quadro. o = {cabeca, roupa, nivel (0 a 7), arma, ajuste(skin, peça)}. Devolve as peças na ordem do desenho. */
function montar(pose, o) {
  if (pose.pronto) return null;
  const R = o.roupa, C = o.cabeca, mago = R.corpo == 'mago';
  let p = {...pose, ...(CORPO_A_CORPO.includes(R.arma) ? pose.corpo : 0), ...(mago ? pose.mago : 0)};
  const {dy, st, g} = p, pecas = [], soco = R.arma == 'punhos';
  let at;
  const cor = ch => {
    let c = '124'.includes(ch) ? C.pal[ch] || BASE[ch] : R.pal[ch] || BASE[ch];      // pele = a da cabeça
    return Array.isArray(c) ? c[o.nivel] : c;
  };
  const peca = (nome, junta) => pecas.push(at = {nome, junta, pts: [], fora: 0});
  const hex = (x, y, c) => { if (o.livre || x >= 0 && x < W && y >= 0 && y < H) at.pts.push([x, y, c]); else at.fora++; };
  const px = (x, y, c) => { if (c != '.') hex(x, y, cor(c)); };
  const m = c => R.manga && R.manga[c] || c;                                          // cor de manga, bota e sombra
  const art = (l, ox, oy) => l.forEach((s, j) => [...s].forEach((c, i) => px(ox + i, oy + j, c)));
  const lin = (x, y, dx, dy, s) => [...s].forEach((c, k) => px(x + dx * k, y + dy * k, c));
  const livreCor = c => BASE[c];
  // capa
  if (R.capa) {
    peca('capa', [3, 9 + dy]);
    const [a, b] = R.capa;
    if (mago) for (let y = 10; y < 14; y++) {
      const e = rint(2 - [0, 0, 1, 2][y - 10] * p.capa / 2);
      for (let x = e; x < 4; x++) px(x, y, b);
      if (p.capa) px(e, y, a);
    } else for (let y = 9; y < 14; y++) {
      const e = rint(2 - [0, 0, 0, 1, 2][y - 9] * p.capa / 2);
      for (let x = e; x < 4; x++) px(x, y, b);
      px(e, y, a);
      if (y > 10) px(11, y, b);
    }
  }
  if (R.aljava) { peca('aljava', [2, 9 + dy]); [[1,7,'O'],[2,6,'j'],[3,7,'C'],[1,8,'T'],[2,7,'S'],[2,8,'t'],[2,9,'T']].forEach(([x, y, c]) => px(x, y + dy, c)); }
  // pernas
  const [P1, P2, BT] = R.pernas;
  for (const perto of [false, true]) {
    const [x, l, jx, jl] = perto ? p.perto : p.longe, fy = 14 - l, q = perto ? 4 : 7;
    peca(perto ? 'pernaP' : 'pernaL', [q + 1, 12]);
    if (l > 2 || jx !== undefined) {                     // chute ou joelhada (só no golpe): coxa, joelho (jx, jl) e canela
      const jy = jx === undefined ? null : 14 - jl, pts = [[q + 1, 12 + Math.min(1, dy)], ...(jy === null ? [] : [[jx, jy]]), [x, fy]];
      for (let i = 0; i + 1 < pts.length; i++) { const [a, b] = pts[i], [c, d] = pts[i + 1], n = Math.max(1, Math.abs(c - a), Math.abs(d - b));
        for (let t = 0; t <= n; t++) { const X = rint(a + (c - a) * t / n), Y = rint(b + (d - b) * t / n); px(X, Y, perto ? P1 : P2); px(X, Y + 1, P2); } }
      px(x, fy, BT); px(x + 1, fy, BT); px(x, fy + 1, BT); px(x + 1, fy + 1, BT); if (l > 3 && jx === undefined) px(x + 1, fy - 1, BT); else px(x + 2, fy + 1, BT); continue;
    }
    if (mago) { px(x, fy, perto ? 'd' : 'D'); px(x + 1, fy, perto ? 'm' : 'D'); px(x + 2, fy, 'x'); continue; }
    for (let y = 12; y < fy; y++) {
      const X = rint(q + (x - q) * (y - 11) / (Math.max(1, fy - 12) + 1));
      px(X, y, perto ? P1 : P2); px(X + 1, y, P2);
    }
    px(x, fy, BT); px(x + 1, fy, BT); px(x + 2, fy, perto ? BT : m('B'));
  }
  if (mago && o.arma) { peca('arma', [13, 10 + dy]); arma(R.arma, st, 13, 10 + dy, g, px, art, lin); }
  // tronco
  const parado = p.perto == PE.perto && p.longe == PE.longe;
  let T = mago || R.manto || parado ? R.tronco : R.tronco.slice(0, 5);
  if (dy) T = T.filter((_, i) => i != (mago ? 3 : 4));
  peca('tronco', [6, 11 + dy]);
  if (R.recorte) for (const [x, y, c] of R.recorte[o.nivel]) { if (!dy || y != 12) hex(x, y + dy, c); }      // Clérigo: recortado do desenho original
  else art(T, 1, 8 + dy);
  // cabeça
  peca('cabeca', [6, 8 + dy]);
  C.cabeca.linhas.forEach((s, y) => [...s].forEach((c, x) => c != '.' && hex(x, y + Math.max(0, dy), C.cabeca.cores[c])));
  // sem braços: quem desenha é o golpe da arma (golpes.js)
  pecas.cor = {manga: cor(R.bracoNu ? '2' : m('m')), sombra: cor(R.bracoNu ? '4' : m('D')), pele: cor('1'), pele2: cor('2'), dy};
  if (o.semBracos) return pecas;
  // braço da frente
  let [ax, ay] = p.md; const sl = R.bracoNu ? '4' : m('m');
  peca('braco', [11, 9 + dy]);
  const punho = (x, n) => { px(x, 11 + dy, soco ? 's' : '1'); if (n > 1) px(x + 1, 11 + dy, soco ? 'S' : '2'); };
  if (p.junto && p.junto[1] !== null && !o.arma) { at.junta = [11, 11 + dy]; if (R.id == 'alchemist') punho(11, 1); else punho(10 + p.junto[1], 2); }
  else if (st == 'guarda') { px(11, 9 + dy, sl); px(12, 9 + dy, sl); px(12, 8 + dy, R.bracoNu ? '2' : m('r')); ax = 12; ay = 7 + dy; px(ax, ay, soco ? 's' : '1'); if (soco) px(ax + 1, ay, 'S'); }
  else if (mago) {
    if (!p.livre) [ax, ay] = st == 'erguido' ? [11, 6] : st == 'golpe' ? [13, 9 + dy] : st == 'fim' ? [12, 10 + dy] : [ax, ay];
    for (let x = 11; x < ax; x++) { px(x, ay, 'm'); px(x, ay + 1, 'D'); }
    if (ay < 9) { for (let y = ay + 1; y < 10; y++) px(12, y, 'r'); px(11, 9, 'm'); }
    px(ax, ay, 'o'); px(ax + 1, ay, '1');
  } else if (o.arma && !soco) {
    if (ax > 11 || ay < 9) px(ax - 1, ay + (ay < 9 ? 1 : 0), sl);
    peca('arma', [ax, ay]); arma(R.arma, st, ax, ay, g, px, art, lin);
    peca('mao', [ax, ay]); px(ax, ay, '1');
  } else {
    if (st == 'erguido') { ax = 12; for (let y = ay + 1; y < 10; y++) px(12, y, R.bracoNu ? '2' : m('r')); px(11, 9, sl); }
    else if (st == 'golpe' || st == 'fim') {
      [ax, ay] = st == 'golpe' ? [14, 9 + dy] : [13, 10 + dy];
      for (let x = 11; x < ax; x++) { px(x, ay, sl); if (!R.bracoNu && x < ax - 1) px(x, ay + 1, m('D')); }
    } else if (ax > 11) px(ax - 1, ay, sl);
    if (soco) { px(ax, ay, 's'); px(ax + 1, ay, st == 'golpe' ? 's' : 'S'); if (st == 'golpe') { px(ax, ay + 1, 's'); px(ax + 1, ay + 1, 'S'); } }
    else px(ax, ay, '1');
  }
  // mão de trás
  const [ex, ey] = p.me; peca('maoT', [ex + 1, ey]);
  if (p.junto) { at.junta = [3 + p.junto[0], 11 + dy]; punho(2 + p.junto[0], 2); }
  else if (soco) { px(ex + 1, ey, 'S'); px(ex, ey, 's'); } else { px(ex + 1, ey, mago ? 'y' : m('m')); px(ex, ey, mago ? '1' : '2'); }
  if (p.papel !== undefined) {
    peca('papel', [7, 10]);
    const pap = mago ? {l: '988b63', L: 'c5bc9f', s: 'e6dfc6'} : {l: BASE.l, L: BASE.L, s: BASE.s};
    ['lllll', ...Array(p.papel).fill('lLsLl'), 'lllll'].forEach((s, j) => [...s].forEach((c, i) => hex(5 + i, 9 + j, pap[c])));
    px(4, 10, '1'); px(10, 10, '1');
  }
  if (o.ajuste) for (const q of pecas) {
    const [dx, d] = o.ajuste(q.nome == 'cabeca' ? C.id : R.id, q.nome) || [0, 0];
    if (dx || d) { q.pts = q.pts.map(([x, y, c]) => [x + dx, y + d, c]); q.junta = [q.junta[0] + dx, q.junta[1] + d]; }
  }
  return pecas;
}
/** junta as peças numa grade 16 x 15 (null = vazio) */
function grade(pecas) {
  const g = Array(W * H).fill(null);
  for (const q of pecas) for (const [x, y, c] of q.pts) if (x >= 0 && x < W && y >= 0 && y < H) g[y * W + x] = c;
  return g;
}
/** posição final no palco: gira em quartos de volta (ponto nunca borra) e apoia no chão */
function lugar(g, pose) {
  let pts = []; g.forEach((c, i) => c && pts.push([i % W, i / W | 0, c]));
  for (let k = 0; k < (pose.giro || 0); k++) pts = pts.map(([x, y, c]) => [15 - y, x, c]);
  let ox = pose.ox || 0, oy = pose.oy || 0;
  if (pose.chao) oy += 14 - Math.max(...pts.map(q => q[1]));
  return pts.map(([x, y, c]) => [x + ox, y + oy, c]);
}
/** pedaços ligados de uma grade (vizinho na diagonal também conta), do maior para o menor */
function pedacos(g) {
  const v = new Int8Array(W * H), r = [];
  for (let i = 0; i < W * H; i++) if (g[i] && !v[i]) {
    const pil = [i], c = []; v[i] = 1;
    while (pil.length) {
      const j = pil.pop(); c.push(j);
      for (let a = -1; a < 2; a++) for (let b = -1; b < 2; b++) {
        const x = j % W + a, y = (j / W | 0) + b, k = y * W + x;
        if (x >= 0 && x < W && y >= 0 && y < H && g[k] && !v[k]) { v[k] = 1; pil.push(k); }
      }
    }
    r.push(c);
  }
  return r.sort((a, b) => b.length - a.length);
}
/** procura defeitos num quadro. o = {noChao, pecas (do esqueleto), forma (grade da armadura de referência), folha (é o desenho do jogo)} */
function defeitos(g, o) {
  const r = [], p = pedacos(g);
  if (p.length > 1) r.push({tipo: 'solto', pts: p.slice(1).flat()});
  if (o.noChao && !g.slice(14 * W).some(Boolean)) r.push({tipo: 'flutua', pts: []});
  if (o.forma) { const d = []; g.forEach((c, i) => !c != !o.forma[i] && d.push(i)); if (d.length) r.push({tipo: 'forma', pts: d}); }
  if (o.pecas && !o.folha) {
    const pts = o.pecas.filter(q => q.fora && q.nome != 'arma' && q.nome != 'capa'); if (pts.length) r.push({tipo: 'cortado', pts: []});
  }
  if (o.pecas && o.folha) {                              // ponto da cor da mão longe das mãos do esqueleto
    const mao = o.pecas.filter(q => ['braco', 'mao', 'maoT', 'papel'].includes(q.nome)).flatMap(q => q.pts), pele = new Set(o.pele);
    const perto = (i, l) => l.some(([x, y]) => Math.abs(x - i % W) < 2 && Math.abs(y - (i / W | 0)) < 2);
    const corpo = grade(o.pecas), d = [];
    g.forEach((c, i) => { if (c && pele.has(c) && i >= 9 * W && c !== corpo[i] && !perto(i, mao)) d.push(i); });
    if (d.length) r.push({tipo: 'mao', pts: d});
  }
  return r;
}
