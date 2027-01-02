package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.blobs.Web;
import com.qsr.customspd.actors.blobs.CorrosiveGas;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Corrosion;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Light;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.buffs.Vulnerable;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.effects.Beam;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.effects.Pushing;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.PurpleParticle;
import com.qsr.customspd.effects.particles.RainbowParticle;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.effects.particles.SparkParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.wands.WandOfCorrosion;
import com.qsr.customspd.items.wands.WandOfCorruption;
import com.qsr.customspd.items.wands.WandOfDisintegration;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.items.wands.WandOfLivingEarth;
import com.qsr.customspd.items.wands.WandOfPrismaticLight;
import com.qsr.customspd.items.wands.WandOfRegrowth;
import com.qsr.customspd.items.wands.WandOfTransfusion;
import com.qsr.customspd.items.wands.WandOfWarding;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Especial do cajado: do +5 em diante o disparo atinge uma área, pago com 2 cargas (3 do +8).
 * Vale para a varinha guardada no Cajado do Mago (e no Grande Cajado) e para os cajados novos.
 */
public class StaffSpecial {

	/** cargas do especial que está sendo resolvido (0 = nenhum) */
	public static int casting = 0;

	/** até esse tempo os pergaminhos do herói não queimam (fogo do próprio especial) */
	public static float scrollShieldUntil = 0f;

	/** pergaminhos protegidos? (o limite de 20 evita sobra de uma partida anterior) */
	public static boolean scrollsSafe() {
		float left = scrollShieldUntil - Actor.now();
		return left > 0f && left <= 21f;
	}

	public static final String INFO = Tr.n("From +5 onward, with enough charges, the shot becomes the special: the hero channels the power and hits an area (bigger with each level), spending 3 charges, or 4 from +8 onward, for a stronger effect.");

	private static MagesStaff staffOf(Wand w) {
		if (Dungeon.hero == null) return null;
		for (MagesStaff s : Dungeon.hero.belongings.getAllItems(MagesStaff.class)) {
			if (s.heldWand() == w) return s;
		}
		return null;
	}

	/** a varinha está dentro de um Cajado do Mago do herói? */
	public static boolean inStaff(Wand w) {
		return staffOf(w) != null;
	}

	private static int level(Wand w) {
		MagesStaff s = staffOf(w);
		if (s != null) return s.level();
		//qualquer varinha tem o especial, com qualquer herói (James 14/12)
		return w.level();
	}

	/** quantas cargas o disparo especial gasta; 0 = disparo normal */
	public static int cost(Wand w) {
		int lvl = level(w);
		if (w.cursed || lvl < 5) return 0;
		if (lvl >= 8 && w.curCharges >= 4) return 4;
		return w.curCharges >= 3 ? 3 : 0;
	}

	/** o disparo atual é o extra (10 cargas)? */
	public static boolean extraShot = false;

	/** cargas do extra (uso único, varinha cheia): 0 = não tem. Desintegração +10: desintegra uma parede. */
	public static int extraCost(Wand w) {
		int lvl = level(w);
		if (w.cursed || w.curCharges < 10) return 0;
		if (w instanceof WandOfDisintegration && lvl >= 10) return 10;
		if (w instanceof Staves.Void && lvl >= 10) return 10;
		//chuva de meteoros: só no Cajado do Mago com a varinha de fogo (James, 23/12)
		if (w instanceof WandOfFireblast && lvl >= 10 && inStaff(w)) return 10;
		return 0;
	}

	public static String extraName(Wand w) {
		if (w instanceof WandOfDisintegration) return Tr.t("Disintegrate wall");
		if (w instanceof Staves.Void) return Tr.t("Swallow lock");
		if (w instanceof WandOfFireblast) return Tr.t("Meteor Shower");
		return "Extra";
	}

	/** chuva de meteoros do cajado de fogo: acerta a área do especial de 4 cargas com o dobro do dano */
	public static void meteors(Wand wand, int center) {
		resolve(wand, center, 4, level(wand));
	}

	public static int radius(int lvl) {
		return Math.min(6, 2 + Math.max(0, lvl - 5) / 2);
	}

	public static boolean canZap(Wand w, Hero hero) {
		if (Phasing.blocks(hero)) return false;
		if (hero.buff(MagicImmune.class) != null) {
			GLog.w(Tr.t("You can't use magic right now."));
			return false;
		}
		return true;
	}

	/** casas da área: um círculo em volta do centro, bloqueado por paredes */
	public static ArrayList<Integer> area(int center, int r) {
		ArrayList<Integer> cells = new ArrayList<>();
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int y = cy - r; y <= cy + r; y++) {
			for (int x = cx - r; x <= cx + r; x++) {
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int d2 = (x - cx) * (x - cx) + (y - cy) * (y - cy);
				if (d2 > r * r + r) continue;
				int c = x + y * w;
				if (c != center && new Ballistica(center, c,
						Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos != c) continue;
				cells.add(c);
			}
		}
		return cells;
	}

