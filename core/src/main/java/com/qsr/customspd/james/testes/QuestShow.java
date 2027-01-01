package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.food.MysteryMeat;
import com.qsr.customspd.james.Ending;
import com.qsr.customspd.james.QuestLine;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.Villager;
import com.qsr.customspd.james.VillagerSprite;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

/**
 * Prévia das missões sem ordem (JAMES_VITRINE=missoes): conversa de verdade com os moradores da vila inicial, aceita as
 * missões de vários sem cumprir nenhuma, abre os pedidos da alquimista e entrega uma no meio.
 */
public class QuestShow {

	public static final boolean ON = "missoes".equals(System.getenv("JAMES_VITRINE"));

	private static final Class<?>[] WHO = {Villager.Farmer.class, Villager.Man.class, Villager.Elder.class, Villager.Baker.class, null, Villager.Baker.class};
	private static int step = 0, frame = 0, wait = 0;
	private static boolean started = false, asked = false;

	public static boolean busy() {
		return ON && started;
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	/** aperta uma opção da janela aberta, como o toque do jogador */
	private static void choose(int index) throws Exception {
		WndOptions w = null;
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof WndOptions) w = (WndOptions) g;
		if (w == null) throw new IllegalStateException("no options window at step " + step);
		w.hide();
		java.lang.reflect.Method m = w.getClass().getDeclaredMethod("onSelect", int.class);
		m.setAccessible(true);
		m.invoke(w, index);
	}

	private static Mob find() {
		for (Mob m : Dungeon.level.mobs) {
			if (WHO[step] == null ? m.sprite instanceof VillagerSprite.Alchemist : WHO[step].isInstance(m)) return m;
		}
		throw new IllegalStateException("villager not found at step " + step);
	}

	public static void frame(String dir) {
		started = true;
		Game.fixedStep = 1 / 30f;
		if (++wait > 3000) {
			AutoTest.log("FAIL quests preview: stopped at step " + step);
			AutoTest.finish();
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
		if (!Towns.KEYS[0].equals(Dungeon.levelName)) {
			if (!asked) {
				asked = true;
				closeAll();
				WndRegion.go(Towns.KEYS[0]);
			}
			return;
		}
		try {
			Hero hero = Dungeon.hero;
			frame++;
			if (step == 0 && frame < 20) return;
			int f = step == 0 ? frame - 20 : frame;
			if (f == 0 || (f == 1 && step > 0)) {
				closeAll();
				if (step == 5) new MysteryMeat().quantity(3).collect();
				Mob who = find();
				for (int d : com.watabou.utils.PathFinder.NEIGHBOURS8) {
					int c = who.pos + d;
					if (Dungeon.level.passable[c] && Dungeon.level.findMob(c) == null) { hero.pos = c; break; }
				}
				hero.sprite.place(hero.pos);
				Dungeon.observe();
				GameScene.updateFog();
				Camera.main.snapTo(who.sprite.center());
				who.interact(hero);
			}
			if (f == 10 && WHO[step] == com.qsr.customspd.james.Villager.Baker.class) choose(0); //"Missão", e não a comida
			if (f == 25) capture(dir + "/missoes_" + (step + 1) + ".png");
			if (f == 27) {
				if (WHO[step] == null) choose(1);
				else if (step < 5) choose(0);
			}
			if (f == 35 && WHO[step] == null) choose(0);
			if (f == 45) {
				step++;
				frame = 0;
				if (step == WHO.length) {
					int open = 0;
					for (int id : QuestLine.all(0)) if (QuestLine.taken(hero, 0, id) && !QuestLine.done(hero, 0, id)) open++;
					boolean ok = open == 4 && QuestLine.done(hero, 0, QuestLine.BAKER) && Integer.bitCount(Ending.state(hero).questsDone) == 1;
					AutoTest.log((ok ? "OK" : "FAIL") + " quests together in the village: " + open + " open, 1 paid");
					AutoTest.finish();
				}
			}
		} catch (Throwable e) {
			AutoTest.log("FAIL quests preview: " + e);
			AutoTest.finish();
		}
	}

	private static void capture(String path) {
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
