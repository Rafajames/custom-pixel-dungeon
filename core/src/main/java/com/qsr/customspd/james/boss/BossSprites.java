package com.qsr.customspd.james.boss;

import com.qsr.customspd.modding.ModManager;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Figuras dos chefes novos (folhas em mobs/). */
public class BossSprites {

	static Integer[] f(int... v) {
		Integer[] r = new Integer[v.length];
		for (int i = 0; i < v.length; i++) r[i] = v[i];
		return r;
	}

	static Integer[] range(int a, int b) {
		Integer[] r = new Integer[b - a + 1];
		for (int i = a; i <= b; i++) r[i - a] = i;
		return r;
	}

	public static abstract class Base extends MobSprite {
		Base(String tex, int w, int h, Integer[] idle, Integer[] run, Integer[] attack, Integer[] die, float scale) {
			super();
			texture(ModManager.INSTANCE.getModdedAssetFilePath(tex));
			TextureFilm frames = new TextureFilm(texture, w, h);
			this.idle = new Animation(6, true);
			this.idle.frames(frames, (Object[]) idle);
			this.run = new Animation(10, true);
			this.run.frames(frames, (Object[]) run);
			this.attack = new Animation(12, false);
			this.attack.frames(frames, (Object[]) attack);
			this.zap = this.attack.clone();
			this.die = new Animation(10, false);
			this.die.frames(frames, (Object[]) die);
			if (scale != 1f) this.scale.set(scale);
			play(this.idle);
		}
	}

	//chefes de região (folhas do jogo)
	public static class Lizard extends Base {
		public Lizard() { super("mobs/lizardman.png", 16, 16, f(0, 0, 0, 0, 0, 0, 1, 1, 2, 1, 2, 0), f(11, 12, 13, 14, 15, 0), f(3, 4, 5, 6, 3, 0), f(7, 8, 9, 10), 1.4f); }
	}
	public static class DarkMimic extends Base {
		public DarkMimic() { super("mobs/darkmimic.png", 16, 16, f(2, 3), f(2, 3, 4, 4, 5, 5, 5, 4, 4, 3, 2), f(6, 7, 7, 6, 8), f(9, 10, 11), 1.4f); }
	}
	public static class Wyrm extends Base {
		public Wyrm() { super("mobs/littledragon.png", 12, 15, f(0, 0, 0, 0, 0, 0, 1, 1, 1, 0), f(4, 5, 6, 0), f(2, 3, 2, 3, 0), f(7, 8, 9, 10), 1.6f); }
	}
	public static class Tank extends Base {
		public Tank() { super("mobs/tank.png", 25, 15, f(0, 1), f(2, 3), f(4, 5, 6, 5, 6), f(10, 11, 12, 13, 14, 15, 16), 1.3f); }
	}
	public static class Werebat extends Base {
		public Werebat() { super("mobs/werebat.png", 16, 20, f(0, 0, 0, 0, 0, 1, 2, 2, 2, 1, 0), f(3, 4, 5, 6), f(7, 8, 9, 10, 11, 10, 9), f(12, 13, 14, 15), 1.4f); }
	}

