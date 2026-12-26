package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

/** Bancada ao lado do caldeirão de alquimia: desmonta itens em fragmentos. */
public class SalvageBench extends NPC {

	{
		spriteClass = BenchSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	@Override public String name() { return Tr.t("Dismantling Bench"); }
	@Override public String description() {
		return Tr.t("Tap to dismantle items you don't use, or to open the forge. Fragments pay for the forge (raising the grade of weapons, armor and wands); ") + Fragments.PER_SCROLL + Tr.t(" of them can be traded for a Scroll of Upgrade.");
	}
	@Override public int defenseSkill( Char enemy ) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage( int dmg, Object src ) {}
	@Override public boolean add( Buff buff ) { return false; }
	@Override public boolean reset() { return true; }

	/** coloca a bancada ao lado do caldeirão, se o andar tiver um e ainda não tiver bancada */
	public static void ensure( Level level, int heroPos ) {
		for (Mob mob : level.mobs) {
			if (mob instanceof SalvageBench) return;
		}
		for (int cell = 0; cell < level.length(); cell++) {
			if (level.map[cell] != Terrain.ALCHEMY) continue;
			for (int step : PathFinder.NEIGHBOURS8) {
				int spot = cell + step;
				if (free(level, spot, heroPos)) {
					SalvageBench bench = new SalvageBench();
					bench.pos = spot;
					level.mobs.add(bench);
					return;
				}
			}
		}
	}

	private static boolean free( Level level, int spot, int heroPos ) {
		if (spot < 0 || spot >= level.length() || spot == heroPos) return false;
		if (!level.passable[spot] || level.solid[spot] || level.map[spot] == Terrain.ALCHEMY) return false;
		if (level.findMob(spot) != null || level.heaps.get(spot) != null) return false;
		//não pode tapar uma porta
		for (int step : PathFinder.NEIGHBOURS9) {
			int near = spot + step;
			if (near < 0 || near >= level.length()) return false;
			int terrain = level.map[near];
			if (terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR
					|| terrain == Terrain.LOCKED_DOOR || terrain == Terrain.SECRET_DOOR) return false;
		}
		return true;
	}

	public static boolean canSalvage( Item item ) {
		//qualquer armadura, até as especiais, menos a vestida e a lendária
		//armadura só desmonta depois de identificada: a recusa não revela o grau (como a Forja)
		if (item instanceof Armor) return !item.isEquipped(Dungeon.hero) && item.isIdentified() && item.rarity < Rarity.MAX;
		return (item instanceof Weapon || item instanceof Armor || item instanceof Wand || item instanceof Ring)
				&& !item.unique && !item.isEquipped(Dungeon.hero);
	}

	/** quantos fragmentos o item rende; cada nível de melhoria devolve metade de um pergaminho */
	public static int value( Item item ) {
		int base = 1;
		if (item instanceof MissileWeapon) base = 1;
		else if (item instanceof MeleeWeapon) base = 1 + ((MeleeWeapon) item).tier / 2;
		else if (item instanceof Armor) base = 1 + ((Armor) item).tier / 2;
		else if (item instanceof Wand) base = 3;
		else if (item instanceof Ring) base = 4;
		//e metade dos fragmentos gastos na forja
		return base + Fragments.PER_SCROLL / 2 * Math.max(0, item.trueLevel()) + Forja.spent(item) / 2;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		final Hero hero = Dungeon.hero;
		//a interação roda fora da tela: a janela precisa ser aberta na linha de renderização
		com.watabou.noosa.Game.runOnRenderThread(new com.watabou.utils.Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Tr.t("Bench"), Tr.t("What do you want to do?"), Tr.t("Dismantle"), Tr.t("Forge")) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) openSelector(hero);
						else Forja.open(hero);
					}
				});
			}
		});
		return true;
	}

	private static void openSelector( final Hero hero ) {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Dismantle what?"); }
			@Override public boolean itemSelectable( Item item ) { return canSalvage(item); }
			@Override public void onSelect( Item item ) {
				if (item != null) confirm(hero, item);
			}
		});
	}

	private static void confirm( final Hero hero, final Item item ) {
		final int value = value(item);
		GameScene.show(new WndOptions(Tr.t("Dismantle ") + item.name() + "?",
				Tr.t("The item will be destroyed and you receive ") + value + Tr.t(" fragment(s)."),
				Tr.t("Dismantle"), Tr.t("Cancel")) {
			@Override
			protected void onSelect( int index ) {
				//a lista volta sozinha; só fecha quando o jogador tocar fora
				if (index != 0) {
					openSelector(hero);
					return;
				}
				item.detachAll(hero.belongings.backpack);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				hero.sprite.operate(hero.pos);
				GLog.i(Tr.t("You dismantled the item: +") + value + Tr.t(" fragment(s)."));
				Fragments.give(hero, value);
				hero.spendAndNext(1f);
				openSelector(hero);
			}
		});
	}
}
