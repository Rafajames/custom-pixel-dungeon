package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.effects.Splash;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.qsr.customspd.sprites.MissileSprite;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.blobs.ConfusionGas;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.ParalyticGas;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.BlastParticle;
import com.qsr.customspd.effects.particles.WindParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.ClothArmor;
import com.qsr.customspd.items.bags.VelvetPouch;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.potions.PotionOfExperience;
import com.qsr.customspd.items.potions.PotionOfFrost;
import com.qsr.customspd.items.potions.PotionOfHaste;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.potions.PotionOfInvisibility;
import com.qsr.customspd.items.potions.PotionOfLevitation;
import com.qsr.customspd.items.potions.PotionOfLiquidFlame;
import com.qsr.customspd.items.potions.PotionOfMindVision;
import com.qsr.customspd.items.potions.PotionOfParalyticGas;
import com.qsr.customspd.items.potions.PotionOfPurity;
import com.qsr.customspd.items.potions.PotionOfStrength;
import com.qsr.customspd.items.potions.PotionOfToxicGas;
import com.qsr.customspd.items.weapon.melee.Dagger;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Sungrass;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Alquimista (James, 27/12): as poções são a arma dele. Beber fortalece (Tonic, com o elemento girando em volta, sem
 * transformar); jogar vira ataque (burst). O alambique (Alembic) prepara frascos com a essência dos inimigos mortos.
 * Vale também para as poções achadas no chão, que continuam dando o efeito normal delas.
 */
public final class Alchemist {

	private Alchemist() {}

	/** talentos próprios das faixas 1 e 2 (James aprovou em 27/12); os da faixa 3 estão em Talent */
	public static final Talent[] OWN = {Talent.AL_HERB_MEAL, Talent.AL_NOSE, Talent.AL_STICKY_ACID, Talent.AL_EMERGENCY,
			Talent.AL_MANIFEST, Talent.AL_HARVEST, Talent.AL_STEADY_HAND, Talent.AL_TANNED};

	//a posição na lista vai gravada na partida: tipo novo entra no fim
	public static final int STRENGTH = 0, HEALING = 1, FIRE = 2, FROST = 3, TOXIC = 4, PARALYTIC = 5, HASTE = 6,
			INVISIBILITY = 7, LEVITATION = 8, MIND = 9, PURITY = 10, EXPERIENCE = 11;

	@SuppressWarnings("unchecked")
	private static final Class<? extends Potion>[] POTIONS = new Class[]{PotionOfStrength.class, PotionOfHealing.class,
			PotionOfLiquidFlame.class, PotionOfFrost.class, PotionOfToxicGas.class, PotionOfParalyticGas.class,
			PotionOfHaste.class, PotionOfInvisibility.class, PotionOfLevitation.class, PotionOfMindVision.class,
			PotionOfPurity.class, PotionOfExperience.class};

	public static final int KINDS = POTIONS.length;

	/** o frasco jogado bate uma vez e meia o frasco ácido */
	public static final float BURST = 1.5f;

	public static boolean is(Char ch) {
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.ALCHEMIST;
	}

	/** o tipo de uma poção comum, ou -1 (exóticas, elixires e misturas seguem as regras do jogo) */
	public static int kindOf(Item item) {
		if (item != null) for (int i = 0; i < KINDS; i++) if (item.getClass() == POTIONS[i]) return i;
		return -1;
	}

	public static Potion potion(int kind) {
		return Reflection.newInstance(POTIONS[kind]);
	}

	/** kit inicial; devolve o alambique para ir à barra rápida */
	public static Alembic setUp(Hero hero) {
		if (hero.belongings.weapon != null) Dungeon.quickslot.clearItem(hero.belongings.weapon);
		Dagger dagger = new Dagger();
		dagger.identify();
		hero.belongings.weapon = dagger;
		dagger.activate(hero);
		if (hero.belongings.armor != null) Dungeon.quickslot.clearItem(hero.belongings.armor);
		hero.belongings.armor = new ClothArmor();
		hero.belongings.armor.identify();
		if (hero.belongings.getItem(VelvetPouch.class) == null) {
			new VelvetPouch().collect(hero.belongings.backpack);
			Dungeon.LimitedDrops.VELVET_POUCH.drop();
		}
		new PotionOfHealing().identify();
		new PotionOfLiquidFlame().identify();
		new PotionOfFrost().identify();
		new com.qsr.customspd.items.scrolls.ScrollOfIdentify().identify();
		new Firebloom.Seed().quantity(2).collect(hero.belongings.backpack);
		new Sungrass.Seed().collect(hero.belongings.backpack);

		Alembic alembic = new Alembic();
		alembic.identify();
		alembic.collect(hero.belongings.backpack);
		alembic.fill(FIRE);
		alembic.fill(FROST);
		return alembic;
	}

