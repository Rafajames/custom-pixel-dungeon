package com.qsr.customspd.james.boss;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.modding.ModManager;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** Objetos das arenas: alavancas, válvulas, braseiros, portais, círculos, cristais, fornalhas, urna, estandarte, placas e altar. */
public class Props {

	static BossFloor floor() {
		return Dungeon.level instanceof BossFloor ? (BossFloor) Dungeon.level : null;
	}

	public static abstract class Prop extends Mob {

		{
			spriteClass = PropSprite.class;
			HP = HT = 1;
			EXP = 0;
			maxLvl = 0;
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
		}

		public boolean on = false;

		abstract int frame();

		@Override protected boolean act() { spend(TICK); return true; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public void beckon(int cell) {}
		@Override public int defenseSkill(Char enemy) { return breakable() ? 0 : INFINITE_EVASION; }
		@Override public void damage(int dmg, Object src) { if (breakable()) super.damage(dmg, src); }
		@Override public boolean add(Buff buff) { return false; }
		@Override public boolean reset() { return true; }
		@Override public float spawningWeight() { return 0; }
		@Override public int drRoll() { return 0; }

		boolean breakable() { return false; }

		@Override
		public boolean interact(Char c) {
			if (c == Dungeon.hero) use();
			return true;
		}

		void use() {}

		void refresh() {
			if (sprite instanceof PropSprite) ((PropSprite) sprite).show(frame());
		}

		/** some do mapa sem animação de morte */
		void vanish() {
			destroy();
			if (sprite != null) sprite.killAndErase();
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("on", on);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			on = b.getBoolean("on");
		}
	}

	/** objetos que o herói quebra a golpes */
	public static abstract class Breakable extends Prop {
		{ alignment = Alignment.ENEMY; }
		@Override boolean breakable() { return true; }
		void setHP(int hp) { HP = HT = hp; }
	}

	/** alavanca da comporta: seca o lago do seu canto por um tempo, depois volta */
	public static class Lever extends Prop {
		public int timer = 0;
		@Override int frame() { return on ? 1 : 0; }
		@Override public String name() { return Tr.t("Sluice lever"); }
		@Override public String description() { return on ? Tr.t("Pulled: the lake in this corner is dry. It resets by itself in ") + timer + Tr.t(" turns.") : Tr.t("Tap it to open the sluice and drain the lake in this corner."); }
		@Override protected boolean act() {
			if (on && --timer <= 0) {
				on = false;
				refresh();
				if (floor() != null) floor().flood(floor().quadrant(pos));
			}
			spend(TICK);
			return true;
		}
		@Override void use() {
			if (on) return;
			BossFloor f = floor();
			int q = f == null ? -1 : f.quadrant(pos);
			if (f != null && f.dry(q)) {
				GLog.i(Tr.t("The lake in this corner is already dry."));
				return;
			}
			on = true;
			timer = 15;
			refresh();
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			if (f != null) f.drain(q);
		}
		/** os canos encheram o lago: a alavanca volta */
		public void close() {
			on = false;
			timer = 0;
			refresh();
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("timer", timer); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); timer = b.getInt("timer"); }
	}

