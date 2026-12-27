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
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.DirectableAlly;
import com.qsr.customspd.effects.Chains;
import com.watabou.noosa.Image;
import com.qsr.customspd.sprites.CharSprite;
import java.util.ArrayList;
import java.util.HashSet;

/** poderes de SummonerPowers (separados do Fists: o código é o mesmo) */
public final class SummonerPowers {

	static boolean summon(Hero hero, int amount){
		if (PactCopy.anyAlive()){
			GLog.w(Tr.t("Your copy is still alive. You can summon again when it falls."));
			return false;
		}
		if (hero.subClass == HeroSubClass.NECROMANCER && Servant.full()){
			GLog.w(Tr.t("You already have too many servants."));
			return false;
		}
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
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			core.finish(hero, power, 1f);
			return true;
		}
		if (power == 9){
			if (summon(hero, 1)) core.finish(hero, power, 1f);
			return true;
		}
		if (power == 10){
			army(core, hero);
			return true;
		}
		if (power == KNIGHT){
			knight(core, hero);
			return true;
		}
		return false;
	}

	/** especial do Necromante: o turno só passa quando o cavaleiro terminou de sair do chão */
	private static void knight(final Fists core, final Hero hero){
		if (Servant.count(KnightServant.class) > 0){
			GLog.w(Tr.t("Your Bone Knight is still standing."));
			return;
		}
		boolean full = Servant.full();
		KnightServant knight = KnightServant.summon();
		if (knight == null){
			GLog.w(Tr.t("There is no room next to you."));
			return;
		}
		if (full) Servant.makeRoom();
		cast(core, hero, KNIGHT, SoulFx.NECRO, knight.sprite);
	}

	/** especial do Doppelgänger: duas cópias saem do chão juntas, com as almas douradas */
	private static void army(Fists core, Hero hero){
		HashSet<Object> before = new HashSet<>(Dungeon.level.mobs);
		if (!summon(hero, PactCopy.MAX)) return;
		ArrayList<CharSprite> made = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy && !before.contains(m)) made.add(m.sprite);
		cast(core, hero, 10, SoulFx.DOUBLE, made.toArray(new CharSprite[0]));
	}

	private static void cast(final Fists core, final Hero hero, final int power, int color, CharSprite... allies){
		hero.busy();
		//sem o retorno próprio, o fim do gesto liberava o herói antes de o poder cobrar a energia e o turno
		hero.sprite.operate(hero.pos, () -> hero.sprite.idle());
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		SoulFx.play(hero.sprite, color, new Callback(){
			@Override public void call(){
				Sample.INSTANCE.play(Assets.Sounds.BONES);
				core.finish(hero, power, 1f);
			}
		}, allies);
	}

	/** Troca de Lugar: herói e cópia trocam de casa */
	static void swap(Fists core, Hero hero, Char target){
		if (!(target instanceof PactCopy)){
			GLog.w(Tr.t("Choose one of your copies."));
			return;
		}
		int from = hero.pos, to = target.pos;
		Fx.vortex(from, 0xE8A032, 1.2f);
		Fx.vortex(to, 0xE8A032, 1.2f);
		ScrollOfTeleportation.appear(target, from);
		ScrollOfTeleportation.appear(hero, to);
		Dungeon.level.occupyCell(target);
		Dungeon.level.occupyCell(hero);
		Dungeon.observe();
		GameScene.updateFog();
		core.finish(hero, SWAP, 1f);
	}

	private static final int CHAIN_REACH = 8, CHAIN_HOLD = 4;
	/** quanto vale cada golpe do Ataque Conjunto */
	private static final float ASSAULT_POWER = 1.5f;

	/** casa para onde a corrente traz o inimigo: a livre mais perto do aliado; -1 = o caminho está fechado, -2 = não há casa livre */
	private static int hook(Char ally, Char target){
		if (Dungeon.level.distance(ally.pos, target.pos) > CHAIN_REACH) return -1;
		Ballistica path = new Ballistica(ally.pos, target.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		if (path.collisionPos != target.pos) return -1;
		for (int c : path.subPath(1, path.dist)){
			if (c == target.pos) break;
			if (Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar(c) == null
					&& (!Char.hasProp(target, Char.Property.LARGE) || Dungeon.level.openSpace[c])) return c;
		}
		return -2;
	}

	/** Corrente do Pacto: o aliado mais perto puxa o inimigo para o lado dele e o segura */
	static void chain(final Fists core, final Hero hero, final Char target){
		Char best = null;
		int to = -1;
		for (Char ally : SoulLink.allies(hero)){
			int c = hook(ally, target);
			if (c == -1 || (best != null && Dungeon.level.distance(ally.pos, target.pos) >= Dungeon.level.distance(best.pos, target.pos))) continue;
			best = ally;
			to = c;
		}
		if (best == null){
			GLog.w(Tr.t("You need an ally with a clear path to this enemy."));
			return;
		}
		boolean heavy = Char.hasProp(target, Char.Property.IMMOVABLE) || Char.hasProp(target, Char.Property.BOSS) || Char.hasProp(target, Char.Property.MINIBOSS);
		final Char ally = best;
		final int cell = heavy || Dungeon.level.adjacent(ally.pos, target.pos) ? -1 : to;
		hero.busy();
		hero.sprite.operate(hero.pos, () -> hero.sprite.idle());
		ally.sprite.turnTo(ally.pos, target.pos);
		Sample.INSTANCE.play(Assets.Sounds.CHAINS);
		hero.sprite.parent.add(new Chains(ally.sprite.center(), target.sprite.center(),
				new Image(Asset.getAssetFilePath(GeneralAsset.ETHEREAL_CHAIN)), () -> {
			if (cell >= 0){
				Actor.addDelayed(new Pushing(target, target.pos, cell), -1);
				target.pos = cell;
				Dungeon.level.occupyCell(target);
			}
			if (target.isAlive()){
				Buff.prolong(target, Roots.class, CHAIN_HOLD);
				if (target instanceof Mob) ((Mob) target).aggro(ally);
				if (ally instanceof DirectableAlly) ((DirectableAlly) ally).targetChar(target);
			}
			Dungeon.observe();
			GameScene.updateFog();
			core.finish(hero, CHAIN, 1f);
		}));
	}

	/** Ataque Conjunto: os aliados à vista surgem em volta do inimigo e batem um depois do outro */
	static void assault(final Fists core, final Hero hero, final Char target){
		ArrayList<Char> allies = SoulLink.allies(hero);
		if (allies.isEmpty()){
			GLog.w(Tr.t("You need an ally that you can see."));
			return;
		}
		final ArrayList<Char> ready = new ArrayList<>();
		ArrayList<Integer> cells = new ArrayList<>();
		for (Char ally : allies){
			if (Dungeon.level.adjacent(ally.pos, target.pos)){
				ready.add(ally);
				cells.add(-1);
				continue;
			}
			int best = -1;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = target.pos + n;
				if (!Dungeon.level.passable[c] || Dungeon.level.avoid[c] || Actor.findChar(c) != null || cells.contains(c)) continue;
				if (best < 0 || Dungeon.level.trueDistance(c, ally.pos) < Dungeon.level.trueDistance(best, ally.pos)) best = c;
			}
			if (best < 0) continue;
			ready.add(ally);
			cells.add(best);
		}
		if (ready.isEmpty()){
			GLog.w(Tr.t("There is no room next to the target."));
			return;
		}
		hero.busy();
		hero.sprite.operate(hero.pos, () -> hero.sprite.idle());
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		for (int i = 0; i < ready.size(); i++){
			Char ally = ready.get(i);
			if (cells.get(i) < 0) continue;
			Fx.burst(ally.pos, PactCopy.AURA, 10);
			ScrollOfTeleportation.appear(ally, cells.get(i));
			Dungeon.level.occupyCell(ally);
		}
		Dungeon.observe();
		GameScene.updateFog();
		SpecialFx.assault(hero.sprite, ready, target, ally -> {
			if (!target.isAlive() || !ally.isAlive()) return;
			if (ally instanceof PactCopy) ((PactCopy) ally).strike(target, ASSAULT_POWER);
			else ally.attack(target, ASSAULT_POWER, 0f, Char.INFINITE_ACCURACY);
			if (target.isAlive() && ally instanceof DirectableAlly) ((DirectableAlly) ally).targetChar(target);
		}, () -> core.finish(hero, ASSAULT, 1f));
	}

	/** escolheu a subclasse: avisa os poderes novos e põe o especial no botão de ação */
	public static void onChoose(Hero hero){
		if (hero.heroClass != HeroClass.SUMMONER) return;
		Item.updateQuickslot(); //o Sino muda de desenho no Necromante
		int special = hero.subClass == HeroSubClass.NECROMANCER ? KNIGHT : 10;
		GLog.p(Tr.t("New power unlocked: ") + Tr.t(NAMES[special]) + Tr.t(". Tap ") + menuHost(hero) + Tr.t(" to use it."));
		PowerCore pc = PowerCore.of(hero);
		if (pc != null && pc.quick != special) pc.setQuick(special);
	}
}
