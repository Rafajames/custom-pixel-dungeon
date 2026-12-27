package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.actors.buffs.Daze;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Adrenaline;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.npcs.MirrorImage;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.effects.Pushing;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.qsr.customspd.sprites.MissileSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Blindness;
import static com.qsr.customspd.james.Fists.*;
import java.util.ArrayList;
import java.util.HashSet;

/** poderes de SpectralPowers (separados do Fists: o código é o mesmo) */
final class SpectralPowers {

	static boolean shadowStep(Hero hero, Char target){
		for (int n : PathFinder.NEIGHBOURS8){
			int c = target.pos + n;
			if (c == hero.pos) return true;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null){
				Fx.vortex(hero.pos, 0x7733AA, 1f);
				ScrollOfTeleportation.appear(hero, c);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
				return true;
			}
		}
		GLog.w(Tr.t("There is no room next to the target."));
		return false;
	}

	static void blade(Fists core, Hero hero, int cell){
		Camera.main.shake(3f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
		HashSet<Char> hit = new HashSet<>();
		for (int c : new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).path){
			if (c == hero.pos) continue;
			if (Dungeon.level.solid[c]) break;
			Fx.slash(c, 0x33FF88);
			Fx.slash(c, 0xCCFFDD);
			hit.addAll(Hit.enemiesNear(c, 1));
		}
		for (Char ch : hit){
			ch.damage(ClassEdge.strike(hero) * 3 / 2, core);
		}
	}

	/** Queda Espectral: a katana cai no alvo e corta também quem está ao lado; congelado leva 50% a mais */
	static void fall(final Fists core, final Hero hero, final Char target){
		hero.busy();
		hero.sprite.operate(hero.pos, () -> hero.sprite.idle());
		SpecialFx.fall(hero.sprite, target, () -> {
			int cell = target.pos;
			ArrayList<Char> near = Hit.enemiesNear(cell, 1);
			int dmg = ClassEdge.strike(hero) * 3;
			if (target.buff(Frost.class) != null) dmg = dmg * 3 / 2;
			target.damage(dmg, core);
			for (Char ch : near) if (ch != target) ch.damage(ClassEdge.strike(hero), core);
		}, () -> core.finish(hero, FALL, 1f));
	}

	static boolean choose(Fists core, Hero hero, int power){
		if (power == MIST){
			FrostMist.create(hero);
			hero.sprite.operate(hero.pos, () -> hero.sprite.idle());
			Sample.INSTANCE.play(Assets.Sounds.GAS);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 32){
			Buff.prolong(hero, com.qsr.customspd.actors.buffs.Invisibility.class, 10f);
			Buff.affect(hero, Barrier.class).setShield(10 + hero.lvl * 2);
			Fx.vortex(hero.pos, 0xAAEEFF, 1.5f);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 40){
			if (SpectralDouble.create(hero)) core.finish(hero, power, 1f);
			else GLog.w(Tr.t("There is no room next to you."));
			return true;
		}
		return false;
	}
}
