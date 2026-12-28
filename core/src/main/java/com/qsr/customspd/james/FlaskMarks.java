package com.qsr.customspd.james;

import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.messages.Tr;
import com.watabou.utils.Bundle;

import kotlin.Pair;

/**
 * Marcas que o frasco surpresa do Alquimista deixa no inimigo (James, 28/12). Cada uma dura pouco e mexe com uma
 * parte do combate que nenhuma poção do alambique já mexe. Fogo, gelo e gases ficam com as poções de jogar.
 */
public final class FlaskMarks {

	private FlaskMarks() {}

	/** Corrosivo: a armadura do inimigo protege metade */
	public static class Corroded extends FlavourBuff {
		public static final float DURATION = 8f;
		{ type = buffType.NEGATIVE; announced = true; }
		@Override
		public Pair<com.qsr.customspd.assets.Asset, com.qsr.customspd.assets.Asset> icon() {
			return com.qsr.customspd.ui.BuffIndicator.DEGRADE;
		}
		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
		@Override
		public String name() { return Tr.t("Corroded"); }
		@Override
		public String desc() { return Tr.t("The corrosive acid ate part of the armor: it protects half as much while this lasts."); }
	}

	/** Fumaça: o inimigo erra mais golpes (acerta 60% do que acertaria) */
	public static class Smoke extends FlavourBuff {
		public static final float DURATION = 6f;
		{ type = buffType.NEGATIVE; announced = true; }
		@Override
		public Pair<com.qsr.customspd.assets.Asset, com.qsr.customspd.assets.Asset> icon() {
			return com.qsr.customspd.ui.BuffIndicator.BLINDNESS;
		}
		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
		@Override
		public String name() { return Tr.t("Smoke"); }
		@Override
		public String desc() { return Tr.t("The smoke blurs its aim: it misses more blows while this lasts."); }
	}

	/** Instável: a próxima poção do alambique que acertar nele causa 30% a mais, e a marca some */
	public static class Unstable extends FlavourBuff {
		public static final float DURATION = 10f;
		{ type = buffType.NEGATIVE; announced = true; }
		@Override
		public Pair<com.qsr.customspd.assets.Asset, com.qsr.customspd.assets.Asset> icon() {
			return com.qsr.customspd.ui.BuffIndicator.VULNERABLE;
		}
		@Override
		public String name() { return Tr.t("Unstable"); }
		@Override
		public String desc() { return Tr.t("The next potion from the alembic that hits it deals 30% more damage."); }
	}
}
