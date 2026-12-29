/* Golpe de cada arma. O corpo é o do esqueleto, sem os braços; aqui entram os dois braços e a arma, que é o desenho do item girado na mão.
   Quadro: f = quadro da folha, a = ângulo da arma (90 em pé, 0 para a frente, 180 para trás, -45 para baixo),
   n = quantos quadros de 1/24 s dura, ox/oy = passo do corpo, m = mão da frente, t = mão de trás, r = [de, até] rastro,
   acerta = momento do golpe, po = poeira, voa = o projétil já saiu (distância). */
const q = (f, a, o) => ({f, a, n: 1, ...o});
/** onde fica a mão da frente em cada quadro da folha */
const MAO = {0: [11, 10], 2: [11, 11], 17: [12, 8], 18: [12, 6], 20: [14, 10], 21: [13, 11], 22: [11, 10]};
const ESTILO = {
  corte: ['Corte', [q(17, 135, {n: 2, ox: -1, m: [8, 6]}), q(20, 0, {ox: 1, r: [135, 0], acerta: 1}), q(20, -45, {ox: 1, r: [80, -45]}), q(21, -45, {ox: 1, n: 2}), q(22, 45)]],
  largo: ['Corte largo', [q(17, 180, {n: 2, ox: -1, m: [9, 8]}), q(18, 90, {r: [180, 90], m: [11, 7]}), q(20, 0, {ox: 2, r: [180, 0], acerta: 1}), q(21, -45, {ox: 2, r: [110, -45]}), q(21, -45, {ox: 1, n: 2}), q(22, 45)]],
  pesado: ['Corte pesado', [q(17, 180, {n: 3, ox: -1, m: [8, 7]}), q(18, 90, {r: [180, 90], ox: 1, m: [11, 6]}), q(20, 0, {ox: 3, r: [180, 0], acerta: 1}), q(21, -45, {ox: 3, r: [120, -45]}), q(21, -45, {ox: 2, n: 2}), q(22, 45, {ox: 1})]],
  duplo: ['Dois cortes', [q(17, 135, {ox: -1, m: [8, 6]}), q(20, 0, {ox: 1, r: [135, 0], acerta: 1}), q(21, -45, {ox: 2, r: [60, -45]}), q(20, 0, {ox: 2, r: [-45, 0], acerta: 1}), q(18, 90, {ox: 2, r: [-20, 90]}), q(18, 90, {ox: 1}), q(22, 45)]],
  saque: ['Saque da katana', [q(2, 180, {n: 3, ox: -1, m: [8, 11], t: [4, 11]}), q(20, 0, {ox: 3, r: [-170, 0], acerta: 1, t: [2, 11]}), q(20, 45, {ox: 3, r: [-90, 45], t: [2, 11]}), q(18, 90, {ox: 2, n: 2}), q(22, 45)]],
  estocada: ['Estocada', [q(22, 0, {n: 2, ox: -1, m: [8, 9], t: [0, 8]}), q(20, 0, {ox: 3, m: [15, 9], risco: 5, acerta: 1, t: [-1, 9]}), q(20, 0, {ox: 3, m: [15, 9], t: [-1, 9]}), q(20, 0, {ox: 2, t: [0, 9]}), q(22, 0, {m: [10, 9]})]],
  punhalada: ['Punhalada rápida', [q(22, 0, {ox: -1, m: [8, 9]}), q(20, 0, {ox: 4, risco: 3, acerta: 1}), q(20, 0, {ox: 4}), q(21, 0, {ox: 2}), q(22, 45)]],
  debaixo: ['Punhalada de baixo', [q(2, -45, {n: 2, ox: -1, m: [10, 12]}), q(20, 0, {ox: 3, r: [-60, 0], m: [13, 11]}), q(20, 45, {ox: 4, r: [-45, 45], m: [14, 8], acerta: 1}), q(18, 45, {ox: 3}), q(22, 45)]],
  traicao: ['Golpe de cima, com salto', [q(18, 90, {n: 2, oy: -3, ox: 1, m: [11, 4], t: [8, 4]}), q(20, -45, {ox: 4, r: [90, -45], acerta: 1}), q(21, -45, {ox: 4, n: 2}), q(22, 45, {ox: 1})]],
  duas: ['Uma em cada mão', [q(22, 0, {m: [8, 9], t: [5, 11]}), q(20, 0, {ox: 2, risco: 3, acerta: 1, t: [5, 11]}), q(22, 0, {ox: 2, m: [9, 9], t: [8, 11]}), q(20, 0, {ox: 4, m: [9, 9], t: [14, 11], acerta: 1}), q(20, 0, {ox: 3, m: [9, 9], t: [14, 11]}), q(22, 45, {t: [4, 11]})]],
  lanca: ['Estocada longa', [q(22, 0, {n: 2, ox: -1, m: [7, 9]}), q(20, 0, {ox: 2, m: [15, 9], risco: 6, acerta: 1}), q(20, 0, {ox: 2, m: [15, 9], n: 2}), q(20, 0, {ox: 1, m: [12, 9]}), q(22, 0, {m: [9, 9]})]],
  glaive: ['Varrida e estocada', [q(17, 135, {n: 2, ox: -1, m: [10, 7]}), q(20, 0, {ox: 1, r: [135, 0], acerta: 1}), q(21, -45, {ox: 1, r: [60, -45]}), q(22, 0, {m: [8, 9]}), q(20, 0, {ox: 2, m: [15, 9], risco: 5, acerta: 1}), q(20, 0, {ox: 1}), q(22, 45)]],
  machado: ['Machadada', [q(17, 135, {n: 2, ox: -1, m: [10, 7]}), q(18, 90, {r: [135, 90]}), q(20, 0, {ox: 1, r: [135, 0], acerta: 1}), q(21, -45, {ox: 2, r: [60, -45], n: 2}), q(22, 45)]],
  machadao: ['Machadada com salto', [q(17, 135, {n: 2, ox: -1, m: [9, 7]}), q(18, 135, {oy: -3, ox: 1, m: [9, 5]}), q(18, 90, {oy: -4, ox: 2, r: [135, 90], m: [11, 5]}), q(20, 0, {ox: 3, r: [135, 0], acerta: 1}), q(21, -45, {ox: 3, r: [60, -45], po: 1}), q(21, -45, {ox: 3, po: 2}), q(21, -45, {ox: 2}), q(22, 45, {ox: 1})]],
  porrada: ['Porrada', [q(17, 135, {n: 2, ox: -1, m: [8, 6]}), q(18, 90, {ox: 1}), q(20, 0, {ox: 2, r: [110, 0], acerta: 1}), q(20, 0, {ox: 1, n: 2}), q(22, 45)]],
  martelo: ['Martelada no chão', [q(17, 135, {n: 3, ox: -1, m: [9, 7]}), q(18, 90, {ox: 1, oy: -1, r: [135, 90], m: [11, 5]}), q(20, 0, {ox: 2, r: [135, 0], acerta: 1}), q(21, -45, {ox: 2, r: [50, -45], po: 1}), q(21, -45, {ox: 2, po: 2}), q(21, -45, {ox: 1, po: 3}), q(22, 45)]],
  gancho: ['Gancho e puxão', [q(17, 90, {n: 2}), q(20, 0, {ox: 3, r: [90, 0], acerta: 1}), q(20, 0, {ox: 1, m: [12, 10]}), q(21, 0, {ox: -1, m: [9, 11], n: 2}), q(22, 45)]],
  ceifa: ['Ceifada', [q(17, 180, {n: 2, ox: -1, m: [9, 7]}), q(18, 90, {r: [180, 90], m: [11, 7]}), q(20, 0, {ox: 2, r: [180, 0], acerta: 1}), q(21, -45, {ox: 2, r: [90, -45]}), q(21, -45, {ox: 1, m: [10, 11]}), q(22, 45)]],
  giro: ['Giro do bastão', [q(22, 90, {m: [10, 9]}), q(18, 45, {ox: 1, r: [90, 45], m: [12, 8]}), q(20, 0, {ox: 2, r: [90, 0], acerta: 1, m: [13, 9]}), q(20, -45, {ox: 2, r: [40, -45], m: [13, 9]}), q(20, 90, {ox: 2, r: [180, 90], m: [13, 8]}), q(20, 45, {ox: 2, r: [120, 45], m: [13, 8]}), q(20, 0, {ox: 3, m: [15, 9], risco: 4, acerta: 1}), q(22, 45)]],
  cajado: ['Giro do cajado (já existe)', [q(17, 90, {n: 2}), q(20, 45, {r: [90, 45]}), q(20, 0, {r: [90, 0], acerta: 1}), q(20, 0, {n: 2}), q(22, 45)]],
  mangual: ['Giro da bola', [q(17, 90, {b: 180}), q(18, 90, {b: 90}), q(18, 90, {b: 0}), q(18, 90, {b: 180}), q(20, 0, {ox: 2, b: 15, r: [120, 10], acerta: 1}), q(21, 0, {ox: 2, b: -50}), q(21, -45, {ox: 1, b: -90}), q(22, 45, {b: -90})]],
  chicote: ['Chicotada', [q(17, 135, {n: 2, b: 'atras'}), q(18, 90, {b: 'alto'}), q(20, 0, {ox: 1, b: 'reto', acerta: 1}), q(20, 0, {ox: 1, b: 'reto'}), q(21, 0, {b: 'cai'}), q(22, 45, {b: 'fim'})]],
  socos: ['Um-dois', [q(22, 0, {ox: -1, m: [10, 8], t: [6, 10]}), q(20, 0, {ox: 3, m: [15, 9], t: [6, 10], risco: 3, acerta: 1}), q(22, 0, {ox: 3, m: [10, 9], t: [8, 10]}), q(20, 0, {ox: 5, m: [9, 9], t: [15, 10], acerta: 2}), q(21, 0, {ox: 3, m: [10, 9], t: [9, 11]}), q(22, 0, {m: [10, 9], t: [6, 10]})]],
  sequencia: ['Direto, cruzado e gancho', [q(20, 0, {ox: 2, m: [15, 9], t: [6, 10], risco: 3, acerta: 1}), q(22, 0, {ox: 2, m: [10, 9], t: [8, 10]}), q(20, 0, {ox: 4, m: [9, 9], t: [15, 10], acerta: 2}), q(2, 0, {ox: 3, m: [11, 12], t: [7, 10]}), q(18, 0, {ox: 5, oy: -2, m: [14, 5], t: [6, 10], acerta: 1}), q(18, 0, {ox: 4, m: [13, 5], t: [6, 10]}), q(22, 0, {m: [10, 9], t: [6, 10]})]],
  murro: ['Murro pesado', [q(17, 0, {n: 3, ox: -2, m: [5, 9], t: [9, 11]}), q(20, 0, {ox: 5, m: [15, 9], t: [2, 11], risco: 5, acerta: 1}), q(20, 0, {ox: 5, m: [15, 9], t: [2, 11], n: 2}), q(21, 0, {ox: 2, t: [5, 11]}), q(22, 0, {t: [5, 11]})]],
  escudada: ['Escudada', [q(22, 0, {n: 2, ox: -2, m: [8, 9], t: [6, 11]}), q(20, 0, {ox: 4, m: [13, 9], t: [10, 11], risco: 4, acerta: 1}), q(20, 0, {ox: 4, m: [13, 9], t: [10, 11], n: 2}), q(22, 0, {ox: 2, t: [8, 11]}), q(22, 0, {t: [7, 11]})]],
  arco: ['Puxa a corda e solta', [q(22, 0, {puxa: 0, m: [14, 9], t: [9, 9]}), q(22, 0, {puxa: 2, m: [14, 9], t: [7, 9]}), q(22, 0, {puxa: 4, m: [14, 9], t: [4, 9], n: 2}), q(22, 0, {voa: 4, m: [14, 9], t: [3, 9]}), q(22, 0, {voa: 12, m: [14, 9], t: [2, 9], acerta: 1}), q(22, 0, {m: [13, 10], t: [6, 11]})]],
  besta: ['Tiro com coice', [q(20, 0, {puxa: 0, n: 2, m: [10, 9]}), q(20, 0, {ox: -1, voa: 4, m: [9, 9]}), q(20, 45, {ox: -2, voa: 12, m: [9, 9], acerta: 1}), q(20, 0, {ox: -1, n: 2, m: [10, 9]}), q(22, 45, {m: [9, 10]})]],
  estilingue: ['Estica e solta', [q(22, 45, {puxa: 1, m: [12, 11], t: [13, 6]}), q(22, 45, {puxa: 6, m: [13, 11], t: [8, 6], n: 3}), q(22, 45, {voa: 6, m: [13, 11], t: [6, 7]}), q(22, 45, {voa: 13, m: [13, 11], t: [5, 8], acerta: 1}), q(22, 45, {m: [12, 11]})]],
  arremesso: ['Arremesso', [q(17, 135, {n: 2, ox: -1, m: [7, 5]}), q(18, 90, {ox: 1}), q(20, null, {ox: 2, voa: 2}), q(20, null, {ox: 2, voa: 9, acerta: 1}), q(21, null, {ox: 1}), q(22, null)]],
};
/* id do desenho (sprites/items), nome, estilo, cor do rastro, opções: vira = lâmina do outro lado, esp = cabo do outro lado, g = onde segura,
   gira = gira no ar, d = segura com as duas mãos (distância da segunda, no cabo) */
