package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.AscensionChallenge;
import com.qsr.customspd.actors.mobs.npcs.Ghost;
import com.qsr.customspd.actors.mobs.npcs.Wandmaker;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.ui.BossHealthBar;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Callback;

/**
 * Músicas do Shattered 4.0: a terceira música de cada região, a versão tensa (missão do fantasma, do fabricante de varinhas
 * e a subida com o amuleto) e o final dos chefes das três últimas regiões, quando eles sangram.
 */
public class Soundtrack {

	private static final String[][] CALM = {
		{Assets.Music.SEWERS_1, Assets.Music.SEWERS_2, Assets.Music.SEWERS_3},
		{Assets.Music.PRISON_1, Assets.Music.PRISON_2, Assets.Music.PRISON_3},
		{Assets.Music.CAVES_1, Assets.Music.CAVES_2, Assets.Music.CAVES_3},
		{Assets.Music.CITY_1, Assets.Music.CITY_2, Assets.Music.CITY_3},
		{Assets.Music.HALLS_1, Assets.Music.HALLS_2, Assets.Music.HALLS_3}};
	private static final String[] TENSE = {Assets.Music.SEWERS_TENSE, Assets.Music.PRISON_TENSE, Assets.Music.CAVES_TENSE,
		Assets.Music.CITY_TENSE, Assets.Music.HALLS_TENSE};
	private static final String[] BOSS = {Assets.Music.SEWERS_BOSS, Assets.Music.PRISON_BOSS, Assets.Music.CAVES_BOSS,
		Assets.Music.CITY_BOSS, Assets.Music.HALLS_BOSS};
	private static final String[] FINALE = {null, null, Assets.Music.CAVES_BOSS_FINALE, Assets.Music.CITY_BOSS_FINALE, Assets.Music.HALLS_BOSS_FINALE};

	private static Level level;
	private static int mood;
	private static float wait;

	/** andar comum da região (0 a 4) */
	public static void region(int r) {
		if (tense()) Music.INSTANCE.play(TENSE[r], true);
		else calm(r);
	}

	public static void calm(int r) {
		String[] m = CALM[r];
		Music.INSTANCE.playTracks(new String[]{m[0], m[1], m[1], m[0], m[2], m[2]}, new float[]{1f, 1f, 0.5f, 0.25f, 1f, 0.5f}, false);
	}

	public static void boss(int r) {
		Music.INSTANCE.play(FINALE[r] != null && finale() ? FINALE[r] : BOSS[r], true);
	}

	private static boolean finale() {
		return BossHealthBar.isAssigned() && BossHealthBar.isBleeding();
	}

	private static boolean tense() {
		return Ghost.Quest.active() || Wandmaker.Quest.active()
				|| (Dungeon.hero != null && Dungeon.hero.buff(AscensionChallenge.class) != null);
	}

	private static int mood() {
		return (tense() ? 1 : 0) + (finale() ? 2 : 0);
	}

	/** a cada segundo: se o clima do andar mudou, abaixa a música e toca a nova */
	public static void update() {
		if (Dungeon.level == null || Dungeon.hero == null) return;
		if (level != Dungeon.level) {
			level = Dungeon.level;
			mood = mood();
			return;
		}
		wait += Game.elapsed;
		if (wait < 1f) return;
		wait = 0;
		int now = mood();
		if (now == mood) return;
		//o chefe que morreu já troca a música sozinho
		boolean bossOver = (mood & 2) != 0 && (now & 2) == 0;
		mood = now;
		if (bossOver) return;
		Music.INSTANCE.fadeOut(1f, new Callback() {
			@Override
			public void call() {
				if (Dungeon.level != null) Dungeon.level.playLevelMusic();
			}
		});
	}
}
