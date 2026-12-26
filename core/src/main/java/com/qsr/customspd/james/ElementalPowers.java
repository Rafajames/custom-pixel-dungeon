package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.actors.buffs.Daze;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Electricity;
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

/** poderes de ElementalPowers (separados do Fists: o código é o mesmo) */
public final class ElementalPowers {

	static void beam(Fists core, Hero hero, int cell){
		Camera.main.shake(6f, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		Fx.vortex(hero.pos, 0xFFDD44, 2f);
		int dmg = punch(hero) * 4;
		for (int c : new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).path){
			if (c == hero.pos) continue;
			if (Dungeon.level.solid[c]) break;
			Fx.burst(c, 0xFFD633, 16);
			Fx.ring(c, 0xFFFFCC, 0.6f);
			Char ch = Actor.findChar(c);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) ch.damage(dmg, core);
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
	}

	static void fireWall(Fists core, Hero hero, int cell){
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		Camera.main.shake(2f, 0.3f);
		ArrayList<Integer> cells = line(hero.pos, cell, 2);
		HashSet<Char> near = new HashSet<>();
		for (int c : cells){
			if (c == hero.pos) continue;
			GameScene.add(Blob.seed(c, 6, Fire.class));
			Fx.burst(c, 0xFF6600, 14);
			Char ch = Actor.findChar(c);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY){
				ch.damage(Math.max(1, punch(hero) / 2), core); //metade: o fogo no chão continua queimando
				if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch);
			}
			near.addAll(Hit.enemiesNear(c, 1));
		}
		if (Random.Float() < 0.5f * points(Talent.LIVING_FLAMES)){
			for (Char ch : near){
				if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch);
			}
		}
	}

	static void meteors(Fists core, int cell){
		for (int n : PathFinder.NEIGHBOURS9){
			if (!Dungeon.level.solid[cell + n]) Fx.meteor(cell + n);
		}
		Fx.ring(cell, 0xFF8833, 2f);
		Camera.main.shake(5f, 0.6f);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		for (Char ch : Hit.enemiesNear(cell, 1)){
			Fx.burst(ch.pos, 0xFF5500, 25);
			ch.damage(20 + 2*Dungeon.depth + Dungeon.hero.lvl + might(Dungeon.hero), core);
		}
	}

	static void blackHole(Fists core, int cell){
		Fx.vortex(cell, 0x9944FF, 4f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		for (Char ch : Hit.enemiesNear(cell, 4)){
			if (!Char.hasProp(ch, Char.Property.IMMOVABLE) && !Char.hasProp(ch, Char.Property.BOSS)){
				//puxa até duas casas em direção ao centro
				for (int step = 0; step < 2; step++){
					int w = Dungeon.level.width();
					int dx = Integer.signum(cell % w - ch.pos % w);
					int dy = Integer.signum(cell / w - ch.pos / w);
					int next = ch.pos + dx + dy * w;
					if (next == ch.pos || !Dungeon.level.passable[next] || Actor.findChar(next) != null) break;
					Actor.addDelayed(new Pushing(ch, ch.pos, next), -1);
					ch.pos = next;
					Dungeon.level.occupyCell(ch);
				}
			}
			if (ch.isAlive()) ch.damage(8 + Dungeon.depth + (Dungeon.hero.lvl + might(Dungeon.hero)) / 2, core);
		}
		Dungeon.observe();
	}

	static void frostNova(Fists core, Hero hero){
		Fx.ring(hero.pos, 0x99EEFF, 3f);
		Fx.ring(hero.pos, 0xFFFFFF, 1.5f);
		Camera.main.shake(2f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		for (Char ch : Hit.enemiesNear(hero.pos, 3)){
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			Fx.burst(ch.pos, 0xCCF4FF, 15);
			ch.damage(Math.round((5 + Dungeon.depth + (hero.lvl + might(hero)) / 2) * (1f + 0.2f * points(Talent.DEEP_WINTER))), core);
			if (ch.isAlive()) Buff.affect(ch, Frost.class, 5f + 2 * points(Talent.DEEP_WINTER));
		}
	}

	/** quantos turnos o cone de gelo deixa cada inimigo congelado */
	static final float ICE_TURNS = 6f;

	/** dano do gelo e do raio: 3/4 do fogo, porque pegam uma área maior e ainda param os inimigos */
	static int areaLo(Hero hero){ return (25 + 3 * Dungeon.depth + 2 * hero.lvl + 2 * weaponLevel(hero)) * 3 / 4; }
	static int areaHi(Hero hero){ return (45 + 4 * Dungeon.depth + 3 * hero.lvl + 3 * weaponLevel(hero)) * 3 / 4; }

	/** cone de gelo (James 23/12): quando o jato chega, machuca e congela TODOS os inimigos dentro do cone desenhado */
	public static void iceCone(Object source, Hero hero, int cell, Callback after){
		hero.sprite.zap(cell);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
		java.util.HashSet<Integer>[] cone = new java.util.HashSet[1];
		cone[0] = StaffFx.ice(hero.sprite.parent, hero.pos, cell, () -> {
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			for (int c : cone[0]){
				Char ch = Actor.findChar(c);
				if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
				//primeiro o dano, depois o gelo: o dano quebraria o gelo
				ch.damage(Random.NormalIntRange(areaLo(hero), areaHi(hero)), source);
				if (ch.isAlive()) Buff.affect(ch, Frost.class, ICE_TURNS);
			}
			after.call();
		});
	}

	/** quantos turnos o chão fica eletrificado e os inimigos paralisados */
	static final int SHOCK_TURNS = 3;

	/**
	 * raio do céu (James 23/12): cai em cima do alvo, machuca e paralisa todos os inimigos em volta (StaffFx.SHOCK), e o
	 * chão fica com a eletricidade do próprio jogo, a mesma que corre na água.
	 */
	public static void skyBolt(Object source, Hero hero, int cell, Callback after){
		if (ElementalForm.fourth > 0){
			hero.sprite.zap(cell);
			for (int c : StaffFx.shocked(cell)){
				Char ch = Actor.findChar(c);
				if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
				ch.damage(Random.NormalIntRange(areaLo(hero), areaHi(hero)), source);
				if (!ch.isAlive()) continue;
				if (ElementalForm.fourth == 1) Buff.prolong(ch, Paralysis.class, SHOCK_TURNS);
				else Buff.prolong(ch, com.qsr.customspd.actors.buffs.Roots.class, 2 * SHOCK_TURNS);
			}
			after.call();
			return;
		}
		hero.sprite.zap(cell);
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		StaffFx.sky(hero.sprite.parent, cell, () -> {
			for (int c : StaffFx.shocked(cell)){
				Char ch = Actor.findChar(c);
				//a eletricidade machuca qualquer um: não nasce em cima da Druida, de aliados ou de vendedores
				if (ch != null && ch.alignment != Char.Alignment.ENEMY) continue;
				GameScene.add(Blob.seed(c, SHOCK_TURNS, Electricity.class));
				if (ch == null) continue;
				ch.damage(Random.NormalIntRange(areaLo(hero), areaHi(hero)), source);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, SHOCK_TURNS);
			}
			after.call();
		});
	}

	static int windLo(Hero hero){ return areaLo(hero); }
	static int windHi(Hero hero){ return areaHi(hero); }

	/**
	 * Redemoinho (James 23/12): as ondas saem da Druida em linha reta e machucam cada inimigo por onde passam;
	 * no fim o redemoinho machuca quem está em volta. Cada inimigo só apanha uma vez.
	 */
	public static void wind(Object source, Hero hero, int cell, Callback after){
		hero.sprite.zap(cell);
		Sample.INSTANCE.play(Assets.Sounds.GAS);
		Ballistica line = new Ballistica(hero.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		//se uma parede cortar o caminho, o redemoinho sobe na última casa livre
		int steps = line.dist > 1 && Dungeon.level.solid[line.collisionPos] ? line.dist - 1 : line.dist;
		final int end = line.path.get(steps);
		final HashSet<Char> struck = new HashSet<>();
		Callback[] pass = new Callback[steps + 1];
		for (int i = 1; i < steps; i++){
			final int c = line.path.get(i);
			pass[i] = () -> blow(source, hero, Actor.findChar(c), struck);
		}
		WindWaves.cast(hero.sprite.parent, hero.pos, end, () -> {
			for (Char ch : Hit.enemiesNear(end, 1)) blow(source, hero, ch, struck);
			after.call();
		}, pass);
	}

	private static void blow(Object source, Hero hero, Char ch, HashSet<Char> struck){
		if (ch == null || ch.alignment != Char.Alignment.ENEMY || !ch.isAlive() || !struck.add(ch)) return;
		ch.damage(Random.NormalIntRange(windLo(hero), windHi(hero)), source);
		if (ch.sprite != null) ch.sprite.flash();
	}

	/** espinhos de lava (James 23/12): saem do chão até o lugar e machucam quem está em volta, com dano de especial */
	static void spikes(Fists core, Hero hero, int cell){
		hero.sprite.zap(cell);
		StaffFx.spikes(hero.sprite.parent, hero.pos, cell, () -> {});
		int lo = areaLo(hero);
		int hi = areaHi(hero);
		for (Char ch : Hit.enemiesNear(cell, 1)){
			if (ch.alignment != Char.Alignment.ENEMY) continue;
			ch.damage(Random.NormalIntRange(lo, hi), core);
		}
	}
}
