package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/** Animações novas feitas só com partículas. São apenas visuais. */
public class Fx {

	private static class Dot extends PixelParticle {
		float full;
		@Override
		public void update() {
			super.update();
			if (!alive) {
				if (parent != null) parent.erase(this);
				return;
			}
			float p = left / lifespan;
			size(full * (0.3f + 0.7f * p));
			alpha(Math.min(1f, p * 2f));
		}
	}

	/** ponto no chão, por baixo dos personagens */
	public static void floorDot(float x, float y, int color, float size, float life){
		Dot d = new Dot();
		d.reset(x, y, color, size, life);
		d.full = size;
		d.speed.set(0, 0);
		GameScene.floorEffect(d);
	}

	public static void dot(float x, float y, float vx, float vy, int color, float size, float life){
		Dot d = new Dot();
		d.reset(x, y, color, size, life);
		d.full = size;
		d.speed.set(vx, vy);
		GameScene.effect(d);
	}

	private static PointF at(int cell){
		return DungeonTilemap.tileCenterToWorld(cell);
	}

	/** explosão de faíscas */
	public static void burst(int cell, int color, int amount){
		PointF c = at(cell);
		for (int i = 0; i < amount; i++){
			float a = Random.Float(6.283f), s = Random.Float(20, 60);
			dot(c.x, c.y, (float)Math.cos(a)*s, (float)Math.sin(a)*s, color, Random.Float(1, 3), Random.Float(0.2f, 0.45f));
		}
	}

	/** onda de choque circular; radius em casas */
	public static void ring(int cell, int color, float radius){
		PointF c = at(cell);
		float life = 0.4f, speed = radius * DungeonTilemap.SIZE / life;
		for (int i = 0; i < 40; i++){
			float a = i * 6.283f / 40;
			dot(c.x, c.y, (float)Math.cos(a)*speed, (float)Math.sin(a)*speed, color, 2.5f, life);
		}
	}

	/** corte em forma de meia-lua */
	public static void slash(int cell, int color){
		PointF c = at(cell);
		float start = Random.Float(6.283f);
		for (int i = 0; i < 18; i++){
			float a = start + i * 0.13f;
			float x = (float)Math.cos(a), y = (float)Math.sin(a);
			dot(c.x + x*7, c.y + y*7, x*14, y*14, color, 1 + 2.5f*(float)Math.sin(i * 3.14f / 17), 0.22f);
		}
	}

	/** meteoro caindo na casa */
	public static void meteor(int cell){
		PointF c = at(cell);
		float life = 0.35f;
		for (int i = 0; i < 14; i++){
			float h = 70 + i*3;
			dot(c.x + h*0.4f, c.y - h, -h*0.4f/life, h/life, i < 5 ? 0xFFEE88 : 0xFF6622, 6 - i*0.3f, life);
		}
	}

	/** partículas sendo sugadas para o centro */
	public static void vortex(int cell, int color, float radius){
		PointF c = at(cell);
		float life = 0.6f;
		for (int i = 0; i < 70; i++){
			float a = Random.Float(6.283f), r = Random.Float(0.5f, 1f) * radius * DungeonTilemap.SIZE;
			float x = (float)Math.cos(a)*r, y = (float)Math.sin(a)*r;
			dot(c.x + x, c.y + y, (-x - y*0.6f)/life, (-y + x*0.6f)/life, color, Random.Float(1.5f, 3), life);
		}
	}

	/** efeito que sobe do chão: faíscas nascem numa roda no chão e sobem girando (invocação do cavaleiro de osso) */
	public static void rise(int cell, int color, float radius){
		PointF c = at(cell);
		float life = 0.9f;
		for (int i = 0; i < 60; i++){
			float a = Random.Float(6.283f), r = Random.Float(0.6f, 1f) * radius * DungeonTilemap.SIZE;
			float x = (float)Math.cos(a)*r, y = (float)Math.sin(a)*r * 0.5f;
			float swirl = Random.Float(6f, 12f);
			dot(c.x + x, c.y + y, -y * swirl / life, -Random.Float(18f, 34f), color, Random.Float(1.5f, 2.5f), life);
		}
	}

	/** impacto de golpe do herói */
	public static void impact(Char enemy, int damage){
		if (!Cheats.impact() || enemy.sprite == null) return;
		boolean heavy = !enemy.isAlive() || damage >= enemy.HT / 3;
		slash(enemy.pos, 0xFFFFFF);
		burst(enemy.pos, heavy ? 0xFFCC33 : 0xFF5544, heavy ? 18 : 8);
		if (heavy) ring(enemy.pos, 0xFFDD88, 1f);
		Camera.main.shake(heavy ? 3f : 1f, heavy ? 0.2f : 0.1f);
	}

