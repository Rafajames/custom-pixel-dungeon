package com.qsr.customspd.james;

import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.Sai;
import com.qsr.customspd.items.weapon.melee.Gloves;
import com.qsr.customspd.items.weapon.melee.Gauntlet;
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
import com.qsr.customspd.actors.hero.HeroSubClass;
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

/** Marca o personagem Lutador e guarda a energia e os poderes dele. */
public class Fists extends Item {

	static final String AC_USE = "USE";
	static final String ENERGY = "energy";

	//0-8 corpo a corpo, 9-11 aliados e gelo, 12-14 arcanos, 15-24 sagrados (do Clérigo)
	static final String[] NAMES = {Tr.n("Fire Fist"), Tr.n("Flurry"), Tr.n("Thunder Palm"), Tr.n("Tornado Kick"),
			Tr.n("Shockwave"), Tr.n("Shadow Step"), Tr.n("Ancestral Wave"), Tr.n("Emerald Blade"), Tr.n("Supreme Aura"),
			Tr.n("Summon Ally"), Tr.n("Army"), Tr.n("Ice Strike"),
			Tr.n("Meteor Shower"), Tr.n("Black Hole"), Tr.n("Ice Nova"),
			Tr.n("Guiding Light"), Tr.n("Holy Weapon"), Tr.n("Holy Ward"), Tr.n("Holy Intuition"), Tr.n("Shield of Light"),
			Tr.n("Sunray"), Tr.n("Cleanse"), Tr.n("Radiance"), Tr.n("Divine Strike"), Tr.n("Lay on Hands"),
			Tr.n("Storm"), Tr.n("Stone Skin"),
			Tr.n("Raise Dead"), Tr.n("Drain"), Tr.n("Bone Explosion"), Tr.n("Curse"),
			Tr.n("Piercing Shot"), Tr.n("Ghost Form"), Tr.n("Blood Pact"), Tr.n("Reap"),
			Tr.n("Ice Bolt"), Tr.n("Rain of Bolts"), Tr.n("Dragon Bolt"),
			Tr.n("Wall of Flames"), Tr.n("Touch of the Beyond"), Tr.n("Spectral Double"), Tr.n("Stone Wall"), Tr.n("Hallowed Ground"),
			Tr.n("Hunter's Mark"), Tr.n("Arcane Leap"),
			Tr.n("Counterattack"), Tr.n("Throw"),
			Tr.n("Vigil"), Tr.n("Crossbow Turret"),
			Tr.n("Wolf Form"), Tr.n("Bear Form"), Tr.n("Bird Form"),
			Tr.n("Bone Knight"), Tr.n("Swap Places"),
			Tr.n("Lava Spikes"), Tr.n("Ice Cone"), Tr.n("Whirlwind"), Tr.n("Thicket"),
			Tr.n("Frost Mist"), Tr.n("Spectral Fall"), Tr.n("Pact Chain"), Tr.n("Joint Assault")};
	static final String[] INFO = {
			Tr.n("A flaming punch on an adjacent enemy: strong damage and fire."), Tr.n("Five quick strikes on an adjacent enemy."),
			Tr.n("A lightning bolt that hits the target and nearby enemies."), Tr.n("Hurls an adjacent enemy away and paralyzes it."),
			Tr.n("A wave around you: pushes and hurts everyone nearby."), Tr.n("Appear next to the enemy and attack."),
			Tr.n("A beam of energy in a straight line, with enormous damage."), Tr.n("A ranged slash that hits everything in its path."),
			Tr.n("More damage and speed for 15 turns."), Tr.n("Summons a copy of yourself that explores, fights, picks up items and changes floors with you. It deals 80% of your damage. You can only summon when no copy is alive."), Tr.n("Summons two copies of yourself (each with less health). You can only summon when no copy is alive."),
			Tr.n("A strike that freezes an adjacent enemy."),
			Tr.n("Meteors fall on the chosen area."), Tr.n("Pulls enemies to one point and hurts them."), Tr.n("Freezes the enemies around you."),
			Tr.n("A ranged shot of light that stuns the enemy."), Tr.n("Your weapon deals extra holy damage for 50 turns."),
			Tr.n("You take less damage for 50 turns."), Tr.n("Reveals whether an item is cursed."), Tr.n("Creates a shield that absorbs damage."),
			Tr.n("A ranged ray of sunlight that blinds."), Tr.n("Removes harmful effects from you."),
			Tr.n("All visible enemies take damage and are paralyzed."), Tr.n("A sure and stronger hit on an adjacent enemy."),
			Tr.n("Heals you."),
			Tr.n("Lightning strikes every visible enemy."), Tr.n("Your skin hardens: less damage for 30 turns and a shield."),
			Tr.n("Raises a skeleton to fight for you. You can keep up to 3 allies: skeletons, the Bone Knight, your copy and the companion of the Bell."), Tr.n("Steals the life of a visible enemy. The damage grows with your weapon."),
			Tr.n("A servant explodes and wounds everyone around it."), Tr.n("The enemy and those next to it deal less damage and take more."),
			Tr.n("A bolt that pierces everything in its path."), Tr.n("You become invisible and gain a shield."),
			Tr.n("Heals you, strengthens your allies and blesses your weapon."), Tr.n("Reaps all visible enemies and restores health."),
			Tr.n("A bolt that freezes the enemy from afar."), Tr.n("Bolts fall on an area of your choice."),
			Tr.n("A huge flaming shot in a straight line."),
			Tr.n("Raises a barrier of fire at the chosen place."), Tr.n("Touches an adjacent enemy: hurts it and causes fear."),
			Tr.n("Creates a copy of you that draws enemies for 12 turns."), Tr.n("Raises stones that block the way for 10 turns."),
			Tr.n("The ground around you becomes hallowed for 10 turns: it heals you and burns undead and demons."),
			Tr.n("A bolt that marks the enemy: it takes 30% more damage from everything for 10 turns."),
			Tr.n("Jump 3 tiles away from the nearest enemy and shoot it."),
			Tr.n("Stand on guard for 6 turns: the next melee hit you take is blocked and returned with the force of your punch."),
			Tr.n("Grabs an adjacent enemy and throws it up to 3 tiles. If it hits a wall or another enemy, both are hurt and stunned."),
			Tr.n("While you don't move: you see 4 tiles farther, spot enemies in the dark even farther away, and every regular shot deals double damage."),
			Tr.n("Sets up a crossbow on the ground, up to 3 tiles away, which shoots the nearest enemy (up to 6 tiles) on its own for 10 turns, with about a sixth of the damage of your shot."),
			Tr.n("Become a wolf: move 2 tiles per turn and attack with bites. As a wolf, with at least 50% energy, tap this button again to howl: every enemy in sight is hurt and flees in dread."),
			Tr.n("Become a bear, standing up: take less damage, strike 25% harder with your claws and push the enemy back. You gain a shield when you change. As a bear, with at least 50% energy, tap this button again to slam the ground: every enemy within 2 tiles is hurt, pushed back and stunned."),
			Tr.n("Become a bird: fly over traps, water and chasms and dodge more. Deals 30% less damage. As a bird, with at least 50% energy, tap this button again to dive in a straight line up to 8 tiles: every enemy in the way is hurt, and you land at the end."),
			Tr.n("The Necromancer's special: souls rise from the ground and raise a Bone Knight, much stronger than a skeleton. He follows you between floors. Only one at a time. If you already have 3 allies, he takes the place of a skeleton."),
			Tr.n("Trade places with one of your copies that you can see."),
			Tr.n("Lava spikes rise from the ground in a line toward a spot up to 8 tiles away and hurt every enemy around it with huge damage. Only in fire form, and only with full energy."),
			Tr.n("A jet of frost opens in a cone up to 5 tiles long. It hurts every enemy inside and freezes them all for 6 turns. Only in ice form, and only with full energy."),
			Tr.n("Wind waves roll in a straight line from the Druid to a spot up to 8 tiles away and end in a whirlwind. They hurt every enemy in their path and around the whirlwind with huge damage. Only in air form, and only with full energy."),
			Tr.n("Vines burst from the ground around a spot up to 8 tiles away. They hurt every enemy within 3 tiles and hold them for 6 turns. Only in grass form, and only with full energy."),
			Tr.n("A freezing mist spreads 2 tiles around you and stays there for 8 turns. Enemies inside are slowed, and those who spend 3 turns in a row in it freeze for 3 turns, once each. It doesn't harm you."),
			Tr.n("A huge spectral katana falls on a visible enemy and also cuts those next to it. A frozen target takes 50% more damage."),
			Tr.n("Your nearest ally hooks a visible enemy up to 8 tiles away with a chain, drags it to its side and holds it for 4 turns. The enemy turns on the ally. Bosses are held, but not dragged. You need an ally with a clear path to the enemy."),
			Tr.n("Every ally you can see appears next to one enemy and strikes it right away, never missing and with 50% more damage. A copy with a charged wand casts it instead, without the bonus. You need an ally that you can see.")};
	static final int[] COSTS = {20, 30, 30, 25, 40, 30, 60, 50, 70, 40, 80, 25,
			50, 45, 40,
			15, 30, 20, 20, 25, 25, 30, 45, 30, 35,
			60, 30,
			35, 25, 40, 30,
			0, 40, 40, 60,
			0, 45, 60,
			25, 30, 40, 30, 40,
			0, 40,
			25, 45,
			30, 50,
			0, 0, 0,
			100, 15,
			100, 100, 100, 100,
			40, 60, 30, 45};