	//chefes novos (folhas do Onyx's Pixel Dungeon, GPLv3)
	public static class RedDragon extends Base {
		public RedDragon() { super("mobs/james_boss_dragaov.png", 24, 24, f(0), f(1, 2, 3, 4, 5, 6), f(7, 8, 9), range(10, 15), 1f); }
	}
	public static class DiamondKing extends Base {
		public DiamondKing() { super("mobs/james_boss_diamante.png", 24, 24, f(0, 0, 0, 1), f(2, 3), f(4, 5, 6, 7, 8), f(9, 10, 11), 1f); }
	}
	public static class RatBeast extends Base {
		public RatBeast() { super("mobs/james_boss_ratazana.png", 21, 18, f(0, 0, 0, 0, 5), f(1, 2, 1, 2), f(3, 4, 5), f(6, 7, 8, 9), 1f); }
	}
	public static class BedrockGolem extends Base {
		public BedrockGolem() { super("mobs/james_boss_golem.png", 22, 21, f(0, 1, 2, 14, 14, 14), f(8, 9), f(3, 4, 5, 6), f(10, 11, 12, 13), 1f); }
	}
	public static class FurnaceDemon extends Base {
		public FurnaceDemon() { super("mobs/james_boss_fornalha.png", 28, 58, f(0, 1, 2, 1, 0, 0), f(3, 4, 3, 0), f(5, 6, 7), range(8, 12), 0.8f); }
	}
	public static class DemonLord extends Base {
		public DemonLord() { super("mobs/james_boss_demonio.png", 22, 20, f(0, 1, 2, 3), f(4, 5, 6, 7, 8), f(9, 10, 11, 12, 13), range(14, 19), 1.1f); }
	}
	public static class DwarfGeneral extends Base {
		public DwarfGeneral() { super("mobs/james_boss_general.png", 32, 32, f(19, 20, 21, 22), f(4, 5, 6, 7, 8, 9), f(10, 11, 12, 13), range(23, 29), 0.9f); }
	}
	public static class Lich extends Base {
		public Lich() { super("mobs/james_boss_lich.png", 16, 16, f(0, 0, 0, 0, 1, 2, 0, 1), f(2, 3, 4, 5), f(6, 7, 8, 9), range(10, 15), 1.2f); }
	}
	public static class DreadKnight extends Base {
		public DreadKnight() { super("mobs/james_boss_sombrio.png", 28, 31, f(0), f(1, 2, 3), f(5, 6, 7, 8), range(9, 14), 0.9f); }
	}
	public static class FireElemental extends Base {
		public FireElemental() { super("mobs/james_boss_elemental.png", 31, 30, f(0, 1, 2, 3), f(0, 1, 2, 3), f(4, 5, 6), range(7, 12), 0.9f); }
	}
	public static class SmallElemental extends Base {
		public SmallElemental() { super("mobs/james_boss_elemental.png", 31, 30, f(0, 1, 2, 3), f(0, 1, 2, 3), f(4, 5, 6), range(7, 12), 0.55f); }
	}
	public static class TrollKnight extends Base {
		public TrollKnight() { super("mobs/james_boss_troll.png", 33, 19, f(0, 0, 0, 0, 0, 1, 1), f(2, 3, 4, 3), f(5, 5, 6, 7, 7), f(8, 9, 10), 1f); }
	}
	public static class FireWitch extends Base {
		public FireWitch() { super("mobs/james_boss_bruxa.png", 24, 24, f(0, 0, 0, 1, 1, 1, 2, 2, 2), f(3, 4, 5), f(6, 7, 8), f(9, 10, 11), 1f); }
	}

	//Rainha Aranha: a aranha do jogo recolorida (tools/make_aranha.py)
	public static class SpiderQueen extends Base {
		public SpiderQueen() { super("sprites/chars/james_boss_aranha.png", 16, 16, f(0, 0, 0, 0, 0, 1, 0, 1), f(0, 2, 0, 3), f(0, 4, 5, 0), f(6, 7, 8, 9), 1.6f); }
		@Override public int blood() { return 0xFFB98FD0; }
	}
	public static class Hatchling extends com.qsr.customspd.sprites.SpinnerSprite {
		public Hatchling() { super(); scale.set(0.75f); }
	}
	//chefes novos da região 5: figuras do jogo recoloridas (tools/make_chefes_novos.py)
	public static class Rasgador extends Base {
		public Rasgador() { super("sprites/chars/james_boss_rasgador.png", 15, 14, f(1, 0, 1, 2), f(3, 4, 5, 6, 7, 8), f(0, 9, 10, 9), f(1, 13, 14, 15, 16), 1.6f); }
	}
	public static class Olho extends Base {
		public Olho() { super("sprites/chars/james_boss_olho.png", 16, 18, f(0, 1, 2), f(5, 6), f(4, 3), f(7, 8, 9), 1.5f); }
	}
	public static class Prototipo extends Base {
		public Prototipo() { super("sprites/chars/james_boss_prototipo.png", 21, 18, f(0, 1), f(0, 1), f(4, 5, 6), f(9, 10, 11), 1.4f); }
	}
}
