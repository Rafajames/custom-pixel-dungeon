package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.scrolls.ScrollOfMagicMapping;
import com.qsr.customspd.items.weapon.melee.Sickle;
import com.qsr.customspd.items.weapon.melee.WarScythe;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.traps.Trap;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.modding.DetectionLevel;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.qsr.customspd.Assets;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Talentos próprios da Druida (James 22/12 aprovou os 9 da proposta "Talentos da Druida"):
 * faixa 1 Pedra na Testa, Colheita da Foice, Chá de Ervas, Amiga das Plantas; faixa 2 Semente Dupla,
 * Seiva para os Poderes, Raízes que Prendem, Faro de Armadilha; faixa 3 Jardim Vivo (3 pontos).
 * No lugar dos talentos da Caçadora que ela usava antes.
 */
public final class DruidTalents {

	private DruidTalents() {}

	/** faixa 4 passiva por subclasse (James 22/12, cartão "Fazer assim"); abre pelo Bosque Escondido (Grove) */
	public static final Talent[] ELEMENTAL4 = {Talent.DR_HEART_FIRE, Talent.DR_HEART_ICE, Talent.DR_HEART_WIND, Talent.DR_HEART_STORM};
	public static final Talent[] META4 = {Talent.DR_SOUL_WOLF, Talent.DR_SOUL_BEAR, Talent.DR_SOUL_FALCON, Talent.DR_WILD_INSTINCT};

	public static final Talent[] OWN = {
			Talent.DR_PEBBLE_STUN, Talent.DR_SICKLE_HARVEST, Talent.DR_HERBAL_TEA, Talent.DR_PLANT_FRIEND,
			Talent.DR_TWIN_SEED, Talent.DR_SAP, Talent.DR_ROOTS, Talent.DR_TRAP_SENSE};

	private static int points(Talent t) {
		Hero hero = Dungeon.hero;
		return hero == null || !Druid.is(hero) ? 0 : hero.pointsInTalent(t);
	}

	// ---------- pedrinha ----------

	/** antes do tiro: o inimigo está dormindo ou não viu a Druida? (Pedra na Testa) */
	public static boolean unaware(Hero hero, Char enemy) {
		if (points(Talent.DR_PEBBLE_STUN) == 0 || !(enemy instanceof Mob)) return false;
		Mob mob = (Mob) enemy;
		return mob.state == mob.SLEEPING || mob.surprisedBy(hero, false);
	}

