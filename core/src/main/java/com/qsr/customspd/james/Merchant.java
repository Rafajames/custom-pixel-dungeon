package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.actors.mobs.npcs.Shopkeeper;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfTransmutation;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Mercador viajante: aparece a cada 10 andares com três itens raros; em 5 dessas visitas, um Ankh. */
public class Merchant extends NPC {

	{
		spriteClass = MerchantSprite.Wanderer.class;
		properties.add(Property.IMMOVABLE);
	}

	private ArrayList<Item> stock = new ArrayList<>();
	/** itens exclusivos do mercador (marcados na janela) */
	private ArrayList<Item> special = new ArrayList<>();
	/** 0 Andarilho, 1 Caravaneiro, 2 Mercador Errante (épico), 3 Grão-Mercador (lendário) */
	private int tier = 0;

	private static final String[] NAMES = {Tr.n("Wayfarer"), Tr.n("Caravaner"), Tr.n("Wandering Merchant"), Tr.n("Grand Merchant")};

	static int tierFor(int depth) {
		return depth <= 25 ? 0 : depth <= 60 ? 1 : depth <= 100 ? 2 : 3;
	}

	@Override
	public com.qsr.customspd.sprites.CharSprite sprite() {
		switch (tier) {
			case 1: return new MerchantSprite.Caravan();
			case 2: return new MerchantSprite.Errant();
			case 3: return new MerchantSprite.Grand();
			default: return new MerchantSprite.Wanderer();
		}
	}

	@Override public String name() { return Tr.t(NAMES[tier]) + Tr.t(" (traveling merchant)"); }
	@Override public String description() { return Tr.t("Roams the dungeon selling things the shops don't have."); }
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	/** mercador que mora num povoado (Towns): faixa fixa, estoque montado uma vez */
	public static Merchant resident(int tier) {
		Merchant m = new Merchant();
		m.tier = tier;
		m.fill();
		return m;
	}

	public static boolean here(String level) {
		return Floors.common(level) && Floors.number(level) % 10 == 5;
	}

	/** só 10 Ankhs à venda no jogo todo (James, 26/12): 5 nas lojas fixas (aldeia, 28, 53, 79 e 106) e 5 aqui, nos intervalos entre elas */
	private static final int[] ANKHS = {15, 45, 65, 95, 125};

	public static boolean ankhHere(String level) {
		int n = Floors.number(level);
		for (int a : ANKHS) if (a == n) return here(level);
		return false;
	}

	/** lojas montadas pelo mapa (como a da aldeia): os itens do chão passam para a janela do mercador */
	public static void shopStock(Level level) {
		for (Mob mob : level.mobs) {
			if (!(mob instanceof Shopkeeper) || !((Shopkeeper) mob).stock.isEmpty()) continue;
			for (com.qsr.customspd.items.Heap h : level.heaps.valueList()) {
				if (h.type != com.qsr.customspd.items.Heap.Type.FOR_SALE) continue;
				((Shopkeeper) mob).stock.addAll(h.items);
				h.destroy();
			}
			//loja da vila: frutas e tortas de fruta (o mercador viajante não vende)
			Comidas.addVillageFood(((Shopkeeper) mob).stock);
			return;
		}
	}

	public static void ensure(Level level, int heroPos) {
		if (!here(Dungeon.levelName)) return;
		for (Mob mob : level.mobs) if (mob instanceof Merchant) return;
		ArrayList<Integer> cells = new ArrayList<>();
		int w = level.width();
		for (int cell = w + 1; cell < level.length() - w - 1; cell++) {
			if (cell != heroPos && Priestess.open(level, cell)) cells.add(cell);
		}
		if (cells.isEmpty()) return;
		//o mais perto possível da entrada
		int best = cells.get(0);
		for (int c : cells) if (level.distance(c, heroPos) >= 2 && level.distance(c, heroPos) < level.distance(best, heroPos)) best = c;
		Merchant m = new Merchant();
		m.pos = best;
		m.tier = tierFor(Floors.number(Dungeon.levelName));
		m.fill();
		level.mobs.add(m);
		GLog.p(Tr.t("A traveling merchant is on this floor."));
	}

