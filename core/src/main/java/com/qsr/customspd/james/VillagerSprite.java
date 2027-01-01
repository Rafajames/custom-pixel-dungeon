package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Moradores da aldeia: mesma animação dos heróis, com outras cores. */
public abstract class VillagerSprite extends MobSprite {

	VillagerSprite(GeneralAsset asset) {
		this(asset, 12, 15, 0);
	}

	VillagerSprite(GeneralAsset asset, int width, int height, int first) {
		super();
		texture(Asset.getAssetFilePath(asset));
		TextureFilm frames = new TextureFilm(texture, width, height);
		idle = new Animation(1, true);
		idle.frames(frames, first, first, first, first + 1, first, first, first + 1, first + 1);
		run = new Animation(15, true);
		run.frames(frames, first + 2, first + 3, first + 4, first + 5, first + 6, first + 7);
		attack = new Animation(8, false);
		attack.frames(frames, first, first);
		zap = attack.clone();
		die = new Animation(4, false);
		die.frames(frames, first, first);
		play(idle);
	}

	/** morador dos povoados, com a roupa e o que ele carrega: uma linha da folha por morador (tools/vilas/jogo.py) */
	public static class Town extends VillagerSprite {
		public Town(int row) { super(GeneralAsset.JAMES_V_POVOADOS, 26, 25, row * 8); }
	}

	/** runista: o Fabricante de Varinhas do Shattered com manto azul */
	public static class Runist extends com.qsr.customspd.sprites.WandmakerSprite {
		public Runist() {
			super();
			texture(Asset.getAssetFilePath(GeneralAsset.JAMES_V_RUNIST));
			play(idle, true); //sem isso a folha inteira aparecia em janelas
		}
	}

	public static class Smith extends VillagerSprite {
		public Smith() { super(GeneralAsset.JAMES_V_SMITH); }
	}

	public static class Baker extends VillagerSprite {
		public Baker() { super(GeneralAsset.JAMES_V_BAKER); }
	}

	public static class Innkeeper extends VillagerSprite {
		public Innkeeper() { super(GeneralAsset.JAMES_V_INNKEEPER); }
	}

	public static class Elder extends VillagerSprite {
		public Elder() { super(GeneralAsset.JAMES_V_ELDER); }
	}

	public static class Man extends VillagerSprite {
		public Man() { super(GeneralAsset.JAMES_V_MAN); }
	}

	public static class Woman extends VillagerSprite {
		public Woman() { super(GeneralAsset.JAMES_V_WOMAN); }
	}

	public static class Boy extends VillagerSprite {
		public Boy() { super(GeneralAsset.JAMES_V_BOY); }
	}

	public static class Girl extends VillagerSprite {
		public Girl() { super(GeneralAsset.JAMES_V_GIRL); }
	}

	public static class Fisher extends VillagerSprite {
		public Fisher() { super(GeneralAsset.JAMES_V_FISHER); }
	}

	public static class Farmer extends VillagerSprite {
		public Farmer() { super(GeneralAsset.JAMES_V_FARMER); }
	}

	public static class Dog extends VillagerSprite {
		public Dog() { super(GeneralAsset.JAMES_V_DOG); }
	}

	public static class Chicken extends VillagerSprite {
		public Chicken() { super(GeneralAsset.JAMES_V_CHICKEN); }
	}

	public static class Priestess extends VillagerSprite {
		public Priestess() { super(GeneralAsset.JAMES_V_PRIESTESS); }
	}

	public static class Alchemist extends VillagerSprite {
		public Alchemist() { super(GeneralAsset.JAMES_V_ALQUIMISTA); }
	}
}