	public static Alembic alembic(Hero hero) {
		return hero == null ? null : hero.belongings.getItem(Alembic.class);
	}

	private static int points(Talent t) {
		return is(Dungeon.hero) ? Dungeon.hero.pointsInTalent(t) : 0;
	}

	/** um frasco está batendo agora? (Nada se Perde) */
	static boolean flaskHit = false;

	/** inimigo morto enche o alambique */
	public static void onKill(Mob mob) {
		if (!is(Dungeon.hero) || mob.alignment != Char.Alignment.ENEMY) return;
		Alembic a = alembic(Dungeon.hero);
		if (a == null) return;
		int gain = Alembic.PER_KILL + 2 * points(Talent.AL_HARVEST);
		if (flaskHit) gain += 5 * points(Talent.AL_NO_WASTE);
		a.gain(mob.properties().contains(Char.Property.BOSS) ? Alembic.MAX : gain);
	}

	/** Refeição de Ervas */
	public static void onFood(Hero hero) {
		Alembic a = alembic(hero);
		if (a != null && points(Talent.AL_HERB_MEAL) > 0) a.gain(10 * points(Talent.AL_HERB_MEAL));
	}

	/** Olfato Apurado: já sabe qual é a poção que pegou? */
	public static void sniff(Potion potion) {
		if (Random.Int(100) < 25 * points(Talent.AL_NOSE)) {
			potion.identify();
			GLog.p(Tr.t("By the smell, this is a %s.", potion.name()));
		}
	}

	/** Gole de Emergência e Bom Trago: valem para frasco e mistura, não para poção achada */
	static void onFlaskDrunk(Hero hero) {
		int shield = 4 * points(Talent.AL_EMERGENCY);
		if (shield > 0 && hero.HP * 10 < hero.HT * 3) Buff.affect(hero, Barrier.class).setShield(shield);
		int heal = Math.min(hero.HT - hero.HP, Math.round(hero.HT * 0.03f * points(Talent.AL_GOOD_DRAUGHT)));
		if (heal > 0) {
			hero.HP += heal;
			if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
		}
	}

	/** Pele Curtida: por 20 turnos depois de jogar um frasco, fogo e gás machucam ele menos ou nada */
	public static void fumes(Hero hero) {
		if (points(Talent.AL_TANNED) > 0) Buff.prolong(hero, Fumes.class, 20f);
	}

	public static class Fumes extends FlavourBuff {

		private static final Class[] BAD = {Fire.class, Burning.class, ToxicGas.class, ParalyticGas.class, Paralysis.class, ConfusionGas.class, Vertigo.class};

		private static HashSet<Class> bad(boolean on) {
			HashSet<Class> set = new HashSet<>();
			if (on) for (Class c : BAD) set.add(c);
			return set;
		}

		@Override
		public HashSet<Class> resistances() {
			return bad(points(Talent.AL_TANNED) == 1);
		}

		@Override
		public HashSet<Class> immunities() {
			return bad(points(Talent.AL_TANNED) > 1);
		}
	}

	/** poção achada que ele bebe: devolve true quando só o efeito dele vale (as que fariam mal a quem bebe) */
	public static boolean drink(Hero hero, Potion potion) {
		int kind = kindOf(potion);
		if (kind < 0 || !is(hero)) return false;
		boolean harmful = kind == FIRE || kind == FROST || kind == TOXIC || kind == PARALYTIC;
		if (harmful) potion.identify();
		else potion.apply(hero);
		Tonic.start(hero, kind);
		return true;
	}

	/** beber esta poção não faria nada: falta o talento do elemento */
	public static boolean pointless(Hero hero, int kind) {
		return (kind == FIRE || kind == FROST || kind == TOXIC || kind == PARALYTIC) && !Tonic.ready(hero, kind);
	}

