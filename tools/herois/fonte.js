// Lê os golpes de tools/visualizador (golpes.js) e o desenho de cada item; devolve golpes.json para golpes.py.
// Sem nada: lista os itens. node fonte.js ICONES.json SAIDA.json   (gera.py chama sozinho)
const fs = require('fs'), path = require('path'), d = path.join(__dirname, '../visualizador/');
(0, eval)(fs.readFileSync(d + 'esqueleto.js', 'utf8') + '\n' + fs.readFileSync(d + 'golpes.js', 'utf8') + '\n;globalThis.X={prepara,girada,miudo,ARMAS,ESCOLA,LUVAS,daEscola,quadrosCombo};');
if (!process.argv[2]) { console.log(X.ARMAS.map(a => a.id).join(' ')); process.exit(); }
const ic = JSON.parse(fs.readFileSync(process.argv[2])), itens = {};
for (const a of X.ARMAS) itens[a.id] = X.prepara(a, ic[a.id]);
itens.punho = {...itens.gloves, id: 'punho', nu: true};
for (const e in X.ESCOLA) for (const l of X.LUVAS) { const v = X.daEscola(itens[l], e); itens[v.id] = v; }
const junta = l => { const o = []; for (const k of l) { const u = o[o.length - 1]; if (u && u.passo == k.passo) u.dura++; else o.push({...k, dura: 1}); } return o; };
const c6 = l => l.map(([x, y, c]) => [x, y, c.slice(0, 6)]), o = {};
for (const it of Object.values(itens)) {                // as mesmas cinco partes de exporta.js: o golpe simples e os outros quatro do combo
  const partes = [junta(X.quadrosCombo(it, 0))], c5 = junta(X.quadrosCombo(it, 5)), fim = c5[c5.length - 1], r = {};
  for (let g = 2; g <= 5; g++) partes.push([...c5.filter(k => k.golpe == g), fim]);
  for (const g of [-135, -90, -45, 0, 45, 90, 135, 180]) r[g] = c6(X.girada(it, g));
  const {P, mapa, cheio, golpes, ...resto} = it;
  o[it.id] = {...resto, partes, r, P: c6(P), miudo: c6(X.miudo(it)), cores: it.cores.map(c => c.slice(0, 6))};
}
fs.writeFileSync(process.argv[3], JSON.stringify(o));
