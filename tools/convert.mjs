// Turns the appendices of docs/PHYCE.md into the mod's data files, so that nothing is retyped by hand.
// Run from the repo: npm install --prefix tools && node tools/convert.mjs
import { parse } from 'acorn';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';

const doc = readFileSync('docs/PHYCE.md', 'utf8'), OUT = 'src/main/resources/data/phyce/';
const after = (heading) => { const a = doc.indexOf('\n' + heading); if (a < 0) throw Error('No ' + heading); return doc.slice(a + 1); };
const write = (name, data) => { mkdirSync(OUT, { recursive: true }); writeFileSync(OUT + name + '.json', JSON.stringify(data, null, '\t') + '\n'); };

// Scripts: for each step, every string a player can see, in source order. {} stands for a value.

const seen = (s) => /[ “’]/.test(s) || /^[A-Z]/.test(s);
const words = (node, out = []) => {
	if (node.type === 'Literal') { if (typeof node.value === 'string' && seen(node.value)) out.push(node.value); return out; }
	if (node.type === 'ImportDeclaration') return out;
	if (node.type === 'TemplateLiteral') { const s = node.quasis.map((q) => q.value.cooked).join('{}'); if (seen(s)) out.push(s); node.expressions.forEach((e) => words(e, out)); return out; }
	Object.values(node).flat().filter((c) => c && typeof c.type === 'string').sort((a, b) => a.start - b.start).forEach((c) => words(c, out));
	return out;
};
const prop = (o, key) => o.properties.find((p) => p.key?.name === key)?.value;
const value = (n) => (n.type === 'ArrayExpression' ? n.elements.map(value) : n.type === 'UnaryExpression' ? -n.argument.value : n.type === 'Identifier' ? undefined : n.value);
const script = (heading) => {
	const part = after(heading), a = part.indexOf('```js\n') + 6, ast = parse(part.slice(a, part.indexOf('\n```', a)), { ecmaVersion: 'latest', sourceType: 'module' });
	const at = ast.body.findIndex((n) => n.type === 'ExportNamedDeclaration' && n.declaration.declarations?.[0].init.type === 'ArrayExpression');
	const list = ast.body[at].declaration.declarations[0].init.elements;
	return {
		shared: ast.body.flatMap((n, i) => (i === at ? [] : words(n))),
		list: list.map((n) => (n.type === 'SpreadElement' ? n.argument.name : {
			title: prop(n, 'title').value, about: prop(n, 'about').value,
			...Object.fromEntries(['hour', 'money', 'clouds', 'at'].filter((k) => prop(n, k) && value(prop(n, k)) !== undefined).map((k) => [k, value(prop(n, k))])),
			steps: prop(n, 'steps').elements.map((e) => words(e)),
		})),
	};
};
const files = { CHAPTERS: script('### A1.'), ERRANDS: script('### A2.'), NIGHTS: script('### A3.'), TICKETS: script('### A4.') }, acts = script('### B1.');
write('story', { shared: Object.fromEntries(Object.entries(files).map(([k, f]) => [k, f.shared])), acts: files.CHAPTERS.list.flatMap((c) => (typeof c === 'string' ? files[c].list : [c])) });
write('dealer', { shared: { ACTS: acts.shared }, acts: acts.list });

// Tables