	/** especial da subclasse Necromante e troca de lugar do Doppelgänger */
	public static final int KNIGHT = 52, SWAP = 53;

	/** especiais da Druida Elemental, na ordem dos elementos (fogo, gelo, ar, raio) */
	public static final int LAVA = 54, ICE = 55, WIND = 56, THICKET = 57;

	/** faixas que estavam vazias (27/12): Névoa Gélida e Queda Espectral (Espectral), Corrente do Pacto e Ataque Conjunto (Invocador) */
	public static final int MIST = 58, FALL = 59, CHAIN = 60, ASSAULT = 61;

	private int energy = 100;

	/** poderes de cada classe, separados pela faixa de talentos (1 a 6) que os libera */
	static int[][] tiersOf(HeroClass cls){
		switch (cls){
			case FIGHTER:     return new int[][]{{0}, {1}, {3}, {45}, {46}, {8}};
			case ARCHER:      return new int[][]{{31}, {35}, {36}, {37}, {43}, {44}};
			case SPECTRAL:    return new int[][]{{5}, {7}, {39}, {40}, {MIST}, {FALL}};
			//o Necromante já tem nove poderes: a Corrente e o Ataque ficam com o Invocador e o Doppelgänger (27/12)
			//Invocador (James 23/12): a subclasse soma os poderes dela; o especial de cada uma já vem na escolha
			case SUMMONER:
				if (sub(HeroSubClass.NECROMANCER)) return new int[][]{{9, 27, KNIGHT}, {4, 28}, {30}, {33, 29}, {34}, {}};
				if (sub(HeroSubClass.DOPPELGANGER)) return new int[][]{{9, SWAP}, {4, 10}, {CHAIN}, {33}, {ASSAULT}, {}};
				return new int[][]{{9}, {4}, {CHAIN}, {33}, {ASSAULT}, {}};
			case DRUID:       return new int[][]{{38}, {14}, {41}, {25}, {12}, {LAVA, ICE, WIND, THICKET}};
			default:          return null;
		}
	}

	private static boolean sub(HeroSubClass sub){
		return Dungeon.hero != null && Dungeon.hero.subClass == sub;
	}

	/** talentos que liberam os poderes da classe numa faixa (1 a 6) */
	public static ArrayList<Talent> powerTalents(HeroClass cls, int tier){
		ArrayList<Talent> out = new ArrayList<>();
		//poderes que liberam pelo nível, num menu: não ocupam vaga de talento
		if (byLevel(cls)) return out;
		int[][] tiers = cls == null ? null : tiersOf(cls);
		if (tiers == null || tier < 1 || tier > tiers.length) return out;
		for (int p : tiers[tier - 1]){
			Talent t = Talent.ofPower(p);
			if (t != null) out.add(t);
		}
		return out;
	}

	/**
	 * Personagens cujos poderes liberam sozinhos pelo nível (um por faixa) e ficam num menu
	 * como o Livro Sagrado do Clérigo, fora da árvore de talentos.
	 */
	public static boolean byLevel(HeroClass cls){
		return cls == HeroClass.ARCHER || cls == HeroClass.FIGHTER || cls == HeroClass.SPECTRAL
				|| cls == HeroClass.SUMMONER || cls == HeroClass.DRUID;
	}

	/** ao subir de nível: avisa os poderes novos (o Arqueiro avisa pelo arco) */
	public static void onLevelUp(Hero hero){
		if (!byLevel(hero.heroClass) || hero.heroClass == HeroClass.ARCHER) return;
		int[][] tiers = tiersOf(hero.heroClass);
		for (int t = 1; t <= tiers.length; t++){
			if (hero.lvl != ArcaneBow.level(t)) continue;
			for (int p : tiers[t - 1]){
				//Druida: só a Elemental tem os poderes, e cada um vai direto para a barra (o estilingue é só munição)
				if (hero.heroClass == HeroClass.DRUID) {
					if (hero.subClass == ElementalForm.SUBCLASS && PowerShortcut.find(hero, p) == null) {
						GLog.p(Tr.t("New power unlocked: ") + Tr.t(NAMES[p]) + ".");
						PowerShortcut.add(hero, p);
						if (hero.sprite != null) Fx.burst(hero.pos, 0xFFDD44, 20);
					}
					continue;
				}
				GLog.p(Tr.t("New power unlocked: ") + Tr.t(NAMES[p]) + Tr.t(". Tap ") + menuHost(hero) + Tr.t(" to use it."));
				if (hero.sprite != null) Fx.burst(hero.pos, 0xFFDD44, 20);
			}
		}
	}

	/** nome do item que abre o menu de poderes de cada personagem */
	static String menuHost(Hero hero){
		switch (hero.heroClass){
			case FIGHTER:     return Tr.t("champion's sash");
			case SPECTRAL:    return Tr.t("spectral mask");
			case SUMMONER:    return Tr.t("bell of pacts");
			default:          return Tr.t("your item");
		}
	}

	public static String talentDesc(int power){
		return Tr.t(INFO[power]) + Tr.t("\n\n_+1:_ Unlocks the power. It goes to the quickslot bar and spends energy, which comes back with every hit you land.");
	}

	/** primeiro ponto no talento: o poder vai para a barra */
	public static void onUnlock(Hero hero, Talent talent){
		if (hero.pointsInTalent(talent) != 1 || talent.power() < 0) return;
		if (hero.buff(PowerCore.class) == null) Buff.affect(hero, PowerCore.class);
		if (PowerShortcut.find(hero, talent.power()) == null) PowerShortcut.add(hero, talent.power());
	}

