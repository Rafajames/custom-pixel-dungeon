package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.SmokeScreen;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.Adrenaline;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Bless;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.ShieldBuff;
import com.qsr.customspd.actors.buffs.Slow;
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.buffs.Vulnerable;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Flare;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.BlastParticle;
import com.qsr.customspd.effects.particles.SparkParticle;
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
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.weapon.melee.Dagger;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Sungrass;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Alquimista (James, 27/12): as poções são a arma dele. Beber fortalece (Tonic, com o elemento girando em volta, sem
 * transformar); jogar vira ataque (burst). O alambique (Alembic) prepara frascos com a essência dos inimigos mortos.
 * Vale também para as poções achadas no chão, que continuam dando o efeito normal delas.
 */
public final class Alchemist {

	private Alchemist() {}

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

	/** inimigo morto enche o alambique */
	public static void onKill(Mob mob) {
		if (!is(Dungeon.hero) || mob.alignment != Char.Alignment.ENEMY) return;
		Alembic a = alembic(Dungeon.hero);
		if (a != null) a.gain(mob.properties().contains(Char.Property.BOSS) ? Alembic.MAX : Alembic.PER_KILL);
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

	/** o frasco preparado: o efeito da poção sem o ganho para sempre da Força */
	static void drinkFlask(Hero hero, int kind) {
		if (kind == STRENGTH) Tonic.start(hero, kind);
		else drink(hero, potion(kind));
	}

	private static int hurt(Hero hero, Char ch, float times) {
		Alembic a = alembic(hero);
		int dmg = a == null ? 5 + hero.lvl : a.acidRoll(hero);
		dmg = Math.round(Tonic.damage(hero, dmg) * times);
		ch.damage(Math.max(1, dmg - ch.drRoll()), hero);
		return dmg;
	}

	/** o frasco que quebra: cada poção vira um ataque em volta de onde caiu */
	public static void burst(Hero hero, int kind, int cell) {
		Potion potion = potion(kind);
		potion.identify();
		//Mestre das Misturas: pega uma casa a mais em volta
		int radius = hero.subClass == HeroSubClass.MIXER ? 2 : 1;
		ArrayList<Char> near = new ArrayList<>();
		for (Char ch : Actor.chars().toArray(new Char[0]))
			if (Dungeon.level.distance(cell, ch.pos) <= radius && (ch.pos == cell || !Dungeon.level.solid[ch.pos])) near.add(ch);

		//as que já tinham efeito ao quebrar mantêm o delas; as outras só quebram
		switch (kind) {
			case FIRE: case FROST: case PARALYTIC: case PURITY: potion.shatter(cell); break;
			case TOXIC: potion.shatter(cell); GameScene.add(Blob.seed(cell, 500, ToxicGas.class)); break;
			default:
				Sample.INSTANCE.play(Assets.Sounds.SHATTER);
				potion.splashAt(cell);
		}
		if (kind == STRENGTH) {
			WandOfBlastWave.BlastWave.blast(cell);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		} else if (kind == FIRE) {
			CellEmitter.get(cell).burst(BlastParticle.FACTORY, 20);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		} else if (kind == INVISIBILITY) {
			GameScene.add(Blob.seed(cell, 60, SmokeScreen.class));
		} else if (kind == EXPERIENCE) {
			GameScene.flash(0x60FFFF66);
		}

		for (Char ch : near) {
			if (!ch.isAlive()) continue;
			if (ch.alignment == Char.Alignment.ALLY) {
				if (kind == HEALING && ch != hero) {
					ch.HP = Math.min(ch.HT, ch.HP + ch.HT / 2);
					if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
				}
				continue;
			}
			if (ch.alignment != Char.Alignment.ENEMY) continue;
			switch (kind) {
				case STRENGTH:
					hurt(hero, ch, BURST);
					if (ch.isAlive()) push(hero, ch, cell);
					break;
				case HEALING:
					if (Char.hasProp(ch, Char.Property.UNDEAD)) {
						if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
						hurt(hero, ch, 2 * BURST);
					}
					break;
				case FIRE: hurt(hero, ch, BURST); break;
				case HASTE:
					CellEmitter.center(ch.pos).burst(SparkParticle.FACTORY, 12);
					Buff.prolong(ch, Slow.class, 10f);
					break;
				case INVISIBILITY: Buff.prolong(ch, Blindness.class, 10f); break;
				case LEVITATION:
					CellEmitter.get(ch.pos).burst(WindParticle.FACTORY, 8);
					hurt(hero, ch, BURST);
					if (ch.isAlive()) Buff.prolong(ch, Vertigo.class, 6f);
					break;
				case MIND:
					CellEmitter.get(ch.pos).start(Speck.factory(Speck.LIGHT), 0.1f, 6);
					Buff.prolong(ch, Vulnerable.class, 20f);
					break;
				case PURITY:
					CellEmitter.get(ch.pos).start(Speck.factory(Speck.BUBBLE), 0.08f, 8);
					for (ShieldBuff s : ch.buffs(ShieldBuff.class)) s.detach();
					Buff.detach(ch, Barrier.class);
					Buff.detach(ch, Haste.class);
					Buff.detach(ch, Adrenaline.class);
					Buff.detach(ch, Bless.class);
					Buff.prolong(ch, Weakness.class, 10f);
					break;
				case EXPERIENCE:
					if (ch.sprite != null) new Flare(6, 24).color(0xFFFF00, true).show(ch.sprite, 1f);
					hurt(hero, ch, 2 * BURST);
					//quem morre no clarão vale o dobro de experiência
					if (!ch.isAlive() && ch instanceof Mob && hero.lvl <= ((Mob) ch).maxLvl)
						hero.earnExp(((Mob) ch).EXP, Alchemist.class);
					break;
				default:
			}
		}
		//o golpe da sombra é um só: vale para o frasco inteiro
		if (kind == STRENGTH || kind == FIRE || kind == LEVITATION || kind == EXPERIENCE) Tonic.spendShadow(hero);
	}

	/** para longe do centro; quem está no próprio centro vai para longe do herói */
	private static void push(Hero hero, Char ch, int from) {
		if (ch.pos == from) from = hero.pos;
		if (ch.pos == from) return;
		int w = Dungeon.level.width();
		int dx = Integer.signum(ch.pos % w - from % w), dy = Integer.signum(ch.pos / w - from / w);
		int to = ch.pos + dx + dy * w;
		if (!Dungeon.level.insideMap(to)) return;
		WandOfBlastWave.throwChar(ch, new Ballistica(ch.pos, to, Ballistica.MAGIC_BOLT), 3, false, true, hero);
	}

	/** golpe do herói fortalecido pela Força empurra uma casa */
	static void nudge(Hero hero, Char enemy) {
		int w = Dungeon.level.width();
		int dx = Integer.signum(enemy.pos % w - hero.pos % w), dy = Integer.signum(enemy.pos / w - hero.pos / w);
		int to = enemy.pos + dx + dy * w;
		if (!Dungeon.level.insideMap(to)) return;
		WandOfBlastWave.throwChar(enemy, new Ballistica(enemy.pos, to, Ballistica.MAGIC_BOLT), 1, false, false, hero);
	}
}
