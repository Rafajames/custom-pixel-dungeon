package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Ooze;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.abilities.ArmorAbility;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.armor.ClassArmor;
import com.qsr.customspd.items.armor.ClothArmor;
import com.qsr.customspd.james.Alchemist;
import com.qsr.customspd.james.Alembic;
import com.qsr.customspd.james.ClassSpecial;
import com.qsr.customspd.james.WndAlembic;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.ActionIndicator;
import com.qsr.customspd.windows.WndChooseAbility;
import com.qsr.customspd.windows.WndChooseSubclass;
import com.qsr.customspd.windows.WndInfoItem;

import java.util.LinkedHashMap;

/** Vitrine "alquimia": o especial, as três habilidades da coroa e os dois frascos do Mestre das Misturas. A cena é a de PotionShow. */
class AlchemyShow {

	static final boolean ON = "alquimia".equals(System.getenv("JAMES_VITRINE")) || WildShow.ON;
	private static final int LONG = 100;

	private static ClassArmor armor;

	/** diz se acabou */
	static boolean frame(String dir, Hero h, Level l, int frame) {
		if (WildShow.ON) return WildShow.frame(dir, h, l);
		int scene = frame / LONG, f = frame % LONG;
		if (scene < 5) {
			if (f == 0) set(h, l, scene);
			if (scene == 0 && f == 3) charge(h);
			if (scene == 0 && f == 18) PotionShow.shot(dir, "alquimia_botao");
			if (f == 20) act(dir, h, l, scene);
			if (f >= 14 && f % 2 == 0) PotionShow.shot(dir, String.format("alquimia_%d_%02d", scene, f));
			if (f == 70) after(h, scene);
			return false;
		}
		if (scene > 5) return true;
		if (f == 0) {
			h.subClass = HeroSubClass.MIXER;
			Alembic a = Alchemist.alembic(h);
			while (a.take(Alchemist.FROST)) ;
			for (int k : new int[]{Alchemist.FIRE, Alchemist.FROST, Alchemist.TOXIC}) while (a.count(k) < 1) if (!a.fill(k)) break;
			new WndAlembic(a, h).choose(Alchemist.FIRE);
		}
		if (f == 10) next(dir, "alquimia_dois");
		if (f == 11) new WndAlembic(Alchemist.alembic(h), h).chooseSecond(Alchemist.FIRE, Alchemist.alembic(h).partners(Alchemist.FIRE));
		if (f == 21) next(dir, "alquimia_dois_qual");
		if (f == 22) GameScene.show(new WndInfoItem(armor));
		if (f == 32) next(dir, "alquimia_armadura");
		if (f == 33) GameScene.show(new WndChooseAbility(null, armor, h));
		if (f == 43) next(dir, "alquimia_habilidades");
		if (f == 44) GameScene.show(new WndChooseSubclass(new com.qsr.customspd.items.TengusMask(), h));
		if (f == 54) next(dir, "alquimia_mestres");
		return false;
	}

	private static void next(String dir, String name) {
		PotionShow.shot(dir, name);
		PotionShow.hide();
	}

	private static void set(Hero h, Level l, int scene) {
		PotionShow.clear(l);
		PotionShow.stand(h, l, scene == 1 || scene == 3 ? 4 : 1);
		h.subClass = scene == 4 ? HeroSubClass.MIXER : HeroSubClass.NONE;
		int w = l.width();
		if (scene == 0) {
			foe(l, PotionShow.cell(4));
			foe(l, PotionShow.cell(6) - w);
			foe(l, PotionShow.cell(7) + w);
			foe(l, PotionShow.cell(8) - w);
		} else if (scene == 1) {
			foe(l, PotionShow.cell(2));
			foe(l, PotionShow.cell(6) - w);
			foe(l, PotionShow.cell(7));
		} else if (scene != 3) {
			foe(l, PotionShow.cell(5));
			foe(l, PotionShow.cell(6) - w);
			foe(l, PotionShow.cell(7) + w);
		}
		if (armor == null) {
			h.lvl = 24;
			armor = ClassArmor.upgrade(h, new ClothArmor());
			armor.identify();
			h.belongings.armor = armor;
		}
		armor.charge = 100;
	}

	private static Mob foe(Level l, int at) {
		return PotionShow.foe(l, new Gnoll(), at);
	}

	private static void charge(Hero h) {
		for (int i = 0; i < 4; i++) ClassSpecial.onFlask(h);
		PotionShow.check(!h.buff(ClassSpecial.class).ready(), "especial: 4 frascos ainda não carregam");
		ClassSpecial.onFlask(h);
		ClassSpecial s = h.buff(ClassSpecial.class);
		PotionShow.check(s.ready() && ActionIndicator.action == s, "especial: 5 frascos acendem o botão");
	}

	private static void act(String dir, Hero h, Level l, int scene) {
		Alembic a = Alchemist.alembic(h);
		if (scene == 0) {
			h.buff(ClassSpecial.class).doAction();
		} else if (scene == 4) {
			while (a.count(Alchemist.FIRE) < 1) if (!a.fill(Alchemist.FIRE)) break;
			while (a.count(Alchemist.FROST) < 1) if (!a.fill(Alchemist.FROST)) break;
			PotionShow.check(a.partners(Alchemist.FIRE).contains(Alchemist.FROST), "dois frascos: fogo com gelo");
			new Alembic.Flask(Alchemist.FIRE, Alchemist.FROST).cast(h, PotionShow.cell(6));
		} else {
			ArmorAbility p = h.heroClass.armorAbilities()[scene - 1];
			h.armorAbility = p;
			Talent.initArmorTalents(h);
			for (LinkedHashMap<Talent, Integer> tier : h.talents) if (tier.containsKey(p.talents()[1])) tier.put(p.talents()[1], 2);
			PotionShow.check(h.pointsInTalent(p.talents()[1]) == 2 && !p.desc().isEmpty(), "coroa: " + p.name());
			if (scene == 3) {
				h.HP = h.HT / 2;
				a.essence = 0;
				for (int k = 0; k < Alchemist.KINDS; k++) while (a.take(k)) ;
			}
			p.use(armor, h);
		}
	}

	private static int hp;

	private static void after(Hero h, int scene) {
		int hurt = 0, worst = 5000;
		StringBuilder what = new StringBuilder();
		for (Mob m : PotionShow.foes) {
			hurt += 5000 - m.HP;
			worst = Math.min(worst, 5000 - m.HP);
			for (Buff b : m.buffs()) if (b.type == Buff.buffType.NEGATIVE) what.append(" ").append(b.getClass().getSimpleName());
		}
		AutoTest.log("alquimia cena " + scene + " dano " + hurt + "," + what);
		if (scene != 3) PotionShow.check(worst > 0, "cena " + scene + ": todos machucados");
		if (scene == 0) PotionShow.check(h.buff(ClassSpecial.class) == null && h.ready, "especial gasto e herói livre");
		if (scene == 1) PotionShow.check(PotionShow.foes.get(0).buff(Ooze.class) != null || what.length() > 0, "caldeirão corrói");
		if (scene == 2) {
			boolean all = true;
			for (Mob m : PotionShow.foes) all &= m.buff(Burning.class) != null || m.buff(Chill.class) != null || m.buff(Poison.class) != null || m.buff(Vertigo.class) != null;
			PotionShow.check(all, "chuva: cada um com o seu efeito");
		}
		if (scene == 3) {
			Alembic a = Alchemist.alembic(h);
			PotionShow.check(a.essence == Alembic.MAX && a.count() == 2, "destilação: essência " + a.essence + ", frascos " + a.count());
		}
	}
}