	/** ataque que muda o ambiente (10 cargas): carga longa com o anel colorido, depois o tiro */
	public static void chargeExtra(final Wand wand, int target, final Callback then) {
		Hero hero = Dungeon.hero;
		final Group parent = hero.sprite.parent;
		//Chuva de Meteoros: o movimento do vídeo do James (28/12); o MeteorStorm diz até quando o Mago fica apontando
		final boolean storm = wand instanceof WandOfFireblast && MageCast.can(wand, hero);
		final float charge = storm ? MAGE : CHARGE;
		if (storm) caster = MageCast.ritual(hero, staffOf(wand), target, color(wand), charge, charge + 1f, true);
		else showStaff(wand, hero, target, charge, true);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		parent.add(new Tweener(parent, charge) {
			@Override
			protected void updateValues(float progress) {}

			@Override
			protected void onComplete() {
				super.onComplete();
				kill();
				then.call();
			}
		});
	}

	public static void cast(final Wand wand, int target, final int cost, final Callback done) {
		final Hero hero = Dungeon.hero;
		final int lvl = level(wand);
		Ballistica shot = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT | Ballistica.STOP_TARGET);
		int c = shot.collisionPos;
		if (Dungeon.level.solid[c] && shot.dist > 0) c = shot.path.get(shot.dist - 1);
		final int center = c;

