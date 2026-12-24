package com.qsr.customspd.james;

import com.qsr.customspd.sprites.MissileSprite;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/**
 * Flecha do Tiro Espiritual da Atiradora: os próprios desenhos do Gemini que o James escolheu (23/12), recortados por
 * tools/make_tiro_espiritual.py. Acompanha a flecha comum, que voa escondida: o acerto, o dano e o tempo do tiro são os dela.
 * Quadros: 0 flecha, 1 voo inicial, 2 velocidade máxima, 3 impacto, 4 explosão, 5 dissipação.
 */
public class SniperFx extends Image {

	/** velocidade do especial, em pixels por segundo (a flecha comum voa a 360): dá tempo de ver o desenho */
	public static final float SPEED = 260f;

	private static final String SHEET = "sprites/james_tiro_espiritual.png";
	private static final int W = 64, H = 48, TIP = 60;
	/** pixels do jogo para cada ponto do desenho */
	private static final float SIZE = 0.45f;
	private static final float IMPACT = 0.1f, BLAST = 0.32f, END = 0.55f;

	private final MissileSprite arrow;
	private final PointF from, to;
	private final float len, turn;
	private float time = 0;
	private boolean landed = false, soft = false;

	/** `from` e `to` são os centros do caminho; sem `arrow` é a flecha parada no arco */
	private SniperFx(MissileSprite arrow, PointF from, PointF to) {
		super(SHEET);
		this.arrow = arrow;
		this.from = from;
		this.to = to;
		len = PointF.distance(from, to);
		turn = (float) Math.toDegrees(Math.atan2(to.y - from.y, to.x - from.x));
		show(0, from, turn, SIZE);
	}

	/** a flecha voando */
	public static SniperFx fly(MissileSprite arrow, PointF from, PointF to) {
		return new SniperFx(arrow, from, to);
	}

	/** a flecha encaixada no arco; quem carrega o tiro move a ponta com `nock` */
	static SniperFx still(PointF from, PointF to) {
		return new SniperFx(null, from, to);
	}

	void nock(PointF tip) {
		show(0, tip, turn, SIZE);
	}

	/** põe a ponta (ou o centro do estouro) do quadro em `p` */
	private void show(int k, PointF p, float angle, float size) {
		frame(k * W, 0, W, H);
		origin.set(k < 3 ? TIP : W / 2f, H / 2f);
		scale.set(size);
		this.angle = angle;
		x = p.x - origin.x;
		y = p.y - origin.y;
	}

	/** desenho macio; só pode ser ligado aqui, porque a rajada cria a flecha fora da linha de execução da tela */
	@Override
	public void draw() {
		if (!soft) {
			soft = true;
			texture.filter(Texture.LINEAR, Texture.LINEAR);
		}
		super.draw();
	}

	@Override
	public void update() {
		super.update();
		if (arrow == null) return;
		if (!landed) {
			PointF c = arrow.center();
			float gone = PointF.distance(from, c);
			if (arrow.alive && gone < len - 0.5f) {
				show(gone < 16 ? 0 : gone < 36 ? 1 : 2, c, turn, SIZE);
				return;
			}
			landed = true;
		}
		time += Game.elapsed;
		if (time < IMPACT) show(3, to, turn, SIZE);
		else if (time < BLAST) {
			float k = (time - IMPACT) / (BLAST - IMPACT);
			show(4, to, 0, SIZE * (0.7f + 0.4f * (float) Math.sqrt(k)));
			alpha(k < 0.6f ? 1 : 1 - (k - 0.6f) * 1.5f);
		} else if (time < END) {
			float k = (time - BLAST) / (END - BLAST);
			show(5, to, 0, SIZE * (1 + 0.3f * k));
			alpha(1 - k * k);
		} else killAndErase();
	}
}