const cell = (s) => { s = s.trim(); return /^-?\d+(\.\d+)?$/.test(s) ? +s : s; };
const tables = (heading, end) => {
	const part = after(heading), text = part.slice(0, part.indexOf('\n' + end)), out = [];
	for (const block of text.split(/\n(?!\|)/)) {
		const rows = block.split('\n').filter((l) => l.startsWith('|')).map((l) => l.slice(1, l.lastIndexOf('|')).split('|').map(cell));
		if (rows.length > 2) out.push(rows.slice(2).map((r) => Object.fromEntries(rows[0].map((k, i) => [String(k), r[i]]))));
	}
	return { text, out };
};
/** "halo 0.65 molten, trails 0.2 ×0.7" */
const mix = (s) => (s ? s.split(', ').map((e) => { const [, id, n, palette, , speed] = e.match(/^(\w+) (-?[\d.]+)(?: ([a-z]+))?( ×([\d.]+))?$/); return { id, strength: +n, ...(palette && { palette }), ...(speed && { speed: +speed }) }; }) : []);
/** "sway 0.4, up true" */
const body = (s) => Object.fromEntries((s || '').split(', ').filter(Boolean).map((e) => { const [k, v] = e.split(' '); return [k, v === 'true' ? 1 : +v]; }));
const three = (s) => String(s).split(' / ').map(Number);
const hex = (s) => s.match(/#[0-9a-f]{6}/g);

const D1 = tables('### D1.', '### D2.');
write('guns', D1.out[0].map((g) => {
	const [dmg, pellets] = String(g.Damage).split(' × ').map(Number), [climb, side, push] = three(g.Kick), slow = g.Special.match(/slows you to (\d[\d.]*\d)/);
	const flags = g.Special.split('.')[0].replace(/ ?slows you.*/, '').split(/[, ]+/).filter((f) => ['auto', 'scope', 'rocket', 'stun', 'spin', 'lob', 'quiet', 'beam', 'flame'].includes(f));
	return { id: g.Id, name: g.Name, damage: dmg, pellets: pellets || 1, rpm: g['Rounds a minute'], mag: g.Magazine, reload: parseFloat(g['Reload s']), each: String(g['Reload s']).includes('each'), spread: g.Spread, climb, side, push, zoom: g.Zoom, flags, slow: slow ? +slow[1] : 1, text: g.Special.replace(/^[^.]*\d?\.?\d*\. /, ''), modes: g['Fire modes'].split(', '), parts: g.Parts ? g.Parts.split(', ') : [], through: g.Through || 0 };
}));
write('parts', D1.out[1].map((p) => ({ slot: p.Slot, name: p.Part, fits: p.Fits.replace(' only', '').split(', '), effect: p['Example of the effect'] })));
write('items', tables('### D2.', '### D3.').out[0].map((i) => ({ id: i.Id, name: i.Name, kind: i.Kind, details: i.Details, text: i.Text })));
write('substances', tables('### D3.', '### D4.').out[0].map((s) => { const [on, hold, off] = three(s['on / hold / off']); return { id: s.Id, name: s.Name, text: s.Text, on, hold, off, body: body(s.Body), fx: mix(s.fx) }; }));
write('strains', tables('### D4.', '### D5.').out[0].map((s) => ({ id: s.Id, name: s.Name.replace(' (wild)', ''), wild: s.Name.includes('(wild)'), text: s.Text, body: body(s.Body), fx: mix(s.fx) })));
const D5 = tables('### D5.', '### D6.');
write('yarts', {
	heat: D5.text.match(/volts\]: (.*)\./)[1].split('; ').map((h) => { const [name, dose, oil, cloud, volts] = h.split(' / '); return { name, dose: +dose, oil: +oil, cloud: +cloud, volts: parseFloat(volts) }; }),
	shells: D5.text.match(/Shells: (.*?)\./)[1].split(', '), mouthpieces: D5.text.match(/Mouthpieces: (.*?)\./)[1].split(', '), papers: D5.out[0].map((p) => ({ name: p.Paper, text: p.Text, gives: p.Gives, puffs: p.Puffs })),
});
const D6 = tables('### D6.', '### D7.'), pairs = (s) => (s === 'standard' ? {} : Object.fromEntries(s.split(', ').map((e) => { const [k, v] = e.split(' '); return [k, v === 'true' ? true : v === 'false' ? false : isNaN(v) ? v : +v]; })));
const ranges = (s) => Object.fromEntries(s.split(', ').map((e) => { const [, k, a, b] = e.match(/^(\w+) (-?[\d.]+) to (-?[\d.]+)$/); return [k, [+a, +b]]; }));
write('vehicles', {
	vehicles: D6.out[0].map((v) => { const [length, width, height] = v.Size.split(' × ').map(Number); return { id: v.Id, name: v.Name, mass: v.Mass, length, width, height, drive: v.Drive, torque: v.Torque, top: v['Top km/h'], grip: v.Grip, notes: v.Notes ? v.Notes.split(', ') : [], text: v.Text }; }),
	paints: hex(D6.text.match(/Paints: .*/)[0]), tuning: ranges(D6.text.match(/Tuning ranges: (.*?)\. Plus/)[1]), setups: D6.out[1].map((s) => ({ name: s.Setup, changes: pairs(s.Changes) })),
	crash: pairs(D6.text.match(/Crash settings start at: (.*?)\. Ranges/)[1]), crashRanges: ranges(D6.text.match(/Ranges: (soft.*?)\. Presets/)[1]), crashes: D6.out[2].map((s) => ({ name: s.Preset, changes: pairs(s.Changes) })), explosions: pairs(D6.text.match(/Explosions start at: (.*)\./)[1]),
});
const D7 = tables('### D7.', '### D8.').text, D8 = tables('### D8.', '### D9.').text;
const sale = (s) => s.split(', ').map((e) => { const [, name, price, n] = e.match(/^(.*) \$(\d+)(?: for (\d+))?$/); return { name, price: +price, n: +(n || 1) }; });
const pos = (s) => [...s.matchAll(/\((-?[\d.]+), (-?[\d.]+)\)/g)].map((m) => [+m[1], +m[2]]);
/** "a, b (1, 2)": yarts have commas in their names. */
const goods = (s) => sale(s.replace(/(Yart), (box|pen)/g, '$1\u0001$2')).map((g) => ({ ...g, name: g.name.replace('\u0001', ', ') }));
write('shops', {
	shops: [...D7.matchAll(/\*\*(corner|liquor|wok)\*\* \((.*?), sign (#\w+)\):\n((?:- .*\n?)+)/g)].map(([, id, signs, color, lines]) => ({ id, signs: signs.split(' / '), color, shelves: lines.trim().split('\n').map((l) => { const [, name, rest] = l.match(/^- (.*?): (.*)$/); return { name, goods: goods(rest) }; }), doors: pos(D8.match(new RegExp(`\\*\\*${id}\\*\\*((?: \\([^)]*\\))+)`))[1]) })),
	dealers: { names: D7.match(/Names: (.*)\./)[1].split(', '), nineOf: goods(D7.match(/9 of these: (.*?)\. And/)[1]), threeOf: goods(D7.match(/3 of these: (.*?)\. And/)[1]), carts: 5, cartPrice: 14 },
});
write('places', {
	landmarks: [...D8.match(/Landmarks \(x, z\): (.*)/)[1].matchAll(/([A-Z][\w ]+) \((-?\d+), (-?\d+)\)/g)].filter((m) => !m[1].startsWith('Top')).map((m) => ({ name: m[1], x: +m[2], z: +m[3] })),
	gangs: [...D8.matchAll(/([A-Z][\w ]+) (#\w{6}), turf centre \((-?\d+), (-?\d+)\), carries ([\w, ]+)\./g)].map((m) => ({ name: m[1], color: m[2], x: +m[3], z: +m[4], carries: m[5].split(', ') })),
	weather: D8.match(/Weather: (.*?)\./)[1].split(', '), skies: [...D8.match(/Sky moods: (.*)/)[1].matchAll(/([A-Z][\w ]+) \((\w+), (#\w+), ([\d.]+)\)/g)].map((m) => ({ id: m[2], name: m[1], color: m[3], strength: +m[4] })),
});
const D9 = tables('### D9.', '### D10.');
write('effects', {
	effects: D9.out[0].map((e) => ({ id: e.Id, name: e.Name, group: e.Group, stage: e.Stage, text: e['What it does'] })),
	styles: D9.text.match(/Styles: (.*?)\./)[1].split(', '), blends: D9.text.match(/Blends: (.*?)\./)[1].split(', '),
	palettes: D9.text.match(/Palettes: (.*)\./)[1].split('; ').map((p) => ({ id: p.match(/\((\w+)\)/)[1], name: p.split(' (')[0], colors: hex(p) })),
	presets: D9.out[1].map((p) => ({ name: p.Name, text: p.Text, fx: mix(p['Effects on']) })),
});
const D10 = tables('### D10.', '### D11.');
write('woods', {
	woods: D10.out[0].map((w) => { const [tint, sky] = w['Sky tint'].split(' '); return { name: w.Name, plants: Object.fromEntries(w['What grows'].split(', ').filter((p) => /^\w+ \d+$/.test(p)).map((p) => [p.split(' ')[0], +p.split(' ')[1]])), ribs: w['What grows'].includes('giant ribs'), dense: w['Plants a cell'], hour: w.Hour, tint, sky: +sky, fog: w.Fog, ground: w.Ground, glow: w.Glow, line: w.Line }; }),
	lines: D10.text.match(/Lines you hear while walking: (.*)/)[1].match(/“[^”]*”/g).map((l) => l.slice(1, -1)), voices: [...D10.text.matchAll(/\(\d\) ([^;]*?)(?:;|\.\n)/g)].map((m) => mix(m[1])),
});
const D11 = tables('### D11.', '## Appendix E').text, start = (re) => pairs(D11.match(re)[1]);
write('settings', {
	keys: D11.match(/Keys: (.*)\./)[1].split('; ').map((k) => { const i = k.lastIndexOf(': '); return { name: k.slice(0, i), key: k.slice(i + 2) }; }),
	hacks: start(/Hacks start at: (.*?)\. Ranges/), hackRanges: ranges(D11.match(/Ranges: (range.*?)\.\n/)[1]), dev: start(/Dev menu switches start at: (.*?)\.\n/), gunFeel: start(/Gun feel starts at: (.*?)\. Ranges/), gunFeelRanges: ranges(D11.match(/Ranges: (recoil.*?)\.\n/)[1]),
	gore: start(/Blood and gore starts at: (.*?)\. Ranges/), goreRanges: ranges(D11.match(/Ranges: (blood.*?)\. Presets/)[1]), gorePresets: Object.fromEntries([...D11.matchAll(/(None|Light|Realistic|Brutal|Ridiculous|Paint) \{(.*?)\}/g)].map((m) => [m[1], m[2] ? pairs(m[2]) : {}])),
	graphics: D11.match(/Graphics presets: (.*?)\./)[1].split(', '), high: start(/What High switches: (.*?)\.\n/), sounds: [...D11.match(/tied to the hallucination: (.*)\./)[1].matchAll(/([A-Z][\w ]+) \((.*?)\)/g)].map((m) => ({ name: m[1], text: m[2] })),
});

// The shaders know an effect by its place in the list.
const GLSL = 'src/main/resources/assets/phyce/shaders/include/'; mkdirSync(GLSL, { recursive: true });
writeFileSync(GLSL + 'effects.glsl', '// Made by tools/convert.mjs.\n' + D9.out[0].map((e, i) => `#define FX_${e.Id.toUpperCase()} ${i}\n`).join(''));