	/** depois do tiro: deixa parado 1 ou 2 turnos quem foi pego de surpresa */
	public static void afterPebble(Char enemy, boolean hit, boolean unaware) {
		if (!hit || !unaware || !enemy.isAlive()) return;
		Buff.prolong(enemy, Paralysis.class, points(Talent.DR_PEBBLE_STUN));
		if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, Tr.t("stunned"));
	}

	/** pedrinha que acerta dá energia para os poderes (Seiva para os Poderes) */
	public static void onPebbleHit(Hero hero) {
		int p = points(Talent.DR_SAP);
		if (p == 0) return;
		Fists book = Fists.of(hero);
		if (book != null) book.gain(3 * p);
	}

	// ---------- sementes ----------

	/** a semente atirada volta para a bolsa? (Semente Dupla) */
	public static boolean keepSeed(Hero hero) {
		int p = points(Talent.DR_TWIN_SEED);
		if (p == 0 || Random.Int(100) >= 15 * p) return false;
		hero.sprite.showStatus(CharSprite.POSITIVE, Tr.t("seed saved"));
		return true;
	}

	/** a semente caiu: proteção da Druida, raízes no inimigo (antes da planta agir) */
	public static void beforeSeed(int cell) {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		if (points(Talent.DR_PLANT_FRIEND) > 0) Buff.prolong(hero, PlantFriend.class, PlantFriend.DURATION);
		int roots = points(Talent.DR_ROOTS);
		Char ch = Actor.findChar(cell);
		if (roots > 0 && ch != null && ch != hero && ch.alignment != Char.Alignment.ALLY) {
			Buff.prolong(ch, Roots.class, roots);
			if (ch.sprite != null && ch.buff(Roots.class) != null) ch.sprite.showStatus(CharSprite.NEGATIVE, Tr.t("rooted"));
		}
	}

	/** depois da planta agir: mato alto onde a semente caiu (Jardim Vivo) */
	public static void afterSeed(int cell) {
		int p = points(Talent.DR_LIVING_GARDEN);
		if (p == 0) return;
		grow(cell);
		if (p >= 2) for (int n : PathFinder.NEIGHBOURS8) grow(cell + n);
	}

	/** Amiga das Plantas: fogo, gelo e veneno pela metade (+1) ou nada (+2) logo depois de atirar uma semente */
	public static class PlantFriend extends FlavourBuff {
		public static final float DURATION = 8f;
		{ type = buffType.POSITIVE; }

		private static final Class[] ELEMENTS = {Burning.class, Fire.class, Frost.class, Chill.class,
				Freezing.class, Poison.class, ToxicGas.class};

		@Override
		public java.util.HashSet<Class> resistances() {
			java.util.HashSet<Class> out = super.resistances();
			if (points(Talent.DR_PLANT_FRIEND) == 1) java.util.Collections.addAll(out, ELEMENTS);
			return out;
		}

		@Override
		public java.util.HashSet<Class> immunities() {
			java.util.HashSet<Class> out = super.immunities();
			if (points(Talent.DR_PLANT_FRIEND) >= 2) java.util.Collections.addAll(out, ELEMENTS);
			return out;
		}
	}

	// ---------- mato ----------

	/** faz brotar mato alto na casa, se ali dá para crescer planta */
	static boolean grow(int cell) {
		Level l = Dungeon.level;
		if (cell < 0 || cell >= l.length()) return false;
		int t = l.map[cell];
		if (!(t == Terrain.EMPTY || t == Terrain.EMBERS || t == Terrain.EMPTY_DECO
				|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)) return false;
		if (l.plants.get(cell) != null || Char.hasProp(Actor.findChar(cell), Char.Property.IMMOVABLE)) return false;
		Level.set(cell, Terrain.HIGH_GRASS);
		GameScene.updateMap(cell);
		if (l.heroFOV[cell]) CellEmitter.get(cell).burst(LeafParticle.LEVEL_SPECIFIC, 3);
		return true;
	}

	/** Jardim Vivo +3: na grama ou no mato ela desvia 20% mais (o mato alto vira grama quando ela pisa) */
	public static float evasion(Hero hero, float evasion) {
		//Coração do Vento (faixa 4): na forma de ar desvia 10% mais por ponto
		if (ElementalForm.current(hero) == 2) evasion *= 1f + 0.1f * points(Talent.DR_HEART_WIND);
		if (points(Talent.DR_LIVING_GARDEN) < 3) return evasion;
		int t = Dungeon.level.map[hero.pos];
		if (t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS || t == Terrain.GRASS) return evasion * 1.2f;
		return evasion;
	}

	// ---------- comida ----------

	/** Chá de Ervas: cura a mais e mato alto em volta; com +2, chance de uma semente no mato */
	public static void onFood(Hero hero) {
		int p = points(Talent.DR_HERBAL_TEA);
		if (p == 0) return;
		int heal = Math.min(hero.HT - hero.HP, 3 * p);
		if (heal > 0) {
			hero.HP += heal;
			hero.sprite.showStatus(CharSprite.POSITIVE, "+" + heal);
		}
		java.util.ArrayList<Integer> grown = new java.util.ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) if (grow(hero.pos + n)) grown.add(hero.pos + n);
		if (p >= 2 && !grown.isEmpty() && Random.Int(100) < 30) {
			Item seed = Generator.randomUsingDefaults(Generator.Category.SEED);
			Dungeon.level.drop(seed, Random.element(grown)).sprite.drop();
		}
	}

	// ---------- foice ----------

	/** qualquer foice do jogo (James 24/12): a pequena, a comum, a de guerra e a vampírica */
	public static boolean scythe(KindOfWeapon w) {
		return w instanceof Weapons.DruidSickle || w instanceof Sickle || w instanceof WarScythe || w instanceof Weapons.VampireScythe;
	}

	/** Colheita da Foice: inimigo morto por uma foice às vezes deixa uma semente */
	public static void onKill(Mob mob, Object cause) {
		Hero hero = Dungeon.hero;
		int p = points(Talent.DR_SICKLE_HARVEST);
		if (p == 0 || cause != hero || mob.alignment != Char.Alignment.ENEMY) return;
		if (!scythe(hero.belongings.attackingWeapon())) return;
		if (Random.Int(100) >= 15 * p) return;
		Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.SEED), mob.pos).sprite.drop();
	}

	// ---------- armadilhas ----------

	/** Faro de Armadilha: andando, vê sozinha as armadilhas escondidas a 2 (+1) ou 4 (+2) casas */
	public static void onMove(Hero hero) {
		int p = points(Talent.DR_TRAP_SENSE);
		if (p == 0 || hero.fieldOfView == null) return;
		if (Dungeon.layout.getDungeon().get(Dungeon.levelName).getTrapDetection() == DetectionLevel.ONLY_TALISMAN) return;
		Level l = Dungeon.level;
		int r = 2 * p;
		boolean found = false;
		for (Trap trap : l.traps.valueList()) {
			int c = trap.pos;
			if (l.map[c] != Terrain.SECRET_TRAP || !trap.canBeSearched) continue;
			if (l.distance(hero.pos, c) > r || !hero.fieldOfView[c]) continue;
			int old = l.map[c];
			GameScene.discoverTile(c, old);
			l.discover(c);
			ScrollOfMagicMapping.discover(c);
			found = true;
		}
		if (found) {
			GLog.w(Tr.t("Trap Sense: you spotted a hidden trap."));
			Sample.INSTANCE.play(Assets.Sounds.SECRET);
			hero.interrupt();
		}
	}

	// ---------- faixa 4: as formas mais fortes ----------

	private static boolean chance(int percent) {
		return percent > 0 && Random.Int(100) < percent;
	}

	/** golpe dela numa forma (Hero.attackProc) */
	public static void onFormHit(Hero hero, Char enemy, int damage) {
		if (!Druid.is(hero) || enemy == null) return;
		switch (ElementalForm.current(hero)) {
			case 0: //Coração de Fogo
				if (enemy.isAlive() && chance(15 * points(Talent.DR_HEART_FIRE))) Buff.affect(enemy, Burning.class).reignite(enemy);
				break;
			case 2: //Coração do Vento
				if (chance(15 * points(Talent.DR_HEART_WIND))) push(hero, enemy);
				break;
			case 3: //Coração do Raio
				if (ElementalForm.fourth == 1) break;
				if (ElementalForm.fourth == 2) {
					hero.HP = Math.min(hero.HT, hero.HP + Math.round(damage * 0.05f * points(Talent.DR_HEART_STORM)));
					break;
				}
				if (points(Talent.DR_HEART_STORM) > 0) chain(hero, enemy, Math.round(damage * 0.25f * points(Talent.DR_HEART_STORM)));
				break;
		}
		switch (MetaForm.current(hero)) {
			case MetaForm.LOBO: //Alma do Lobo
				if (enemy.isAlive() && points(Talent.DR_SOUL_WOLF) > 0) {
					Buff.affect(enemy, com.qsr.customspd.actors.buffs.Bleeding.class).set(Math.max(1f, damage * 0.15f * points(Talent.DR_SOUL_WOLF)));
				}
				break;
			case MetaForm.URSO: { //Alma do Urso
				int heal = Math.min(hero.HT - hero.HP, Math.round(damage * 0.1f * points(Talent.DR_SOUL_BEAR)));
				if (heal > 0) {
					hero.HP += heal;
					if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, "+" + heal);
				}
				break;
			}
			case MetaForm.PASSARO: //Alma do Falcão
				if (enemy.isAlive() && chance(10 * points(Talent.DR_SOUL_FALCON))) {
					Buff.prolong(enemy, com.qsr.customspd.actors.buffs.Blindness.class, 3f);
					if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEGATIVE, Tr.t("blinded"));
				}
				break;
		}
	}

	/** apanhou de perto na forma de gelo (Coração de Gelo) */
	public static void onFormDefend(Hero hero, Char enemy) {
		if (!Druid.is(hero) || enemy == null || ElementalForm.current(hero) != 1) return;
		int p = points(Talent.DR_HEART_ICE);
		if (p == 0 || !Dungeon.level.adjacent(hero.pos, enemy.pos)) return;
		Buff.prolong(enemy, Chill.class, 1 + p);
		if (p >= 3 && chance(p == 3 ? 15 : 30)) Buff.affect(enemy, Frost.class, 3f);
	}

	/** Coração do Vento: o golpe joga o inimigo uma casa para trás */
	private static void push(Hero hero, Char enemy) {
		if (!enemy.isAlive() || enemy.properties().contains(Char.Property.IMMOVABLE)) return;
		int to = enemy.pos + (enemy.pos - hero.pos);
		com.qsr.customspd.mechanics.Ballistica way = new com.qsr.customspd.mechanics.Ballistica(enemy.pos, to, com.qsr.customspd.mechanics.Ballistica.MAGIC_BOLT);
		com.qsr.customspd.items.wands.WandOfBlastWave.throwChar(enemy, way, 1, false, false, hero);
	}

	/** Coração do Raio: o golpe pula para o inimigo mais perto (até 2 casas) */
	private static void chain(Hero hero, Char enemy, int dmg) {
		if (dmg <= 0) return;
		Mob next = null;
		for (Mob m : Dungeon.level.mobs) {
			if (m == enemy || !m.isAlive() || m.alignment != Char.Alignment.ENEMY) continue;
			int d = Dungeon.level.distance(enemy.pos, m.pos);
			if (d <= 2 && (next == null || d < Dungeon.level.distance(enemy.pos, next.pos))) next = m;
		}
		if (next == null) return;
		if (enemy.sprite != null && next.sprite != null && enemy.sprite.parent != null) {
			enemy.sprite.parent.addToFront(new com.qsr.customspd.effects.Lightning(enemy.sprite.center(), next.sprite.center(), null));
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		next.damage(dmg, new com.qsr.customspd.items.weapon.enchantments.Shocking());
	}

	/** Instinto Selvagem (James 23/12): +1 turno de forma de animal por ponto */
	public static int instinctTurns() {
		return points(Talent.DR_WILD_INSTINCT);
	}

	/** Instinto Selvagem: energia com que ela volta ao normal */
	public static int instinctEnergy() {
		return 10 * points(Talent.DR_WILD_INSTINCT);
	}
}