const ARMAS = [
  ['worn_shortsword', 'Espada curta desgastada', 'corte'], ['shortsword', 'Espada curta', 'corte'], ['sword', 'Espada', 'corte'],
  ['longsword', 'Espada longa', 'largo', 0, {d: 3, g: 4}], ['greatsword', 'Espada larga', 'pesado', 0, {d: 3, g: 4}], ['scimitar', 'Cimitarra', 'duplo'],
  ['runic_blade', 'Lâmina rúnica', 'corte', '3fe0d8'], ['james_thunder_blade', 'Lâmina do trovão', 'largo', 'ffe14a', {d: 3, g: 4}], ['james_aldric_blade', 'Lâmina de Aldric', 'pesado', 'b98cff', {d: 3, g: 4}],
  ['katana', 'Katana', 'saque', 0, {d: 3, g: 4}], ['james_ice_katana', 'Katana de gelo', 'saque', '7ad8ff', {d: 3, g: 4}],
  ['rapier', 'Florete', 'estocada'], ['dagger', 'Adaga', 'punhalada'], ['dirk', 'Punhal', 'debaixo'], ['assassins_blade', 'Lâmina assassina', 'traicao', '8a76c8'],
  ['james_hunter_dagger', 'Adaga de caça', 'duplo'], ['sai', 'Sai', 'duas', 0, {metade: 1}],
  ['spear', 'Lança', 'lanca', 0, {g: 6, d: 5}], ['glaive', 'Gládio', 'glaive', '9fd0dc', {g: 5, d: 5}],
  ['hand_axe', 'Machadinha', 'machado', 0, {vira: 1}], ['battle_axe', 'Machado de batalha', 'machado', 0, {d: 4, g: 5}], ['greataxe', 'Machado grande', 'machadao', 0, {vira: 1, d: 4, g: 5}],
  ['mace', 'Clava', 'porrada'], ['james_cudgel', 'Porrete', 'porrada'], ['war_hammer', 'Martelo de guerra', 'martelo', 'ffe27a', {d: 4, g: 5}], ['james_seismic_hammer', 'Martelo sísmico', 'martelo', 'ff9a3c', {d: 4, g: 5}],
  ['pickaxe', 'Picareta', 'machado', 0, {esp: 1, d: 4, g: 5}],
  ['sickle', 'Foice', 'gancho'], ['war_scythe', 'Foice de guerra', 'ceifa', 0, {vira: 1, d: 4, g: 5}], ['james_vampire_scythe', 'Foice vampírica', 'ceifa', 'ff4a6a', {vira: 1, d: 4, g: 5}],
  ['quarterstaff', 'Bastão', 'giro', 'c9a86a', {g: 6, d: 5}], ['mages_staff', 'Cajado do mago', 'cajado', 'ffa62e', {g: 4}],
  ['flail', 'Mangual', 'mangual'], ['whip', 'Chicote', 'chicote'],
  ['gloves', 'Luvas cravejadas', 'socos'], ['james_gloves', 'Luvas de combate', 'sequencia'], ['gauntlets', 'Manopla de pedra', 'murro'],
  ['round_shield', 'Escudo redondo', 'escudada'], ['greatshield', 'Escudo grande', 'escudada'],
  ['spirit_bow', 'Arco espiritual', 'arco', 0, {em: [12, 3]}], ['crossbow', 'Besta', 'besta', 0, {g: 3, d: -4}], ['james_crossbow', 'Besta do Besteiro', 'besta', 0, {g: 3, d: -4}], ['james_slingshot', 'Estilingue', 'estilingue', 0, {g: 3}],
  ['throwing_stone', 'Pedra', 'arremesso', 0, {solto: 1}], ['throwing_knife', 'Faca de arremesso', 'arremesso'], ['throwing_spike', 'Cravo', 'arremesso'], ['dart', 'Dardo', 'arremesso', 0, {g: 5}],
  ['shuriken', 'Shuriken', 'arremesso', 0, {gira: 1, solto: 1}], ['kunai', 'Kunai', 'arremesso'], ['throwing_club', 'Porrete de arremesso', 'arremesso', 0, {gira: 1}], ['throwing_hammer', 'Martelo de arremesso', 'arremesso', 0, {gira: 1}],
  ['tomahawk', 'Tomahawk', 'arremesso', 0, {gira: 1}], ['boomerang', 'Bumerangue', 'arremesso', 0, {gira: 1, solto: 1}], ['bolas', 'Boleadeira', 'arremesso', 0, {gira: 1, solto: 1}], ['force_cube', 'Cubo de força', 'arremesso', 0, {solto: 1}],
  ['fishing_spear', 'Arpão de pesca', 'arremesso', 0, {g: 3}], ['throwing_spear', 'Lança de arremesso', 'arremesso', 0, {g: 5}], ['javelin', 'Azagaia', 'arremesso', 0, {g: 7}], ['trident', 'Tridente', 'arremesso', 0, {g: 7}],
].map(([id, nome, estilo, cor, o]) => ({id, nome, estilo, cor: cor || 'dfe8ee', ...o}));

