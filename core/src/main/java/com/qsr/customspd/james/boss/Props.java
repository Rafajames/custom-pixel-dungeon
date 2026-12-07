package com.qsr.customspd.james.boss;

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

	public static class Lever extends Prop {
		@Override int frame() { return on ? 1 : 0; }
		@Override public String name() { return "Alavanca"; }
		@Override public String description() { return on ? "Já foi puxada." : "Uma alavanca enferrujada. Toque nela para puxar."; }
		@Override void use() {
			if (on) return;
			on = true;
			refresh();
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			if (floor() != null) floor().onLever();
		}
	}

	public static class Valve extends Prop {
		@Override int frame() { return on ? 3 : 2; }
		@Override public String name() { return "Válvula"; }
		@Override public String description() { return on ? "Aberta: a água jorra." : "Uma válvula de água. Toque nela para abrir."; }
		@Override void use() {
			if (on) return;
			on = true;
			refresh();
			Sample.INSTANCE.play(Assets.Sounds.WATER);
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 8);
			if (floor() != null) floor().onValve(this);
		}
	}

	public static class Brazier extends Prop {
		@Override int frame() { return on ? 5 : 4; }
		@Override public String name() { return on ? "Braseiro aceso" : "Braseiro apagado"; }
		@Override public String description() { return on ? "Ilumina o salão. Perto dele as trevas não protegem o chefe." : "Toque nele para acender."; }
		@Override void use() {
			if (on) return;
			on = true;
			refresh();
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			CellEmitter.get(pos).burst(FlameParticle.FACTORY, 10);
			GLog.p("O braseiro se acende!");
		}
	}

	public static class Portal extends Prop {
		@Override int frame() { return 6; }
		@Override public String name() { return "Portal demoníaco"; }
		@Override public String description() { return "Protege o Lorde Demônio e solta diabretes. Toque nele para fechá-lo."; }
		@Override void use() {
			CellEmitter.get(pos).burst(ShadowParticle.UP, 12);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			GLog.p("Você fechou um portal!");
			vanish();
		}
	}

	public static class Circle extends Prop {
		@Override int frame() { return 7; }
		@Override public String name() { return "Círculo mágico"; }
		@Override public String description() { return "A Bruxa salta entre estes círculos. Toque nele para apagá-lo."; }
		@Override void use() {
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 8);
			GLog.p("Você apagou um círculo mágico!");
			vanish();
		}
	}

	public static class Crystal extends Breakable {
		@Override int frame() { return 8; }
		@Override public String name() { return "Pilar de cristal"; }
		@Override public String description() { return "Faça o Rei de Diamante investir contra ele para rachar a armadura do rei."; }
		@Override public void die(Object cause) {
			CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 12);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			super.die(cause);
		}
	}

	public static class Furnace extends Prop {
		{ on = true; }
		@Override int frame() { return on ? 9 : 10; }
		@Override public String name() { return on ? "Fornalha acesa" : "Fornalha apagada"; }
		@Override public String description() { return on ? "Alimenta o demônio. Abra as válvulas para apagar." : "Fria e apagada."; }
		@Override void use() { GLog.i(on ? "Está quente demais. Abra uma válvula para apagar." : "Já está apagada."); }
		void off() {
			on = false;
			refresh();
			CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 12);
		}
	}

	public static class Urn extends Breakable {
		@Override int frame() { return 11; }
		@Override public String name() { return "Urna da alma"; }
		@Override public String description() { return "Enquanto existir, o Lich volta da morte. Quebre-a!"; }
		@Override public void die(Object cause) {
			CellEmitter.get(pos).burst(ShadowParticle.UP, 15);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			GLog.p("A urna se quebrou! O Lich não pode mais voltar.");
			super.die(cause);
		}
	}

	public static class Banner extends Breakable {
		@Override int frame() { return 12; }
		@Override public String name() { return "Estandarte de guerra"; }
		@Override public String description() { return "Os soldados lutam por ele. Derrube-o e eles fogem."; }
		@Override public void die(Object cause) {
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			GLog.p("O estandarte caiu! Os soldados perdem a coragem.");
			super.die(cause);
			if (floor() != null) floor().onBanner();
		}
	}

	public static class Plate extends Prop {
		@Override int frame() { return on ? 14 : 13; }
		@Override public String name() { return "Placa de runa"; }
		@Override public String description() { return on ? "Ativada." : "Toque nela para ativar. São três."; }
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
		@Override public String description() { return on ? "A chama do altar ilumina a catedral." : "Toque nele para acender a chama e enxergar no escuro."; }
		@Override void use() {
			if (on) return;
			on = true;
			CellEmitter.get(pos).burst(FlameParticle.FACTORY, 12);
			if (floor() != null) floor().onAltar();
		}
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