	/** faíscas amarelas e brancas num ponto (raio) */
	public static void sparks(PointF c, int amount){
		for (int i = 0; i < amount; i++){
			float a = Random.Float(6.283f), s = Random.Float(15, 45);
			dot(c.x, c.y, (float)Math.cos(a)*s, (float)Math.sin(a)*s, Random.Int(2) == 0 ? 0xFFE94D : 0xFFFFFF, Random.Float(1, 2), Random.Float(0.15f, 0.35f));
		}
	}

	private static final int[] FIRE = {0xFFF3A0, 0xFFB02E, 0xFFB02E, 0xE8501A, 0xE8501A, 0x7A1D12};

	/** explosão da bola de fogo: clarão, chamas e brasas */
	public static void fireBlast(int cell, int power){
		PointF c = at(cell);
		dot(c.x, c.y, 0, 0, 0xFFF3A0, 10 + 3*power, 0.15f);
		for (int i = 0; i < 12 + 8*power; i++){
			float a = Random.Float(6.283f), s = Random.Float(20, 50 + 10*power);
			dot(c.x, c.y, (float)Math.cos(a)*s, (float)Math.sin(a)*s, FIRE[Random.Int(FIRE.length)], Random.Float(2, 4), Random.Float(0.25f, 0.5f));
		}
	}

	/** rastro da bola de fogo: chamas que encolhem e um pouco de fumaça */
	public static void fireTrail(PointF c, int power){
		for (int i = 0; i < 1 + power; i++){
			dot(c.x + Random.Float(-2, 2), c.y + Random.Float(-2, 2), Random.Float(-6, 6), Random.Float(-14, -2),
					FIRE[Random.Int(FIRE.length)], Random.Float(2, 3 + power), Random.Float(0.3f, 0.6f));
		}
		if (Random.Int(3) == 0) dot(c.x, c.y, Random.Float(-4, 4), -10, 0x4A3A3A, 2.5f, 0.6f);
	}

	/** rastro do cristal de gelo */
	public static void frostTrail(PointF c){
		dot(c.x + Random.Float(-2, 2), c.y + Random.Float(-2, 2), Random.Float(-4, 4), Random.Float(-4, 4),
				Random.Int(2) == 0 ? 0x9FDCFF : 0xE6F8FF, Random.Float(1, 2), 0.35f);
	}

	/** cristais de gelo que brotam do chão; delay em segundos para crescer depois do alvo */
	public static void iceSpikes(int cell, float delay){
		spikes(cell, delay, 0xFF5AA9E6, 0xFF9FDCFF, 0xFFFFFFFF);
	}

	/** espinhos verdes que brotam do chão (armadilha de espinhos) */
	public static void thornSpikes(int cell, float delay){
		spikes(cell, delay, 0xFF2E7D32, 0xFF4CAF50, 0xFFC5E1A5);
	}

	private static void spikes(int cell, float delay, int c1, int c2, int tipc){
		PointF c = DungeonTilemap.tileToWorld(cell);
		int[][] spikes = {{3, 9}, {7, 13}, {11, 10}, {14, 7}};
		for (int[] sp : spikes){
			if (com.qsr.customspd.Dungeon.hero == null || com.qsr.customspd.Dungeon.hero.sprite == null
					|| com.qsr.customspd.Dungeon.hero.sprite.parent == null) return;
			com.qsr.customspd.Dungeon.hero.sprite.parent.addToFront(
					new Spike(c.x + sp[0], c.y + 15, sp[1] + Random.Int(-1, 2), delay + Random.Float(0.08f), c1, c2, tipc));
		}
	}

	/** geada no chão com flocos caindo; o delay faz o círculo se espalhar a partir do alvo */
	public static void frostCell(int cell, float delay){
		if (com.qsr.customspd.Dungeon.hero == null || com.qsr.customspd.Dungeon.hero.sprite == null
				|| com.qsr.customspd.Dungeon.hero.sprite.parent == null
				|| !com.qsr.customspd.Dungeon.level.heroFOV[cell]) return;
		//o quadrado azul saiu: o gelo agora é a camada IceSheet; aqui só os flocos caindo
		com.qsr.customspd.effects.CellEmitter.get(cell).start(com.qsr.customspd.effects.particles.SnowParticle.FACTORY, 0.2f, 6);
	}

