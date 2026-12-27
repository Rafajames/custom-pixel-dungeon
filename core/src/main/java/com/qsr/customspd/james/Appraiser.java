package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.stones.StoneOfBlink;
import com.qsr.customspd.items.weapon.missiles.darts.Dart;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ShopkeeperSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Avaliador (pedido do James, 26/12): loja na vila que compra e vende itens com preços próprios.
 * Compra por 1,25 vez o valor e vende por 3 vezes (com o aumento da região).
 * Avaliação em duas etapas:
 * - 1ª (50 ouro): mostra o item e o nível, nunca o grau. Se houver uma opção oculta, avisa.
 * - 2ª (150 ouro): descobre o grau dos raros ou acima. Item comum às vezes não tem nada: aí dá um brinde.
 * Item já conhecido pelo uso também pode passar pela 1ª: ela libera a explicação do dano na ficha.
 * O aviso é igual para item raro e comum (comum às vezes dá alarme falso), para não entregar a resposta.
 */
public class Appraiser extends NPC {

	{
		spriteClass = ShopkeeperSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	/** o que o avaliador paga pelo item (sobre o valor base, sem o aumento da região) */
	public static int buyPrice(Item item) {
		return Math.round(item.value() * 1.25f);
	}

	/** o que o avaliador cobra pelo item */
	public static int sellPrice(Item item) {
		return WndShop.scale(item.value() * 3);
	}

	/** 1ª avaliação (ouro, com o aumento da região) */
	public static int appraisalCost() {
		return WndShop.scale(50);
	}

	/** 2ª avaliação, a que descobre o grau */
	public static int deepCost() {
		return WndShop.scale(150);
	}

	private ArrayList<Item> stock = new ArrayList<>();

	/** itens à venda (a prévia mostra a janela da loja) */
	public ArrayList<Item> stockList() { return stock; }

	/** o avaliador de um andar: três equipamentos já identificados à venda */
	public static Appraiser resident() {
		Appraiser a = new Appraiser();
		Generator.Category[] cats = {Generator.Category.WEAPON, Generator.Category.ARMOR, Generator.Category.WAND};
		for (Generator.Category c : cats) {
			Item item = Generator.randomUsingDefaults(c);
			if (item == null) continue;
			Rarity.plain(item);
			item.identify();
			item.studied = true;
			a.stock.add(item);
		}
		return a;
	}

	/** 1ª avaliação: mostra o tipo e o nível, nunca o grau. Devolve true se há opção oculta (avisa). */
	public static boolean firstAppraisal(Item item) {
		item.studied = true;
		//já conhecido pelo uso: só faltava a explicação do dano
		if (item.isIdentified() && Rarity.known(item)) return false;
		//poção, pergaminho, anel e arremesso não têm grau: a 1ª já identifica tudo
		if (!Rarity.gradable(item)) {
			item.identify();
			return false;
		}
		if (item instanceof Wand) ((Wand) item).curChargeKnown = true;
		item.levelKnown = true;
		item.cursedKnown = true;
		//raro ou acima sempre tem; comum às vezes dá alarme falso (sorteado uma vez por item)
		if (item.hint < 0) item.hint = (item.rarity >= 1 || Random.Int(4) == 0) ? 1 : 0;
		return item.hint == 1;
	}

	/** 2ª avaliação: revela o grau dos raros ou acima; no comum sem nada, um brinde. Devolve true se revelou. */
	public static boolean deepAppraisal(Item item, Hero hero) {
		//raro ou acima sempre revela (para não jogar fora uma arma boa); o erro fica só no item comum
		boolean revealed = item.rarity >= 1;
		item.hint = 2;
		if (revealed) item.gradeKnown = true;
		else reward(hero);
		return revealed;
	}

