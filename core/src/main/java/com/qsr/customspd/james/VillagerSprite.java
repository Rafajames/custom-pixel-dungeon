package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Moradores da aldeia: mesma animação dos heróis, com outras cores. */
public abstract class VillagerSprite extends MobSprite {

	VillagerSprite(GeneralAsset asset) {
		super();
		texture(Asset.getAssetFilePath(asset));
		TextureFilm frames = new TextureFilm(texture, 12, 15);
		idle = new Animation(1, true);
		idle.frames(frames, 0, 0, 0, 1, 0, 0, 1, 1);
		run = new Animation(15, true);
		run.frames(frames, 2, 3, 4, 5, 6, 7);
		attack = new Animation(8, false);
		attack.frames(frames, 0, 0);
		zap = attack.clone();
		die = new Animation(4, false);
		die.frames(frames, 0, 0);
		play(idle);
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
