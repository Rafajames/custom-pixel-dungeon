package com.qsr.customspd.james;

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

/** Mercador viajante: aparece a cada 10 andares com três itens raros. */
public class Merchant extends NPC {

	{
		spriteClass = FixedSprite.MerchantSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	private ArrayList<Item> stock = new ArrayList<>();

	@Override public String name() { return "Mercador Viajante"; }
	@Override public String description() { return "Anda pela masmorra vendendo coisas que as lojas não têm."; }
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	public static boolean here(String level) {
		return Floors.common(level) && Floors.number(level) % 10 == 5;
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
		m.fill();
		level.mobs.add(m);
		GLog.p("Um mercador viajante está neste andar.");
	}

	private void fill() {
		Generator.Category gear = Random.Int(2) == 0 ? Generator.Category.WEAPON : Generator.Category.ARMOR;
		Generator.Category magic = Random.Int(2) == 0 ? Generator.Category.RING : Generator.Category.WAND;
		for (Generator.Category c : new Generator.Category[]{gear, magic}) {
			Item item = Generator.randomUsingDefaults(c);
			item.cursed = false;
			item.upgrade();
			item.upgrade();
			item.identify(false);
			stock.add(item);
		}
		stock.add(Random.Int(4) == 0 ? new SharpenRune() : new ScrollOfTransmutation().identify(false));
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		final Hero hero = Dungeon.hero;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() { shop(hero); }
		});
		return true;
	}

	private int price(Item item) {
		return Math.max(300, Shopkeeper.sellPrice(item));
	}

	private void shop(final Hero hero) {
		if (stock.isEmpty()) {
			GLog.i("O mercador não tem mais nada para vender.");
			return;
		}
		String[] options = new String[stock.size() + 1];
		for (int i = 0; i < stock.size(); i++) options[i] = stock.get(i).title() + " - " + price(stock.get(i)) + " ouro";
		options[stock.size()] = "Sair";
		GameScene.show(new WndOptions("Mercador Viajante", "Seu ouro: " + Dungeon.gold, options) {
			@Override
			protected void onSelect(int index) {
				if (index >= stock.size()) return;
				Item item = stock.get(index);
				if (Dungeon.gold < price(item)) {
					GLog.w("Ouro insuficiente.");
					shop(hero);
					return;
				}
				Dungeon.gold -= price(item);
				stock.remove(index);
				if (!item.collect()) Dungeon.level.drop(item, hero.pos).sprite.drop();
				GLog.p("Você comprou: " + item.title());
				Item.updateQuickslot();
				if (!stock.isEmpty()) shop(hero);
			}
		});
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("stock", stock);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		stock = new ArrayList<>();
		for (Bundlable i : b.getCollection("stock")) stock.add((Item) i);
	}
}
