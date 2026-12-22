package com.qsr.customspd.james.boss;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.CustomMob;
import com.qsr.customspd.actors.mobs.Guard;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.keys.IronKey;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;

/** Itens, perigos e ajudantes dos andares de chefe. */
public class ArenaStuff {

	/** isca: jogada no chão da arena, distrai a Fera Ratazana */
	public static class Bait extends Item {
		{
			image = GeneralAsset.MEAT;
			stackable = true;
		}
		@Override public String name() { return Tr.t("Meat bait"); }
		@Override public String desc() { return Tr.t("Old, greenish meat with a very strong smell. Not fit to eat. Throw it on the ground near the Rat Beast: it can only be hurt while eating the bait."); }
		/** brilho verde, para não parecer a carne comum */
		@Override public com.qsr.customspd.sprites.ItemSprite.Glowing glowing() { return new com.qsr.customspd.sprites.ItemSprite.Glowing(0x77CC33, 2f); }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
	}

	/** engrenagem: três delas abrem o portão da Máquina de Guerra */
	public static class Gear extends Item {
		{
			image = GeneralAsset.JAMES_GEAR;
			stackable = true;
		}
		@Override public String name() { return Tr.t("Gear"); }
		@Override public String desc() { return Tr.t("Combine three to assemble the key to the garage gate."); }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override
		public boolean doPickUp(Hero hero, int pos) {
			if (!super.doPickUp(hero, pos)) return false;
			Gear all = hero.belongings.getItem(Gear.class);
			if (all != null && all.quantity() >= 3) {
				all.detachAll(hero.belongings.backpack);
				new IronKey(Dungeon.levelName).doPickUp(hero, pos);
				GLog.p(Tr.t("The three gears fit together: you assembled the gate key!"));
			} else {
				GLog.i(Tr.t("Gears: ") + (all == null ? 0 : all.quantity()) + Tr.t(" of 3."));
			}
			return true;
		}
	}

	/** quem guarda a chave do andar (capataz ou oficial) */
	public static class KeyKeeper extends Guard {
		@Override public String name() { return Dungeon.depth > 15 ? Tr.t("Dwarf Officer") : Tr.t("Foreman"); }
		@Override public String description() { return Tr.t("Carries the key to the boss room on their belt."); }
		@Override
		public void die(Object cause) {
			Dungeon.level.drop(new IronKey(Dungeon.levelName), pos).sprite.drop();
			GLog.p(name() + Tr.t(" dropped a key!"));
			super.die(cause);
		}
	}

	static Mob soldier() {
		try {
			return new CustomMob("armordwarf");
		} catch (Throwable e) {
			com.watabou.noosa.Game.reportException(e);
			return new Guard();
		}
	}

	static abstract class Field extends Blob {
		int turns = 0;
		@Override
		protected void evolve() {
			for (int cell = 0; cell < cur.length; cell++) {
				off[cell] = cur[cell];
				volume += off[cell];
			}
			turns++;
			if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
			for (int cell = 0; cell < cur.length; cell++) if (cur[cell] > 0) tick(cell);
		}
		void tick(int cell) {}
		@Override public void storeInBundle(com.watabou.utils.Bundle b) { super.storeInBundle(b); b.put("turns", turns); }
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) { super.restoreFromBundle(b); turns = b.getInt("turns"); }
	}

	/** lava (a água dos Salões nos andares de chefe): queima quem pisa */
	public static class Lava extends Field {
		@Override
		void tick(int cell) {
			Char ch = Actor.findChar(cell);
			if (ch != null && !ch.flying && !ch.isImmune(Burning.class) && Dungeon.level.water[cell]) {
				Buff.affect(ch, Burning.class).reignite(ch);
			}
		}
		@Override public String tileDesc() { return Tr.t("Lava. Burns anyone who steps on it."); }
	}

	/** fogueira acesa para sempre */
	public static class FirePit extends Field {
		@Override
		void tick(int cell) {
			if (turns % 2 == 0) GameScene.add(Blob.seed(cell, 3, Fire.class));
		}
		@Override public void use(BlobEmitter e) { super.use(e); e.pour(com.qsr.customspd.effects.particles.FlameParticle.FACTORY, 0.4f); }
		@Override public String tileDesc() { return Tr.t("Bonfire. It never goes out."); }
	}

	/** teto rachado sobre a arena do Golem */
	public static class Crack extends Field {
		@Override public void use(BlobEmitter e) { super.use(e); e.pour(Speck.factory(Speck.ROCK), 1.5f); }
		@Override public String tileDesc() { return Tr.t("Cracked ceiling. It may collapse."); }
	}
}
