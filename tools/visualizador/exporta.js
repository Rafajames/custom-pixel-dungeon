// Leva os golpes da página para o jogo: node tools/visualizador/exporta.js PAGINA.html (feita por monta.py)
// Grava em core/src/main/assets/strikes/: ARMA.bin (quadros da arma, dos braços e do rastro) e HEROI.png (corpo sem braços, em cada pose e armadura).
// Quem lê: james/Strike.java. Os números daqui (CW, CH, CX, CY, POR) têm de ser os mesmos de lá.
const {chromium} = require('playwright'), fs = require('fs'), path = require('path');
const SAIDA = path.join(__dirname, '../../core/src/main/assets/strikes');
(async () => {
  const b = await chromium.launch(), p = await b.newPage();
  p.on('pageerror', e => { throw e; });
  await p.goto('file://' + path.resolve(process.argv[2]));
  await p.waitForFunction(() => window.teste);
  const r = await p.evaluate(() => {
    const T = teste, CW = 32, CH = 24, CX = 8, CY = 5, POR = 16;
    const COR = {manga: 'M00000', sombra: 'M00001', pele: 'M00002', pele2: 'M00003'}, poses = new Map, armas = {}, corta = new Set;
    const itens = {...T.itens}; itens.punho = {...T.itens.gloves, id: 'punho', nu: true};
    for (const e in T.ESCOLA) for (const l of T.LUVAS) { const v = T.daEscola(itens[l], e); itens[v.id] = v; }     // o Lutador tem golpes próprios (Strike.java)
    const INC = {'-2': -1, '-1': 0, 0: 0, 1: 1, 2: 2, 3: 0};
    for (const it0 of Object.values(itens)) {
      const it = {...it0, semTiro: true}, tudo = T.quadrosCombo(it, 0), junta = l => { const o = []; for (const k of l) { const u = o[o.length - 1]; if (u && u.passo == k.passo) u.dura++; else o.push({...k, dura: 1}); } return o; };
      const partes = [junta(tudo)], c5 = junta(T.quadrosCombo(it, 5)), fim = c5[c5.length - 1];
      for (let g = 2; g <= 5; g++) partes.push([...c5.filter(k => k.golpe == g), fim]);
      const pal = [], B = [1, partes.length], s8 = v => { if (v < -128 || v > 127) throw Error('longe demais ' + it.id); return v & 255; };
      const cor = c => { if (c[0] == 'M') return +c[5]; let i = pal.indexOf(c); if (i < 0) i = pal.push(c) - 1; if (i > 250) throw Error('cores demais'); return i + 4; };
      for (const q of partes) { B.push(q.length); q.forEach((k, i) => {
        const L = k.L ?? INC[k.v], pose = JSON.stringify([k.v, k.dy || 0, k.pe, L]); if (!poses.has(pose)) poses.set(pose, poses.size);
        const g = T.golpe(it, k, {cor: COR, L, dy: k.dy || 0}, i), n = poses.get(pose);
        B.push(n >> 8, n & 255, k.dura, s8(k.ox || 0), s8(k.oy || 0), (k.acerta ? 1 : 0) | (k.treme ? 2 : 0) | (k.voa ? 4 : 0));
        for (const l of [g.atras, g.frente]) { const m = new Map; for (const [x, y, c] of l) { const h = x + ',' + y, a = c.slice(6) == 'ff'; if (a) { m.delete(h); m.set(h, [[x, y, c]]); } else (m.get(h) || m.set(h, []).get(h)).push([x, y, c]); }
          const f = [...m.values()].flat(); B.push(f.length >> 8, f.length & 255); for (const [x, y, c] of f) B.push(s8(x), s8(y), cor(c)); }
      }); }
      B.push(pal.length); for (const c of pal) for (let i = 0; i < 8; i += 2) B.push(parseInt(c.slice(i, i + 2), 16));
      armas[it.id] = B;
    }
    const lp = [...poses.keys()].map(k => { const [v, dy, pe, L] = JSON.parse(k); return {v, dy, pe, L}; }), herois = {};
    for (const h of T.ROUPAS.filter(h => !h.soFolha)) {
      const c = document.createElement('canvas'); c.width = POR * CW; c.height = Math.ceil(lp.length * 8 / POR) * CH + 1; const x = c.getContext('2d');
      for (let t = 0; t < 8; t++) lp.forEach((k, i) => { const n = t * lp.length + i, X = n % POR * CW, Y = (n / POR | 0) * CH;
        const q = T.corpoGolpe(k, {cabeca: h, roupa: h, nivel: t, arma: false, ajuste: null});
        for (const [a, b, cc] of q.corpo) { if (a < -CX || a >= CW - CX || b < -CY || b >= CH - CY) { corta.add(h.id + ' ' + a + ',' + b); continue; } x.fillStyle = '#' + cc; x.fillRect(X + a + CX, Y + b + CY, 1, 1); }
        if (!i) ['manga', 'sombra', 'pele', 'pele2'].forEach((m, j) => { x.fillStyle = '#' + q.cor[m]; x.fillRect(t * 4 + j, c.height - 1, 1, 1); }); });
      x.fillStyle = '#' + lp.length.toString(16).padStart(6, '0'); x.fillRect(32, c.height - 1, 1, 1);      // quantas poses por armadura
      herois[h.folha] = c.toDataURL();
    }
    return {armas, herois, poses: lp.length, corta: [...corta]};
  });
  fs.mkdirSync(SAIDA, {recursive: true}); let t = 0;
  for (const [k, v] of Object.entries(r.armas)) { fs.writeFileSync(path.join(SAIDA, k + '.bin'), Buffer.from(v)); t += v.length; }
  for (const [k, v] of Object.entries(r.herois)) { const f = Buffer.from(v.split(',')[1], 'base64'); fs.writeFileSync(path.join(SAIDA, k + '.png'), f); t += f.length; }
  console.log(Object.keys(r.armas).length, 'armas,', Object.keys(r.herois).length, 'heróis,', r.poses, 'poses,', t >> 10, 'KB; pontos cortados:', r.corta.length, r.corta.slice(0, 5));
  await b.close();
})();