	/** começo do jogo: o núcleo de energia */
	public static void start(Hero hero){
		int[][] tiers = tiersOf(hero.heroClass);
		if (tiers == null) return;
		//nenhum poder vem liberado: todos custam pontos de talento
		Buff.affect(hero, PowerCore.class);
	}

	/** só os poderes da classe do personagem, na ordem do livro; null = personagem sem livro */
	public static int[] powersOf(HeroClass cls){
		int[][] tiers = tiersOf(cls);
		if (tiers == null) return null;
		int n = 0;
		for (int[] t : tiers) n += t.length;
		int[] out = new int[n];
		int i = 0;
		for (int[] t : tiers) for (int p : t) out[i++] = p;
		return out;
	}

	static HeroClass cls(){
		return Dungeon.hero == null ? HeroClass.FIGHTER : Dungeon.hero.heroClass;
	}

	public static Asset icon(int power){
		Asset[] holy = {GeneralAsset.JAMES_SPELL_GUIDING_LIGHT, GeneralAsset.JAMES_SPELL_HOLY_WEAPON,
				GeneralAsset.JAMES_SPELL_HOLY_WARD, GeneralAsset.JAMES_SPELL_HOLY_INTUITION,
				GeneralAsset.JAMES_SPELL_SHIELD_OF_LIGHT, GeneralAsset.JAMES_SPELL_SUNRAY,
				GeneralAsset.JAMES_SPELL_CLEANSE, GeneralAsset.JAMES_SPELL_RADIANCE,
				GeneralAsset.JAMES_SPELL_SMITE, GeneralAsset.JAMES_SPELL_LAY_ON_HANDS};
		if (power == 43) return GeneralAsset.HERO_ICON_SNIPERS_MARK;
		if (power == 45) return GeneralAsset.JAMES_POWER_45;
		if (power == 46) return GeneralAsset.JAMES_POWER_46;
		if (MetaForm.formOfPower(power) >= 0) return MetaForm.icon(power);
		if (power == KNIGHT) return GeneralAsset.JAMES_POWER_52;
		if (power == SWAP) return GeneralAsset.JAMES_POWER_53;
		if (power == 47) return GeneralAsset.JAMES_POWER_47;
		if (power == 48) return GeneralAsset.JAMES_POWER_48;
		if (power == 44) return GeneralAsset.JAMES_POWER_44;
		if (power == 38) return GeneralAsset.JAMES_POWER_38;
		if (power == 39) return GeneralAsset.JAMES_POWER_39;
		if (power == 40) return GeneralAsset.JAMES_POWER_40;
		if (power == 41) return GeneralAsset.JAMES_POWER_41;
		if (power == 42) return GeneralAsset.JAMES_POWER_42;
		if (power == 27) return GeneralAsset.JAMES_POWER_27;
		if (power == 28) return GeneralAsset.JAMES_POWER_28;
		if (power == 29) return GeneralAsset.JAMES_POWER_29;
		if (power == 30) return GeneralAsset.JAMES_POWER_30;
		if (power == 35) return GeneralAsset.JAMES_POWER_35;
		if (power == 36) return GeneralAsset.JAMES_POWER_36;
		if (power == 37) return GeneralAsset.JAMES_POWER_37;
		if (power == 31) return GeneralAsset.JAMES_POWER_31;
		if (power == 32) return GeneralAsset.JAMES_POWER_32;
		if (power == 33) return GeneralAsset.JAMES_POWER_33;
		if (power == 34) return GeneralAsset.JAMES_POWER_34;
		if (power == 25) return GeneralAsset.JAMES_POWER_25;
		if (power == 26) return GeneralAsset.JAMES_POWER_26;
		if (power == LAVA) return GeneralAsset.JAMES_POWER_54;
		if (power == ICE) return GeneralAsset.JAMES_POWER_11;
		if (power == WIND) return GeneralAsset.JAMES_POWER_56;
		if (power == THICKET) return GeneralAsset.JAMES_POWER_57;
		if (power == MIST) return GeneralAsset.JAMES_POWER_58;
		if (power == FALL) return GeneralAsset.JAMES_POWER_59;
		if (power == CHAIN) return GeneralAsset.JAMES_POWER_60;
		if (power == ASSAULT) return GeneralAsset.JAMES_POWER_61;
		if (power >= 15) return holy[power - 15];
		Asset[] own = {GeneralAsset.JAMES_POWER_0, GeneralAsset.JAMES_POWER_1, GeneralAsset.JAMES_POWER_2, GeneralAsset.JAMES_POWER_3, GeneralAsset.JAMES_POWER_4, GeneralAsset.JAMES_POWER_5, GeneralAsset.JAMES_POWER_6, GeneralAsset.JAMES_POWER_7, GeneralAsset.JAMES_POWER_8, GeneralAsset.JAMES_POWER_9, GeneralAsset.JAMES_POWER_10, GeneralAsset.JAMES_POWER_11, GeneralAsset.JAMES_POWER_12, GeneralAsset.JAMES_POWER_13, GeneralAsset.JAMES_POWER_14};
		return own[power];
	}

