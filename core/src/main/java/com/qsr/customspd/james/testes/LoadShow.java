package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.journal.Document;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.watabou.noosa.Game;

/** Vitrine "telas": a pintura de cada região com a história, na primeira vez que se chega lá (item 48 do Shattered). */
public class LoadShow {

	public static final boolean ON = "telas".equals(System.getenv("JAMES_VITRINE"));
	private static int photo = 0, step = 0;
	private static boolean done;

	public static boolean busy() {
		return ON && step > 0;
	}

	public static void frame(String dir) {
		if (done) return;
		step++;
		if (Game.scene() instanceof GameScene) {
			if (RoomsShow.TALL) Gdx.graphics.setWindowedMode(432, 768);
			int depth = photo * 5 + 1;
			Document.INTROS.deletePage(photo + 1);
			Statistics.deepestFloor = depth - 1;
			InterlevelScene.curTransition = new LevelTransition();
			InterlevelScene.curTransition.destLevel = String.valueOf(depth);
			InterlevelScene.curTransition.destType = LevelTransition.Type.REGULAR_ENTRANCE;
			InterlevelScene.curTransition.departLevel = Dungeon.levelName;
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			ShatteredPixelDungeon.switchNoFade(InterlevelScene.class);
			step = 1;
			return;
		}
		if (!(Game.scene() instanceof InterlevelScene) || step != 200) return;
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/tela_" + photo + ".png"), p, -1, true);
		p.dispose();
		AutoTest.log("OK shattered telas: " + photo);
		if (++photo < 5) {
			((InterlevelScene) Game.scene()).skipStory();
		} else {
			done = true;
			AutoTest.finish();
		}
	}
}
