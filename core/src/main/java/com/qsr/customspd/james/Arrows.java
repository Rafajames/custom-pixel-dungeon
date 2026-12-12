package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;

/** Flechas novas: qualquer classe pode atirar e elas não se desgastam. */
public class Arrows {

	public static abstract class Base extends MissileWeapon {
		{ tier = 1; levelKnown = true; cursedKnown = true; quantity = 3;
		  hitSound = Assets.Sounds.HIT_ARROW; image = GeneralAsset.THROWING_SPIKE; }
		abstract String label();
		abstract String text();
		abstract int color();

		@Override public String name() { return label(); }
		@Override public String info() { return text(); }
		@Override public String desc() { return text(); }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(color()); }
		@Override public int STRReq(int lvl) { return 10; }
		//equilíbrio (12/12): era 4–12 (+3 por nível); com o efeito de cada flecha, dano de arremesso tier 2
		@Override public int min(int lvl) { return 3 + lvl; }
		@Override public int max(int lvl) { return 9 + 2*lvl; }
		@Override public float durabilityPerUse() { return 0; }

		/** efeito da flecha, usado pelo item e pelo arco */
		void effect(Char attacker, Char defender, int damage) {}

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			effect(attacker, defender, damage);
			return super.proc(attacker, defender, damage);
		}
	}

	public static class Explosive extends Base {
		{ image = GeneralAsset.JAMES_ARROW_EXPLOSIVE; }
		String label() { return "Flecha explosiva"; }
		String text()  { return "Explode no alvo e fere os inimigos ao redor."; }
		int color()    { return 0xFF6600; }

		@Override
		void effect(Char attacker, Char defender, int damage) {
			Fx.burst(defender.pos, 0xFF7722, 40);
			Fx.ring(defender.pos, 0xFFCC33, 1.6f);
			Camera.main.shake(4f, 0.3f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			for (Char ch : Hit.enemiesNear(defender.pos, 1)){
				if (ch != defender) ch.damage(damage, this);
			}
		}
	}

	public static class Piercing extends Base {
		{ image = GeneralAsset.JAMES_ARROW_PIERCING; }
		String label() { return "Flecha perfurante"; }
		String text()  { return "Atravessa o alvo e acerta quem estiver na fila."; }
		int color()    { return 0xDDDDDD; }

		@Override
		void effect(Char attacker, Char defender, int damage) {
			Ballistica line = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_SOLID);
			for (int cell : line.path){
				Char ch = Actor.findChar(cell);
				if (ch != null && ch != defender && ch.alignment == Char.Alignment.ENEMY){
					Fx.slash(cell, 0xFFFFFF);
					ch.damage(damage, this);
				}
			}
		}
	}

	public static class Triple extends Base {
		{ image = GeneralAsset.JAMES_ARROW_TRIPLE; }
		String label() { return "Flecha tripla"; }
		String text()  { return "Estilhaça e acerta até mais dois inimigos próximos."; }
		int color()    { return 0x33FF99; }

		@Override
		void effect(Char attacker, Char defender, int damage) {
			int hits = 0;
			for (Char ch : Hit.enemiesNear(defender.pos, 3)){
				if (ch == defender || !Dungeon.level.heroFOV[ch.pos]) continue;
				Fx.burst(ch.pos, 0x66FFAA, 10);
				ch.damage(damage, this);
				if (++hits == 2) break;
			}
		}
	}

	public static class Homing extends Base {
		{ image = GeneralAsset.JAMES_ARROW_HOMING; }
		String label() { return "Flecha teleguiada"; }
		String text()  { return "Nunca erra o alvo."; }
		int color()    { return 0xFF33CC; }

		@Override
		public float accuracyFactor(Char owner, Char target) {
			return 1000f;
		}

		@Override
		void effect(Char attacker, Char defender, int damage) {
			Fx.vortex(defender.pos, 0xFF66DD, 1f);
		}
	}

	/** tipos de flecha que o arco do Arqueiro dispara; 0 = comum */
	public static final String[] BOW_TYPES = {"Comum", "Explosiva", "Perfurante", "Tripla", "Teleguiada"};

	private static Base make(int type) {
		switch (type) {
			case 1:  return new Explosive();
			case 2:  return new Piercing();
			case 3:  return new Triple();
			case 4:  return new Homing();
			default: return null;
		}
	}

	public static void fromBow(int type, Char attacker, Char defender, int damage) {
		Base arrow = make(type);
		if (arrow != null) arrow.effect(attacker, defender, damage);
	}

	public static com.qsr.customspd.assets.Asset bowImage(int type) {
		Base arrow = make(type);
		return arrow == null ? GeneralAsset.SPIRIT_ARROW : arrow.image();
	}
}