	private static class FrostTile extends com.watabou.noosa.ColorBlock {
		private final int cell;
		private float t;
		private boolean snowed;
		private final float peak;

		FrostTile(int cell, float delay){
			super(DungeonTilemap.SIZE, DungeonTilemap.SIZE, Elements.water(cell) ? 0xFFA8E4FF : 0xFF78C8FF);
			this.cell = cell;
			peak = Elements.water(cell) ? 0.5f : 0.32f;
			t = -delay;
			PointF p = DungeonTilemap.tileToWorld(cell);
			x = p.x; y = p.y;
			alpha(0);
		}

		@Override
		public void update(){
			super.update();
			t += com.watabou.noosa.Game.elapsed;
			if (t < 0) return;
			if (!snowed) {
				snowed = true;
				com.qsr.customspd.effects.CellEmitter.get(cell).start(
						com.qsr.customspd.effects.particles.SnowParticle.FACTORY, 0.2f, 6);
			}
			alpha(peak * Math.max(0, Math.min(1, Math.min(t * 3, (2.5f - t) * 2))));
			if (t >= 2.5f) killAndErase();
		}
	}

	/** estilhaços de gelo caindo */
	public static void iceShatter(int cell){
		PointF c = at(cell);
		int[] cols = {0xFFFFFF, 0xE6F8FF, 0x9FDCFF, 0x5AA9E6};
		for (int i = 0; i < 14; i++){
			float a = -Random.Float(3.14f), s = Random.Float(15, 45);
			Dot d = new Dot();
			d.reset(c.x + Random.Float(-6, 6), c.y + Random.Float(-6, 4), cols[i % 4], 2, Random.Float(0.4f, 0.7f));
			d.full = 2;
			d.speed.set((float)Math.cos(a)*s, (float)Math.sin(a)*s);
			d.acc.set(0, 120);
			GameScene.effect(d);
		}
	}

	// ---------- poderes de armadura

	private static void cloud(int cell, int color, int amount, float spread){
		PointF c = at(cell);
		for (int i = 0; i < amount; i++){
			dot(c.x + Random.Float(-spread, spread), c.y + Random.Float(-spread, spread), Random.Float(-6, 6), Random.Float(-6, 2),
					color, Random.Float(3, 5), Random.Float(0.6f, 1.1f));
		}
	}

	/** golpe em área em volta do herói, com a cor e o estilo do efeito */
	public static void nova(int cell, int radius, String status){
		PointF c = at(cell);
		switch (status){
			case "PARA":
				ring(cell, 0x9A7340, radius);
				for (int i = 0; i < 24; i++){
					float a = Random.Float(6.283f), r = Random.Float(0.5f, radius) * DungeonTilemap.SIZE;
					Dot d = new Dot();
					d.reset(c.x + (float)Math.cos(a)*r, c.y + (float)Math.sin(a)*r, Random.Int(2) == 0 ? 0x8A6A3A : 0x5A4320, 3, 0.6f);
					d.full = 3; d.speed.set(0, -60); d.acc.set(0, 220);
					GameScene.effect(d);
				}
				break;
			case "BURN":
				ring(cell, 0xFFB02E, radius);
				ring(cell, 0xE8501A, radius * 0.7f);
				fireBlast(cell, 3);
				break;
			case "FROST":
				ring(cell, 0xE6F8FF, radius);
				ring(cell, 0x9FDCFF, radius * 0.6f);
				break;
			case "ROOT":
				ring(cell, 0x4CAF50, radius);
				break;
			case "POISON":
				ring(cell, 0x7FBF3F, radius);
				for (int i = 0; i < 30; i++){
					float a = Random.Float(6.283f), r = Random.Float(0.3f, radius) * DungeonTilemap.SIZE;
					dot(c.x + (float)Math.cos(a)*r, c.y + (float)Math.sin(a)*r, Random.Float(-5, 5), -6, Random.Int(2) == 0 ? 0x5FA030 : 0x9ACD32, Random.Float(3, 6), Random.Float(0.8f, 1.3f));
				}
				break;
			default:
				ring(cell, 0xFFAA33, radius);
		}
	}