	{
		image = GeneralAsset.MASTERY;
		defaultAction = AC_USE;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override
	public Asset image() {
		if (cls() == null) return image;
		switch (cls()) {
			case CLERIC:    return GeneralAsset.JAMES_TOME;
			case FIGHTER:   return GeneralAsset.JAMES_BOOK_FIGHTER;
			case ARCHER:    return GeneralAsset.JAMES_BOOK_ARCHER;
			case SPECTRAL:  return GeneralAsset.JAMES_BOOK_SPECTRAL;
			case SUMMONER:  return GeneralAsset.JAMES_BOOK_SUMMONER;
			case DRUID:     return GeneralAsset.POUCH;
			default:        return image;
		}
	}

	/** bônus de dano sagrado nos golpes */
	public static class HolyWeapon extends FlavourBuff {}
	/** redução do dano recebido */
	public static class HolyWard extends FlavourBuff {}

	/** comeu com o talento Banquete: o próximo poder vem mais forte */
	public static class Feast extends com.qsr.customspd.actors.buffs.Buff {}

	static int points(Talent talent){
		return Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(talent);
	}

	/** bônus dos talentos que valem para qualquer poder */
	public static int boost(int dmg){
		Hero hero = Dungeon.hero;
		if (hero == null) return dmg;
		float f = 1f;
		if (hero.buff(Feast.class) != null) f += 0.3f * points(Talent.ELEMENTAL_FEAST);
		if (hero.HP < hero.HT * 0.4f) f += 0.2f * points(Talent.ELEMENT_FURY);
		f += ClassTalents.powerBonus(hero, hero.buff(Feast.class) != null);
		Fists book = of(hero);
		if (book != null) f *= Rarity.mult(book);
		return Math.round(dmg * f);
	}

	/** Absorção: matar com um poder cura */
	public static void absorb(){
		Hero hero = Dungeon.hero;
		if (hero != null && hero.heroClass == HeroClass.ARCHER) ArcaneBow.onPowerKill(hero);
		if (hero == null || points(Talent.ABSORPTION) == 0) return;
		int heal = Math.min(hero.HT - hero.HP, 3 * points(Talent.ABSORPTION) + hero.lvl / 4);
		if (heal <= 0) return;
		hero.HP += heal;
		hero.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
	}

	public void gain(int amount){
		energy = Math.min(100, energy + amount);
		updateQuickslot();
	}

	/** transformação temporária */
	public static class Aura extends FlavourBuff {}

	public static Fists of(Hero hero){
		if (hero == null) return null;
		PowerCore pc = hero.buff(PowerCore.class);
		return pc == null ? null : pc.core;
	}

	/** força acima da inicial, soma no dano dos poderes */
	static int might(Hero hero){
		return Math.max(0, hero.STR() - 10);
	}

	static int weaponLevel(Hero hero){
		Object weapon = hero.belongings.weapon;
		return weapon instanceof com.qsr.customspd.items.weapon.Weapon
				? Math.max(0, ((com.qsr.customspd.items.weapon.Weapon) weapon).buffedLvl()) : 0;
	}

	/** as luvas e manoplas com que o Lutador continua socando (James 24/12) */
	public static boolean isGlove(Object w){
		return w instanceof Weapons.CombatGloves || w instanceof Gloves || w instanceof Sai || w instanceof Gauntlet;
	}

	/** nível da luva ou manopla: cada um soma 2 no soco, no golpe comum e em todos os poderes de soco */
	public static int gloves(Hero hero){
		Object w = hero.belongings.weapon;
		return isGlove(w) ? 2 * Math.max(0, ((Weapon) w).buffedLvl()) : 0;
	}

	/** as melhores batem mais forte: sai +10%, manopla +20% */
	static float style(Hero hero){
		Object w = hero.belongings.weapon;
		return w instanceof Gauntlet ? 1.2f : w instanceof Sai ? 1.1f : 1f;
	}

	/**
	 * Parte de um soco que cabe a cada golpe: as luvas rápidas do jogo (2 golpes por turno) dão meio soco por golpe,
	 * e a energia, a Faixa, o especial e as chances dos talentos também valem a metade.
	 */
	public static float share(Hero hero){
		Object w = hero.belongings.weapon;
		return hero.heroClass == HeroClass.FIGHTER && isGlove(w) ? ((Weapon) w).DLY : 1f;
	}

	/** Dreno Vital, com o mesmo corte dos outros poderes do Invocador */
	static int drainLo(Hero hero){ return Math.round((3 + hero.lvl / 2 + 2 * weaponLevel(hero)) * ClassEdge.punch(hero)); }
	static int drainHi(Hero hero){ return Math.round((8 + hero.lvl + 3 * weaponLevel(hero)) * ClassEdge.punch(hero)); }

	/** dano do soco desarmado, cresce com o nível, a força e as luvas */
	public static int punch(Hero hero){
		int s = might(hero), g = gloves(hero);
		int dmg = Random.NormalIntRange(2 + hero.lvl + s / 2 + g, 8 + 2 * hero.lvl + s + g);
		return Math.max(1, Math.round(dmg * style(hero) * ClassEdge.punch(hero) * (hero.buff(Aura.class) != null ? ClassEdge.AURA : 1f)));
	}

	/** chamado quando um golpe comum do herói acerta */
	public static void onHit(Hero hero, Char enemy){
		Fists f = of(hero);
		if (f == null) return;
		//como animal a barra só desce (James 25/12)
		if (!MetaForm.active(hero)) {
			float gain = 12 * share(hero) * (hero.heroClass == HeroClass.SUMMONER ? ClassEdge.SUMMONER_HIT_ENERGY : 1f);
			f.energy = Math.min(100, f.energy + Math.round(gain));
		}
		if (hero.heroClass == HeroClass.FIGHTER && hero.belongings.weapon() == null) Fx.burst(enemy.pos, hero.buff(Aura.class) != null ? 0xFFDD33 : 0x66CCFF, 6);
		updateQuickslot();
	}

	@Override public String name() {
		switch (cls()){
			case ARCHER:    return Tr.t("Arcane Grimoire");
			case SPECTRAL:  return Tr.t("Spectral Soul");
			case SUMMONER:  return Tr.t("Summoner's Pact");
			case DRUID:     return Tr.t("Druid Powers");
			case CLERIC:    return Tr.t("Holy Book");
			default:        return Tr.t("fists of energy");
		}
	}
	@Override public String desc() {
		return Tr.t("Open it to use the powers of your class.")
				+ (Cheats.charges() ? "" : Tr.t(" Energy: ") + energy + Tr.t("/100. Every hit you land restores energy."));
	}
	@Override public String status() { return Cheats.charges() ? null : energy + "%"; }
	@Override public String actionName(String action, Hero hero) {
		return AC_USE.equals(action) ? Tr.t("OPEN") : super.actionName(action, hero);
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public ItemSprite.Glowing glowing() { ItemSprite.Glowing g = Rarity.glow(this); return g != null ? g : new ItemSprite.Glowing(0x33CCFF); }

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_USE.equals(action)) return;

		int[] powers = powersOf(hero.heroClass);
		if (powers == null) return;
		GameScene.show(new WndTome(name(), Cheats.charges() ? -1 : energy, powers){
			@Override
			protected void onPick(int power) {
				choose(hero, power);
			}
		});
	}

	/** nível em que cada faixa de talentos começa */
	static final int[] TIER_LEVEL = {2, 7, 13, 21, 30, 40};

	/** faixa (1 a 6) que libera o poder */
	static int tier(int power){
		int[][] tiers = tiersOf(cls());
		if (tiers == null) return 1;
		for (int t = 0; t < tiers.length; t++){
			for (int p : tiers[t]) if (p == power) return t + 1;
		}
		return 1;
	}

	static int unlockLevel(int power){
		return TIER_LEVEL[tier(power) - 1];
	}

	public static boolean unlocked(int power){
		if (power == Besteiro.VIGILIA || power == Besteiro.TORRE)
			return Dungeon.hero != null && Besteiro.subPower(Dungeon.hero) == power;
		if (MetaForm.formOfPower(power) >= 0)
			return Dungeon.hero != null && MetaForm.unlocked(Dungeon.hero, power);
		if (Dungeon.hero != null && byLevel(Dungeon.hero.heroClass)) {
			//Druida (James 23/12): os poderes por nível são só da subclasse Elemental
			if (Dungeon.hero.heroClass == HeroClass.DRUID && Dungeon.hero.subClass != ElementalForm.SUBCLASS) return false;
			return Dungeon.hero.lvl >= ArcaneBow.level(tier(power));
		}
		Talent t = Talent.ofPower(power);
		return Dungeon.hero == null || t == null || Dungeon.hero.pointsInTalent(t) > 0;
	}

	/** quando o poder libera; null se já está liberado */
	static String locked(Hero hero, int power) {
		if (unlocked(power)) return null;
		if (MetaForm.formOfPower(power) >= 0) return Tr.t(NAMES[power]) + Tr.t(" unlocks with a point in the talent of the same name.");
		if (byLevel(hero.heroClass)) return Tr.t(NAMES[power]) + Tr.t(" unlocks at level ") + ArcaneBow.level(tier(power)) + ".";
		return Tr.t(NAMES[power]) + Tr.t(" unlocks with a talent point in tier ") + tier(power) + ".";
	}

	/** a explicação do poder nos menus, dizendo quando ele libera (nos que liberam por nível, describe(int) já diz) */
	static String describe(Hero hero, int power) {
		String locked = byLevel(hero.heroClass) && MetaForm.formOfPower(power) < 0 ? null : locked(hero, power);
		return (locked == null ? "" : "_" + locked + "_\n\n") + describe(power);
	}