	/** brinde simples de quem não achou nada: poção, runa ou dardos fracos */
	static void reward(Hero hero) {
		Item prize;
		switch (Random.Int(3)) {
			case 0: prize = new PotionOfHealing(); break;
			case 1: prize = new StoneOfBlink(); break;
			default: prize = new Dart().quantity(3); break;
		}
		if (!prize.collect()) Dungeon.level.drop(prize, hero.pos).sprite.drop();
		GLog.i(Tr.t("A small gift, to make up for it: ") + prize.name() + ".");
	}

	/** pergunta se o jogador quer pagar a 2ª avaliação (mesmo aviso para qualquer item) */
	public static void askDeep(final Item item) {
		final int cost = deepCost();
		GameScene.show(new WndOptions(Tr.t("Appraiser"),
				Tr.t("I see a hidden option on this item. Want me to dig deeper? It costs more."),
				Tr.t("Pay for a deeper look") + ": " + cost, Tr.t("Not now")) {
			@Override
			protected void onSelect(int index) {
				if (index != 0) return;
				if (Dungeon.gold < cost) {
					GLog.w(Tr.t("Not enough gold."));
					return;
				}
				Dungeon.gold -= cost;
				boolean revealed = deepAppraisal(item, Dungeon.hero);
				if (revealed) GLog.p(Tr.t("The appraiser found: ") + Rarity.nameOf(item.rarity) + "!");
				else GLog.i(Tr.t("Nothing special here."));
			}
		});
	}

	@Override public String name() { return Tr.t("Appraiser"); }
	@Override public String description() { return Tr.t("Identifies your items for gold, and buys and sells them at its own prices."); }
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(name(), Tr.t("What do you need?"),
						Tr.t("Appraise an item"), Tr.t("Buy"), Tr.t("Sell"), Tr.t("Nothing")) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) appraise();
						else if (index == 1) buy();
						else if (index == 2) sell();
					}
				});
			}
		});
		return true;
	}

	private void appraise() {
		final int cost = appraisalCost();
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Appraise what?") + " (" + cost + Tr.t(" gold") + ")"; }
			@Override public boolean itemSelectable(Item item) {
				return !item.isIdentified() || Rarity.hidden(item) || Forja.canStudy(item);
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				if (item.studied && Rarity.hidden(item)) { //já passou pela 1ª: vai à 2ª
					askDeep(item);
					return;
				}
				if (Dungeon.gold < cost) {
					GLog.w(Tr.t("Not enough gold."));
					return;
				}
				Dungeon.gold -= cost;
				boolean known = item.isIdentified();
				boolean hint = firstAppraisal(item);
				Item.updateQuickslot();
				GLog.p((known ? Tr.t("The appraiser explained: ") : Tr.t("The appraiser identified: ")) + item.title());
				if (hint) askDeep(item);
			}
		});
	}

	private void sell() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Sell what?"); }
			@Override public boolean itemSelectable(Item item) {
				return item.isIdentified() && item.value() > 0 && !item.unique && !item.isEquipped(Dungeon.hero);
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				Hero hero = Dungeon.hero;
				int price = buyPrice(item);
				item.detachAll(hero.belongings.backpack);
				new Gold(price).doPickUp(hero);
				GLog.i(Tr.t("Sold for ") + price + Tr.t(" gold."));
			}
		});
	}

	private void buy() {
		final Appraiser self = this;
		GameScene.show(new WndShop(new WndShop.Shop() {
			@Override public String title() { return Tr.t("Appraiser"); }
			@Override public com.watabou.noosa.Image icon() { return self.sprite(); }
			@Override public void sell() { self.sell(); }
			@Override public void caught() {}
			@Override public ArrayList<WndShop.Entry> entries() {
				ArrayList<WndShop.Entry> list = new ArrayList<>();
				for (final Item item : new ArrayList<>(stock)) {
					list.add(new WndShop.Entry(item, sellPrice(item), false, () -> stock.remove(item)));
				}
				return list;
			}
		}, 0, -1));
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