	private void fill() {
		if (ankhHere(Dungeon.levelName)) stock.add(new com.qsr.customspd.items.Ankh());
		//equipamentos: melhores a cada faixa de andar
		int plus = 2 + tier;
		Generator.Category gear = Random.Int(2) == 0 ? Generator.Category.WEAPON : Generator.Category.ARMOR;
		Generator.Category magic = Random.Int(2) == 0 ? Generator.Category.RING : Generator.Category.WAND;
		for (Generator.Category c : new Generator.Category[]{gear, magic}) {
			Item item = Generator.randomUsingDefaults(c);
			item.cursed = false;
			Rarity.plain(item);
			for (int i = 0; i < plus; i++) item.upgrade();
			if (tier >= 2 && item instanceof Staves.Base) item.rarity = item.giftRarity = tier;
			item.identify(false);
			stock.add(item);
		}
		//comida: o mercador sempre tem duas rações (as lojas fixas só existem até o andar 21)
		stock.add(new com.qsr.customspd.items.food.Food());
		stock.add(new com.qsr.customspd.items.food.Food());
		//comidas do Shattered: um bolo ou torta, a comida da festa (só nas datas) e a ração de suprimento
		com.qsr.customspd.james.Comidas.addTreats(stock);
		stock.add(new com.qsr.customspd.james.Comidas.SupplyRation());
		//exclusivos: alguns por visita, um de cada
		ArrayList<Item> pool = new ArrayList<>();
		pool.add(new Fragments(Random.Int(Fragments.KINDS)).quantity(10));
		pool.add(new com.qsr.customspd.items.potions.elixirs.ElixirOfMight());
		pool.add(new com.qsr.customspd.items.scrolls.ScrollOfUpgrade().identify(false));
		pool.add(new Arrows(10));
		pool.add(new Slingshot());
		//novo-item: mercador (não apague esta linha)
		java.util.Collections.shuffle(pool, new java.util.Random(Random.Long()));
		for (int i = 0; i < 3 + Math.min(1, tier); i++) special.add(pool.get(i));
		//Runa de Afiar: rara no mercador (1 em 5 visitas); fora isso só cai dos chefes de região
		if (Random.Int(5) == 0) special.add(new SharpenRune());
	}

	private static int base(Item item) {
		if (item instanceof SharpenRune) return 400;
		if (item instanceof Fragments) return 175;
		if (item instanceof com.qsr.customspd.items.potions.elixirs.ElixirOfMight) return 450;
		if (item instanceof com.qsr.customspd.items.scrolls.ScrollOfUpgrade) return 300; //era 600, com os 10 fragmentos que valem um pergaminho por 175 na mesma janela
		if (item instanceof Arrows) return 15 * item.quantity();
		if (item instanceof com.qsr.customspd.items.Ankh) return 500;
		return Math.max(150, item.value() * 5);
	}

	/** pego roubando: some com as mercadorias */
	public void flee() {
		yell(Tr.t("Thief! I'm never coming back here!"));
		destroy();
		if (sprite != null) {
			sprite.killAndErase();
			com.qsr.customspd.effects.CellEmitter.get(pos).burst(com.qsr.customspd.effects.particles.ElmoParticle.FACTORY, 6);
		}
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		final Merchant self = this;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndShop(new WndShop.Shop() {
					@Override public String title() { return Tr.t(NAMES[tier]); }
					@Override public com.watabou.noosa.Image icon() { return self.sprite(); }
					@Override public void sell() { Shopkeeper.sell(); }
					@Override public void caught() { self.flee(); }
					@Override public ArrayList<WndShop.Entry> entries() {
						ArrayList<WndShop.Entry> list = new ArrayList<>();
						for (final Item item : new ArrayList<>(special)) {
							list.add(new WndShop.Entry(item, WndShop.scale(base(item)), true, () -> special.remove(item)));
						}
						for (final Item item : new ArrayList<>(stock)) {
							list.add(new WndShop.Entry(item, WndShop.scale(base(item)), false, () -> stock.remove(item)));
						}
						return list;
					}
				}, 0, -1));
			}
		});
		return true;
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("stock", stock);
		b.put("special", special);
		b.put("tier", tier);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		stock = new ArrayList<>();
		for (Bundlable i : b.getCollection("stock")) stock.add((Item) i);
		special = new ArrayList<>();
		if (b.contains("special")) for (Bundlable i : b.getCollection("special")) special.add((Item) i);
		tier = b.getInt("tier");
	}
}
