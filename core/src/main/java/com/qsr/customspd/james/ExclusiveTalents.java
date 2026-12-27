package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Berserk;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.items.BrokenSeal;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Talentos das faixas 5 e 6 que só um personagem tem (James 27/12). Entram no lugar da Sorte Lendária e do Passo do Vento.
 * Espectral: Gelo Eterno e Estilhaço. Guerreiro: Muralha e Último de Pé.
 */
public class ExclusiveTalents {

	/** turnos de lentidão dos cacos de gelo */
	private static final float SHARDS = 3f;

	/** o talento da faixa 5 deste personagem; quem não tem um próprio fica com a Sorte Lendária */
	public static Talent legendary(HeroClass cls) {
		switch (cls) {
			case SPECTRAL: return Talent.SP_ETERNAL_ICE;
			case WARRIOR: return Talent.WR_BULWARK;
			default: return Talent.LG_LUCK;
		}
	}

	/** o talento da faixa 6 deste personagem; quem não tem um próprio fica com o Passo do Vento */
	public static Talent mythic(HeroClass cls) {
		switch (cls) {
			case SPECTRAL: return Talent.SP_SHATTER;
			case WARRIOR: return Talent.WR_LAST_STAND;
			default: return Talent.MT_SWIFT;
		}
	}

	/** o Pergaminho de Metamorfose não troca nem oferece estes */
	public static boolean is(Talent t) {
		return t == Talent.SP_ETERNAL_ICE || t == Talent.SP_SHATTER || t == Talent.WR_BULWARK || t == Talent.WR_LAST_STAND;
	}

	// ---------- Espectral

	/** congela com um golpe; com o Gelo Eterno dura mais e vira um bloco em volta do alvo */
	public static void freeze(Char ch, Char target, float turns) {
		int points = ch instanceof Hero ? ((Hero) ch).pointsInTalent(Talent.SP_ETERNAL_ICE) : 0;
		Frost ice = Buff.affect(target, Frost.class, turns + points);
		//imune ao gelo: o efeito não pega
		if (points == 0 || target.buff(Frost.class) != ice) return;
		ice.eternal = true;
		EternalIce.show(target);
	}

	/** golpe em quem está congelado: quebra o gelo (ou não) e devolve o dano */
	public static int onFrozen(Char target, Object src, int dmg) {
		Hero hero = Dungeon.hero;
		boolean own = hero != null && (src == hero || src instanceof Fists) && target.alignment == Char.Alignment.ENEMY;
		int shatter = own ? hero.pointsInTalent(Talent.SP_SHATTER) : 0;
		dmg = Math.round(dmg * (1f + 0.2f * shatter));
		if (own && Random.Float() < 0.1f * hero.pointsInTalent(Talent.SP_ETERNAL_ICE)) {
			EternalIce.hold(target);
			return dmg;
		}
		Buff.detach(target, Frost.class);
		if (shatter > 0) {
			if (target.sprite != null && target.sprite.visible) {
				Fx.iceShatter(target.pos);
				Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			}
			for (int n : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(target.pos + n);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.buff(Frost.class) == null) Buff.prolong(ch, Chill.class, SHARDS);
			}
		}
		return dmg;
	}

	// ---------- Guerreiro

	/** Muralha: o golpe que acerta devolve parte do escudo do selo, até o máximo dele */
	public static void onHit(Hero hero) {
		int points = hero.pointsInTalent(Talent.WR_BULWARK);
		BrokenSeal.WarriorShield shield = points > 0 ? hero.buff(BrokenSeal.WarriorShield.class) : null;
		if (shield == null) return;
		int room = shield.maxShield() - shield.shielding();
		if (room > 0) shield.incShield(Math.min(points, room));
	}

	/** Muralha: menos dano com o escudo do selo de pé */
	public static int taken(Hero hero, Object src, int dmg) {
		int points = hero.pointsInTalent(Talent.WR_BULWARK);
		if (points == 0 || dmg <= 0 || src instanceof Hunger) return dmg;
		BrokenSeal.WarriorShield shield = hero.buff(BrokenSeal.WarriorShield.class);
		return shield == null || shield.shielding() <= 0 ? dmg : Math.max(1, Math.round(dmg * (1f - 0.05f * points)));
	}

	/** Último de Pé: uma vez por andar, o que ia matar deixa 1 de vida e um escudo. Vem antes da Fúria Imortal, que demora mais a voltar. */
	public static void lastStand(Hero hero, Object src) {
		int points = hero.pointsInTalent(Talent.WR_LAST_STAND);
		if (points == 0 || hero.HP > 0 || src instanceof Hunger) return;
		Berserk rage = hero.buff(Berserk.class);
		if (rage != null && rage.raging()) return;
		if (!Buff.affect(hero, LastStand.class).use(Dungeon.levelName)) return;
		hero.HP = 1;
		Buff.affect(hero, Barrier.class).setShield(Math.round(hero.HT * 0.1f * points));
		GLog.p(Tr.t("Last one standing! You endure the blow."));
		if (hero.sprite != null) {
			hero.sprite.showStatus(CharSprite.POSITIVE, Tr.t("last one standing!"));
			Fx.ring(hero.pos, 0xFFFFFF, 2f);
		}
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
	}

	/** andares em que o Último de Pé já foi usado: voltar ao andar não o devolve */
	public static class LastStand extends Buff {

		{
			revivePersists = true;
		}

		private final ArrayList<String> floors = new ArrayList<>();

		boolean use(String floor) {
			if (floor == null || floors.contains(floor)) return false;
			floors.add(floor);
			return true;
		}

		private static final String FLOORS = "floors";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(FLOORS, floors.toArray(new String[0]));
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			floors.clear();
			if (bundle.contains(FLOORS)) floors.addAll(Arrays.asList(bundle.getStringArray(FLOORS)));
		}
	}
}
