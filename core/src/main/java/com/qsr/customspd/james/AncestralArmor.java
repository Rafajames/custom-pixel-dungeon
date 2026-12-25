package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

/** Armadura dourada: força 18, bloqueia 4 a 17 (+1 a +4 por nível) e queima os inimigos ao redor. */
public class AncestralArmor extends Armor {

	{
		image = GeneralAsset.JAMES_ANCESTRAL_ARMOR;
		levelKnown = true;
		cursedKnown = true;
		unique = true;
	}

	public AncestralArmor() {
		super(5);
	}

	@Override
	public int DRMax(int lvl) {
		//equilíbrio (12/12): era 20–40, quase o triplo da Armadura de Placas; agora um pouco acima dela (+ a aura de fogo)
		return 17 + 4 * lvl;
	}

	@Override
	public int DRMin(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int STRReq(int lvl) {
		//como nas outras armaduras, melhorias reduzem a força exigida
		return 18 - (int) (Math.sqrt(8 * Math.max(0, lvl) + 1) - 1) / 2;
	}

	@Override
	public void activate(Char ch) {
		super.activate(ch);
		Buff.affect(ch, FireAura.class);
	}

	@Override
	public String name() {
		String name = Tr.t("ancestral armor");
		return glyph != null && (cursedKnown || !glyph.curse()) ? glyph.name(name) : name;
	}

	@Override
	public String desc() {
		return Tr.t("Forged in ancient gold. It blocks a lot of damage and its aura of fire burns enemies next to you. Don't use the King's Crown on it, or its power is lost.");
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return glyph != null ? super.glowing() : new ItemSprite.Glowing(0xFFAA22);
	}

	/** age a cada turno enquanto a armadura está vestida */
	public static class FireAura extends Buff {

		@Override
		public boolean act() {
			if (!(target instanceof Hero) || !(((Hero) target).belongings.armor() instanceof AncestralArmor)) {
				detach();
				return true;
			}
			if (target.sprite != null) {
				target.sprite.emitter().burst(FlameParticle.FACTORY, 3);
			}
			boolean burned = false;
			for (Char enemy : Hit.enemiesNear(target.pos, 1)) {
				Buff.affect(enemy, Burning.class).reignite(enemy);
				enemy.damage(Random.NormalIntRange(3, 6 + Dungeon.depth / 2), this);
				burned = true;
			}
			if (burned) Fx.ring(target.pos, 0xFF8822, 1.4f);
			spend(TICK);
			return true;
		}
	}
}
