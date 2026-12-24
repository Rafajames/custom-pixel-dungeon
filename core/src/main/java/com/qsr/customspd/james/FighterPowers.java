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

/** poderes de FighterPowers (separados do Fists: o código é o mesmo) */
final class FighterPowers {

	/** Arremesso do Lutador: joga o inimigo longe; batendo em algo, machuca e atordoa */
	static void hurl(Fists core, Hero hero, Char target){
		Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
		Camera.main.shake(4f, 0.3f);
		target.damage(ClassEdge.strike(hero) * 3 / 2, core);
		if (!target.isAlive()) return;
		if (Char.hasProp(target, Char.Property.IMMOVABLE) || Char.hasProp(target, Char.Property.BOSS)){
			Buff.prolong(target, Paralysis.class, 1f);
			return;
		}
		int w = Dungeon.level.width();
		int dx = Integer.signum(target.pos % w - hero.pos % w);
		int dy = Integer.signum(target.pos / w - hero.pos / w);
		Char hit = null;
		boolean wall = false;
		for (int i = 0; i < 3; i++){
			int next = target.pos + dx + dy * w;
			if (!Dungeon.level.passable[next]) { wall = Dungeon.level.solid[next]; break; }
			Char other = Actor.findChar(next);
			if (other != null) { hit = other; break; }
			Actor.addDelayed(new Pushing(target, target.pos, next), -1);
			target.pos = next;
			Dungeon.level.occupyCell(target);
		}
		Fx.vortex(target.pos, 0xFFCC66, 1f);
		FighterTalents.onPush(target);
		if (hit != null || wall){
			Fx.burst(target.pos, 0xFFFFFF, 25);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			target.damage(ClassEdge.strike(hero), core);
			if (target.isAlive()) Buff.prolong(target, Paralysis.class, 2f);
			if (hit != null && hit.alignment == Char.Alignment.ENEMY){
				hit.damage(ClassEdge.strike(hero), core);
				if (hit.isAlive()) Buff.prolong(hit, Paralysis.class, 2f);
			}
		}
	}

	static void shockwave(Fists core, Hero hero){
		Fx.ring(hero.pos, 0xFFFFFF, 2.5f);
		Fx.ring(hero.pos, 0x66CCFF, 1.5f);
		Camera.main.shake(5f, 0.4f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		for (Char ch : Hit.enemiesNear(hero.pos, 2)){
			push(ch, hero.pos, 2);
			ch.damage(ClassEdge.strike(hero) * 3 / 2, core);
		}
		Dungeon.observe();
	}

	static void aura(Hero hero){
		Buff.prolong(hero, Aura.class, 15f);
		Buff.prolong(hero, Adrenaline.class, 15f);
		Fx.ring(hero.pos, 0xFFDD33, 2f);
		Fx.vortex(hero.pos, 0xFFEE88, 2f);
		Camera.main.shake(4f, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		GLog.p(Tr.t("Supreme Aura! More damage and speed for 15 turns."));
	}

	static boolean choose(Fists core, Hero hero, int power){
		if (power == 4){
			FighterPowers.shockwave(core, hero);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 8){
			FighterPowers.aura(hero);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 45){
			Buff.prolong(hero, Counter.class, FighterTalents.counterTurns(hero));
			Fx.ring(hero.pos, 0xFFAA33, 1.2f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
			hero.sprite.showStatus(0xFFAA33, Tr.t("On guard"));
			core.finish(hero, power, 1f);
			return true;
		}
		return false;
	}
}