	/** tomada de vapor da Máquina de Guerra (o pilar do DM-300): acesa, dá choque em volta e blinda a máquina */
	public static class Socket extends Prop {
		{ spriteClass = SocketSprite.class; }
		private int spin = 0;
		@Override int frame() { return 0; }
		@Override public String name() { return on ? Tr.t("Lit steam outlet") : Tr.t("Steam outlet"); }
		@Override public String description() { return on ? Tr.t("Powers and armors the War Machine. Shocks everything around it. Tap it to shut it off.") : Tr.t("Shut off, for now."); }
		@Override protected boolean act() {
			if (on && Dungeon.hero != null && Dungeon.hero.isAlive()) {
				BossFloor f = floor();
				int tier = f == null ? 0 : f.tier;
				for (int k : new int[]{spin, (spin + 4) % 8}) {
					int c = pos + com.watabou.utils.PathFinder.CIRCLE8[k];
					if (sprite != null && Dungeon.level.heroFOV[c] && sprite.parent != null) {
						sprite.parent.add(new com.qsr.customspd.effects.Lightning(sprite.center(),
								com.qsr.customspd.tiles.DungeonTilemap.raisedTileCenterToWorld(c), null));
						CellEmitter.get(c).burst(com.qsr.customspd.effects.particles.SparkParticle.FACTORY, 3);
					}
					Char ch = com.qsr.customspd.actors.Actor.findChar(c);
					if (ch != null && !(ch instanceof BossMob) && !(ch instanceof Prop)) {
						ch.damage(com.watabou.utils.Random.NormalIntRange(3 + 3 * tier, 6 + 5 * tier), new BossMob.Hit());
						if (ch == Dungeon.hero && !ch.isAlive()) {
							Dungeon.fail(BossKinds.WarMachine.class);
							GLog.n(Tr.t("The shock from the steam outlet was fatal."));
						}
					}
				}
				if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				spin = (spin + 1) % 8;
			}
			spend(TICK);
			return true;
		}
		public void turnOn() {
			on = true;
			if (sprite instanceof SocketSprite) ((SocketSprite) sprite).power(true);
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 10);
		}
		@Override void use() {
			if (!on) {
				GLog.i(Tr.t("This outlet is shut off."));
				return;
			}
			on = false;
			if (sprite instanceof SocketSprite) ((SocketSprite) sprite).power(false);
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 14);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			BossFloor f = floor();
			if (f != null) for (com.qsr.customspd.actors.mobs.Mob m : f.mobs) {
				if (m instanceof BossKinds.WarMachine && m.isAlive()) ((BossKinds.WarMachine) m).overload();
			}
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("spin", spin); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); spin = b.getInt("spin"); }
	}

	public static class SocketSprite extends com.qsr.customspd.sprites.PylonSprite {
		private final Animation off;
		private final Animation lit;
		public SocketSprite() {
			super();
			off = idle.clone();
			activate();
			lit = idle.clone();
			idle = off.clone();
			idle();
		}
		@Override
		public void link(Char ch) {
			super.link(ch);
			if (ch instanceof Prop) power(((Prop) ch).on);
		}
		void power(boolean on) {
			idle = (on ? lit : off).clone();
			idle();
		}
	}

	public static class Valve extends Prop {
		private int spin = 0;
		@Override int frame() { return on ? 3 : 2; }
		@Override public String name() { return Tr.t("Valve"); }
		@Override public String description() { return Tr.t("A water valve. Tap it to put out the furnace on the other side of the foundry."); }
		@Override protected boolean act() {
			if (on && --spin <= 0) { on = false; refresh(); }
			spend(TICK);
			return true;
		}
		@Override void use() {
			if (on) return;
			on = true;
			spin = 3;
			refresh();
			Sample.INSTANCE.play(Assets.Sounds.WATER);
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 8);
			if (floor() != null) floor().onValve(this);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("spin", spin); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); spin = b.getInt("spin"); }
	}

	public static class Brazier extends Prop {
		/** turnos até apagar sozinho */
		public int fuel = 0;
		@Override int frame() { return on ? 5 : 4; }
		@Override public String name() { return on ? Tr.t("Lit brazier") : Tr.t("Unlit brazier"); }
		@Override public String description() { return on ? Tr.t("Lights up the hall. Near it, darkness doesn't protect the boss. Goes out in ") + fuel + Tr.t(" turns.") : Tr.t("Tap it to light it."); }
		@Override protected boolean act() {
			if (on && --fuel <= 0) douse();
			spend(TICK);
			return true;
		}
		@Override void use() {
			if (on) return;
			on = true;
			fuel = 20;
			refresh();
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			CellEmitter.get(pos).burst(FlameParticle.FACTORY, 10);
			GLog.p(Tr.t("The brazier lights up!"));
		}
		public void douse() {
			if (!on) return;
			on = false;
			fuel = 0;
			refresh();
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 6);
			if (Dungeon.level.heroFOV[pos]) GLog.w(Tr.t("A brazier has gone out!"));
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("fuel", fuel); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); fuel = b.getInt("fuel"); }
	}

	public static class Portal extends Prop {
		@Override int frame() { return 6; }
		@Override public String name() { return Tr.t("Demonic portal"); }
		@Override public String description() { return Tr.t("Protects the Demon Lord and releases imps. Tap it to close it."); }
		@Override void use() {
			CellEmitter.get(pos).burst(ShadowParticle.UP, 12);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			GLog.p(Tr.t("You closed a portal!"));
			vanish();
		}
	}

	public static class Circle extends Prop {
		@Override int frame() { return 7; }
		@Override public String name() { return Tr.t("Magic circle"); }
		@Override public String description() { return Tr.t("The Witch jumps between these circles. Tap it to erase it."); }
		@Override void use() {
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 8);
			GLog.p(Tr.t("You erased a magic circle!"));
			vanish();
		}
	}

	public static class Crystal extends Breakable {
		@Override int frame() { return 8; }
		@Override public String name() { return Tr.t("Crystal pillar"); }
		@Override public String description() { return Tr.t("Make the Diamond King charge into it to crack his armor."); }
		@Override public void die(Object cause) {
			CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 12);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			super.die(cause);
		}
	}

	public static class Furnace extends Prop {
		{ on = true; }
		private int cold = 0;
		@Override int frame() { return on ? 9 : 10; }
		@Override public String name() { return on ? Tr.t("Lit furnace") : Tr.t("Unlit furnace"); }
		@Override public String description() { return on ? Tr.t("Feeds the demon. The valve on the other side of the foundry puts out this furnace.") : Tr.t("Out. It relights in ") + (20 - cold) + Tr.t(" turns."); }
		@Override protected boolean act() {
			if (!on && ++cold >= 20) {
				on = true;
				cold = 0;
				refresh();
				CellEmitter.get(pos).burst(FlameParticle.FACTORY, 12);
				GLog.w(Tr.t("A furnace has relit!"));
			}
			spend(TICK);
			return true;
		}
		@Override void use() { GLog.i(on ? Tr.t("It's too hot. The valve on the other side of the foundry puts this one out.") : Tr.t("It's already out.")); }
		void off() {
			on = false;
			cold = 0;
			refresh();
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 12);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("cold", cold); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); cold = b.getInt("cold"); }
	}

	public static class Urn extends Breakable {
		@Override int frame() { return 11; }
		@Override public String name() { return Tr.t("Soul urn"); }
		@Override public String description() { return Tr.t("As long as it exists, the Lich returns from death. Break it!"); }
		@Override public void die(Object cause) {
			CellEmitter.get(pos).burst(ShadowParticle.UP, 15);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			GLog.p(Tr.t("The urn broke! The Lich can no longer return."));
			super.die(cause);
		}
	}

	public static class Banner extends Breakable {
		@Override int frame() { return 12; }
		@Override public String name() { return Tr.t("War banner"); }
		@Override public String description() { return Tr.t("The soldiers fight for it. Take it down and they flee."); }
		@Override public void die(Object cause) {
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			GLog.p(Tr.t("The banner has fallen! The soldiers lose their courage."));
			super.die(cause);
			if (floor() != null) floor().onBanner();
		}
	}

	public static class Plate extends Prop {
		@Override int frame() { return on ? 14 : 13; }
		@Override public String name() { return Tr.t("Rune plate"); }
		@Override public String description() { return on ? Tr.t("Activated.") : Tr.t("Tap it to activate it. There are three."); }
		@Override void use() {
			if (on) return;
			on = true;
			refresh();
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			if (floor() != null) floor().onPlate();
		}
	}

	public static class Altar extends Prop {
		@Override int frame() { return 15; }
		@Override public String name() { return "Altar"; }
		@Override public String description() { return on ? Tr.t("The altar flame lights up the cathedral.") : Tr.t("Tap it to light the flame and see in the dark."); }
		@Override void use() {
			if (on) return;
			on = true;
			CellEmitter.get(pos).burst(FlameParticle.FACTORY, 12);
			if (floor() != null) floor().onAltar();
		}
	}

	/** casulo da Rainha Aranha: se ninguém quebrar, eclode num filhote */
	public static class Cocoon extends Breakable {
		{ spriteClass = CocoonSprite.class; }
		public int tier = 0, age = 0;
		static final int HATCH = 14;
		@Override int frame() { return 0; }
		@Override public String name() { return Tr.t("Cocoon"); }
		@Override public String description() { return Tr.t("While there are cocoons, the Spider Queen heals and takes half damage. Hatches in ") + Math.max(1, HATCH - age) + Tr.t(" turns."); }
		@Override protected boolean act() {
			if (++age >= HATCH) {
				BossKinds.Hatchling h = BossKinds.Hatchling.make(tier);
				int c = pos;
				vanish();
				h.pos = c;
				h.state = h.HUNTING;
				com.qsr.customspd.scenes.GameScene.add(h, 1f);
				CellEmitter.get(c).burst(Speck.factory(Speck.DUST), 8);
				GLog.w(Tr.t("A cocoon has hatched!"));
				return true;
			}
			spend(TICK);
			return true;
		}
		@Override public void die(Object cause) {
			CellEmitter.get(pos).burst(Speck.factory(Speck.DUST), 10);
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
			super.die(cause);
			GLog.p(Tr.t("You tore a cocoon open!"));
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("tier", tier); b.put("age", age); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); tier = b.getInt("tier"); age = b.getInt("age"); }
	}

	public static class CocoonSprite extends MobSprite {
		public CocoonSprite() {
			super();
			texture(ModManager.INSTANCE.getModdedAssetFilePath("sprites/chars/james_boss_aranha.png"));
			TextureFilm film = new TextureFilm(texture, 16, 16);
			idle = new Animation(2, true);
			idle.frames(film, 10, 10, 10, 11);
			run = idle.clone();
			attack = idle.clone();
			zap = idle.clone();
			die = new Animation(8, false);
			die.frames(film, 11, 11);
			play(idle);
		}
		@Override public void turnTo(int from, int to) {}
		@Override public int blood() { return 0xFFE8E0D0; }
	}

	public static class PropSprite extends MobSprite {
		private final TextureFilm film;

		public PropSprite() {
			super();
			texture(ModManager.INSTANCE.getModdedAssetFilePath("sprites/chars/james_boss_props.png"));
			film = new TextureFilm(texture, 16, 16);
			show(0);
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (ch instanceof Prop) show(((Prop) ch).frame());
			scale.x = Math.abs(scale.x);
		}

		@Override
		public void turnTo(int from, int to) {
			//objetos não viram de lado
		}

		void show(int frame) {
			idle = new Animation(1, true);
			idle.frames(film, frame);
			run = idle.clone();
			attack = idle.clone();
			zap = idle.clone();
			die = new Animation(8, false);
			die.frames(film, frame, frame);
			play(idle);
		}
	}
}