	/** descrição com os números atuais, para dar para conferir */
	public static String describe(int power){
		Hero hero = Dungeon.hero;
		if (hero == null) return Tr.t(INFO[power]);
		int lvl = hero.lvl, s = might(hero), depth = Dungeon.depth;
		int lo = 2 + lvl + s / 2 + gloves(hero), hi = 8 + 2 * lvl + s + gloves(hero);
		float part = style(hero) * ClassEdge.punch(hero) * (hero.buff(Aura.class) != null ? ClassEdge.AURA : 1f);
		lo = Math.max(1, Math.round(lo * part));
		hi = Math.max(1, Math.round(hi * part));
		lo = ClassEdge.power(hero, lo);
		hi = ClassEdge.power(hero, hi);
		String now = null;
		switch (power){
			case 0: case 3: case 5: now = Tr.t("Damage: ") + span(lo*2, hi*2); break;
			case 1:  now = Tr.t("Damage: 5 hits of ") + span(Math.max(1, lo*3/5), Math.max(1, hi*3/5)); break;
			case 2:  now = Tr.t("Damage: ") + span(lo, hi); break;
			case 4: case 7: case 11: case 39: now = Tr.t("Damage: ") + span(lo*3/2, hi*3/2); break;
			case FALL: now = Tr.t("Damage: ") + span(lo*3, hi*3) + Tr.t(". Those next to it: ") + span(lo, hi); break;
			case 6:  now = Tr.t("Damage: ") + span(lo*4, hi*4); break;
			case 45: now = Tr.t("Damage returned: ") + span(Math.round(lo * FighterTalents.counterMult(hero)), Math.round(hi * FighterTalents.counterMult(hero))); break;
			case 46: now = Tr.t("Damage: ") + span(lo*3/2, hi*3/2) + Tr.t(", plus ") + span(lo, hi) + Tr.t(" if it hits something"); break;
			case 12: now = Tr.t("Damage: ") + boost(20 + 2*depth + lvl + s); break;
			case ICE: case THICKET: now = Tr.t("Damage: ") + span(ElementalPowers.areaLo(hero), ElementalPowers.areaHi(hero)) + Tr.t(" to each one"); break;
			case LAVA: case WIND: now = Tr.t("Damage: ") + span(ElementalPowers.windLo(hero), ElementalPowers.windHi(hero)) + Tr.t(" to each one"); break;
			case 13: now = Tr.t("Damage: ") + boost(8 + depth + (lvl + s)/2); break;
			case 14: now = Tr.t("Damage: ") + boost(5 + depth + (lvl + s)/2); break;
			case 15: case 20: now = Tr.t("Damage: ") + span(4 + lvl/2 + s/2, 8 + lvl + s); break;
			case 19: now = Tr.t("Shield: ") + (10 + lvl*3); break;
			case 22: now = Tr.t("Damage: ") + boost(lvl + 5 + s); break;
			case 23: now = Tr.t("Damage: weapon damage +") + (5 + s) + Tr.t(" to +") + (10 + lvl + s); break;
			case 24: now = Tr.t("Healing: ") + (10 + lvl*3); break;
			case 25: case 34: now = Tr.t("Damage: ") + span(lo, hi) + Tr.t(" to each one"); break;
			case 26: now = Tr.t("Shield: ") + (10 + lvl*2); break;
			case 31: case 44: now = Tr.t("Damage: ") + shotSpan(hero, power, 2, 1); break;
			case 35: now = Tr.t("Damage: ") + shotSpan(hero, power, 3, 2) + Tr.t(". Freezes for 6 turns and the next shot doesn't break the ice (extra damage). Those who don't freeze are slowed"); break;
			case 36: now = Tr.t("Damage: ") + shotSpan(hero, power, 3, 2) + Tr.t(" to each one"); break;
			case 37: now = Tr.t("Damage: ") + shotSpan(hero, power, 4, 1); break;
			case 43: now = Tr.t("Damage: ") + shotSpan(hero, power, 1, 1) + Tr.t(", and the target takes +30% damage for 10 turns"); break;
			case 38: now = Tr.t("Damage when raised: ") + span(lo / 2, hi / 2) + Tr.t(", and the fire burns anyone who passes"); break;
			case 40: now = Tr.t("Copy's health: ") + (15 + lvl*3); break;
			case 42: now = Tr.t("Healing per turn: ") + (2 + lvl/5) + Tr.t(". Damage per turn: ") + (4 + lvl); break;
			case 32: now = Tr.t("Shield: ") + (10 + lvl*2); break;
			case 33: now = Tr.t("Healing: ") + (10 + lvl*2); break;
			case KNIGHT: now = Tr.t("Health: ") + KnightServant.health(hero) + Tr.t(". Damage: ") + KnightServant.lo(hero) + Tr.t(" to ") + KnightServant.hi(hero); break;
			case 28: now = Tr.t("Damage: ") + span(drainLo(hero), drainHi(hero)); break;
			case 29: now = Tr.t("Damage: ") + boost(10 + 2*lvl + 3*weaponLevel(hero)); break;
		}
		if (hero.heroClass == HeroClass.ARCHER && now != null && ArcaneBow.tier(hero) >= 5) now += Tr.t(". The farther the enemy, the more damage");
		if (MetaForm.formOfPower(power) >= 0){
			int f = MetaForm.formOfPower(power);
			String text = Tr.t(INFO[power]) + Tr.t("\n\nShe can only change with 100% energy. As an animal the energy drops every turn, and at 0% she returns to normal. A full bar lasts ")
					+ MetaForm.duration(hero, f) + Tr.t(" turns. The special spends 50% energy. Hits only restore energy in her normal form.");
			if (!unlocked(power)) text += Tr.t("\n\nShapeshifter power: unlock it with a point in the talent ") + Tr.t(NAMES[power]) + ".";
			return text;
		}
		if (hero.heroClass == HeroClass.ARCHER){
			String text = Tr.t(INFO[power]) + (now == null ? "" : "\n\n" + now)
					+ Tr.t("\n\nCosts 1 bolt") + Tr.t(" and ") + cost(power) + Tr.t(" energy.");
			if (power == Besteiro.VIGILIA) text += Tr.t("\n\nSentinel power.");
			else if (power == Besteiro.TORRE) text += Tr.t("\n\nArtificer power.");
			else if (!unlocked(power)) text += Tr.t("\n\nThe crossbow unlocks this power at level ") + ArcaneBow.level(tier(power)) + ".";
			return text;
		}
		if (byLevel(hero.heroClass)){
			String text = Tr.t(INFO[power]) + (now == null ? "" : "\n\n" + now)
					+ (COSTS[power] > 0 ? Tr.t("\n\nCosts ") + cost(power) + Tr.t(" energy. Every hit you land restores energy.") : "");
			if (!unlocked(power)) text += Tr.t("\n\nUnlocks by itself at level ") + ArcaneBow.level(tier(power)) + ".";
			return text;
		}
		String text = Tr.t(INFO[power]) + (now == null ? "" : "\n\n" + now) + Tr.t("\n\nPower of talent tier ") + tier(power) + Tr.t(".");
		if (!unlocked(power)) text += Tr.t("\n\nUnlock it by spending a talent point in tier ") + tier(power) + Tr.t(" (level ") + unlockLevel(power) + ").";
		return text;
	}

