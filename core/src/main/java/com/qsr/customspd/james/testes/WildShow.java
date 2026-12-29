package com.qsr.customspd.james.testes;

import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Slow;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.james.FlaskMarks;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.Alchemist;
import com.qsr.customspd.james.Alembic;
import com.qsr.customspd.james.FlaskQuick;
import com.qsr.customspd.james.WildFlask;
import com.qsr.customspd.james.WndAlembic;
import com.qsr.customspd.james.WndFlasks;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.ActionIndicator;

/** Vitrine "frasco": os cinco efeitos do frasco surpresa, o frasco no botão de ação, o menu e a lista. A cena é a de PotionShow. */
class WildShow {

	static final boolean ON = "frasco".equals(System.getenv("JAMES_VITRINE"));
	private static final int LONG = 80, BUTTON = 200;
	private static final Class[] BUFF = {FlaskMarks.Corroded.class, Slow.class, FlaskMarks.Smoke.class, Weakness.class, FlaskMarks.Unstable.class};

	private static int scene = 0, f = 0, tries = 0, seen = 0;

	/** diz se acabou */
	@SuppressWarnings("unchecked")
	static boolean frame(String dir, Hero h, Level l) {
		Alembic a = Alchemist.alembic(h);
		if (scene < WildFlask.COUNT) {
			if (f == 0) {
				if (!h.ready) return false;
				set(h, l, false);
				seen = 0;
			}
			if (f == 10) a.new Acid(scene).cast(h, PotionShow.cell(6));
			Mob m = f == 0 ? null : PotionShow.foes.get(0);
			if (f > 10 && scene < BUFF.length && m.buff(BUFF[scene]) != null) seen = 1;
			if (f == 40 && m.HP == 5000 && ++tries < 8) { //errou o arremesso: de novo
				f = 0;
				return false;
			}
			if (f >= 8 && f % 2 == 0) PotionShow.shot(dir, String.format("frasco_%d_%02d", scene, f));
			if (f == 45) PotionShow.check(seen == 1, "frasco surpresa, efeito " + scene + ", dano " + (5000 - m.HP));
			step(LONG);
			return false;
		}
		if (scene == WildFlask.COUNT) return button(dir, h, l, a);
		if (f == 0) {
			int[] n = new int[WildFlask.COUNT];
			for (int i = 0; i < 5000; i++) n[WildFlask.roll(null)]++;
			boolean even = true;
			for (int x : n) even &= x > 850 && x < 1150;
			PotionShow.check(even, "os cinco efeitos saem por igual");
			GameScene.show(new WndAlembic(a, h));
		}
		if (f == 12) {
			PotionShow.shot(dir, "frasco_menu");
			PotionShow.hide();
			GameScene.show(new WndFlasks(h));
		}
		if (f == 24) {
			PotionShow.shot(dir, "frasco_lista");
			PotionShow.hide();
			return true;
		}
		f++;
		return false;
	}

	/** segurar o surpresa e tocar no botão várias vezes; depois um frasco de fogo, que acaba e volta para o surpresa */
	private static boolean button(String dir, Hero h, Level l, Alembic a) {
		if (f == 0) {
			if (!h.ready) return false;
			set(h, l, false);
			while (a.take(Alchemist.FIRE)) ;
			a.fill(Alchemist.FIRE);
			FlaskQuick.of(h).set(FlaskQuick.WILD);
			PotionShow.check(ActionIndicator.action instanceof FlaskQuick, "segurar põe o frasco no botão de ação");
		}
		//quatro toques gastam quatro dos cinco frascos; depois o sobrado é tirado e o toque não faz nada
		if (f >= 10 && f <= 100 && f % 30 == 10) {
			int before = 0;
			for (Mob m : PotionShow.foes) before += m.HP;
			ActionIndicator.action.doAction();
			if (f < 100) PotionShow.check(!GameScene.isCellSelecting() && !h.ready, "um toque no botão joga sozinho no inimigo (" + before + ")");
		}
		if (f == 165) {
			FlaskQuick.of(h).set(Alchemist.FIRE);
			ActionIndicator.action.doAction();
			PotionShow.check(a.count(Alchemist.FIRE) == 0, "o botão joga o frasco de fogo preparado");
		}
		if (f == 120) while (a.wild() > 0) a.takeWild();
		if (f == 130) ActionIndicator.action.doAction();
		if (f == 131) PotionShow.check(a.wild() == 0 && FlaskQuick.of(h).holds(FlaskQuick.WILD), "sem frasco surpresa, o toque não gasta a vez");
		if (f == BUTTON - 1) PotionShow.check(a.wild() == 0 || a.count(Alchemist.FIRE) == 0, "botão com o surpresa");
		if (f % 2 == 0) PotionShow.shot(dir, String.format("botao_%03d", f));
		step(BUTTON);
		return false;
	}

	private static void step(int len) {
		if (++f < len) return;
		f = 0;
		tries = 0;
		scene++;
	}

	private static void set(Hero h, Level l, boolean three) {
		PotionShow.clear(l);
		PotionShow.stand(h, l, 1);
		Buff.detach(h, Slow.class);
		PotionShow.foe(l, new Gnoll(), PotionShow.cell(6));
		if (!three) return;
		PotionShow.foe(l, new Gnoll(), PotionShow.cell(7) - l.width());
		PotionShow.foe(l, new Gnoll(), PotionShow.cell(7) + l.width());
	}
}
