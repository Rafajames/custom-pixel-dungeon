package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.effects.Transmuting;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.quest.Pickaxe;
import com.qsr.customspd.items.weapon.melee.AssassinsBlade;
import com.qsr.customspd.items.weapon.melee.Dagger;
import com.qsr.customspd.items.weapon.melee.Dirk;
import com.qsr.customspd.items.weapon.melee.Gloves;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.melee.Rapier;
import com.qsr.customspd.items.weapon.melee.Sai;
import com.qsr.customspd.items.weapon.melee.Shortsword;
import com.qsr.customspd.items.weapon.melee.Sickle;
import com.qsr.customspd.items.weapon.melee.Whip;
import com.qsr.customspd.items.weapon.melee.WornShortsword;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** James (28/12): o Alquimista pode empunhar qualquer arma. A pesada também pode ser derretida no alambique, e vira essência. */
public class Melting {

	public static final String AC_MELT = "MELT";

	/** leves: lâminas curtas, luvas, foice pequena e chicote */
	private static final List<Class<?>> LIGHT = Arrays.<Class<?>>asList(Dagger.class, Dirk.class, AssassinsBlade.class,
			WornShortsword.class, Shortsword.class, Rapier.class, Sai.class, Gloves.class, Sickle.class, Whip.class,
			Weapons.CombatGloves.class, Weapons.HunterDagger.class, Weapons.DruidSickle.class);

	/** arma pesada: pode derreter (ferramenta de missão e arma única ficam de fora) */
	public static boolean heavy(Hero hero, Item item) {
		return Alchemist.is(hero) && item instanceof MeleeWeapon && !item.unique && !(item instanceof Pickaxe)
				&& !LIGHT.contains(item.getClass()) && !item.isEquipped(hero);
	}

	/** 10 por tier e 5 por melhoria */
	public static int worth(MeleeWeapon w) {
		return 10 * w.tier + 5 * Math.max(0, w.level());
	}

	/** o que aparece antes de derreter não entrega a melhoria de arma não identificada */
	static int shown(MeleeWeapon w) {
		return w.levelKnown ? worth(w) : 10 * w.tier;
	}

	public static ArrayList<MeleeWeapon> inBag(Hero hero) {
		ArrayList<MeleeWeapon> list = new ArrayList<>();
		for (Item i : hero.belongings) if (heavy(hero, i)) list.add((MeleeWeapon) i);
		return list;
	}

	public static String about(MeleeWeapon w) {
		return Tr.t("Heavy for the Alchemist. He can wield it, or melt it in the alembic for _%d_ essence.", shown(w));
	}

	/** pergunta antes: a arma não volta */
	public static void ask(final Hero hero, final MeleeWeapon w) {
		GameScene.show(new WndOptions(new ItemSprite(w), Messages.titleCase(w.name()),
				about(w) + "\n\n" + Tr.t("The weapon is lost."), Tr.t("Melt"), Tr.t("Keep it")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) melt(hero, w);
			}
		});
	}

	public static boolean melt(Hero hero, MeleeWeapon w) {
		Alembic alembic = Alchemist.alembic(hero);
		if (alembic == null || !hero.ready || !heavy(hero, w) || !hero.belongings.contains(w)) return false;
		if (alembic.essence >= Alembic.MAX) {
			GLog.w(Tr.t("The alembic is already full of essence."));
			return false;
		}
		int before = alembic.essence;
		Transmuting.show(hero, w, alembic);
		w.detach(hero.belongings.backpack);
		alembic.gain(worth(w));
		GLog.p(Tr.t("%1$s melted: +%2$d essence.", Messages.titleCase(w.name()), alembic.essence - before));
		Splash.at(hero.sprite.center(), 0x9BDB3C, 10);
		hero.sprite.emitter().burst(Speck.factory(Speck.STEAM), 6);
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		hero.sprite.operate(hero.pos);
		hero.busy();
		hero.spend(Tonic.time(hero));
		return true;
	}
}
