package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.CustomMob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.TalentButton;
import com.qsr.customspd.ui.TalentsPane;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndSettings;
import com.qsr.customspd.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;

/** Vitrine "textos": fotos da ficha dos poderes, dos Ajustes, da fala do Guarda Fantasma e das árvores de talentos. */
public class TextShow {

	public static final boolean ON = "textos".equals(System.getenv("JAMES_VITRINE"));

	private static final Object[][] POWERS = {
			{HeroClass.ARCHER, HeroSubClass.NONE, new int[]{31, 35, 36, 37, 43, 44}},
			{HeroClass.SUMMONER, HeroSubClass.NECROMANCER, new int[]{4, 28, 29, 34}},
			{HeroClass.DRUID, com.qsr.customspd.james.ElementalForm.SUBCLASS, new int[]{Fists.LAVA}},
			{HeroClass.DRUID, MetaForm.SUBCLASS, new int[]{MetaForm.POWERS[0]}},
	};
	private static final Object[][] TREES = {
			{HeroClass.SPECTRAL, HeroSubClass.NONE, Talent.SP_VENGEFUL},
			{HeroClass.SPECTRAL, HeroSubClass.VEILWALKER, Talent.SP_VENGEFUL},
			{HeroClass.SUMMONER, HeroSubClass.NONE, Talent.SU_MASTERY},
			{HeroClass.SUMMONER, HeroSubClass.NECROMANCER, Talent.SU_MASTERY},
			{HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, Talent.SU_MASTERY},
	};

	private static int step = 0, wait = 0;
	private static String name;
	private static Window wnd;

	private static void become(HeroClass cls, HeroSubClass sub) {
		Hero hero = Dungeon.hero;
		hero.heroClass = cls;
		hero.subClass = sub;
		hero.armorAbility = null;
		hero.talents.clear();
		Talent.initClassTalents(hero);
		Talent.initSubclassTalents(hero);
		hero.lvl = 45;
		hero.STR = 14;
		hero.updateHT(true);
		hero.HP = hero.HT;
		hero.belongings.weapon = null;
		if (hero.buff(PowerCore.class) == null) Buff.affect(hero, PowerCore.class);
		if (hero.belongings.getItem(SpiritBow.class) == null) hero.belongings.backpack.items.add(new SpiritBow());
	}

	private static void close() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	/** monta a cena; devolve false quando acabou */
	private static boolean open(int n) {
		for (Object[] row : POWERS) {
			int[] list = (int[]) row[2];
			if (n >= list.length) { n -= list.length; continue; }
			become((HeroClass) row[0], (HeroSubClass) row[1]);
			name = "poder_" + list[n];
			wnd = new WndTitledMessage(new Image(Asset.getAssetFilePath(Fists.icon(list[n]))), Fists.title(list[n]), Fists.describe(list[n]));
			AutoTest.log("INFO texto " + list[n] + ": " + Fists.describe(list[n]).replace("\n", " "));
			return true;
		}
		for (Object[] row : TREES) {
			if (n-- > 0) continue;
			become((HeroClass) row[0], (HeroSubClass) row[1]);
			Talent talent = (Talent) row[2];
			boolean there = Dungeon.hero.talents.get(2).containsKey(talent);
			int before = Dungeon.hero.talentPointsAvailable(3), normal = Fists.boost(1000);
			for (int i = 0; i < 2 && there; i++) Dungeon.hero.upgradeTalent(talent);
			int full = Fists.boost(1000);
			Dungeon.hero.HP = Dungeon.hero.HT / 4;
			int hurt = Fists.boost(1000);
			Dungeon.hero.HP = Dungeon.hero.HT;
			AutoTest.log("INFO talento " + talent + " " + row[1] + " aparece=" + there + " pontos " + before + " -> " + Dungeon.hero.talentPointsAvailable(3)
					+ ", dano de 1000: " + normal + " -> " + full + " com vida cheia, " + hurt + " com pouca vida");
			name = "talentos_" + row[0] + "_" + row[1];
			final TalentsPane pane = new TalentsPane(TalentButton.Mode.UPGRADE);
			wnd = new Window() {{
				add(pane);
				pane.setRect(0, 0, 120, 10);
				int h = (int) Math.min(pane.content().height(), PixelScene.uiCamera.height - 12);
				resize(120, h);
				pane.setRect(0, 0, 120, h);
			}};
			return true;
		}
		//faixas 5 e 6 de quem tem talento próprio, e a ficha de cada um
		for (HeroClass cls : new HeroClass[]{HeroClass.SPECTRAL, HeroClass.WARRIOR}) {
			if (n >= 3) { n -= 3; continue; }
			become(cls, HeroSubClass.NONE);
			if (n > 0) {
				Talent talent = n == 1 ? com.qsr.customspd.james.ExclusiveTalents.legendary(cls) : com.qsr.customspd.james.ExclusiveTalents.mythic(cls);
				name = "talento_" + talent;
				wnd = new com.qsr.customspd.windows.WndInfoTalent(talent, 0, null);
				return true;
			}
			name = "faixas_" + cls;
			final TalentsPane.TalentTierPane five = new TalentsPane.TalentTierPane(Dungeon.hero.talents.get(4), 5, TalentButton.Mode.INFO);
			final TalentsPane.TalentTierPane six = new TalentsPane.TalentTierPane(Dungeon.hero.talents.get(5), 6, TalentButton.Mode.INFO);
			wnd = new Window() {{
				add(five);
				add(six);
				five.setRect(0, 2, 120, 0);
				six.setRect(0, five.bottom() + 4, 120, 0);
				resize(120, (int) six.bottom() + 2);
			}};
			return true;
		}
		if (n == 0) {
			WndSettings.last_index = 3;
			name = "ajustes";
			wnd = new WndSettings();
			return true;
		}
		if (n == 1) {
			name = "guarda";
			wnd = null;
			CustomMob guard = new CustomMob("ghostlyguard");
			for (int d : PathFinder.NEIGHBOURS8) {
				int c = Dungeon.hero.pos + d;
				if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
				guard.pos = c;
				GameScene.add(guard);
				guard.die(null);
				break;
			}
			return true;
		}
		return false;
	}

	public static void frame() {
		if (wait == 0) {
			close();
			if (!open(step)) {
				AutoTest.log("OK vitrine textos " + step);
				AutoTest.finish();
				return;
			}
			if (wnd != null) GameScene.show(wnd);
		}
		if (++wait < 15) return;
		if (wnd != null) AutoTest.shotWindow(name, wnd);
		else AutoTest.shot(name);
		step++;
		wait = 0;
	}
}
