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

/** poderes de SummonerPowers (separados do Fists: o código é o mesmo) */
final class SummonerPowers {

	static boolean summon(Hero hero, int amount){
		int made = PactCopy.create(hero, amount);
		if (made == 0) GLog.w(Tr.t("There is no room to summon."));
		return made > 0;
	}

	static boolean choose(Fists core, Hero hero, int power){
		if (power == 33){
			hero.HP = Math.min(hero.HT, hero.HP + 10 + hero.lvl * 2);
			Buff.prolong(hero, HolyWeapon.class, 30f);
			for (Char ch : Dungeon.level.mobs){
				if (ch.alignment != Char.Alignment.ALLY) continue;
				ch.HP = ch.HT;
				Buff.prolong(ch, Adrenaline.class, 20f);
				Fx.burst(ch.pos, 0xFF5555, 12);
			}
			Fx.ring(hero.pos, 0xDD3333, 2f);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 9 || power == 10){
			if (SummonerPowers.summon(hero, power == 9 ? 1 : 3)) core.finish(hero, power, 1f);
			return true;
		}
		return false;
	}
}
