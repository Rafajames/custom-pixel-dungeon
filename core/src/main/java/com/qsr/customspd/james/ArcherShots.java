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

/** poderes de ArcherShots (separados do Fists: o código é o mesmo) */
final class ArcherShots {

	/** cor da flecha de cada poder do arco */
	static int arrowColor(int power){
		switch (power){
			case 35: return 0x99E6FF; //gelo
			case 36: return StuckArrow.GOLD; //chuva: faíscas douradas
			case 37: return 0xFF7722; //fogo
			case 43: return 0xFF3344; //marca: sangue
			case 44: return 0xCC77FF; //salto: arcano roxo
			default: return 0x66EE55; //perfurante: verde
		}
	}

	/** rastro do elemento atrás da flecha */
	static com.watabou.noosa.particles.Emitter.Factory arrowTrail(int power){
		switch (power){
			case 35: return com.qsr.customspd.effects.particles.SnowParticle.FACTORY;
			case 37: return com.qsr.customspd.effects.particles.FlameParticle.FACTORY;
			case 43: return com.qsr.customspd.effects.particles.BloodParticle.FACTORY;
			case 44: return com.qsr.customspd.effects.particles.PurpleParticle.MISSILE;
			case 36: return com.qsr.customspd.effects.particles.SparkParticle.FACTORY;
			default: return com.qsr.customspd.effects.particles.EnergyParticle.FACTORY;
		}
	}

	/** pinta a flecha e prende o rastro nela; devolve o aviso de chegada que desliga tudo */
	static Callback element(Hero hero, final MissileSprite ms, int power, final Callback onHit){
		StuckArrow.paint(ms, arrowColor(power));
		final com.watabou.noosa.particles.Emitter trail = new com.watabou.noosa.particles.Emitter();
		hero.sprite.parent.add(trail);
		trail.pos(ms);
		if (power != 31) trail.pour(arrowTrail(power), power == 37 ? 0.008f : power == 36 ? 0.05f : 0.015f);
		//Tiro Perfurante: redemoinho de luz girando em volta da flecha
		//prévia (24/12): o Perfurante vira raio azul e branco em zigue-zague, como o vídeo mandado pelo James
		final Spiral spiral = power == 31 ? new Spiral(ms, 0x3399FF, true) : null;
		if (spiral != null) hero.sprite.parent.add(spiral);
		return new Callback() {
			@Override
			public void call() {
				if (spiral != null) spiral.killAndErase();
				trail.on = false;
				trail.autoKill = true;
				//a mesma figura volta para o tiro comum: tira a cor
				ms.resetColor();
				if (onHit != null) onHit.call();
			}
		};
	}

	/** dois fios de luz girando em hélice em volta da flecha; os pontos ficam um instante e somem */
	static class Spiral extends com.watabou.noosa.Gizmo {
		private final MissileSprite arrow;
		private final int color;
		private PointF last = null;
		private float travelled = 0;
		//modo raio: o desvio anda aos trancos (passo aleatório), não em hélice
		private final boolean zigzag;
		private final float[] jitter = {0, 0};

		Spiral(MissileSprite arrow, int color){
			this(arrow, color, false);
		}

		Spiral(MissileSprite arrow, int color, boolean zigzag){
			this.arrow = arrow;
			this.color = color;
			this.zigzag = zigzag;
		}

		@Override
		public void update() {
			super.update();
			if (parent == null || arrow.speed == null) return;
			PointF c = arrow.center();
			if (last == null){ last = c; return; }
			float dx = c.x - last.x, dy = c.y - last.y;
			float len = (float) Math.sqrt(dx * dx + dy * dy);
			if (len < 0.01f) return;
			//perpendicular ao voo
			float px = -dy / len, py = dx / len;
			//pontos a cada 1 pixel do caminho, girando pela distância: a hélice fica contínua
			for (float d = 0; d < len; d += 1f){
				float t = travelled + d;
				float ax = last.x + dx * d / len, ay = last.y + dy * d / len;
				for (int k = 0; k < 2; k++){
					float off;
					if (zigzag){
						jitter[k] = Math.max(-5f, Math.min(5f, jitter[k] + com.watabou.utils.Random.Float(-2.5f, 2.5f)));
						off = jitter[k];
					} else {
						off = 4f * (float) Math.sin(t * 0.45f + k * Math.PI);
					}
					com.watabou.noosa.particles.PixelParticle p = (com.watabou.noosa.particles.PixelParticle)
							parent.recycle(com.watabou.noosa.particles.PixelParticle.Shrinking.class);
					p.reset(ax + px * off, ay + py * off, k == 0 ? 0xFFFFFF : color, 1.5f, 0.3f);
					parent.add(p);
				}
			}
			travelled += len;
			last = c;
		}
	}

