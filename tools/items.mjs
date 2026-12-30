// Writes the item definitions, flat item models and block states of everything in the catalog.
// Run after changing Catalog.java:  tools/test-core.sh && java -cp build/core:src/main/resources:<gson.jar> dev.phyce.core.Catalog | node tools/items.mjs
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';

const root = new URL('../src/main/resources/assets/phyce/', import.meta.url).pathname;
const entries = readFileSync(0, 'utf8').trim().split('\n').map((l) => l.split('\t'));
const put = (path, o) => { mkdirSync(root + path.replace(/[^/]*$/, ''), { recursive: true }); writeFileSync(root + path, JSON.stringify(o, null, '\t') + '\n'); };
const flat = (icon) => ({ type: 'minecraft:model', model: `phyce:item/${icon}` });

const items = new Map();
for (const [item, variant, kind, icon, mesh] of entries) {
	if (kind === 'block') continue; // tools/blocks.py
	if (!items.has(item)) items.set(item, { kind, icon, mesh, kinds: [] });
	const it = items.get(item);
	if (icon !== it.icon) it.kinds.push([variant, icon]);
	put(`models/item/${icon}.json`, { parent: 'minecraft:item/generated', textures: { layer0: `phyce:item/${icon}` } });
}
for (const [item, it] of items) {
	const picture = it.kinds.length ? { type: 'minecraft:select', property: 'minecraft:component', component: 'phyce:variant', cases: it.kinds.map(([v, icon]) => ({ when: v, model: flat(icon) })), fallback: flat(it.icon) } : flat(it.icon);
	put(`items/${item}.json`, { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: 'gui', model: picture }], fallback: ['person', 'sign'].includes(it.kind) ? picture : { type: 'minecraft:special', base: `phyce:item/mesh`, model: { type: 'phyce:mesh' } } }, hand_animation_on_swap: true });
	if (['furniture', 'street', 'plant', 'sign'].includes(it.kind)) put(`blockstates/${item}.json`, { variants: { '': { model: 'phyce:block/nothing' } } });
}
put('models/item/mesh.json', { gui_light: 'side', textures: { particle: 'phyce:item/street/cone' } });
put('models/block/nothing.json', { textures: { particle: 'minecraft:block/gray_concrete' } });