	static String label(int power){
		if (!unlocked(power) && MetaForm.formOfPower(power) >= 0) return Tr.t(NAMES[power]) + Tr.t(" - talent");
		if (!unlocked(power)) return Tr.t(NAMES[power]) + (Dungeon.hero != null && byLevel(Dungeon.hero.heroClass)
				? Tr.t(" - level ") + ArcaneBow.level(tier(power)) : Tr.t(" - tier ") + tier(power));
		return Tr.t(NAMES[power]) + (Cheats.charges() ? "" : " (" + cost(power) + ")");
	}
	static int cost(int power){
		if (MetaForm.formOfPower(power) >= 0) return 100; //a barra inteira, gasta aos poucos (MetaForm.drain)
		int base = Besteiro.cost(Dungeon.hero, COSTS[power]);
		if (power == 9 || power == 27) base = Math.round(base * ClassEdge.SUMMON_COST);
		return com.qsr.customspd.items.rings.RingOfSorcery.energy(Dungeon.hero, base);
	}
	public static String title(int power){ return Tr.t(NAMES[power]); }

	public boolean canPay(int power){
		if (Cheats.charges()) return true;
		if (Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.ARCHER && Arrows.count(Dungeon.hero) < 1) return false;
		if (MetaForm.formOfPower(power) >= 0) return MetaForm.canUse(Dungeon.hero, power, energy);
		return energy >= cost(power);
	}

	public int energy(){ return energy; }
	void fill(){ energy = 100; }

	/** dano do arco do Arqueiro (o tiro comum), base dos poderes do arco */
	static int bowDamage(Hero hero, Char target){
		com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		int dmg = bow == null ? punch(hero) : bow.damageRoll(hero);
		//o bônus de talentos e subclasse entra uma vez só, em Char.damage
		return Math.max(1, Math.round(ArcaneBow.damage(hero, target, dmg) * ClassEdge.BOLT_POWER));
	}
	/** menor (max = false) ou maior dano que um tiro de poder causa, com as mesmas contas de bowDamage e de Char.damage */
	private static int shot(Hero hero, int power, boolean max, int times, int over){
		com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		int s = might(hero), dmg;
		if (bow == null) dmg = max ? 8 + 2 * hero.lvl + s : 2 + hero.lvl + s / 2;
		else {
			dmg = bow.augment.damageFactor(max ? bow.max() : bow.min());
			if (max) dmg += Math.max(0, hero.STR() - bow.STRReq()); //força que sobra
		}
		//o Salto sempre afasta uma casa antes de atirar
		dmg = Math.max(1, Math.round(Math.round(dmg * ArcaneBow.factor(hero, max ? 8 : power == 44 ? 2 : 1, max)) * ClassEdge.BOLT_POWER));
		return boost(dmg * times / over);
	}

	private static String shotSpan(Hero hero, int power, int times, int over){
		return shot(hero, power, false, times, over) + Tr.t(" to ") + shot(hero, power, true, times, over);
	}

	/** "de X a Y" como o inimigo leva: Char.damage soma o bônus de subclasse e de talentos em todo golpe de poder */
	private static String span(int lo, int hi){
		return boost(lo) + Tr.t(" to ") + boost(hi);
	}

	/** poderes que pedem um alvo (inimigo ou lugar) */
	public static boolean aims(int power){
		switch (power){
			case 0: case 1: case 2: case 3: case 5: case 6: case 7: case 11: case 12: case 13:
			case 15: case 20: case 23: case 28: case 30: case 31: case 35: case 36: case 37: case 38: case 39: case 41: case 43: case 46: case 48: case SWAP: case LAVA: case ICE: case WIND: case THICKET: case FALL: case CHAIN: case ASSAULT: return true;
			default: return false;
		}
	}

	/** poderes que só alcançam quem está ao lado */
	public static boolean melee(int power){
		return power == 0 || power == 1 || power == 3 || power == 11 || power == 23 || power == 39 || power == 46;
	}

	/** especiais da forma Elemental (James 23/12): LAVA, ICE, WIND e THICKET; só na forma deles e com a energia cheia */
	public static String formBlock(Hero hero, int power, int energy){
		if (power < LAVA || power > THICKET) return null;
		if (ElementalForm.current(hero) != power - LAVA){
			switch (power){
				case LAVA: return Tr.t("Only in fire form.");
				case ICE: return Tr.t("Only in ice form.");
				case WIND: return Tr.t("Only in air form.");
				default: return Tr.t("Only in grass form.");
			}
		}
		return energy < 100 ? Tr.t("Needs full energy.") : null;
	}