	/** flecha voando do herói até a casa; o efeito acontece quando ela chega */
	static void fly(Hero hero, int cell, int power, Callback onHit){
		com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		if (bow == null || hero.sprite == null || hero.sprite.parent == null){
			onHit.call();
			return;
		}
		hero.busy();
		hero.sprite.zap(cell);
		Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW);
		MissileSprite ms = (MissileSprite) hero.sprite.parent.recycle(MissileSprite.class);
		ms.reset(hero.sprite, cell, bow.knockArrow(), null);
		ms.callback = element(hero, ms, power, onHit);
	}

	/** uma flecha da Chuva caindo do céu na casa; ao chegar crava no inimigo (e fere) ou no chão.
	 *  landed é chamado quando ela chega (ou na hora, se não der para desenhar). */
	static void fall(Fists core, final Hero hero, final int cell, final Callback landed){
		com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		if (bow == null || hero.sprite == null || hero.sprite.parent == null){
			landed.call();
			return;
		}
		final PointF to = DungeonTilemap.raisedTileCenterToWorld(cell);
		final Char aim = Actor.findChar(cell);
		//no chão cai em qualquer ponto da casa; no inimigo, no corpo dele
		if (aim == null){
			to.x += Random.Float(-6, 6);
			to.y += Random.Float(-5, 5);
		}
		final float tilt = Random.Float(-8, 8);
		//alturas bem diferentes: as flechas chegam espalhadas no tempo, como uma saraivada
		PointF from = new PointF(to.x - tilt, to.y - 50 - Random.Int(90));
		final com.watabou.noosa.Group parent = hero.sprite.parent;
		MissileSprite ms = (MissileSprite) parent.recycle(MissileSprite.class);
		ms.reset(from, to, bow.knockArrow(), null);
		ms.callback = element(hero, ms, 36, new Callback() {
			@Override
			public void call() {
				Char ch = Actor.findChar(cell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()){
					StuckArrow.stickFrom(ch, tilt, 60, arrowColor(36));
					ch.damage(bowDamage(hero, ch) * 3 / 2, core);
				} else if (ch == null || ch != hero){
					StuckArrow.ground(parent, to.x, to.y + 4, tilt, 60, arrowColor(36));
				}
				landed.call();
			}
		});
	}

	/** os poderes do arco do Arqueiro: a flecha voa e o efeito vem quando ela chega */
	static void archerShot(Fists core, final Hero hero, final int power, final int cell){
		final Char target = Actor.findChar(cell);
		if ((power == 35 || power == 43) && (target == null || target.alignment != Char.Alignment.ENEMY)){
			GLog.w(Tr.t("Choose an enemy."));
			return;
		}
		int dest = cell;
		if (power == 31 || power == 37) dest = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).collisionPos;
		fly(hero, dest, power, new Callback() {
			@Override
			public void call() {
				archerHit(core, hero, power, cell, target);
			}
		});
	}

	static void archerHit(Fists core, Hero hero, int power, int cell, Char target){
		if (power == 31){
			//Tiro Perfurante: atravessa todos na linha
			Sample.INSTANCE.play(Assets.Sounds.HIT_ARROW);
			HashSet<Char> hit = new HashSet<>();
			int last = hero.pos;
			for (int c : new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).path){
				if (c == hero.pos) continue;
				if (Dungeon.level.solid[c]) break;
				last = c;
				Char ch = Actor.findChar(c);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY) hit.add(ch);
			}

			//uma flecha só: fica cravada no último inimigo da linha
			StuckArrow.stick(hero, farthest(hero, hit), arrowColor(power));
			for (Char ch : hit) ch.damage(bowDamage(hero, ch) * 2, core);
			ArcaneBow.afterShot(hero, hit.isEmpty() ? null : hit.iterator().next());
			core.finish(hero, power, 1f);
		} else if (power == 35){
			//Flecha de Gelo: congela, e a próxima flechada não quebra o gelo
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			Fx.burst(target.pos, 0xCCF4FF, 30);
			StuckArrow.stick(hero, target, arrowColor(power));
			target.damage(bowDamage(hero, target) * 3 / 2, core);
			if (target.isAlive()){
				if (!target.isImmune(Frost.class)) Buff.affect(target, Frost.class, 6f);
				if (target.buff(Frost.class) != null) Buff.affect(target, FrostLock.class, 6f);
				else Buff.prolong(target, com.qsr.customspd.actors.buffs.Slow.class, 8f);
			}
			ArcaneBow.afterShot(hero, target);
			core.finish(hero, power, 1f);
		} else if (power == 36){
			//Chuva de Flechas: a área redonda é só o limite. Dentro dela as flechas caem espalhadas,
			//em pontos e tempos diferentes; todo inimigo dentro leva ao menos uma, o chão leva umas aqui e ali
			//O turno do herói só acaba quando a ÚLTIMA flecha cai: antes ele acabava na hora e os
			//inimigos andavam enquanto as flechas ainda feriam/matavam, o que às vezes travava o jogo.
			Camera.main.shake(3f, 0.4f);
			int w = Dungeon.level.width();
			int cx = cell % w, cy = cell / w;
			final ArrayList<Integer> cells = new ArrayList<>();
			for (int y = cy - 2; y <= cy + 2; y++){
				for (int x = cx - 2; x <= cx + 2; x++){
					if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
					if ((x - cx) * (x - cx) + (y - cy) * (y - cy) > 5) continue; //redondo
					int c = x + y * w;
					if (Dungeon.level.solid[c]) continue;
					Char ch = Actor.findChar(c);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY) cells.add(c);
					else if (ch == null && Random.Int(10) < 6) cells.add(c);
				}
			}
			if (cells.isEmpty()){
				core.finish(hero, power, 1f);
				return;
			}
			hero.busy();
			final int[] left = {cells.size()};
			final Hero h = hero;
			Callback landed = new Callback() {
				@Override
				public void call() {
					if (--left[0] == 0) core.finish(h, 36, 1f);
				}
			};
			for (int c : cells) fall(core, hero, c, landed);
		} else if (power == 37){
			//Flecha do Dragão: linha em chamas
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Camera.main.shake(5f, 0.5f);
			HashSet<Char> hit = new HashSet<>();
			for (int c : new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).path){
				if (c == hero.pos) continue;
				if (Dungeon.level.solid[c]) break;
				Fx.burst(c, 0xFF6600, 12);
				hit.addAll(Hit.enemiesNear(c, 1));
			}
			StuckArrow.stick(hero, farthest(hero, hit), arrowColor(power));
			for (Char ch : hit){
				ch.damage(bowDamage(hero, ch) * 4, core);
				if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch);
			}
			core.finish(hero, power, 2f);
		} else if (power == 43){
			//Marca do Caçador
			Sample.INSTANCE.play(Assets.Sounds.HIT_ARROW);
			Fx.burst(target.pos, 0xFF3344, 16);
			StuckArrow.stick(hero, target, arrowColor(power));
			target.damage(bowDamage(hero, target), core);
			if (target.isAlive()){
				Buff.prolong(target, HunterMark.class, 10f);
				if (target.sprite != null) target.sprite.showStatus(0xFF3344, Tr.t("Marked"));
			}
			ArcaneBow.afterShot(hero, target);
			core.finish(hero, power, 1f);
		}
	}

	/** o inimigo mais longe do herói (onde a flecha que atravessa a linha para) */
	static Char farthest(Hero hero, java.util.Collection<Char> chars){
		Char far = null;
		for (Char ch : chars){
			if (far == null || Dungeon.level.trueDistance(hero.pos, ch.pos) > Dungeon.level.trueDistance(hero.pos, far.pos)) far = ch;
		}
		return far;
	}

	/** Salto Arcano: pula para longe do inimigo mais perto e atira nele */
	static void leap(Fists core, final Hero hero){
		Char near = null;
		for (Char ch : Dungeon.level.mobs){
			if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos] || ch.invisible > 0) continue;
			if (near == null || Dungeon.level.distance(hero.pos, ch.pos) < Dungeon.level.distance(hero.pos, near.pos)) near = ch;
		}
		if (near == null){
			GLog.w(Tr.t("No enemies in sight."));
			return;
		}
		int w = Dungeon.level.width();
		int dx = Integer.signum(hero.pos % w - near.pos % w);
		int dy = Integer.signum(hero.pos / w - near.pos / w);
		int dest = hero.pos;
		for (int i = 0; i < 3; i++){
			int c = dest + dx + dy * w;
			if (c < 0 || c >= Dungeon.level.length() || !Dungeon.level.passable[c] || Dungeon.level.pit[c]
					|| Actor.findChar(c) != null) break;
			dest = c;
		}
		if (dest == hero.pos){
			GLog.w(Tr.t("There is no room to leap."));
			return;
		}
		final int to = dest;
		final Char enemy = near;
		hero.busy();
		hero.sprite.jump(hero.pos, to, new Callback() {
			@Override
			public void call() {
				hero.move(to);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
				if (!enemy.isAlive() || !Dungeon.level.heroFOV[enemy.pos]){
					core.finish(hero, 44, 1f);
					return;
				}
				fly(hero, enemy.pos, 44, new Callback() {
					@Override
					public void call() {
						Fx.burst(enemy.pos, 0xCC66FF, 16);
						StuckArrow.stick(hero, enemy, arrowColor(44));
						enemy.damage(bowDamage(hero, enemy) * 2, core);
						ArcaneBow.afterShot(hero, enemy);
						core.finish(hero, 44, 1f);
					}
				});
			}
		});
	}
}