	/** o frasco preparado: o efeito da poção sem o ganho para sempre da Força */
	static void drinkFlask(Hero hero, int kind) {
		onFlaskDrunk(hero);
		if (kind == STRENGTH) Tonic.start(hero, kind);
		else drink(hero, potion(kind));
	}

	public static int hurt(Hero hero, Char ch, float times) {
		Alembic a = alembic(hero);
		int dmg = a == null ? 5 + hero.lvl : a.acidRoll(hero);
		dmg = Math.round(Tonic.damage(hero, dmg) * times);
		//frasco instável: a poção do alambique que acerta depois dele causa 30% a mais, uma vez
		if (ch.buff(FlaskMarks.Unstable.class) != null) {
			dmg = Math.round(dmg * 1.3f);
			ch.buff(FlaskMarks.Unstable.class).detach();
		}
		flaskHit = true;
		try {
			ch.damage(Math.max(1, dmg - ch.drRoll()), hero);
		} finally {
			flaskHit = false;
		}
		return dmg;
	}

	/** James (27/12): só estas servem para jogar; as outras ele usa só nele. Levitação já deixava tonto ao quebrar. */
	public static boolean throwable(int kind) {
		return kind == FIRE || kind == FROST || kind == TOXIC || kind == PARALYTIC || kind == LEVITATION;
	}

	static ArrayList<Char> enemiesNear(int cell, int radius) {
		ArrayList<Char> near = new ArrayList<>();
		for (Char ch : Actor.chars().toArray(new Char[0]))
			if (ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(cell, ch.pos) <= radius
					&& (ch.pos == cell || !Dungeon.level.solid[ch.pos])) near.add(ch);
		return near;
	}

	/** o frasco que quebra: vira um ataque em volta de onde caiu */
	public static void burst(Hero hero, int kind, int cell) {
		Potion potion = potion(kind);
		potion.identify();
		//Mestre das Misturas: pega uma casa a mais em volta
		int radius = hero.subClass == HeroSubClass.MIXER ? 2 : 1;
		ArrayList<Char> near = enemiesNear(cell, radius);
		if (!near.isEmpty()) ClassSpecial.onFlask(hero);
		fumes(hero);
		Tonic.reveal(hero);

		if (kind == LEVITATION) {
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			potion.splashAt(cell);
		} else potion.shatter(cell);
		if (kind == TOXIC) GameScene.add(Blob.seed(cell, 500, ToxicGas.class));
		if (kind == FIRE) {
			CellEmitter.get(cell).burst(BlastParticle.FACTORY, 20);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		}
		if (kind != FIRE && kind != LEVITATION) return;

		for (Char ch : near) {
			if (kind == LEVITATION) CellEmitter.get(ch.pos).burst(WindParticle.FACTORY, 8);
			hurt(hero, ch, BURST);
			if (kind == LEVITATION && ch.isAlive()) Buff.prolong(ch, Vertigo.class, 6f);
		}
	}

	/** Chuva de Frascos: um frasco cai no inimigo; devolve o elemento dele */
	static int rainFlask(final Char ch) {
		final int kind = Random.oneOf(FIRE, FROST, TOXIC);
		final int cell = ch.pos;
		if (ch.sprite == null || ch.sprite.parent == null) return kind;
		PointF to = ch.sprite.center();
		MissileSprite m = (MissileSprite) ch.sprite.parent.recycle(MissileSprite.class);
		m.reset(new PointF(to.x, to.y - 70), to, new Alembic.Flask(kind), new Callback() {
			@Override
			public void call() {
				Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.6f, 1.2f);
				Splash.at(cell, kind == FIRE ? 0xFF9A28 : kind == FROST ? 0x8ADCFF : 0x7FBF3F, 10);
				if (kind == FIRE) CellEmitter.get(cell).burst(BlastParticle.FACTORY, 8);
			}
		});
		return kind;
	}

	/** Grande Destilação: alambique cheio de essência e, com o talento, frascos prontos das poções de atacar que ele conhece */
	static void distillAll(Hero hero, int ready) {
		Alembic a = alembic(hero);
		if (a == null) return;
		a.gain(Alembic.MAX);
		ArrayList<Integer> known = new ArrayList<>();
		for (int k = 0; k < KINDS; k++) if (throwable(k) && Alembic.brewable(k)) known.add(k);
		for (int i = 0; i < ready && !known.isEmpty(); i++) if (!a.fill(Random.element(known))) break;
	}
}