	public void choose(final Hero hero, final int power){
		//forma de espectro (Máscara): só os poderes de ataque ficam parados; o Passo Sombra e o Duplo funcionam (James 18/12)
		if (power != 5 && power != 40 && Phasing.blocks(hero)) return;
		//atalho antigo de um poder que foi trocado
		boolean mine = false;
		int[] own = powersOf(hero.heroClass);
		if (own != null) for (int p : own) mine |= p == power;
		mine |= power == Besteiro.subPower(hero);
		mine |= MetaForm.is(hero) && MetaForm.formOfPower(power) >= 0;
		if (!mine){
			GLog.w(Tr.t(NAMES[power]) + Tr.t(" was replaced by another power. Remove this shortcut from the bar."));
			return;
		}
		if (MetaForm.formOfPower(power) >= 0){
			if (!unlocked(power)) GLog.w(Tr.t(NAMES[power]) + Tr.t(" unlocks with a point in the talent of the same name."));
			else MetaForm.become(this, hero, power); //confere a energia lá
			return;
		}
		String locked = locked(hero, power);
		if (locked != null){
			GLog.w(locked);
			return;
		}
		if (!Cheats.charges() && hero.heroClass == HeroClass.ARCHER && Arrows.count(hero) < 1){
			GLog.w(Tr.t("No bolts. Each crossbow power spends one."));
			return;
		}
		String no = Cheats.charges() ? null : formBlock(hero, power, energy);
		if (no != null){
			GLog.w(no);
			return;
		}
		if (!Cheats.charges() && energy < cost(power)){
			GLog.w(Tr.t("Not enough energy."));
			return;
		}
		if (power == 44){
			ArcherShots.leap(this, hero);
			return;
		}
		if (power == Besteiro.VIGILIA){
			Besteiro.vigil(this, hero);
			return;
		}
		if (FighterPowers.choose(this, hero, power) || SpectralPowers.choose(this, hero, power) || SummonerPowers.choose(this, hero, power) || HolyPowers.choose(this, hero, power)) return;
		if (power == 14){
			ElementalPowers.frostNova(this, hero);
			finish(hero, power, 1f);
		} else if (power == 12 || power == 13){
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell == null) return;
					if (!Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell]){
						GLog.w(Tr.t("Choose a free spot that you can see."));
						return;
					}
					hero.sprite.zap(cell);
					if (power == 12) ElementalPowers.meteors(Fists.this, cell);
					else ElementalPowers.blackHole(Fists.this, cell);
					finish(hero, power, 1f);
				}

				@Override
				public String prompt() {
					return Tr.t("Choose the target");
				}
			});
		} else if (power == 27){
			if (Servant.full()) GLog.w(Tr.t("You already have too many servants."));
			else if (Servant.raise(new Servant(), 0)) finish(hero, power, 1f);
			else GLog.w(Tr.t("There is no room next to you."));
		} else if (power == 29){
			Servant servant = null;
			for (Object mob : Dungeon.level.mobs){
				if (mob.getClass() == Servant.class) servant = (Servant) mob;
			}
			if (servant == null){
				GLog.w(Tr.t("You don't have any skeletons."));
				return;
			}
			Fx.ring(servant.pos, 0xEEEECC, 2.5f);
			Camera.main.shake(5f, 0.4f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			for (Char ch : Hit.enemiesNear(servant.pos, 2)){
				ch.damage(10 + 2*hero.lvl + 3*weaponLevel(hero), this);
			}
			servant.die(this);
			finish(hero, power, 1f);
		} else if (power == 25){
			Camera.main.shake(4f, 0.5f);
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])){
				if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos]) continue;
				com.qsr.customspd.effects.Lightning.nextPower = com.qsr.customspd.effects.Lightning.powerFor(hero.lvl / 4);
				hero.sprite.parent.addToFront(new Lightning(hero.pos, ch.pos, null));
				Fx.burst(ch.pos, 0xFFFF66, 14);
				ch.damage(punch(hero), this);
			}
			finish(hero, power, 1f);
		} else if (power == 34){
			int total = 0;
			Camera.main.shake(4f, 0.4f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])){
				if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos]) continue;
				int dmg = punch(hero);
				Fx.slash(ch.pos, 0x66FF99);
				ch.damage(dmg, this);
				total += dmg;
			}
			hero.HP = Math.min(hero.HT, hero.HP + total / 4);
			finish(hero, power, 1f);
		} else {
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell != null) aimed(hero, power, cell);
				}

				@Override
				public String prompt() {
					return Tr.t("Choose the target");
				}
			});
		}
	}

	/** usa o poder direto numa casa, sem pedir o alvo (prévia automática) */
	public void cast(Hero hero, int power, int cell){
		if (!unlocked(power) || !canPay(power)) return;
		if (power == 44) ArcherShots.leap(this, hero);
		else if (power == Besteiro.VIGILIA) Besteiro.vigil(this, hero);
		else if (!aims(power)) choose(hero, power);
		else aimed(hero, power, cell);
	}

	void finish(Hero hero, int power, float time){
		if (!Cheats.charges() && MetaForm.formOfPower(power) < 0) energy -= cost(power);
		if (hero.heroClass == HeroClass.ARCHER){
			Arrows.spend(hero);
			Besteiro.afterPower(hero);
			ArcaneBow.afterShot(hero, null);
		}
		//o banquete vale para um poder que causa dano
		Feast feast = hero.buff(Feast.class);
		if (feast != null && power != 27 && power != 30 && power != 8 && power != 9 && power != 10 && power != 26 && power != 32 && power != 33 && power != 40 && power != 41 && power != 42 && power != KNIGHT && power != SWAP && power != MIST && power != CHAIN && power != ASSAULT) feast.detach();
		if (points(Talent.RESILIENT_CORE) > 0){
			Buff.affect(hero, Barrier.class).setShield(3 * points(Talent.RESILIENT_CORE) + hero.lvl / 2);
		}
		ClassTalents.onCast(hero);
		updateQuickslot();
		hero.spendAndNext(time);
	}

	void aimed(Hero hero, int power, int cell){
		if (cell == hero.pos || !Dungeon.level.heroFOV[cell]){
			GLog.w(Tr.t("Choose a target that you can see."));
			return;
		}
		if (power == 38){
			hero.sprite.zap(cell);
			ElementalPowers.fireWall(this, hero, cell);
			finish(hero, power, 1f);
			return;
		}
		if (power == 41){
			if (StoneWall.raise(hero.pos, cell)){
				hero.sprite.zap(cell);
				finish(hero, power, 1f);
			} else GLog.w(Tr.t("There is no room for the stones."));
			return;
		}
		if (power == Besteiro.TORRE){
			Besteiro.tower(this, hero, cell);
			return;
		}
		if (power == 31 || power == 35 || power == 36 || power == 37 || power == 43){
			ArcherShots.archerShot(this, hero, power, cell);
			return;
		}
		if (power == 6 || power == 7){
			hero.sprite.zap(cell);
			if (power == 6) ElementalPowers.beam(this, hero, cell);
			else SpectralPowers.blade(this, hero, cell);
			finish(hero, power, power == 6 ? 2f : 1f);
			return;
		}

		if (power == ICE){
			hero.busy();
			ElementalPowers.iceCone(this, hero, cell, () -> finish(hero, power, 1f));
			return;
		}
		if ((power == LAVA || power == THICKET) && Dungeon.level.distance(hero.pos, cell) > 8){
			GLog.w(Tr.t("Too far away."));
			return;
		}
		if (power == THICKET){
			hero.busy();
			ElementalPowers.thicket(this, hero, cell, () -> finish(hero, power, 1f));
			return;
		}
		if (power == LAVA){
			ElementalPowers.spikes(this, hero, cell);
			finish(hero, power, 1f);
			return;
		}
		//ondas de vento (James 23/12): mesma regra dos espinhos, só na forma de ar e com energia cheia
		if (power == WIND){
			if (Dungeon.level.distance(hero.pos, cell) > 8){
				GLog.w(Tr.t("Too far away."));
				return;
			}
			if (Dungeon.level.solid[cell] && com.qsr.customspd.actors.Actor.findChar(cell) == null){
				GLog.w(Tr.t("Choose a free spot that you can see."));
				return;
			}
			if (!Cheats.charges() && (ElementalForm.current(hero) != 2 || energy < 100)){
				GLog.w(ElementalForm.current(hero) != 2 ? Tr.t("Only in air form.") : Tr.t("Needs full energy."));
				return;
			}
			hero.busy();
			ElementalPowers.wind(this, hero, cell, () -> finish(hero, power, 1f));
			return;
		}

		Char target = Actor.findChar(cell);
		if (power == SWAP){
			SummonerPowers.swap(this, hero, target);
			return;
		}
		if (target == null || target.alignment != Char.Alignment.ENEMY){
			GLog.w(Tr.t("Choose an enemy."));
			return;
		}
		if (power == FALL){
			SpectralPowers.fall(this, hero, target);
			return;
		}
		if (power == CHAIN){
			SummonerPowers.chain(this, hero, target);
			return;
		}
		if (power == ASSAULT){
			SummonerPowers.assault(this, hero, target);
			return;
		}
		if (power == 28){
			hero.sprite.zap(target.pos);
			hero.sprite.parent.addToFront(new Lightning(target.pos, hero.pos, null));
			Fx.burst(target.pos, 0x66FF99, 20);
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
			int dmg = Random.NormalIntRange(drainLo(hero), drainHi(hero));
			target.damage(dmg, this);
			hero.HP = Math.min(hero.HT, hero.HP + dmg / 2);
			hero.sprite.showStatusWithIcon(0x00FF00, "+" + dmg / 2, com.qsr.customspd.effects.FloatingText.HEALING);
			finish(hero, power, 1f);
			return;
		}
		if (power == 30){
			hero.sprite.zap(target.pos);
			Fx.ring(target.pos, 0x7733AA, 1.8f);
			Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
			for (Char ch : Hit.enemiesNear(target.pos, 1)){
				Buff.prolong(ch, com.qsr.customspd.actors.buffs.Weakness.class, 10f);
				Buff.prolong(ch, com.qsr.customspd.actors.buffs.Vulnerable.class, 10f);
			}
			finish(hero, power, 1f);
			return;
		}
		if (power == 15 || power == 20){
			hero.sprite.zap(target.pos);
			Fx.burst(target.pos, 0xFFFFAA, 25);
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			target.damage(Random.NormalIntRange(4 + hero.lvl / 2 + might(hero) / 2, 8 + hero.lvl + might(hero)), this);
			if (target.isAlive()){
				if (power == 20) Buff.prolong(target, Blindness.class, 4f);
				else Buff.prolong(target, Daze.class, 5f);
			}
			finish(hero, power, 1f);
			return;
		}
		if (power == 5){
			if (!SpectralPowers.shadowStep(hero, target)) return;
			if (Phasing.on(hero)){ //como espectro ele só aparece ao lado, sem o golpe
				finish(hero, power, 1f);
				return;
			}
		} else if (power != 2 && power != 15 && power != 20 && !Dungeon.level.adjacent(hero.pos, target.pos)){
			GLog.w(Tr.t("This power only reaches an enemy next to you."));
			return;
		}

		hero.sprite.zap(target.pos);
		if (power == 0){
			Fx.burst(target.pos, 0xFF6600, 30);
			Fx.ring(target.pos, 0xFFAA22, 1f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			target.damage(ClassEdge.strike(hero) * 2, this);
			if (target.isAlive()) Buff.affect(target, Burning.class).reignite(target);
			if (Random.Float() < 0.5f * points(Talent.LIVING_FLAMES)){
				for (Char ch : Hit.enemiesNear(target.pos, 1)){
					if (ch != target) Buff.affect(ch, Burning.class).reignite(ch);
				}
			}
		} else if (power == 1){
			for (int i = 0; i < 5 && target.isAlive(); i++){
				Fx.slash(target.pos, i % 2 == 0 ? 0xFFFFFF : 0x66CCFF);
				target.damage(Math.max(1, ClassEdge.strike(hero) * 3 / 5), this);
			}
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
		} else if (power == 2){
			com.qsr.customspd.effects.Lightning.nextPower = com.qsr.customspd.effects.Lightning.powerFor(hero.lvl / 4);
			hero.sprite.parent.addToFront(new Lightning(hero.pos, target.pos, null));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			int thunder = points(Talent.THUNDER_DOMAIN);
			for (Char ch : Hit.enemiesNear(target.pos, 3 + thunder)){
				if (!Dungeon.level.heroFOV[ch.pos]) continue;
				if (ch != target) { com.qsr.customspd.effects.Lightning.nextPower = com.qsr.customspd.effects.Lightning.powerFor(hero.lvl / 4); hero.sprite.parent.addToFront(new Lightning(target.pos, ch.pos, null)); }
				Fx.burst(ch.pos, 0xFFFF66, 12);
				ch.damage(Math.round(ClassEdge.strike(hero) * (1f + 0.15f * thunder)), this);
			}
		} else if (power == 23){
			Fx.slash(target.pos, 0xFFFFAA);
			Fx.burst(target.pos, 0xFFFFFF, 25);
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			target.damage(hero.damageRoll() + Random.NormalIntRange(5, 10 + hero.lvl) + might(hero), this);
		} else if (power == 11){
			Fx.burst(target.pos, 0xCCF4FF, 30);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			target.damage(Math.round(ClassEdge.strike(hero) * 3 / 2 * (1f + 0.2f * points(Talent.DEEP_WINTER))), this);
			if (target.isAlive()) Buff.affect(target, Frost.class, 5f + 2 * points(Talent.DEEP_WINTER));
		} else if (power == 39){
			Fx.vortex(target.pos, 0x99FFDD, 1.2f);
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
			target.damage(ClassEdge.strike(hero) * 3 / 2, this);
			if (target.isAlive()) Buff.affect(target, com.qsr.customspd.actors.buffs.Terror.class, 8f).object = hero.id();
		} else if (power == 46){
			FighterPowers.hurl(this, hero, target);
		} else if (power == 3){
			Fx.vortex(target.pos, 0xAAEEFF, 1.5f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
			push(target, hero.pos, 4);
			target.damage(ClassEdge.strike(hero) * 2, this);
			if (target.isAlive()) Buff.affect(target, Paralysis.class, 2f);
		} else {
			Fx.vortex(target.pos, 0x7733AA, 1.2f);
			target.damage(ClassEdge.strike(hero) * 2, this);
		}
		Camera.main.shake(3f, 0.25f);
		finish(hero, power, 1f);
	}

	/** casas em linha, atravessadas na frente de quem lança */
	static ArrayList<Integer> line(int from, int cell, int half){
		int w = Dungeon.level.width();
		int dx = cell % w - from % w, dy = cell / w - from / w;
		int step = Math.abs(dx) >= Math.abs(dy) ? w : 1;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = -half; i <= half; i++){
			int c = cell + i * step;
			if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c]
					&& (step == w || c / w == cell / w)) cells.add(c);
		}
		return cells;
	}


	static void holyFx(Hero hero){
		hero.sprite.operate(hero.pos);
		Fx.ring(hero.pos, 0xFFEE88, 1.2f);
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}













	/** Flecha de Gelo: o primeiro golpe depois não quebra o gelo */
	public static class FrostLock extends FlavourBuff {}

	/** Marca do Caçador: o alvo leva mais dano */
	public static class HunterMark extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }
		@Override public kotlin.Pair<Asset, Asset> icon() { return com.qsr.customspd.ui.BuffIndicator.MARK; }
		@Override public String name() { return Tr.t("Hunter's Mark"); }
		@Override public String desc() { return Tr.t("Marked by the Crossbowman: takes 30% more damage.\n\nTurns remaining: ") + dispTurns(); }
	}

	/** Contra-Ataque do Lutador: o próximo golpe corpo a corpo recebido volta para quem bateu */
	public static class Counter extends FlavourBuff {
		{ type = buffType.POSITIVE; announced = true; }
		@Override public kotlin.Pair<Asset, Asset> icon() { return com.qsr.customspd.ui.BuffIndicator.ARMOR; }
		@Override public String name() { return Tr.t("Counterattack"); }
		@Override public String desc() { return Tr.t("On guard: the next melee hit you take is blocked and returned.\n\nTurns remaining: ") + dispTurns(); }
	}

	/** chamado quando o herói leva um golpe: com o Contra-Ataque, bloqueia e devolve */
	public static int counter(Hero hero, Char enemy, int damage){
		Counter c = hero.buff(Counter.class);
		if (c == null || damage <= 0 || enemy == null || !Dungeon.level.adjacent(hero.pos, enemy.pos)) return damage;
		c.detach();
		Fists core = of(hero);
		hero.sprite.showStatus(0xFFAA33, Tr.t("Blocked!"));
		Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
		Fx.burst(enemy.pos, 0xFFAA33, 20);
		Camera.main.shake(3f, 0.25f);
		enemy.damage(Math.round(ClassEdge.strike(hero) * FighterTalents.counterMult(hero)), core != null ? core : hero);
		if (enemy.isAlive()) push(enemy, hero.pos, 1);
		return 0;
	}


	/** empurra o inimigo para longe de uma casa */
	public static void knock(Char ch, int from, int cells){
		push(ch, from, cells);
	}

	static void push(Char ch, int from, int cells){
		if (Char.hasProp(ch, Char.Property.IMMOVABLE) || Char.hasProp(ch, Char.Property.BOSS)) return;
		int w = Dungeon.level.width();
		int dx = Integer.signum(ch.pos % w - from % w);
		int dy = Integer.signum(ch.pos / w - from / w);
		for (int i = 0; i < cells; i++){
			int next = ch.pos + dx + dy * w;
			if (next == ch.pos || !Dungeon.level.passable[next] || Actor.findChar(next) != null) break;
			Actor.addDelayed(new Pushing(ch, ch.pos, next), -1);
			ch.pos = next;
			Dungeon.level.occupyCell(ch);
		}
		FighterTalents.onPush(ch);
	}







	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ENERGY, energy);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		energy = bundle.getInt(ENERGY);
	}
}