		final Group parent = hero.sprite.parent;
		if (MageCast.can(wand, hero)) MageCast.ritual(hero, staffOf(wand), center, shotColor(wand), SHORT, SHORT + 0.5f, false);
		else showStaff(wand, hero, center, SHORT, false);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		parent.add(new Tweener(parent, SHORT) {
			@Override
			protected void updateValues(float progress) {}

			@Override
			protected void onComplete() {
				super.onComplete();
				kill();
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
				Callback hit = new Callback() {
					@Override
					public void call() {
						resolve(wand, center, cost, lvl);
						done.call();
					}
				};
				int type = missile(wand);
				if (wand instanceof WandOfLivingEarth) {
					//rajada de pedras da varinha e, ao bater, chuva de pedras nos inimigos da área
					RockShot.volley(parent, hero.sprite.center(), RockShot.target(center), 2, new Callback() {
						@Override
						public void call() {
							rockRain(parent, center, lvl, hit);
						}
					});
				} else if (wand instanceof WindWand) {
					if (!StaffFx.shoot(wand, true, cost, parent, hero, center, hit)) WindWand.bolt(parent, hero, center, cost, hit);
				} else if (StaffFx.style(wand, true) == StaffArt.METEOR) {
					StaffFx.rain(parent, center, radius(lvl), 3, center % Dungeon.level.width() < hero.pos % Dungeon.level.width(), hit);
				} else if (type >= 0 && StaffFx.shoot(wand, true, cost, parent, hero, center, hit)) {
					//jato próprio do Cajado do Mago
				} else if (type < 0) {
					hit.call();
				} else {
					MagicMissile.nextPower = cost;
					MagicMissile.boltFromChar(parent, type, hero.sprite, center, hit);
				}
			}
		});
	}

	/** pedras despencando do alto sobre cada inimigo da área (e algumas soltas no chão);
	 *  o golpe acontece quando a última pedra grande cai */
	private static void rockRain(Group parent, int center, int lvl, Callback hit) {
		ArrayList<Integer> cells = area(center, radius(lvl));
		ArrayList<Integer> hits = new ArrayList<>();
		for (Integer c : cells) {
			Char ch = Actor.findChar(c);
			if (ch != null && ch != Dungeon.hero && ch.isAlive()
					&& (ch.alignment == Char.Alignment.ENEMY || c == center)) hits.add(c);
		}
		if (!hits.contains(center)) hits.add(0, center);
		Camera.main.shake(1f, 0.4f);
		//uma pedra grande cai na cabeça de cada inimigo e se espatifa; o golpe vem com a última
		for (int i = 0; i < hits.size(); i++) {
			RockShot.drop(parent, RockShot.target(hits.get(i)), i * 0.08f, 1.5f, i == hits.size() - 1 ? hit : null);
		}
	}

	/** -1: o efeito não usa projétil (raios) */
	private static int missile(Wand w) {
		if (w instanceof WandOfFireblast || w instanceof Staves.Meteor) return MagicMissile.FIREBALL;
		if (w instanceof WandOfFrost) return MagicMissile.ICE_SHARD;
		if (w instanceof WandOfBlastWave) return MagicMissile.FORCE;
		if (w instanceof WandOfCorrosion) return MagicMissile.CORROSION;
		if (w instanceof WandOfCorruption || w instanceof Staves.Void) return MagicMissile.SHADOW;
		if (w instanceof WandOfLivingEarth) return MagicMissile.EARTH;
		if (w instanceof WandOfRegrowth) return MagicMissile.FOLIAGE;
		if (w instanceof WandOfWarding) return MagicMissile.WARD;
		if (w instanceof WandOfLightning || w instanceof Staves.Storm || w instanceof WandOfDisintegration
				|| w instanceof WandOfPrismaticLight || w instanceof WandOfTransfusion
				|| w instanceof Staves.Vampire) return -1;
		return MagicMissile.MAGIC_MISSILE;
	}

	private static PointF mid(Char ch) {
		return ch.sprite.center();
	}

	/** efeito do especial; público para o teste automático */
	public static void resolve(Wand wand, final int center, int cost, int lvl) {
		final Hero hero = Dungeon.hero;
		Item.curUser = hero;
		casting = cost;
		try {
			effect(wand, hero, center, cost, lvl);
		} finally {
			casting = 0;
		}
	}

	private static void effect(Wand wand, Hero hero, int center, int cost, int lvl) {
		ArrayList<Integer> cells = area(center, radius(lvl));
		Char primary = Actor.findChar(center);

		ArrayList<Char> targets = new ArrayList<>();
		for (Integer c : cells) {
			Char ch = Actor.findChar(c);
			if (ch == null || ch == hero || !ch.isAlive()) continue;
			if (ch.alignment == Char.Alignment.ENEMY
					|| (ch == primary && ch.alignment != Char.Alignment.ALLY && !(ch instanceof NPC))) {
				targets.add(ch);
			}
		}
		Dungeon.level.pressCell(center);

		float strong = cost >= 4 ? 1.5f : 1f;

		if (wand instanceof WandOfFireblast || wand instanceof Staves.Meteor) {
			//a varinha de fogo já cresce com o número de cargas
			if (wand instanceof WandOfFireblast) strong = extraShot ? 2f : 1f;
			boolean blue = Elements.blue(lvl);
			Elements.lightPath(new Ballistica(hero.pos, center, Ballistica.MAGIC_BOLT));
			//no Cajado do Mago o próprio jato já é a explosão
			boolean jet = StaffFx.style(wand, true) >= 0;
			if (!jet) {
				Fx.fireBlast(center, 3 + cost);
				Fx.ring(center, blue ? 0x3A7BFF : 0xFFAA33, radius(lvl));
			}
			for (Integer c : cells) {
				if (!jet && Random.Int(3) == 0) Fx.fireBlast(c, 0);
				//como a varinha de fogo: abre a porta, derrete o gelo e acende a casa
				if (Dungeon.level.map[c] == Terrain.DOOR) {
					Level.set(c, Terrain.OPEN_DOOR);
					GameScene.updateMap(c);
				}
				if (!Dungeon.level.solid[c] || Dungeon.level.flamable[c]) {
					WandOfFireblast.thaw(c, lvl);
					if (Elements.water(c) && Random.Int(2) == 0) Elements.steam(c, lvl, true);
					GameScene.add(Blob.seed(c, 1 + cost, Fire.class));
					if (blue) GameScene.add(Blob.seed(c, 1 + cost, Elements.BlueFlame.class));
				}
			}
			//marcas de fuligem em círculo no piso e nas paredes (somem em ~20 turnos)
			{
				int w = Dungeon.level.width(), r = radius(lvl), cx = center % w, cy = center / w;
				for (int y = cy - r - 1; y <= cy + r + 1; y++) {
					for (int x = cx - r - 1; x <= cx + r + 1; x++) {
						if (x < 1 || y < 1 || x >= w - 1 || y >= Dungeon.level.height() - 1) continue;
						int c = x + y * w;
						float d = (float) Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy));
						if (d > r + Random.Float(-0.6f, 0.4f)) continue;
						if (Dungeon.level.water[c] || Dungeon.level.pit[c]) continue;
						if (Dungeon.level.solid[c]) {
							//só a parede que a explosão alcança (linha livre a partir do centro)
							Ballistica b = new Ballistica(center, c, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
							if (b.collisionPos != c) continue;
						} else if (!cells.contains(c)) continue;
						ScorchMark.add(c, d <= r * 0.4f ? 2 : d <= r * 0.75f ? 1 : 0);
					}
				}
			}
			//o herói pode queimar na grama, mas os pergaminhos não
			scrollShieldUntil = Actor.now() + 20f;
			GasBlast.check(); //explode o gás na hora
			GameScene.flash(0x663300, true);
			Camera.main.shake(4f, 0.35f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			for (Char ch : targets) {
				damage(wand, ch, ch == primary, strong, cost);
				if (ch.isAlive()) {
					Elements.ignite(ch, blue);
					//efeito por carga, como na varinha de fogo
					if (cost == 3) Buff.affect(ch, Cripple.class, 4f);
					else if (cost >= 4) Buff.affect(ch, Paralysis.class, 4f);
				}
			}
			ArrayList<Char> thrown = new ArrayList<>(targets);
			if (cells.contains(hero.pos)) {
				//armadura Ancestral: imune ao fogo (não leva dano nem queima)
				if (!ElementArmor.fireproof(hero)) {
					int self = Math.max(1, Math.round(roll(wand, lvl) * (extraShot ? 1f : strong) * 0.35f));
					if (hero.buff(Burning.class) == null) Buff.affect(hero, Burning.class).reignite(hero, 1f);
					hero.damage(self, wand);
					if (!hero.isAlive()) {
						die(wand);
						return;
					}
				}
				thrown.add(hero);
			}
			push(thrown, center, 1);

		} else if (wand instanceof WandOfBlastWave) {
			WandOfBlastWave.BlastWave.blast(center);
			Elements.wave(center, radius(lvl), cost);
			Fx.ring(center, 0xCCEEFF, radius(lvl));
			Camera.main.shake(3f, 0.3f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			for (Char ch : targets) damage(wand, ch, ch == primary, strong, cost);
			ArrayList<Char> thrown = new ArrayList<>(targets);
			if (cells.contains(hero.pos)) thrown.add(hero);
			push(thrown, center, cost);

		} else if (wand instanceof WandOfFrost) {
			Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
			int w = Dungeon.level.width();
			for (Integer c : cells) {
				int dx = c % w - center % w, dy = c / w - center / w;
				Fx.frostCell(c, 0.12f * (float) Math.sqrt(dx * dx + dy * dy));
				if (fire != null && fire.volume > 0) fire.clear(c);
				//gelo no chão e itens congelados, como a varinha (menos onde o herói está)
				if (!Dungeon.level.solid[c] && c != hero.pos) WandOfFrost.iceGround(c, WandOfFrost.turnsFor(lvl));
			}
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			IceSheet.crystal(center);
			for (Char ch : targets) {
				boolean wet = Elements.water(ch.pos) || IceSheet.frozenWater(ch.pos);
				damage(wand, ch, ch == primary, wet ? strong * 1.5f : strong, cost);
				if (ch.isAlive()) {
					Buff.affect(ch, Frost.class, (cost >= 4 ? 5f : 3f) * (wet ? 2f : 1f));
					if (ch.buff(Frost.class) != null) ch.sprite.iceRise(0f);
				}
			}

		} else if (wand instanceof WandOfLightning || wand instanceof Staves.Storm) {
			Lightning.nextPower = cost - 1;
			List<Lightning.Arc> arcs = new ArrayList<>();
			Collections.sort(targets, nearest(center));
			PointF from = mid(hero);
			for (Char ch : targets) {
				arcs.add(new Lightning.Arc(from, mid(ch)));
				from = mid(ch);
			}
			if (!arcs.isEmpty()) hero.sprite.parent.addToFront(new Lightning(arcs, null));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			//raio na água eletrifica a poça; faísca em gás explode
			int shockPower = Math.min(5, 1 + cost);
			Elements.shock(center, shockPower);
			for (Char ch : targets) Elements.shock(ch.pos, shockPower);
			for (Char ch : targets) {
				ch.sprite.centerEmitter().burst(SparkParticle.FACTORY, 6);
				ch.sprite.flash();
				damage(wand, ch, ch == primary || Dungeon.level.water[ch.pos], strong, cost);
				if (wand instanceof Staves.Storm && ch.isAlive() && Random.Int(4) == 0) {
					Buff.prolong(ch, Paralysis.class, 1f);
				}
			}

		} else if (wand instanceof WandOfDisintegration) {
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			//como a varinha: limpa teias e destrói o que é inflamável
			Blob web = Dungeon.level.blobs.get(Web.class);
			boolean changed = false;
			for (Integer c : cells) {
				if (web != null && web.volume > 0) web.clear(c);
				if (Dungeon.level.flamable[c]) {
					Dungeon.level.destroy(c);
					GameScene.updateMap(c);
					changed = true;
				}
			}
			if (changed) Dungeon.observe();
			for (Char ch : targets) {
				if (!StaffFx.shoot(wand, true, cost, hero.sprite.parent, hero, ch.pos, null))
					hero.sprite.parent.add(new Beam.DeathRay(mid(hero), mid(ch)));
				ch.sprite.centerEmitter().burst(PurpleParticle.BURST, 8);
				ch.sprite.flash();
				damage(wand, ch, ch == primary, strong, cost);
			}

		} else if (wand instanceof WandOfPrismaticLight) {
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			GameScene.flash(0x555533, true);
			Buff.prolong(hero, Light.class, 10f + lvl * 5);
			Elements.reflect(center, lvl);
			for (Integer c : cells) {
				if (Random.Int(3) == 0) CellEmitter.center(c).burst(Speck.factory(Speck.LIGHT), 2);
			}
			for (Char ch : targets) {
				hero.sprite.parent.add(new Beam.LightRay(mid(hero), mid(ch)));
				ch.sprite.centerEmitter().burst(RainbowParticle.BURST, 10);
				boolean evil = Char.hasProp(ch, Char.Property.DEMONIC) || Char.hasProp(ch, Char.Property.UNDEAD);
				damage(wand, ch, ch == primary, evil ? strong * 1.33f : strong, cost);
				if (ch.isAlive()) Buff.prolong(ch, Blindness.class, 2f + lvl / 3f);
			}

		} else if (wand instanceof WandOfTransfusion || wand instanceof Staves.Vampire) {
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			int total = 0;
			for (Char ch : targets) {
				hero.sprite.parent.add(new Beam.HealthRay(mid(ch), mid(hero)));
				ch.sprite.emitter().burst(ShadowParticle.UP, 6);
				total += damage(wand, ch, ch == primary, strong, cost);
			}
			//cura limitada: um quarto do dano, no máximo um quinto da vida
			int heal = Math.min(hero.HT - hero.HP, Math.min(total / 4, hero.HT / 5));
			if (heal > 0) {
				hero.HP += heal;
				hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
				hero.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
			}

		} else if (wand instanceof Staves.Void) {
			//buraco grande: puxa a área toda, apaga a magia e fica 2 turnos; no fim implode
			int r = radius(lvl);
			boolean door = false; //engolir tranca agora é só o ataque de 10 cargas
			VoidHole.suck(center, r + 0.5f, 60 + 10 * r);
			strong *= VoidHole.feed(center, r);
			Sample.INSTANCE.play(Assets.Sounds.DEGRADE);
			Camera.main.shake(1f, 0.3f);
			for (Char ch : targets) {
				damage(wand, ch, ch == primary, strong, cost);
				VoidHole.erase(ch, 4f + cost);
			}
			VoidHole.pull(targets, center, cost);
			int implode = Math.max(1, Math.round(roll(wand, wand.buffedLvl()) * 0.75f * strong));
			if (!door && !Dungeon.level.solid[center]) VoidHole.open(center, 2, r, implode);

		} else if (wand instanceof WandOfCorrosion) {
			Sample.INSTANCE.play(Assets.Sounds.GAS);
			//como a varinha: solta a nuvem corrosiva no alvo
			GameScene.add(Blob.seed(center, 50 + 10 * lvl, CorrosiveGas.class));
			Elements.acid(center, lvl);
			for (Integer c : cells) CellEmitter.get(c).burst(Speck.factory(Speck.CORROSION), 2);
			for (Char ch : targets) {
				wand.wandProc(ch, lvl, cost);
				Buff.affect(ch, Corrosion.class).set(2f + 2 * cost, Math.round((2 + lvl / 2) * strong), wand.getClass());
			}

		} else if (wand instanceof WandOfCorruption) {
			Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC);
			if (primary instanceof Mob && targets.contains(primary)) {
				wand.onZap(new Ballistica(hero.pos, center, Ballistica.STOP_TARGET));
			}
			for (Char ch : targets) {
				ch.sprite.emitter().burst(ShadowParticle.UP, 8);
				if (ch != primary && ch.isAlive()) {
					wand.wandProc(ch, lvl, cost);
					Buff.prolong(ch, Weakness.class, 3f + 2 * cost);
					Buff.prolong(ch, Vulnerable.class, 3f + 2 * cost);
				}
			}

		} else if (wand instanceof WandOfLivingEarth) {
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			Elements.mud(center, lvl);
			Camera.main.shake(2f, 0.3f);
			for (Char ch : targets) {
				ch.sprite.centerEmitter().burst(RockShot.SHARD, 5);
				damage(wand, ch, ch == primary, strong, cost);
			}
			guardian(hero, lvl, cost);

		} else if (wand instanceof WandOfRegrowth) {
			Sample.INSTANCE.play(Assets.Sounds.PLANT);
			for (Integer c : cells) {
				int t = Dungeon.level.map[c];
				//só grama baixa, para não virar fábrica de sementes e orvalho
				if (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS) {
					Level.set(c, Terrain.GRASS);
					GameScene.updateMap(c);
				}
			}
			Elements.regrow(cells);
			for (Char ch : targets) {
				wand.wandProc(ch, lvl, cost);
				Fx.thornSpikes(ch.pos, 0f);
				Buff.prolong(ch, Roots.class, 3f * cost);
			}

		} else if (wand instanceof WandOfWarding) {
			wards(cells, targets, center, lvl, cost);

		} else if (wand instanceof WindWand) {
			WindWand.tornado(wand, hero, center, cells, targets, primary, cost, lvl, strong);

		} else {
			Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC);
			//rajada do Míssil Mágico: um disparo depois do outro em cada inimigo da área, mais 2 extras no alvo (sem dano extra)
			ArrayList<Integer> shots = new ArrayList<>();
			for (Char ch : targets) if (ch != primary) shots.add(ch.pos);
			if (primary != null) { shots.add(primary.pos); shots.add(primary.pos); }
			volleyMissiles(hero, shots, 0);
			for (Char ch : targets) {
				ch.sprite.burst(0xFFFFFFFF, 6);
				damage(wand, ch, ch == primary, strong, cost);
			}
		}
	}

	/** dispara um Míssil Mágico por casa da lista, cada um só depois que o anterior chega (visual) */
	private static void volleyMissiles(final Hero hero, final ArrayList<Integer> cells, final int i) {
		if (i >= cells.size()) return;
		MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.MAGIC_MISSILE, hero.sprite, cells.get(i), new Callback() {
			@Override
			public void call() {
				volleyMissiles(hero, cells, i + 1);
			}
		});
	}

	private static int roll(Wand wand, int lvl) {
		return wand instanceof DamageWand
				? ((DamageWand) wand).damageRoll()
				: Random.NormalIntRange(2 + lvl, 8 + 2 * lvl);
	}

	/** dano do especial para efeitos de fora (varinha do vento) */
	public static int hitFor(Wand wand, Char ch, boolean full, float strong, int cost) {
		return damage(wand, ch, full, strong, cost);
	}

	/** o alvo mirado leva o dano cheio; os outros, 60% */
	private static int damage(Wand wand, Char ch, boolean full, float strong, int cost) {
		int lvl = wand.buffedLvl();
		wand.wandProc(ch, lvl, cost);
		int dmg = Math.max(1, Math.round(roll(wand, lvl) * strong * (full ? 1f : 0.6f)));
		ch.damage(dmg, wand);
		return dmg;
	}

	private static Comparator<Char> nearest(final int center) {
		return new Comparator<Char>() {
			@Override
			public int compare(Char a, Char b) {
				return Float.compare(Dungeon.level.trueDistance(a.pos, center),
						Dungeon.level.trueDistance(b.pos, center));
			}
		};
	}

	/** joga para longe do centro; quem está no centro voa na direção do disparo */
	private static void push(ArrayList<Char> chars, int center, int steps) {
		//os de fora primeiro, para abrir espaço
		Collections.sort(chars, Collections.reverseOrder(nearest(center)));
		int w = Dungeon.level.width();
		for (Char ch : chars) {
			int from = ch.pos == center ? Dungeon.hero.pos : center;
			int dx = ch.pos % w - from % w, dy = ch.pos / w - from / w;
			int max = Math.max(Math.abs(dx), Math.abs(dy));
			if (max == 0) continue;
			int step = Math.round(dx / (float) max) + w * Math.round(dy / (float) max);
			move(ch, step, steps);
		}
	}

	/** puxa para o centro */
	private static void pull(ArrayList<Char> chars, int center, int steps) {
		Collections.sort(chars, nearest(center));
		int w = Dungeon.level.width();
		for (Char ch : chars) {
			for (int i = 0; i < steps && Dungeon.level.distance(ch.pos, center) > 1; i++) {
				int dx = center % w - ch.pos % w, dy = center / w - ch.pos / w;
				move(ch, Integer.signum(dx) + w * Integer.signum(dy), 1);
			}
		}
	}

	private static void move(Char ch, int step, int steps) {
		if (!ch.isAlive() || ch.rooted || Char.hasProp(ch, Char.Property.IMMOVABLE)) return;
		if (Char.hasProp(ch, Char.Property.BOSS)) steps = steps / 2;
		int to = ch.pos;
		for (int i = 0; i < steps; i++) {
			int next = to + step;
			if (next < 0 || next >= Dungeon.level.length() || !Dungeon.level.passable[next]
					|| Actor.findChar(next) != null
					|| (Char.hasProp(ch, Char.Property.LARGE) && !Dungeon.level.openSpace[next])) break;
			to = next;
		}
		if (to == ch.pos) return;
		int old = ch.pos;
		ch.pos = to;
		Actor.addDelayed(new Pushing(ch, old, to), -1);
		Dungeon.level.occupyCell(ch);
		if (ch == Dungeon.hero) {
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	private static void die(Wand wand) {
		Badges.validateDeathFromFriendlyMagic();
		Dungeon.fail(wand);
		GLog.n(Tr.t("You were caught in your own explosion."));
	}

	private static void guardian(Hero hero, int lvl, int cost) {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof WandOfLivingEarth.EarthGuardian) {
				((WandOfLivingEarth.EarthGuardian) m).setInfo(hero, lvl, lvl * cost);
				return;
			}
		}
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null) {
				WandOfLivingEarth.EarthGuardian g = new WandOfLivingEarth.EarthGuardian();
				g.setInfo(hero, lvl, (8 + 4 * lvl) * cost / 2);
				g.pos = c;
				GameScene.add(g, 1);
				Dungeon.level.occupyCell(g);
				return;
			}
		}
	}

	/** no máximo 3 sentinelas ao mesmo tempo; com 3 já de pé, elas se curam */
	private static void wards(ArrayList<Integer> cells, ArrayList<Char> targets, int center, int lvl, int cost) {
		int have = 0;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof WandOfWarding.Ward) {
				have++;
				((WandOfWarding.Ward) m).wandHeal(lvl);
			}
		}
		ArrayList<Integer> free = new ArrayList<>(cells);
		Random.shuffle(free);
		for (Integer c : free) {
			if (have >= 3) break;
			if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			WandOfWarding.Ward ward = new WandOfWarding.Ward();
			ward.pos = c;
			ward.wandLevel = lvl;
			GameScene.add(ward, 1f);
			Dungeon.level.occupyCell(ward);
			if (cost >= 4) ward.upgrade(lvl);
			ward.sprite.emitter().burst(MagicMissile.WardParticle.UP, ward.tier + 3);
			have++;
		}
	}

	/** tempo de carga antes do disparo */
	//carga longa: o especial demora para sair, e o poder gira na ponta da varinha enquanto carrega (pedido do James)
	/** quanto o Mago leva para girar o cajado antes da Chuva de Meteoros */
	private static final float MAGE = 0.6f;
	private static MageCast caster = null;

	/** chuva de meteoros caindo; o Mago aponta até o último impacto */
	public static void storm(int impact, int radius, boolean fromRight, Callback hit) {
		float last = MeteorStorm.cast(impact, radius, fromRight, hit);
		if (caster != null) caster.hold(last + 0.15f);
		caster = null;
	}

	/** tiro comum do Cajado do Mago: gira o cajado junto com o disparo */
	public static void swing(Wand wand, Hero hero, int target) {
		if (MageCast.can(wand, hero)) MageCast.quick(hero, staffOf(wand), target, shotColor(wand));
	}

	private static final float CHARGE = 1.6f, SHORT = 0.6f, RELEASE = 0.35f, BACK = 0.15f;
	/** cores da base do anel: a energia começa colorida e chega na varinha com a cor do poder */
	private static final int[] RAINBOW = {0x55FFEE, 0x66FF88, 0xCC66FF, 0x5588FF, 0xFF77DD, 0xFFEE66};

	/** faísca que sobe do anel até a ponta da varinha, mudando da cor da base para a cor do poder */
	public static class Channel extends com.watabou.noosa.particles.PixelParticle {
		private float x0, y0, x1, y1, phase;
		private int c0, c1;

		public void reset(float x0, float y0, float x1, float y1, int c0, int c1, float life) {
			revive();
			this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1;
			this.c0 = c0; this.c1 = c1;
			phase = Random.Float(6.283f);
			left = lifespan = life;
			x = x0; y = y0;
			color(c0);
			size(1.5f);
		}

		@Override
		public void update() {
			super.update();
			float p = 1f - left / lifespan;
			float e = p * p * (3 - 2 * p);
			x = x0 + (x1 - x0) * e + 3f * (1 - p) * (float) Math.sin(phase + p * 9f);
			y = y0 + (y1 - y0) * e;
			color(com.watabou.utils.ColorMath.interpolate(c0, c1, Math.min(1f, p * 1.3f)));
			size(1.5f - 0.5f * p);
			am = p < 0.15f ? p / 0.15f : 1f;
		}
	}

	/** tamanho da varinha na mão (o ícone tem 16 px; o herói, 12x15) */
	private static final float WAND_SCALE = 0.5f;

	/** cor do tiro do cajado: a da varinha, menos no fogo azul */
	private static int shotColor(Wand w) {
		return w instanceof WandOfFireblast && Elements.blue(w.buffedLvl()) ? 0x3A7BFF : color(w);
	}

	private static int color(Wand w) {
		if (w instanceof WandOfFireblast || w instanceof Staves.Meteor) return 0xFF8822;
		if (w instanceof WandOfFrost) return 0x9FDCFF;
		if (w instanceof WandOfLightning || w instanceof Staves.Storm) return 0xFFE94D;
		if (w instanceof WandOfDisintegration) return 0xCC2288;
		if (w instanceof WandOfBlastWave) return 0xCCEEFF;
		if (w instanceof WandOfCorrosion) return 0xFF9900;
		if (w instanceof WandOfCorruption || w instanceof Staves.Void) return 0x9933BB;
		if (w instanceof WandOfLivingEarth) return 0xAA9977;
		if (w instanceof WandOfPrismaticLight) return 0xFFFFAA;
		if (w instanceof WandOfRegrowth) return 0x77CC33;
		if (w instanceof WandOfTransfusion || w instanceof Staves.Vampire) return 0xDD2233;
		if (w instanceof WandOfWarding) return 0xAA66FF;
		if (w instanceof WindWand) return WindWand.MINT;
		return 0x66AAFF;
	}

	/**
	 * movimento do especial: ergue o cajado carregando a esfera (anel girando nos pés),
	 * aponta com um recuo e volta. O cajado só aparece na mão aqui.
	 */
	private static void showStaff(Wand wand, final Hero hero, int target, final float charge, final boolean grand) {
		final boolean left = target % Dungeon.level.width() < hero.pos % Dungeon.level.width();
		final float dir = left ? -1 : 1;
		final int color = color(wand);
		final CharSprite body = hero.sprite;
		final int start = hero.pos;
		//como no GIF do James: a varinha pequena (não o cajado), segurada na frente do peito enquanto carrega
		final ItemSprite img = new ItemSprite(wand.image());
		final Group parent = body.parent;
		body.turnTo(hero.pos, target);
		img.flipHorizontal = left;
		img.origin.set(img.width / 2f, img.height / 2f);
		img.scale.set(WAND_SCALE);
		parent.addToFront(img);
		if (body instanceof HeroSprite && ((HeroSprite) body).casting()) body.idle();

		final float total = charge + RELEASE + BACK;
		parent.add(new Tweener(img, total) {
			private float recoil = 0;

			@Override
			protected void updateValues(float p) {
				float t = p * total;
				boolean charging = t < charge, out = !charging && t < charge + RELEASE;
				float back = out ? -2 * dir : 0;
				if (hero.pos == start) {
					body.x += back - recoil;
					recoil = back;
				}
				//carregando: parado, varinha na diagonal na frente do peito; soltando: braço à frente, varinha na horizontal
				if (body instanceof HeroSprite && p < 1f && !charging) ((HeroSprite) body).castPose(true);

				float fx = body.x + body.width() / 2f, fy = body.y + body.height() - 1;
				float cx, cy, tx, ty;
				//o desenho das varinhas já é diagonal: cabo embaixo, ponta em cima, para a frente
				float tip = 5f * WAND_SCALE;
				if (charging) {
					cx = fx + 2 * dir;
					cy = body.y + body.height() * 0.62f + 0.5f * (float) Math.sin(t * 6);
					img.angle = 0;
					tx = cx + tip * dir;
					ty = cy - tip;
				} else {
					cx = fx + 7 * dir;
					cy = body.y + body.height() * 0.55f;
					img.angle = 45 * dir;
					tx = cx + tip * 1.414f * dir;
					ty = cy;
				}
				img.x = cx - img.origin.x;
				img.y = cy - img.origin.y;
				img.alpha(out || charging ? 1f : Math.max(0f, 1f - (t - charge - RELEASE) / BACK));

				if (charging) {
					float k = t / charge;
					//brilho na ponta que cresce
					Fx.dot(tx, ty, 0, 0, color, 2 + 4 * k, 0.07f);
					Fx.dot(tx, ty, 0, 0, 0xFFFFFF, 1 + 2 * k, 0.07f);
					//o poder gira na ponta: anel que gira mais rápido e fecha conforme carrega
					float spin = t * 16, rr = 2 + 5 * k * (1f - 0.5f * k);
					for (int i = 0; i < 3; i++) {
						float o = spin + i * 2.094f;
						Fx.dot(tx + rr * (float) Math.cos(o), ty + rr * (float) Math.sin(o), 0, 0, color, 1.2f + 1.5f * k, 0.06f);
					}
					//faíscas sugadas para a ponta
					float q = Random.Float(6.283f), r = 10 - 6 * k;
					Fx.dot(tx + r * (float) Math.cos(q), ty + r * (float) Math.sin(q),
							-r * 6 * (float) Math.cos(q), -r * 6 * (float) Math.sin(q), color, 1.2f, 0.16f);
					//energia colorida sobe do anel até a ponta, tomando a cor do poder no caminho (pedido do James)
					if (grand && Random.Float() < 0.4f + k) {
						float o = Random.Float(6.283f);
						Channel ch = new Channel();
						ch.reset(fx + 10 * (float) Math.cos(o), fy + 4 * (float) Math.sin(o), tx, ty,
								RAINBOW[Random.Int(RAINBOW.length)], color, Random.Float(0.35f, 0.55f));
						GameScene.effect(ch);
					}
					//anel colorido cintilante no chão (as cores giram)
					for (int i = 0; i < 20; i++) {
						float o = i * 6.283f / 20;
						int c = grand ? RAINBOW[(i / 2 + (int) (t * 10)) % RAINBOW.length] : color;
						Fx.floorDot(fx + 10 * (float) Math.cos(o), fy + 4 * (float) Math.sin(o), c,
								Random.Int(4) == 0 ? 2f : 1f, 0.07f);
					}
					for (int i = 0; i < 4; i++) {
						float o = t * 12 + i * 0.25f;
						Fx.floorDot(fx + 10 * (float) Math.cos(o), fy + 4 * (float) Math.sin(o), 0xFFFFFF, 2f, 0.1f);
					}
				} else if (out && t < charge + 0.12f) {
					//clarão na ponta quando solta
					float f = 1f - (t - charge) / 0.12f;
					Fx.dot(tx, ty, 0, 0, color, 3 + 6 * f, 0.06f);
					Fx.dot(tx, ty, 0, 0, 0xFFFFFF, 2 + 3 * f, 0.06f);
				}
			}

			@Override
			protected void onComplete() {
				super.onComplete();
				if (body instanceof HeroSprite && ((HeroSprite) body).casting()) body.idle();
				img.killAndErase();
				killAndErase();
			}
		});
	}

}
