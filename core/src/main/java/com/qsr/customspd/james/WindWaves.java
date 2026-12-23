package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

/**
 * Vento da Druida, com o desenho do James (folha recortada por tools/make_vento_druida.py): ondas de vento nascem
 * uma atrás da outra em linha reta, cada uma maior que a anterior, e no inimigo sobe o redemoinho grande, que estoura.
 */
public class WindWaves extends Image {

	private static final int W = 48, H = 52, FOOT = 48;
	/** intervalo entre uma casa e a seguinte, e quanto dura cada quadro */
	private static final float TRAVEL = 0.09f, FRAME = 0.075f;
	/** quadros de cada tamanho de onda: cresce, depois se desfaz; o último é o redemoinho no alvo */
	private static final int[][] WAVES = {
			{0, 1, 1, 0, 13, 14},
			{0, 1, 2, 2, 1, 12, 13, 14},
			{0, 1, 2, 3, 3, 7, 11, 12, 13, 14},
			{0, 1, 2, 3, 7, 8, 10, 11, 12, 13, 14}};
	private static final int[] WHIRL = {0, 1, 2, 3, 4, 5, 5, 6, 6, 9, 10, 11, 12, 13, 14};
	/** o redemoinho bate quando chega ao tamanho cheio */
	private static final int STRIKE = 5;
	/** as ondas do caminho batem quando passam pela casa */
	private static final int PASS = 2;

	private final int[] frames;
	private final int strike;
	private float time;
	private Callback hit;

	private WindWaves(int[] frames, PointF foot, boolean left, float delay, Callback hit) {
		super(Asset.getAssetFilePath(GeneralAsset.JAMES_DRUID_WIND));
		this.frames = frames;
		this.hit = hit;
		strike = frames == WHIRL ? STRIKE : PASS;
		time = -delay;
		flipHorizontal = left;
		frame(frames[0] * W, 0, W, H);
		x = foot.x - W / 2f;
		y = foot.y - FOOT;
		visible = false;
	}

	/** solta as ondas de `from` até `to`; `hit` vem quando o redemoinho chega ao tamanho cheio */
	public static void cast(Group parent, int from, int to, Callback hit) {
		cast(parent, from, to, hit, null);
	}

	/** pass[i] vem quando a onda da casa i do caminho (1 = ao lado de quem ataca) passa por ela */
	public static void cast(Group parent, int from, int to, Callback hit, Callback[] pass) {
		PointF a = DungeonTilemap.tileCenterToWorld(from), b = DungeonTilemap.tileCenterToWorld(to);
		boolean left = b.x < a.x;
		int steps = Math.max(1, Dungeon.level.distance(from, to));
		//quem está mais para baixo na tela fica na frente
		boolean up = b.y < a.y;
		for (int n = 1; n <= steps; n++) {
			int i = up ? steps + 1 - n : n;
			PointF foot = PointF.inter(a, b, i / (float) steps);
			foot.y += 2; //a mesma linha dos pés dos personagens, que o jogo desenha 6 pixels acima da borda da casa
			boolean last = i == steps;
			int size = Math.min(WAVES.length - 1, Math.round((i - 1) * (WAVES.length - 1) / Math.max(1f, steps - 2)));
			parent.addToFront(new WindWaves(last ? WHIRL : WAVES[size], foot, left, (i - 1) * TRAVEL, last ? hit : pass == null ? null : pass[i]));
		}
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (time < 0) return;
		int k = (int) (time / FRAME);
		if (hit != null && k >= strike) {
			Callback c = hit;
			hit = null;
			c.call();
		}
		if (k >= frames.length) {
			killAndErase();
			destroy();
			return;
		}
		visible = true;
		frame(frames[k] * W, 0, W, H);
	}
}