/** prepara o desenho do item: {w, h, g: cores rrggbbaa} vira pontos em volta do lugar onde a mão segura, com a ponta para cima e para a frente */
function prepara(ar, im) {
  let P = [];
  for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const c = im.g[y * im.w + x]; if (c && parseInt(c.slice(6), 16) > 127) P.push([x, y, c.slice(0, 6) + 'ff']); }   // sem a sombra em volta do item
  if (ar.metade) { const cheio = P.filter(p => p[2].endsWith('ff') && p[0] + p[1] <= 14 && !(p[0] > 8 && p[1] > 7)); P = cheio; }
  if (ar.esp) P = P.map(([x, y, c]) => [im.w - 1 - x, y, c]);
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
const seno = a => [Math.cos(a * Math.PI / 180), -Math.sin(a * Math.PI / 180)];
/** pontos da arma, do rastro e dos efeitos. mao = [x, y] no quadro do herói; k = quadro do estilo; cor = cores do braço (montar) */
function golpe(p, k, cor, passo) {
  const est = p.estilo, r = [], atras = [], [hx, hy] = k.m || MAO[k.f], soco = ['socos', 'sequencia', 'murro'].includes(est), põe = (l, x, y) => { for (const [a, b, c] of l) r.push([a + x, b + y, c]); };
  const [ca, sa] = seno(k.a || 0), X = hx, Y = hy, dy = cor.dy;
  // mão de trás: no cabo da arma, onde o quadro mandar, ou solta para trás
  const tras = k.t || (p.d ? [Math.round(hx - ca * p.d), Math.round(hy - sa * p.d)] : [0, 10 + dy]);
  const braco = (de, ate, c1, c2) => { const [a, b] = de, [c, d] = ate, n = Math.max(1, Math.abs(c - a), Math.abs(d - b));
    for (const [e, k1] of [[1, c2], [0, c1]]) for (let t = 0; t < n; t++) r.push([Math.round(a + (c - a) * t / n), Math.round(b + (d - b) * t / n) + e, k1 + 'ff']); };
  const luva = (x0, y0) => { const C = p.cores, g = est == 'murro' ? 2 : 1, [a, b, c] = [C[C.length > 3 ? 1 : 0], C[C.length >> 1], C[C.length - 2] || C[C.length - 1]];
    for (let y = -g; y <= g; y++) for (let x = -g; x <= g; x++) if (g < 2 || Math.abs(x) + Math.abs(y) < 4) r.push([x0 + x, y0 + y, y == -g ? a : y == g || x == -g ? c : b]); };
  braco([3, 10 + dy], tras, cor.manga, cor.sombra);
  const naFrente = p.d || k.t;                              // a mão de trás aparece por cima da arma
  if (!naFrente) r.push([tras[0], tras[1], cor.pele2 + 'ff']);
  braco([11, 9 + dy], [hx, hy], cor.manga, cor.sombra);
  if (k.r) {                                                      // rastro: meia-lua fina que afina para trás
    const [de, ate] = k.r, R = Math.max(7, p.alc) + (est == 'mangual' ? 7 : 0), tot = Math.abs(ate - de), visto = new Set;
    for (let i = 0; i <= tot; i += 3) { const f = i / tot, [c, z] = seno(de + (ate - de) * f), esp = f < .35 ? 1 : f < .7 ? 2 : 3;
      for (let e = 0; e < esp; e++) { const x = Math.round(X + c * (R - e)), y = Math.round(Y + z * (R - e)), v = x + ',' + y; if (visto.has(v)) continue; visto.add(v); r.push([x, y, (e == 0 && f > .5 ? 'ffffff' : p.cor) + (f < .35 ? '99' : 'ff')]); } }
  }
  const linha = (pts) => { for (let i = 0; i + 1 < pts.length; i++) { const [a, b] = pts[i], [c, d] = pts[i + 1], n = Math.max(1, Math.abs(c - a), Math.abs(d - b)); for (let t = 0; t <= n; t++) { const x = Math.round(a + (c - a) * t / n), y = Math.round(b + (d - b) * t / n); r.push([x, y, (x + y) % 3 ? p.corda : p.corda2]); } } };
  const cabo = n => { const base = p.cheio.reduce((m, q) => q[0] - q[1] < m[0] - m[1] ? q : m);
    for (let i = -2; i < n; i++) r.push([Math.round(hx + ca * i), Math.round(hy + sa * i), i % 3 ? 'a4732cff' : '7a5420ff']); return [Math.round(hx + ca * n), Math.round(hy + sa * n)]; };
  if (est == 'mangual') {
    const [tx, ty] = cabo(8), [bc, bs] = seno(k.b), L = 6, bx = Math.round(tx + bc * L), by = Math.round(ty + bs * L);
    for (let i = 1; i < L - 1; i++) r.push([Math.round(tx + bc * i), Math.round(ty + bs * i), i % 2 ? 'dcdcdcff' : '8a8a8aff']);
    põe([[-1,-2,'b4b4b4ff'],[0,-2,'dcdcdcff'],[1,-2,'8a8a8aff'],[-2,-1,'dcdcdcff'],[-1,-1,'ffffffff'],[0,-1,'b4b4b4ff'],[1,-1,'8a8a8aff'],[2,-1,'6a6a6aff'],[-2,0,'b4b4b4ff'],[-1,0,'b4b4b4ff'],[0,0,'8a8a8aff'],[1,0,'6a6a6aff'],[2,0,'505050ff'],[-2,1,'8a8a8aff'],[-1,1,'8a8a8aff'],[0,1,'6a6a6aff'],[1,1,'505050ff'],[-1,2,'6a6a6aff'],[0,2,'505050ff']], bx, by);
  } else if (est == 'chicote') {
    p.corda = '8a5a20ff'; p.corda2 = '5c3a12ff'; const [x, y] = cabo(5);
    linha({atras: [[x, y], [x - 5, y - 1], [x - 9, y + 4], [x - 8, y + 8]], alto: [[x, y], [x - 5, y - 4], [x - 11, y - 1]], reto: [[x, y], [x + 7, y - 1], [x + 15, y], [x + 19, y - 1]], cai: [[x, y], [x + 5, y + 1], [x + 9, y + 5], [x + 13, y + 5]], fim: [[x, y], [x + 2, y + 5], [x - 1, y + 8]]}[k.b]);
    if (k.acerta) põe([[1,-1,'ffffffff'],[2,-2,'ffffffff'],[1,1,'ffffffff'],[2,2,'ffffffff'],[2,0,'ffe27aff']], x + 19, y - 1);
  } else if (soco) { luva(...tras); luva(hx, hy);
  } else if (est == 'escudada') {                                   // escudo menor, preso no braço
    const xs = p.cheio.map(q => q[0]), ys = p.cheio.map(q => q[1]), x0 = Math.min(...xs), y0 = Math.min(...ys), w = Math.max(...xs) - x0 + 1, h = Math.max(...ys) - y0 + 1, H = p.id == 'greatshield' ? 11 : 9, W1 = Math.max(4, Math.round(w * H / h * .7));
    for (let y = -1; y <= H; y++) for (let x = -1; x <= W1; x++) { const c = x >= 0 && y >= 0 && x < W1 && y < H && p.mapa.get((x0 + Math.floor((x + .5) * w / W1)) + ',' + (y0 + Math.floor((y + .5) * h / H))); if (c && c.endsWith('ff')) r.push([hx - 1 + x, hy - (H >> 1) + y, c]); }
  } else if (k.a !== null) { if (est == 'duas') põe(girada(p, k.a), ...tras); 
    const l = p.solto ? p.P.filter(([x, y]) => !(x & 1) && !(y & 1)).map(([x, y, c]) => [x / 2, y / 2, c]) : girada(p, k.a).map(([x, y, c]) => p.fio ? [Math.round(x * .6), y, c] : [x, y, c]);       // pedra e afins: menores na mão
    if (k.a >= 135) for (const [a, b, c] of l) atras.push([a + X, b + Y, c]); else põe(l, X, Y);                      // arma erguida para trás passa por trás do corpo
    if (p.fio) { const v = l.map(q => q[1]), topo = l.filter(q => q[1] == Math.min(...v)), pe = l.filter(q => q[1] == Math.max(...v)), m = t => [X + Math.min(...t.map(q => q[0])), Y + t[0][1]];
      p.corda = p.corda2 = p.fio; const meio = [k.puxa ? tras[0] : m(topo)[0], hy]; linha([m(topo), meio, m(pe)]); } }
  if (k.risco) for (const d of [-2, 2]) for (let i = 0; i < k.risco; i++) r.push([hx - 1 + i - (d > 0 ? 1 : 0) + 2, hy + d + (d > 0 ? 1 : -1), 'ffffff' + (i < 2 ? '88' : 'dd')]);
  // projéteis
  const reta = {arco: 'e8c98a', besta: 'c8ccd4'}[est];
  if (reta && (k.puxa !== undefined || k.voa)) { const o = k.voa ? 4 + k.voa : est == 'arco' ? tras[0] - hx + 4 : 1; for (let i = -4; i <= 4; i++) r.push([hx + o + i, hy, i == 4 ? 'ffffffff' : i < -2 ? 'd83028ff' : reta + 'ff']); }
  if (est == 'estilingue') { const [x, y] = tras;
    if (k.puxa) { p.corda = p.corda2 = 'e0cfa8ff'; linha([[hx + 5, hy - 9], [x + 1, y - 1]]); linha([[hx + 8, hy - 5], [x + 1, y]]); põe([[0, -1, 'c8c8c8ff'], [1, -1, '9a9a9aff']], x + 1, y); }
    else if (k.voa) põe([[0, 0, 'c8c8c8ff'], [1, 0, '9a9a9aff'], [0, 1, '9a9a9aff'], [1, 1, '6a6a6aff']], hx + k.voa, hy - 6 + (k.voa >> 2)); }
  if (est == 'arremesso' && k.voa) põe(girada(p, p.gira ? 45 - 90 * (passo % 4) : p.solto ? 45 : 0), hx + 3 + k.voa, hy);
  // poeira no chão
  if (k.po) { const cx = hx + Math.round(p.alc * .7), cy = 14 - (k.oy || 0), c = p.id == 'james_seismic_hammer' ? 'ff9a3c' : 'b9ae98';
    for (const d of [-1, 1]) for (let i = 0; i < 3; i++) { r.push([cx + d * (k.po * 3 + i * 2 - 1), cy - (i + k.po) % 3, c + (k.po > 2 ? '88' : 'ff')]); } }
  if (!soco && naFrente) r.push([tras[0], tras[1], cor.pele2 + 'ff']);
  if (!soco && est != 'escudada') r.push([hx, hy, cor.pele + 'ff']);
  return {atras, frente: r};
}
/** todos os quadros do golpe, já repetidos no tempo de 1/24 s */
const quadrosGolpe = p => ESTILO[p.estilo][1].flatMap((k, i) => Array(k.n).fill({...k, passo: i}));