	/** efeito em cada inimigo atingido por um poder */
	public static void powerHit(Char hero, Char ch, String kind, String status){
		int cell = ch.pos;
		PointF c = at(cell);
		if (kind.equals("VOLLEY") && status.equals("PARA")) {
			com.qsr.customspd.effects.Lightning.nextPower = 2;
			hero.sprite.parent.addToFront(new com.qsr.customspd.effects.Lightning(new PointF(c.x + Random.Float(-6, 6), c.y - 120), cell, null));
			return;
		}
		if (kind.equals("VOLLEY") && status.equals("NONE")) {
			//flechas caindo do céu
			for (int i = 0; i < 3; i++){
				float x = c.x + Random.Float(-6, 6);
				for (int k = 0; k < 4; k++) dot(x, c.y - 70 - k*3, 0, 260, k == 0 ? 0xFFFFFF : 0x8A6A3A, 1.5f, 0.27f);
			}
			burst(cell, 0xE6D6A0, 6);
			return;
		}
		if (status.equals("LEECH")) {
			PointF h = hero.sprite.center();
			for (int i = 0; i < 12; i++){
				float life = Random.Float(0.4f, 0.6f);
				dot(c.x, c.y, (h.x - c.x)/life + Random.Float(-15, 15), (h.y - c.y)/life + Random.Float(-15, 15), Random.Int(2) == 0 ? 0xCC1133 : 0xFF6080, 2, life);
			}
			slash(cell, 0x8A0A1A);
			return;
		}
		if (status.equals("BLEED")) {
			slash(cell, 0xFFFFFF);
			slash(cell, 0xCC2233);
			burst(cell, 0xCC1133, 10);
			return;
		}
		switch (status){
			case "FROST": iceSpikes(cell, 0.05f); break;
			case "ROOT": thornSpikes(cell, 0.05f); break;
			case "BURN": burst(cell, 0xFFB02E, 10); break;
			case "POISON": cloud(cell, 0x7FBF3F, 8, 4); break;
			case "PARA":
				if (kind.equals("STRIKE")) { meteor(cell); fireBlast(cell, 3); }
				else burst(cell, 0x9A7340, 12);
				break;
			default: burst(cell, 0xFFDD66, 12);
		}
	}

	/** poderes no próprio herói */
	public static void focus(Char hero, String status){
		PointF c = hero.sprite.center();
		if (status.equals("HASTE")) {
			for (int i = 0; i < 30; i++){
				float a = i * 0.42f, r = 4 + i * 0.3f;
				dot(c.x + (float)Math.cos(a)*r, c.y + 6 - i*0.6f, 0, -30, i % 2 == 0 ? 0xFFE94D : 0xFFFFFF, 2, 0.5f);
			}
		} else if (status.equals("INVIS")) {
			vortex(hero.pos, 0x6A3AA0, 1.2f);
			cloud(hero.pos, 0x3A2A55, 12, 6);
		} else {
			ring(hero.pos, 0x5AA9E6, 1.2f);
		}
	}

	/** servos surgindo: portal escuro e fumaça */
	public static void summon(Char hero){
		vortex(hero.pos, 0x5A2D8F, 1.5f);
		cloud(hero.pos, 0x2A1646, 14, 10);
	}

	/** grito de guerra: anel dourado e brilho nos aliados */
	public static void rally(Char hero){
		ring(hero.pos, 0xFFD95A, 2.5f);
		for (com.qsr.customspd.actors.mobs.Mob m : com.qsr.customspd.Dungeon.level.mobs) {
			if (m.alignment != Char.Alignment.ALLY || m.sprite == null) continue;
			PointF c = m.sprite.center();
			for (int i = 0; i < 8; i++) dot(c.x + Random.Float(-5, 5), c.y + 4, 0, -25, 0xFFF3A0, 2, 0.6f);
		}
	}

		// ---------- subida de nível

	/** coluna de luz dourada subindo do herói, com faíscas */
	public static void levelUp(Char hero){
		if (hero.sprite == null || hero.sprite.parent == null) return;
		PointF c = hero.sprite.center();
		hero.sprite.parent.addToFront(new LightColumn(c.x, hero.sprite.y + hero.sprite.height));
		for (int i = 0; i < 20; i++){
			float a = i * 6.283f / 20;
			dot(c.x, c.y + 6, (float)Math.cos(a)*40, (float)Math.sin(a)*12, 0xFFE94D, 2, 0.5f);
		}
		for (int i = 0; i < 24; i++){
			dot(c.x + Random.Float(-6, 6), c.y + Random.Float(-4, 8), Random.Float(-4, 4), Random.Float(-70, -30),
					Random.Int(3) == 0 ? 0xFFFFFF : 0xFFD95A, Random.Float(1, 2.5f), Random.Float(0.5f, 1f));
		}
	}

