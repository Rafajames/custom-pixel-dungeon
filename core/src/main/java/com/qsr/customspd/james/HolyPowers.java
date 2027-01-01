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
import java.util.ArrayList;
import java.util.HashSet;
import static com.qsr.customspd.james.Fists.*;

/** poderes sagrados do Clérigo (separados do Fists: o código é o mesmo) */
final class HolyPowers {

	static boolean choose(Fists core, Hero hero, int power){
		if (power == 16){
			Buff.prolong(hero, HolyWeapon.class, 50f);
			holyFx(hero);
			GLog.p(Tr.t("Your weapon shines with holy light."));
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 17){
			Buff.prolong(hero, HolyWard.class, 50f);
			holyFx(hero);
			GLog.p(Tr.t("A holy ward surrounds you."));
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 18){
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override
				public String textPrompt() { return Tr.t("Choose an item"); }

				@Override
				public boolean itemSelectable(Item item) {
					return !item.cursedKnown && !item.isIdentified();
				}

				@Override
				public void onSelect(Item item) {
					if (item == null) return;
					item.cursedKnown = true;
					if (item.cursed) GLog.w(Tr.t("This item is cursed."));
					else GLog.p(Tr.t("This item is not cursed."));
					holyFx(hero);
					core.finish(hero, power, 1f);
				}
			});
			return true;
		}
		if (power == 19){
			Buff.affect(hero, Barrier.class).setShield(10 + hero.lvl * 3);
			holyFx(hero);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 21){
			for (Buff b : hero.buffs()){
				if (b.type == Buff.buffType.NEGATIVE) b.detach();
			}
			holyFx(hero);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 24){
			int heal = 10 + hero.lvl * 3;
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			hero.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
			holyFx(hero);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 22){
			Camera.main.shake(4f, 0.5f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Fx.ring(hero.pos, 0xFFFFDD, 3f);
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])){
				if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos]) continue;
				Fx.burst(ch.pos, 0xFFFFAA, 20);
				ch.damage(hero.lvl + 5 + might(hero), core);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 3f);
			}
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 26){
			Buff.prolong(hero, HolyWard.class, 30f);
			Buff.affect(hero, Barrier.class).setShield(10 + hero.lvl * 2);
			Fx.ring(hero.pos, 0xBB9966, 1.5f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			GLog.p(Tr.t("Your skin hardens like stone."));
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 42){
			HolyGround.create(hero);
			holyFx(hero);
			core.finish(hero, power, 1f);
			return true;
		}
		return false;
	}
}
