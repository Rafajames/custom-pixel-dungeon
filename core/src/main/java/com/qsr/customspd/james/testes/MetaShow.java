package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.PowerShortcut;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.QuickSlotButton;
import com.watabou.noosa.Game;

import java.util.Arrays;
import java.util.LinkedHashMap;

/**
 * Vitrine "energia" (James 25/12): a Metamorfa com a tela de jogo inteira. Com menos de 100% o animal é recusado;
 * com 100% ela vira lobo, a energia desce a cada turno e em 0% ela volta ao normal. Depois, o urso com o especial.
 */
public class MetaShow {

	public static final boolean ON = "energia".equals(System.getenv("JAMES_VITRINE"));
	/** t = toca no botão do animal, a = ataca o rato, c = ataca até encher, v = ataca até voltar ao normal, e = energia para o próximo passo, f = fim */
	private static final String[] STEPS = {"e82", "t0", "c", "t0", "v", "a", "e100", "t1", "a", "t1", "v", "a", "f"};
	private static final int GAP = 40;
	private static int step = -1, frame = 0, wait = 0, shots = 0;
	private static Rat rat;
	private static boolean ok = true;
	private static final StringBuilder bars = new StringBuilder();

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (step < 0) {
			Game.fixedStep = 1 / 30f;
			if (!Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine energia: area");
				AutoTest.finish();
				return;
			}
			setup(hero, l);
			step = 0;
			return;
		}
		hero.HP = hero.HT;
		//longe da parede de trás, o urso não empurra o rato para fora do alcance
		rat.HP = rat.HT;
		frame++;
		if (frame % 2 == 0) capture(dir);
		if (++wait < GAP || !hero.ready || hero.sprite.isMoving) return;
		wait = 0;
		Fists core = Fists.of(hero);
		bars.append(' ').append(core.energy()).append(MetaForm.current(hero) >= 0 ? "*" : "");
		String s = STEPS[step++];
		if (s.equals("c") && core.energy() < 100 || s.equals("v") && MetaForm.active(hero)) step--;
		else if (s.equals("c") || s.equals("v")) {
			//encheu, ou voltou ao normal: vai direto ao próximo passo
			wait = GAP;
			return;
		}
		if (s.equals("f")) {
			ok &= !MetaForm.active(hero);
			AutoTest.log((ok ? "OK" : "FALHA") + " vitrine energia (* = animal):" + bars);
			Game.fixedStep = 0;
			AutoTest.finish();
		} else if (s.startsWith("e")) {
			core.gain(Integer.parseInt(s.substring(1)) - core.energy());
		} else if (s.startsWith("t")) {
			int form = s.charAt(1) - '0', energy = core.energy(), was = MetaForm.current(hero);
			PowerShortcut.find(hero, MetaForm.POWERS[form]).execute(hero);
			if (was < 0) ok &= (MetaForm.current(hero) == form) == (energy >= 100);
		} else {
			//quem foi empurrado volta para o lado dela
			int side = hero.pos + 1;
			if (rat.pos != side) {
				rat.pos = side;
				rat.sprite.place(side);
			}
			if (hero.handle(rat.pos)) hero.next();
		}
	}

	private static void setup(Hero hero, Level l) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (com.qsr.customspd.items.Heap h : new java.util.ArrayList<>(l.heaps.valueList())) h.destroy();
		for (int y = 0; y < Vitrine.H; y++) for (int x = 0; x < Vitrine.W; x++) {
			int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
			l.traps.remove(c);
			if (l.map[c] != Terrain.EMPTY) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		hero.lvl = 15;
		hero.updateHT(true);
		hero.subClass = MetaForm.SUBCLASS;
		Talent.initSubclassTalents(hero);
		Talent[] meta = {Talent.SC_FLAMELORD_1, Talent.SC_FLAMELORD_2, Talent.SC_FLAMELORD_3};
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) for (Talent t : meta) if (tier.containsKey(t)) tier.put(t, 1);
		if (hero.buff(PowerCore.class) == null) Buff.affect(hero, PowerCore.class);
		for (int slot = 0; slot < 3; slot++) {
			if (PowerShortcut.find(hero, MetaForm.POWERS[slot]) == null) PowerShortcut.add(hero, MetaForm.POWERS[slot]);
			QuickSlotButton.set(slot, PowerShortcut.find(hero, MetaForm.POWERS[slot]));
		}
		QuickSlotButton.refresh();
		hero.pos = Vitrine.cell(Vitrine.x0 + 3, Vitrine.y0 + Vitrine.H / 2);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		rat = Vitrine.rat(hero.pos + 1);
		rat.HP = rat.HT = 5000;
		rat.defenseSkill = 0;
		Arrays.fill(l.visited, true);
		Dungeon.observe();
		GameScene.updateFog();
		com.watabou.noosa.Camera.main.snapTo(hero.sprite.center());
	}

	private static void capture(String dir) {
		int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, w, h);
		PixmapIO.writePNG(Gdx.files.absolute(String.format("%s/energia_%04d.png", dir, shots++)), p, 3, true);
		p.dispose();
	}
}