	private static class LightColumn extends com.watabou.noosa.Group {
		private final com.watabou.noosa.ColorBlock outer, inner;
		private final float bx, by;
		private float t;
		private static final float LIFE = 1.1f, H = 60;

		LightColumn(float x, float y){
			bx = x; by = y;
			outer = new com.watabou.noosa.ColorBlock(12, 1, 0xFFFFE680);
			inner = new com.watabou.noosa.ColorBlock(6, 1, 0xFFFFF5BE);
			add(outer); add(inner);
		}

		@Override
		public void update(){
			super.update();
			t += com.watabou.noosa.Game.elapsed;
			float h = Math.min(1f, t / 0.25f) * H;
			outer.size(12, h); inner.size(6, h);
			outer.x = bx - 6; outer.y = by - h;
			inner.x = bx - 3; inner.y = by - h;
			float a = t < 0.4f ? 1f : Math.max(0, 1f - (t - 0.4f) / (LIFE - 0.4f));
			outer.alpha(0.3f * a); inner.alpha(0.55f * a);
			if (t > LIFE) killAndErase();
		}
	}

	// ---------- mini-chefe

	/** entrada do mini-chefe: tremor, clarão vermelho e aviso */
	public static void bossEntrance(Char boss){
		Camera.main.shake(3f, 0.4f);
		GameScene.flash(0x660011, false);
		if (boss.sprite != null) boss.sprite.showStatus(0xFF4444, Tr.t("Mini-boss!"));
		burst(boss.pos, 0x8A0A1A, 20);
		ring(boss.pos, 0xAA1122, 1.5f);
	}

	/** aura do mini-chefe: fumaça vermelha escura subindo (chamado a cada turno) */
	public static void bossAura(Char boss){
		if (boss.sprite == null || !boss.sprite.visible) return;
		PointF c = boss.sprite.center();
		for (int i = 0; i < 4; i++){
			dot(c.x + Random.Float(-7, 7), c.y + Random.Float(2, 8), Random.Float(-3, 3), Random.Float(-14, -6),
					Random.Int(3) == 0 ? 0x2A0A14 : (Random.Int(2) == 0 ? 0x781428 : 0x3C0A1E), Random.Float(2.5f, 4), Random.Float(0.8f, 1.3f));
		}
	}

		private static class Spike extends com.watabou.noosa.Group {
		private final com.watabou.noosa.ColorBlock body, tip;
		private final float bx, by, h;
		private float t, delay;
		private boolean shattered;
		private int shard;
		private static final float GROW = 0.15f, HOLD = 0.5f, FADE = 0.25f;

		Spike(float x, float y, float h, float delay, int c1, int c2, int tipc){
			bx = x; by = y; this.h = h; this.delay = delay;
			body = new com.watabou.noosa.ColorBlock(2, 1, Random.Int(2) == 0 ? c1 : c2);
			tip = new com.watabou.noosa.ColorBlock(1, 2, tipc);
			shard = tipc & 0xFFFFFF;
			add(body); add(tip);
			body.visible = tip.visible = false;
		}

		@Override
		public void update(){
			super.update();
			float e = com.watabou.noosa.Game.elapsed;
			if (delay > 0){ delay -= e; return; }
			t += e;
			float g = Math.min(1f, t / GROW);
			float cur = Math.max(1, h * g);
			body.visible = tip.visible = true;
			body.size(2, cur);
			body.x = bx - 1; body.y = by - cur;
			tip.x = bx - 0.5f; tip.y = by - cur - 1;
			if (!shattered && t >= GROW + HOLD) {
				shattered = true;
				for (int i = 0; i < 3; i++) {
					Dot d = new Dot();
					d.reset(bx, by - h * Random.Float(), shard, 2, Random.Float(0.3f, 0.5f));
					d.full = 2;
					d.speed.set(Random.Float(-20, 20), Random.Float(-30, -5));
					d.acc.set(0, 120);
					GameScene.effect(d);
				}
			}
			float a = t < GROW + HOLD ? 1f : 1f - (t - GROW - HOLD) / FADE;
			body.alpha(Math.max(0, a)); tip.alpha(Math.max(0, a));
			if (t > GROW + HOLD + FADE) killAndErase();
		}
	}
}
