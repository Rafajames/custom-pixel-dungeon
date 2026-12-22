package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Ending;
import com.qsr.customspd.james.Regions;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.james.WndWorld;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

/**
 * Prévia do menu dos andares (teste automático com JAMES_VITRINE=mapa, janela em pé como no celular):
 * fotos do mapa-múndi e das 5 regiões, depois grava o herói andando no mundo até a Região 3,
 * escolhendo a mini região 2 e descendo para o andar.
 */
public class MapShow {

	public static final boolean ON = "mapa".equals(System.getenv("JAMES_VITRINE"));

	private static int frame = 0, step = 0, wait = 0;
	private static boolean leaving = false;

	/** true enquanto o herói está descendo para o andar escolhido */
	public static boolean busy() {
		return ON && leaving;
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static <T> T find(Class<T> type) {
		for (Gizmo g : Game.scene().snapshot()) if (type.isInstance(g)) return type.cast(g);
		return null;
	}

	public static void frame(String dir) {
		if (leaving) {
			if (Game.scene() instanceof GameScene && !"1".equals(Dungeon.levelName)) {
				//chegou no andar escolhido
				for (int i = 0; i < 20; i++) capture(dir + "/mapa/q" + String.format("%04d", frame++) + ".png");
				AutoTest.log("OK previa mapa chegou no andar " + Dungeon.floorLabel() + " (" + Dungeon.levelName + ")");
				Game.fixedStep = 0;
				AutoTest.finish();
				return;
			}
			if (++wait % 2 == 0) capture(dir + "/mapa/q" + String.format("%04d", frame++) + ".png");
			if (wait > 1500) {
				AutoTest.log("FALHA previa mapa: não desceu para o andar");
				AutoTest.finish();
			}
			return;
		}
		Game.fixedStep = 1 / 30f;
		Ending.State s = Ending.state(Dungeon.hero);
		step++;
		try {
			//fotos paradas: mundo no começo do jogo e cada região
			if (step == 1) {
				closeAll();
				s.deepestDepth = 0;
				GameScene.show(new WndWorld(0));
			}
			if (step == 20) {
				capture(dir + "/mapa_mundo_inicio.png");
				closeAll();
			}
			for (int r = 0; r < Regions.COUNT; r++) {
				int at = 25 + r * 25;
				if (step == at) {
					s.deepestDepth = Regions.FIRST[r][2];
					GameScene.show(new WndRegion(r));
				}
				if (step == at + 20) {
					capture(dir + "/mapa_regiao_" + (r + 1) + ".png");
					closeAll();
				}
			}
			//animação: vencidas as regiões 1 e 2, chegou ao andar 60 (Gelo)
			final int A = 160;
			if (step == A) {
				s.deepestDepth = 60;
				GameScene.show(new WndWorld(0));
			}
			if (step >= A) {
				if (step % 2 == 0) capture(dir + "/mapa/q" + String.format("%04d", frame++) + ".png");
				WndWorld world = find(WndWorld.class);
				WndRegion region = find(WndRegion.class);
				if (step == A + 25 && world != null) world.onMapClick(world.at(Regions.TOWN_AT[3]).x, world.at(Regions.TOWN_AT[3]).y);
				if (step == A + 45 && world != null) world.onMapClick(world.at(Regions.TOWN_AT[1]).x, world.at(Regions.TOWN_AT[1]).y);
				if (step == A + 65 && world != null) world.onMapClick(world.at(Regions.TOWN_AT[2]).x, world.at(Regions.TOWN_AT[2]).y);
				if (step == A + 85 && world != null) world.travel();
				if (region != null) {
					if (wait == 0) wait = step;
					if (step == wait + 30) region.choose(0);
					if (step == wait + 50) region.choose(1);
					if (step == wait + 70) {
						region.travel();
						leaving = true;
						wait = 0;
					}
				}
				if (step > A + 1200) {
					AutoTest.log("FALHA previa mapa: o herói não chegou");
					AutoTest.finish();
				}
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa mapa: " + e);
			AutoTest.finish();
		}
	}

	private static void capture(String path) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
