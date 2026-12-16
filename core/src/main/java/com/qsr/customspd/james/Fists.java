package com.qsr.customspd.james;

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

/** Marca o personagem Lutador e guarda a energia e os poderes dele. */
public class Fists extends Item {

	private static final String AC_USE = "USE";
	private static final String ENERGY = "energy";

	//0-8 corpo a corpo, 9-11 aliados e gelo, 12-14 arcanos, 15-24 sagrados (do Clérigo)
	private static final String[] NAMES = {"Punho de Fogo", "Rajada", "Palma do Trovão", "Chute Tornado",
			"Onda de Impacto", "Passo Sombra", "Onda Ancestral", "Lâmina Esmeralda", "Aura Suprema",
			"Invocar Aliado", "Exército", "Golpe de Gelo",
			"Chuva de Meteoros", "Buraco Negro", "Nova de Gelo",
			"Luz Guia", "Arma Sagrada", "Proteção Sagrada", "Intuição Sagrada", "Escudo de Luz",
			"Raio de Sol", "Purificar", "Resplendor", "Golpe Divino", "Imposição das Mãos",
			"Tempestade", "Pele de Pedra",
			"Erguer Mortos", "Dreno", "Explosão de Ossos", "Maldição",
			"Tiro Perfurante", "Forma Fantasma", "Pacto de Sangue", "Ceifa",
			"Flecha de Gelo", "Chuva de Flechas", "Flecha do Dragão",
			"Muro de Chamas", "Toque do Além", "Duplo Espectral", "Muralha de Pedra", "Solo Sagrado",
			"Marca do Caçador", "Salto Arcano",
			"Contra-Ataque", "Arremesso"};
	static final String[] INFO = {
			"Soco em chamas num inimigo ao lado: dano dobrado e fogo.", "Cinco golpes seguidos num inimigo ao lado.",
			"Raio que atinge o alvo e os inimigos próximos.", "Joga o inimigo ao lado para longe e paralisa.",
			"Onda ao seu redor: empurra e machuca todos perto.", "Aparece ao lado do inimigo e ataca.",
			"Feixe de energia em linha reta, dano enorme.", "Corte à distância que atinge tudo no caminho.",
			"Mais dano e velocidade por 15 turnos.", "Chama uma cópia sua que explora, luta, pega itens e muda de andar com você.", "Chama três cópias suas (cada uma com menos vida).",
			"Golpe que congela o inimigo ao lado.",
			"Meteoros caem na área escolhida.", "Puxa os inimigos para um ponto e machuca.", "Congela os inimigos à sua volta.",
			"Disparo de luz à distância que atordoa o inimigo.", "Sua arma causa dano sagrado extra por 50 turnos.",
			"Você recebe menos dano por 50 turnos.", "Revela se um item está amaldiçoado.", "Cria um escudo que absorve dano.",
			"Raio de sol à distância que cega.", "Remove os efeitos ruins de você.",
			"Todos os inimigos à vista tomam dano e ficam paralisados.", "Golpe certeiro e mais forte num inimigo ao lado.",
			"Cura você.",
			"Raios caem em todos os inimigos à vista.", "Sua pele endurece: menos dano por 30 turnos e um escudo.",
			"Ergue um esqueleto para lutar por você.", "Rouba a vida de um inimigo à vista. O dano cresce com sua arma.",
			"Um servo explode e fere todos em volta dele.", "O inimigo e quem está ao lado causam menos dano e sofrem mais.",
			"Flecha que atravessa tudo no caminho.", "Fica invisível e ganha um escudo.",
			"Cura você, fortalece os aliados e abençoa sua arma.", "Ceifa todos os inimigos à vista e devolve vida.",
			"Flecha que congela o inimigo à distância.", "Flechas caem numa área à sua escolha.",
			"Disparo em linha, enorme e em chamas.",
			"Ergue uma barreira de fogo no lugar escolhido.", "Toca o inimigo ao lado: machuca e causa medo.",
			"Cria uma cópia sua que atrai os inimigos por 12 turnos.", "Ergue pedras que bloqueiam a passagem por 10 turnos.",
			"O chão ao redor fica sagrado por 10 turnos: cura você e queima mortos-vivos e demônios.",
			"Flecha que marca o inimigo: ele leva 30% mais dano de tudo por 10 turnos.",
			"Pula 3 casas para longe do inimigo mais perto e atira nele com o dobro do dano.",
			"Fica em guarda por 6 turnos: o próximo golpe corpo a corpo que você levar é bloqueado e devolvido com o dobro do soco.",
			"Agarra o inimigo ao lado e arremessa a até 3 casas. Se ele bater numa parede ou noutro inimigo, os dois se machucam e ficam atordoados."};
	private static final int[] COSTS = {20, 30, 30, 25, 40, 30, 60, 50, 70, 40, 80, 25,
			50, 45, 40,
			15, 30, 20, 20, 25, 25, 30, 45, 30, 35,
			60, 30,
			35, 25, 40, 30,
			0, 40, 40, 60,
			0, 45, 60,
			25, 30, 40, 30, 40,
			0, 40,
			25, 45};

	private int energy = 100;

	/** poderes de cada classe, separados pela faixa de talentos (1 a 6) que os libera */
	private static int[][] tiersOf(HeroClass cls){
		switch (cls){
			case FIGHTER:     return new int[][]{{0}, {1}, {3}, {45}, {46}, {8}};
			case ARCHER:      return new int[][]{{31}, {35}, {36}, {37}, {43}, {44}};
			case SPECTRAL:    return new int[][]{{5}, {7}, {39}, {40}, {}, {}};
			case SUMMONER:    return new int[][]{{9}, {4}, {10}, {33}, {}, {}};
			case NECROMANCER: return new int[][]{{27}, {28}, {30}, {29}, {34}, {}};
			case ELEMENTAL:   return new int[][]{{38, 2}, {11, 14}, {41}, {12}, {25}, {13}};
			default:          return null;
		}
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
	 * como o Livro Sagrado do Clérigo, fora da árvore de talentos. O Elemental ainda usa talentos.
	 */
	public static boolean byLevel(HeroClass cls){
		return cls == HeroClass.ARCHER || cls == HeroClass.FIGHTER || cls == HeroClass.SPECTRAL
				|| cls == HeroClass.SUMMONER || cls == HeroClass.NECROMANCER;
	}

	/** ao subir de nível: avisa os poderes novos (o Arqueiro avisa pelo arco) */
	public static void onLevelUp(Hero hero){
		if (!byLevel(hero.heroClass) || hero.heroClass == HeroClass.ARCHER) return;
		int[][] tiers = tiersOf(hero.heroClass);
		for (int t = 1; t <= tiers.length; t++){
			if (hero.lvl != ArcaneBow.level(t)) continue;
			for (int p : tiers[t - 1]){
				GLog.p("Poder novo liberado: " + NAMES[p] + ". Toque em " + menuHost(hero) + " para usar.");
				if (hero.sprite != null) Fx.burst(hero.pos, 0xFFDD44, 20);
			}
		}
	}

	/** nome do item que abre o menu de poderes de cada personagem */
	static String menuHost(Hero hero){
		switch (hero.heroClass){
			case FIGHTER:     return "Faixa do Campeão";
			case SPECTRAL:    return "Máscara Espectral";
			case SUMMONER:    return "Sino dos Pactos";
			case NECROMANCER: return "Lanterna das Almas";
			default:          return "seu item";
		}
	}

	public static String talentDesc(int power){
		return INFO[power] + "\n\n_+1:_ Libera o poder. Ele vai para a barra de atalhos e gasta energia, que volta a cada golpe acertado.";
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

	private static HeroClass cls(){
		return Dungeon.hero == null ? HeroClass.FIGHTER : Dungeon.hero.heroClass;
	}

	static Asset icon(int power){
		Asset[] holy = {GeneralAsset.JAMES_SPELL_GUIDING_LIGHT, GeneralAsset.JAMES_SPELL_HOLY_WEAPON,
				GeneralAsset.JAMES_SPELL_HOLY_WARD, GeneralAsset.JAMES_SPELL_HOLY_INTUITION,
				GeneralAsset.JAMES_SPELL_SHIELD_OF_LIGHT, GeneralAsset.JAMES_SPELL_SUNRAY,
				GeneralAsset.JAMES_SPELL_CLEANSE, GeneralAsset.JAMES_SPELL_RADIANCE,
				GeneralAsset.JAMES_SPELL_SMITE, GeneralAsset.JAMES_SPELL_LAY_ON_HANDS};
		if (power == 43) return GeneralAsset.HERO_ICON_SNIPERS_MARK;
		if (power == 45) return GeneralAsset.JAMES_POWER_45;
		if (power == 46) return GeneralAsset.JAMES_POWER_46;
		if (power == 44) return GeneralAsset.HERO_ICON_HEROIC_LEAP;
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
			case NECROMANCER: return GeneralAsset.JAMES_BOOK_NECRO;
			case ELEMENTAL: return GeneralAsset.JAMES_BOOK_ELEMENTAL;
			default:        return image;
		}
	}

	/** bônus de dano sagrado nos golpes */
	public static class HolyWeapon extends FlavourBuff {}
	/** redução do dano recebido */
	public static class HolyWard extends FlavourBuff {}

	/** comeu com o talento Banquete: o próximo poder vem mais forte */
	public static class Feast extends com.qsr.customspd.actors.buffs.Buff {}

	private static int points(Talent talent){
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
		hero.sprite.showStatus(0x00FF00, "+" + heal);
	}

	void gain(int amount){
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
	private static int might(Hero hero){
		return Math.max(0, hero.STR() - 10);
	}

	private static int weaponLevel(Hero hero){
		Object weapon = hero.belongings.weapon;
		return weapon instanceof com.qsr.customspd.items.weapon.Weapon
				? Math.max(0, ((com.qsr.customspd.items.weapon.Weapon) weapon).buffedLvl()) : 0;
	}

	/** Luvas de Combate: cada nível soma 3 no soco, no golpe comum e em todos os poderes de soco */
	public static int gloves(Hero hero){
		Object w = hero.belongings.weapon;
		return w instanceof Weapons.CombatGloves ? 3 * Math.max(0, ((Weapons.CombatGloves) w).buffedLvl()) : 0;
	}

	/** dano do soco desarmado, cresce com o nível, a força e as luvas */
	public static int punch(Hero hero){
		int s = might(hero), g = gloves(hero);
		int dmg = Random.NormalIntRange(2 + hero.lvl + s / 2 + g, 8 + 2 * hero.lvl + s + g);
		return hero.buff(Aura.class) != null ? Math.round(dmg * 1.5f) : dmg;
	}

	/** chamado quando um golpe comum do herói acerta */
	public static void onHit(Hero hero, Char enemy){
		Fists f = of(hero);
		if (f == null) return;
		f.energy = Math.min(100, f.energy + 12);
		if (hero.heroClass == HeroClass.FIGHTER && hero.belongings.weapon() == null) Fx.burst(enemy.pos, hero.buff(Aura.class) != null ? 0xFFDD33 : 0x66CCFF, 6);
		updateQuickslot();
	}

	@Override public String name() {
		switch (cls()){
			case ARCHER:    return "Grimório Arcano";
			case SPECTRAL:  return "Alma Espectral";
			case SUMMONER:  return "Pacto do Invocador";
			case NECROMANCER: return "Livro dos Mortos";
			case ELEMENTAL: return "Núcleo Elemental";
			case CLERIC:    return "Livro Sagrado";
			default:        return "Punhos de Energia";
		}
	}
	@Override public String desc() {
		return "Abra para usar os poderes da sua classe."
				+ (Cheats.charges() ? "" : " Energia: " + energy + "/100. Cada golpe acertado recupera energia.");
	}
	@Override public String status() { return Cheats.charges() ? null : energy + "%"; }
	@Override public String actionName(String action, Hero hero) {
		return AC_USE.equals(action) ? "ABRIR" : super.actionName(action, hero);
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
	private static final int[] TIER_LEVEL = {2, 7, 13, 21, 30, 40};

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

	static boolean unlocked(int power){
		if (Dungeon.hero != null && byLevel(Dungeon.hero.heroClass))
			return Dungeon.hero.lvl >= ArcaneBow.level(tier(power));
		Talent t = Talent.ofPower(power);
		return Dungeon.hero == null || t == null || Dungeon.hero.pointsInTalent(t) > 0;
	}

	/** descrição com os números atuais, para dar para conferir */
	static String describe(int power){
		Hero hero = Dungeon.hero;
		if (hero == null) return INFO[power];
		int lvl = hero.lvl, s = might(hero), depth = Dungeon.depth;
		int lo = 2 + lvl + s / 2 + gloves(hero), hi = 8 + 2 * lvl + s + gloves(hero);
		if (hero.buff(Aura.class) != null){ lo = Math.round(lo * 1.5f); hi = Math.round(hi * 1.5f); }
		String now = null;
		switch (power){
			case 0: case 3: case 5: case 7: now = "Dano: " + lo*2 + " a " + hi*2; break;
			case 1:  now = "Dano: 5 golpes de " + Math.max(1, lo*3/5) + " a " + Math.max(1, hi*3/5); break;
			case 2:  now = "Dano: " + lo + " a " + hi; break;
			case 4: case 11: now = "Dano: " + lo*3/2 + " a " + hi*3/2; break;
			case 6:  now = "Dano: " + lo*4 + " a " + hi*4; break;
			case 45: now = "Dano devolvido: " + lo*2 + " a " + hi*2; break;
			case 46: now = "Dano: " + lo*3/2 + " a " + hi*3/2 + ", mais " + lo + " a " + hi + " se bater em algo"; break;
			case 12: now = "Dano: " + (20 + 2*depth + lvl + s); break;
			case 13: now = "Dano: " + (8 + depth + (lvl + s)/2); break;
			case 14: now = "Dano: " + (5 + depth + (lvl + s)/2); break;
			case 15: case 20: now = "Dano: " + (4 + lvl/2 + s/2) + " a " + (8 + lvl + s); break;
			case 19: now = "Escudo: " + (10 + lvl*3); break;
			case 22: now = "Dano: " + (lvl + 5 + s); break;
			case 23: now = "Dano: o da arma +" + (5 + s) + " a +" + (10 + lvl + s); break;
			case 24: now = "Cura: " + (10 + lvl*3); break;
			case 25: now = "Dano: " + lo + " a " + hi + " em cada um"; break;
			case 26: now = "Escudo: " + (10 + lvl*2); break;
			case 35: now = "Dano: " + bowLo(hero)*3/2 + " a " + bowHi(hero)*3/2 + ". Congela 6 turnos e a próxima flechada não quebra o gelo (dano extra). Quem não congela fica lento"; break;
			case 36: now = "Dano: " + bowLo(hero)*3/2 + " a " + bowHi(hero)*3/2 + " em cada um"; break;
			case 37: now = "Dano: " + bowLo(hero)*4 + " a " + bowHi(hero)*4; break;
			case 38: now = "Dano ao erguer: " + lo + " a " + hi + ", e o fogo queima quem passar"; break;
			case 39: now = "Dano: " + lo*3/2 + " a " + hi*3/2; break;
			case 40: now = "Vida da cópia: " + (15 + lvl*3); break;
			case 42: now = "Cura por turno: " + (2 + lvl/5) + ". Dano por turno: " + (4 + lvl); break;
			case 31: now = "Dano: " + bowLo(hero)*2 + " a " + bowHi(hero)*2; break;
			case 43: now = "Dano: " + bowLo(hero) + " a " + bowHi(hero) + ", e o alvo leva +30% de dano por 10 turnos"; break;
			case 44: now = "Dano: " + bowLo(hero)*2 + " a " + bowHi(hero)*2; break;
			case 32: now = "Escudo: " + (10 + lvl*2); break;
			case 33: now = "Cura: " + (10 + lvl*2); break;
			case 34: now = "Dano: " + lo*2 + " a " + hi*2 + " em cada um"; break;
			case 28: now = "Dano: " + (3 + lvl/2 + 2*weaponLevel(hero)) + " a " + (8 + lvl + 3*weaponLevel(hero)); break;
			case 29: now = "Dano: " + (10 + 2*lvl + 3*weaponLevel(hero)); break;
		}
		if (hero.heroClass == HeroClass.ARCHER){
			String text = INFO[power] + (now == null ? "" : "\n\n" + now)
					+ "\n\nGasta 1 flecha" + (COSTS[power] > 0 ? " e " + cost(power) + " de energia." : ".");
			if (!unlocked(power)) text += "\n\nO arco libera este poder no nível " + ArcaneBow.level(tier(power)) + ".";
			return text;
		}
		if (byLevel(hero.heroClass)){
			String text = INFO[power] + (now == null ? "" : "\n\n" + now)
					+ (COSTS[power] > 0 ? "\n\nGasta " + cost(power) + " de energia. Cada golpe acertado recupera energia." : "");
			if (!unlocked(power)) text += "\n\nLibera sozinho no nível " + ArcaneBow.level(tier(power)) + ".";
			return text;
		}
		String text = INFO[power] + (now == null ? "" : "\n\n" + now) + "\n\nPoder da faixa " + tier(power) + " dos talentos.";
		if (!unlocked(power)) text += "\n\nLibere gastando um ponto de talento na faixa " + tier(power) + " (nível " + unlockLevel(power) + ").";
		return text;
	}

	static String label(int power){
		if (!unlocked(power)) return NAMES[power] + (Dungeon.hero != null && byLevel(Dungeon.hero.heroClass)
				? " - nível " + ArcaneBow.level(tier(power)) : " - faixa " + tier(power));
		return NAMES[power] + (Cheats.charges() ? "" : " (" + cost(power) + ")");
	}
	static int cost(int power){
		return com.qsr.customspd.items.rings.RingOfSorcery.energy(Dungeon.hero, COSTS[power]);
	}
	public static String title(int power){ return NAMES[power]; }

	boolean canPay(int power){
		if (Cheats.charges()) return true;
		if (Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.ARCHER && Arrows.count(Dungeon.hero) < 1) return false;
		return energy >= cost(power);
	}

	public int energy(){ return energy; }

	/** dano do arco do Arqueiro (o tiro comum), base dos poderes do arco */
	static int bowDamage(Hero hero, Char target){
		com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		int dmg = bow == null ? punch(hero) : bow.damageRoll(hero);
		return boost(ArcaneBow.damage(hero, target, dmg));
	}
	private static int bowLo(Hero hero){
		com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		return bow == null ? 2 + hero.lvl : bow.min();
	}
	private static int bowHi(Hero hero){
		com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		return bow == null ? 8 + 2 * hero.lvl : bow.max();
	}

	/** poderes que pedem um alvo (inimigo ou lugar) */
	static boolean aims(int power){
		switch (power){
			case 0: case 1: case 2: case 3: case 5: case 6: case 7: case 11: case 12: case 13:
			case 15: case 20: case 23: case 28: case 30: case 31: case 35: case 36: case 37: case 38: case 39: case 41: case 43: case 46: return true;
			default: return false;
		}
	}

	/** poderes que só alcançam quem está ao lado */
	static boolean melee(int power){
		return power == 0 || power == 1 || power == 3 || power == 11 || power == 23 || power == 39 || power == 46;
	}

	void choose(final Hero hero, final int power){
		if (Phasing.blocks(hero)) return;
		//atalho antigo de um poder que foi trocado
		boolean mine = false;
		int[] own = powersOf(hero.heroClass);
		if (own != null) for (int p : own) mine |= p == power;
		if (!mine){
			GLog.w(NAMES[power] + " foi trocado. Tire o atalho e abra o livro.");
			return;
		}
		if (!unlocked(power)){
			if (byLevel(hero.heroClass)) GLog.w(NAMES[power] + " libera no nível " + ArcaneBow.level(tier(power)) + ".");
			else GLog.w(NAMES[power] + " libera com um ponto de talento na faixa " + tier(power) + ".");
			return;
		}
		if (!Cheats.charges() && hero.heroClass == HeroClass.ARCHER && Arrows.count(hero) < 1){
			GLog.w("Sem flechas. Cada poder do arco gasta uma.");
			return;
		}
		if (!Cheats.charges() && energy < cost(power)){
			GLog.w("Energia insuficiente.");
			return;
		}
		if (power == 44){
			leap(hero);
			return;
		}
		if (power == 14){
			frostNova(hero);
			finish(hero, power, 1f);
		} else if (power == 12 || power == 13){
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell == null) return;
					if (!Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell]){
						GLog.w("Escolha um lugar livre que você esteja vendo.");
						return;
					}
					hero.sprite.zap(cell);
					if (power == 12) meteors(cell);
					else blackHole(cell);
					finish(hero, power, 1f);
				}

				@Override
				public String prompt() {
					return "Escolha o alvo";
				}
			});
		} else if (power == 16){
			Buff.prolong(hero, HolyWeapon.class, 50f);
			holyFx(hero);
			GLog.p("Sua arma brilha com luz sagrada.");
			finish(hero, power, 1f);
		} else if (power == 17){
			Buff.prolong(hero, HolyWard.class, 50f);
			holyFx(hero);
			GLog.p("Uma proteção sagrada envolve você.");
			finish(hero, power, 1f);
		} else if (power == 18){
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override
				public String textPrompt() { return "Escolha um item"; }

				@Override
				public boolean itemSelectable(Item item) {
					return !item.cursedKnown && !item.isIdentified();
				}

				@Override
				public void onSelect(Item item) {
					if (item == null) return;
					item.cursedKnown = true;
					if (item.cursed) GLog.w("Este item está amaldiçoado.");
					else GLog.p("Este item não está amaldiçoado.");
					holyFx(hero);
					finish(hero, power, 1f);
				}
			});
		} else if (power == 19){
			Buff.affect(hero, Barrier.class).setShield(10 + hero.lvl * 3);
			holyFx(hero);
			finish(hero, power, 1f);
		} else if (power == 21){
			for (Buff b : hero.buffs()){
				if (b.type == Buff.buffType.NEGATIVE) b.detach();
			}
			holyFx(hero);
			finish(hero, power, 1f);
		} else if (power == 24){
			int heal = 10 + hero.lvl * 3;
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			hero.sprite.showStatus(0x00FF00, "+" + heal);
			holyFx(hero);
			finish(hero, power, 1f);
		} else if (power == 22){
			Camera.main.shake(4f, 0.5f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Fx.ring(hero.pos, 0xFFFFDD, 3f);
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])){
				if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos]) continue;
				Fx.burst(ch.pos, 0xFFFFAA, 20);
				ch.damage(hero.lvl + 5 + might(hero), this);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 3f);
			}
			finish(hero, power, 1f);
		} else if (power == 27){
			if (Servant.count(Servant.class) >= 2 + hero.lvl / 6) GLog.w("Você já tem servos demais.");
			else if (Servant.raise(new Servant(), 0)) finish(hero, power, 1f);
			else GLog.w("Não há espaço ao seu lado.");
		} else if (power == 29){
			Servant servant = null;
			for (Object mob : Dungeon.level.mobs){
				if (mob.getClass() == Servant.class) servant = (Servant) mob;
			}
			if (servant == null){
				GLog.w("Você não tem nenhum esqueleto.");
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
		} else if (power == 32){
			Buff.prolong(hero, com.qsr.customspd.actors.buffs.Invisibility.class, 10f);
			Buff.affect(hero, Barrier.class).setShield(10 + hero.lvl * 2);
			Fx.vortex(hero.pos, 0xAAEEFF, 1.5f);
			finish(hero, power, 1f);
		} else if (power == 33){
			hero.HP = Math.min(hero.HT, hero.HP + 10 + hero.lvl * 2);
			Buff.prolong(hero, HolyWeapon.class, 30f);
			for (Char ch : Dungeon.level.mobs){
				if (ch.alignment != Char.Alignment.ALLY) continue;
				ch.HP = ch.HT;
				Buff.prolong(ch, Adrenaline.class, 20f);
				Fx.burst(ch.pos, 0xFF5555, 12);
			}
			Fx.ring(hero.pos, 0xDD3333, 2f);
			finish(hero, power, 1f);
		} else if (power == 34){
			int total = 0;
			Camera.main.shake(4f, 0.4f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])){
				if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos]) continue;
				int dmg = punch(hero) * 2;
				Fx.slash(ch.pos, 0x66FF99);
				ch.damage(dmg, this);
				total += dmg;
			}
			hero.HP = Math.min(hero.HT, hero.HP + total / 4);
			finish(hero, power, 1f);
		} else if (power == 26){
			Buff.prolong(hero, HolyWard.class, 30f);
			Buff.affect(hero, Barrier.class).setShield(10 + hero.lvl * 2);
			Fx.ring(hero.pos, 0xBB9966, 1.5f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			GLog.p("Sua pele endurece como pedra.");
			finish(hero, power, 1f);
		} else if (power == 40){
			if (SpectralDouble.create(hero)) finish(hero, power, 1f);
			else GLog.w("Não há espaço ao seu lado.");
		} else if (power == 42){
			HolyGround.create(hero);
			holyFx(hero);
			finish(hero, power, 1f);
		} else if (power == 4){
			shockwave(hero);
			finish(hero, power, 1f);
		} else if (power == 8){
			aura(hero);
			finish(hero, power, 1f);
		} else if (power == 45){
			Buff.prolong(hero, Counter.class, FighterTalents.counterTurns(hero));
			Fx.ring(hero.pos, 0xFFAA33, 1.2f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
			hero.sprite.showStatus(0xFFAA33, "Em guarda");
			finish(hero, power, 1f);
		} else if (power == 9 || power == 10){
			if (summon(hero, power == 9 ? 1 : 3)) finish(hero, power, 1f);
		} else {
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell != null) aimed(hero, power, cell);
				}

				@Override
				public String prompt() {
					return "Escolha o alvo";
				}
			});
		}
	}

	/** usa o poder direto numa casa, sem pedir o alvo (prévia automática) */
	void cast(Hero hero, int power, int cell){
		if (!unlocked(power) || !canPay(power)) return;
		if (power == 44) leap(hero);
		else if (!aims(power)) choose(hero, power);
		else aimed(hero, power, cell);
	}

	private void finish(Hero hero, int power, float time){
		if (!Cheats.charges()) energy -= cost(power);
		if (hero.heroClass == HeroClass.ARCHER){
			Arrows.spend(hero);
			ArcaneBow.afterShot(hero, null);
		}
		//o banquete vale para um poder que causa dano
		Feast feast = hero.buff(Feast.class);
		if (feast != null && power != 27 && power != 30 && power != 8 && power != 9 && power != 10 && power != 26 && power != 32 && power != 33 && power != 40 && power != 41 && power != 42) feast.detach();
		if (points(Talent.RESILIENT_CORE) > 0){
			Buff.affect(hero, Barrier.class).setShield(3 * points(Talent.RESILIENT_CORE) + hero.lvl / 2);
		}
		ClassTalents.onCast(hero);
		updateQuickslot();
		hero.spendAndNext(time);
	}

	private void aimed(Hero hero, int power, int cell){
		if (cell == hero.pos || !Dungeon.level.heroFOV[cell]){
			GLog.w("Escolha um alvo que você esteja vendo.");
			return;
		}
		if (power == 38){
			hero.sprite.zap(cell);
			fireWall(hero, cell);
			finish(hero, power, 1f);
			return;
		}
		if (power == 41){
			if (StoneWall.raise(hero.pos, cell)){
				hero.sprite.zap(cell);
				finish(hero, power, 1f);
			} else GLog.w("Não há espaço para as pedras.");
			return;
		}
		if (power == 31 || power == 35 || power == 36 || power == 37 || power == 43){
			archerShot(hero, power, cell);
			return;
		}
		if (power == 6 || power == 7){
			hero.sprite.zap(cell);
			if (power == 6) beam(hero, cell);
			else blade(hero, cell);
			finish(hero, power, power == 6 ? 2f : 1f);
			return;
		}

		Char target = Actor.findChar(cell);
		if (target == null || target.alignment != Char.Alignment.ENEMY){
			GLog.w("Escolha um inimigo.");
			return;
		}
		if (power == 28){
			hero.sprite.zap(target.pos);
			hero.sprite.parent.addToFront(new Lightning(target.pos, hero.pos, null));
			Fx.burst(target.pos, 0x66FF99, 20);
			int dmg = Random.NormalIntRange(3 + hero.lvl/2 + 2*weaponLevel(hero), 8 + hero.lvl + 3*weaponLevel(hero));
			target.damage(dmg, this);
			hero.HP = Math.min(hero.HT, hero.HP + dmg / 2);
			hero.sprite.showStatus(0x00FF00, "+" + dmg / 2);
			finish(hero, power, 1f);
			return;
		}
		if (power == 30){
			hero.sprite.zap(target.pos);
			Fx.ring(target.pos, 0x7733AA, 1.8f);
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
			if (!shadowStep(hero, target)) return;
		} else if (power != 2 && power != 15 && power != 20 && !Dungeon.level.adjacent(hero.pos, target.pos)){
			GLog.w("Esse poder só alcança um inimigo ao seu lado.");
			return;
		}

		hero.sprite.zap(target.pos);
		if (power == 0){
			Fx.burst(target.pos, 0xFF6600, 30);
			Fx.ring(target.pos, 0xFFAA22, 1f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			target.damage(punch(hero) * 2, this);
			if (target.isAlive()) Buff.affect(target, Burning.class).reignite(target);
			if (Random.Float() < 0.5f * points(Talent.LIVING_FLAMES)){
				for (Char ch : Hit.enemiesNear(target.pos, 1)){
					if (ch != target) Buff.affect(ch, Burning.class).reignite(ch);
				}
			}
		} else if (power == 1){
			for (int i = 0; i < 5 && target.isAlive(); i++){
				Fx.slash(target.pos, i % 2 == 0 ? 0xFFFFFF : 0x66CCFF);
				target.damage(Math.max(1, punch(hero) * 3 / 5), this);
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
				ch.damage(Math.round(punch(hero) * (1f + 0.15f * thunder)), this);
			}
		} else if (power == 23){
			Fx.slash(target.pos, 0xFFFFAA);
			Fx.burst(target.pos, 0xFFFFFF, 25);
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			target.damage(hero.damageRoll() + Random.NormalIntRange(5, 10 + hero.lvl) + might(hero), this);
		} else if (power == 11){
			Fx.burst(target.pos, 0xCCF4FF, 30);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			target.damage(Math.round(punch(hero) * 3 / 2 * (1f + 0.2f * points(Talent.DEEP_WINTER))), this);
			if (target.isAlive()) Buff.affect(target, Frost.class, 5f + 2 * points(Talent.DEEP_WINTER));
		} else if (power == 39){
			Fx.vortex(target.pos, 0x99FFDD, 1.2f);
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
			target.damage(punch(hero) * 3 / 2, this);
			if (target.isAlive()) Buff.affect(target, com.qsr.customspd.actors.buffs.Terror.class, 8f).object = hero.id();
		} else if (power == 46){
			hurl(hero, target);
		} else if (power == 3){
			Fx.vortex(target.pos, 0xAAEEFF, 1.5f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
			push(target, hero.pos, 4);
			target.damage(punch(hero) * 2, this);
			if (target.isAlive()) Buff.affect(target, Paralysis.class, 2f);
		} else {
			Fx.vortex(target.pos, 0x7733AA, 1.2f);
			target.damage(punch(hero) * 2, this);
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

	private void fireWall(Hero hero, int cell){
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
				ch.damage(punch(hero), this);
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

	private void holyFx(Hero hero){
		hero.sprite.operate(hero.pos);
		Fx.ring(hero.pos, 0xFFEE88, 1.2f);
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}

	private void meteors(int cell){
		for (int n : PathFinder.NEIGHBOURS9){
			if (!Dungeon.level.solid[cell + n]) Fx.meteor(cell + n);
		}
		Fx.ring(cell, 0xFF8833, 2f);
		Camera.main.shake(5f, 0.6f);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		for (Char ch : Hit.enemiesNear(cell, 1)){
			Fx.burst(ch.pos, 0xFF5500, 25);
			ch.damage(20 + 2*Dungeon.depth + Dungeon.hero.lvl + might(Dungeon.hero), this);
		}
	}

	private void blackHole(int cell){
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
			if (ch.isAlive()) ch.damage(8 + Dungeon.depth + (Dungeon.hero.lvl + might(Dungeon.hero)) / 2, this);
		}
		Dungeon.observe();
	}

	private void frostNova(Hero hero){
		Fx.ring(hero.pos, 0x99EEFF, 3f);
		Fx.ring(hero.pos, 0xFFFFFF, 1.5f);
		Camera.main.shake(2f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		for (Char ch : Hit.enemiesNear(hero.pos, 3)){
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			Fx.burst(ch.pos, 0xCCF4FF, 15);
			ch.damage(Math.round((5 + Dungeon.depth + (hero.lvl + might(hero)) / 2) * (1f + 0.2f * points(Talent.DEEP_WINTER))), this);
			if (ch.isAlive()) Buff.affect(ch, Frost.class, 5f + 2 * points(Talent.DEEP_WINTER));
		}
	}

	/** cor da flecha de cada poder do arco */
	private static int arrowColor(int power){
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
	private static com.watabou.noosa.particles.Emitter.Factory arrowTrail(int power){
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
	private static Callback element(Hero hero, final MissileSprite ms, int power, final Callback onHit){
		StuckArrow.paint(ms, arrowColor(power));
		final com.watabou.noosa.particles.Emitter trail = new com.watabou.noosa.particles.Emitter();
		hero.sprite.parent.add(trail);
		trail.pos(ms);
		if (power != 31) trail.pour(arrowTrail(power), power == 37 ? 0.008f : power == 36 ? 0.05f : 0.015f);
		//Tiro Perfurante: redemoinho de luz girando em volta da flecha
		final Spiral spiral = power == 31 ? new Spiral(ms, arrowColor(power)) : null;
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
	private static class Spiral extends com.watabou.noosa.Gizmo {
		private final MissileSprite arrow;
		private final int color;
		private PointF last = null;
		private float travelled = 0;

		Spiral(MissileSprite arrow, int color){
			this.arrow = arrow;
			this.color = color;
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
					float off = 4f * (float) Math.sin(t * 0.45f + k * Math.PI);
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
	private static void fly(Hero hero, int cell, int power, Callback onHit){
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
	private void fall(final Hero hero, final int cell, final Callback landed){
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
					ch.damage(bowDamage(hero, ch) * 3 / 2, Fists.this);
				} else if (ch == null || ch != hero){
					StuckArrow.ground(parent, to.x, to.y + 4, tilt, 60, arrowColor(36));
				}
				landed.call();
			}
		});
	}

	/** os poderes do arco do Arqueiro: a flecha voa e o efeito vem quando ela chega */
	private void archerShot(final Hero hero, final int power, final int cell){
		final Char target = Actor.findChar(cell);
		if ((power == 35 || power == 43) && (target == null || target.alignment != Char.Alignment.ENEMY)){
			GLog.w("Escolha um inimigo.");
			return;
		}
		int dest = cell;
		if (power == 31 || power == 37) dest = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).collisionPos;
		fly(hero, dest, power, new Callback() {
			@Override
			public void call() {
				archerHit(hero, power, cell, target);
			}
		});
	}

	private void archerHit(Hero hero, int power, int cell, Char target){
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
			for (Char ch : hit) ch.damage(bowDamage(hero, ch) * 2, this);
			ArcaneBow.afterShot(hero, hit.isEmpty() ? null : hit.iterator().next());
			finish(hero, power, 1f);
		} else if (power == 35){
			//Flecha de Gelo: congela, e a próxima flechada não quebra o gelo
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			Fx.burst(target.pos, 0xCCF4FF, 30);
			StuckArrow.stick(hero, target, arrowColor(power));
			target.damage(bowDamage(hero, target) * 3 / 2, this);
			if (target.isAlive()){
				if (!target.isImmune(Frost.class)) Buff.affect(target, Frost.class, 6f);
				if (target.buff(Frost.class) != null) Buff.affect(target, FrostLock.class, 6f);
				else Buff.prolong(target, com.qsr.customspd.actors.buffs.Slow.class, 8f);
			}
			ArcaneBow.afterShot(hero, target);
			finish(hero, power, 1f);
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
				finish(hero, power, 1f);
				return;
			}
			hero.busy();
			final int[] left = {cells.size()};
			final Hero h = hero;
			Callback landed = new Callback() {
				@Override
				public void call() {
					if (--left[0] == 0) finish(h, 36, 1f);
				}
			};
			for (int c : cells) fall(hero, c, landed);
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
				ch.damage(bowDamage(hero, ch) * 4, this);
				if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch);
			}
			finish(hero, power, 2f);
		} else if (power == 43){
			//Marca do Caçador
			Sample.INSTANCE.play(Assets.Sounds.HIT_ARROW);
			Fx.burst(target.pos, 0xFF3344, 16);
			StuckArrow.stick(hero, target, arrowColor(power));
			target.damage(bowDamage(hero, target), this);
			if (target.isAlive()){
				Buff.prolong(target, HunterMark.class, 10f);
				if (target.sprite != null) target.sprite.showStatus(0xFF3344, "Marcado");
			}
			ArcaneBow.afterShot(hero, target);
			finish(hero, power, 1f);
		}
	}

	/** o inimigo mais longe do herói (onde a flecha que atravessa a linha para) */
	private static Char farthest(Hero hero, java.util.Collection<Char> chars){
		Char far = null;
		for (Char ch : chars){
			if (far == null || Dungeon.level.trueDistance(hero.pos, ch.pos) > Dungeon.level.trueDistance(hero.pos, far.pos)) far = ch;
		}
		return far;
	}

	/** Salto Arcano: pula para longe do inimigo mais perto e atira nele */
	private void leap(final Hero hero){
		Char near = null;
		for (Char ch : Dungeon.level.mobs){
			if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos] || ch.invisible > 0) continue;
			if (near == null || Dungeon.level.distance(hero.pos, ch.pos) < Dungeon.level.distance(hero.pos, near.pos)) near = ch;
		}
		if (near == null){
			GLog.w("Nenhum inimigo à vista.");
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
			GLog.w("Não há espaço para saltar.");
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
					finish(hero, 44, 1f);
					return;
				}
				fly(hero, enemy.pos, 44, new Callback() {
					@Override
					public void call() {
						Fx.burst(enemy.pos, 0xCC66FF, 16);
						StuckArrow.stick(hero, enemy, arrowColor(44));
						enemy.damage(bowDamage(hero, enemy) * 2, Fists.this);
						ArcaneBow.afterShot(hero, enemy);
						finish(hero, 44, 1f);
					}
				});
			}
		});
	}

	/** Flecha de Gelo: o primeiro golpe depois não quebra o gelo */
	public static class FrostLock extends FlavourBuff {}

	/** Marca do Caçador: o alvo leva mais dano */
	public static class HunterMark extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }
		@Override public kotlin.Pair<Asset, Asset> icon() { return com.qsr.customspd.ui.BuffIndicator.MARK; }
		@Override public String name() { return "Marca do Caçador"; }
		@Override public String desc() { return "Marcado pelo Arqueiro: leva 30% mais dano.\n\nTurnos restantes: " + dispTurns(); }
	}

	/** Contra-Ataque do Lutador: o próximo golpe corpo a corpo recebido volta para quem bateu */
	public static class Counter extends FlavourBuff {
		{ type = buffType.POSITIVE; announced = true; }
		@Override public kotlin.Pair<Asset, Asset> icon() { return com.qsr.customspd.ui.BuffIndicator.ARMOR; }
		@Override public String name() { return "Contra-Ataque"; }
		@Override public String desc() { return "Em guarda: o próximo golpe corpo a corpo que você levar é bloqueado e devolvido.\n\nTurnos restantes: " + dispTurns(); }
	}

	/** chamado quando o herói leva um golpe: com o Contra-Ataque, bloqueia e devolve */
	public static int counter(Hero hero, Char enemy, int damage){
		Counter c = hero.buff(Counter.class);
		if (c == null || damage <= 0 || enemy == null || !Dungeon.level.adjacent(hero.pos, enemy.pos)) return damage;
		c.detach();
		Fists core = of(hero);
		hero.sprite.showStatus(0xFFAA33, "Bloqueou!");
		Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
		Fx.burst(enemy.pos, 0xFFAA33, 20);
		Camera.main.shake(3f, 0.25f);
		enemy.damage(boost(Math.round(punch(hero) * FighterTalents.counterMult(hero))), core != null ? core : hero);
		if (enemy.isAlive()) push(enemy, hero.pos, 1);
		return 0;
	}

	/** Arremesso do Lutador: joga o inimigo longe; batendo em algo, machuca e atordoa */
	private void hurl(Hero hero, Char target){
		Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
		Camera.main.shake(4f, 0.3f);
		target.damage(punch(hero) * 3 / 2, this);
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
			target.damage(punch(hero), this);
			if (target.isAlive()) Buff.prolong(target, Paralysis.class, 2f);
			if (hit != null && hit.alignment == Char.Alignment.ENEMY){
				hit.damage(punch(hero), this);
				if (hit.isAlive()) Buff.prolong(hit, Paralysis.class, 2f);
			}
		}
	}

	/** empurra o inimigo para longe de uma casa */
	public static void knock(Char ch, int from, int cells){
		push(ch, from, cells);
	}

	private static void push(Char ch, int from, int cells){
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

	private void shockwave(Hero hero){
		Fx.ring(hero.pos, 0xFFFFFF, 2.5f);
		Fx.ring(hero.pos, 0x66CCFF, 1.5f);
		Camera.main.shake(5f, 0.4f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		for (Char ch : Hit.enemiesNear(hero.pos, 2)){
			push(ch, hero.pos, 2);
			ch.damage(punch(hero) * 3 / 2, this);
		}
		Dungeon.observe();
	}

	private boolean shadowStep(Hero hero, Char target){
		for (int n : PathFinder.NEIGHBOURS8){
			int c = target.pos + n;
			if (c == hero.pos) return true;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null){
				Fx.vortex(hero.pos, 0x7733AA, 1f);
				ScrollOfTeleportation.appear(hero, c);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
				return true;
			}
		}
		GLog.w("Não há espaço ao lado do alvo.");
		return false;
	}

	private void beam(Hero hero, int cell){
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
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) ch.damage(dmg, this);
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
	}

	private void blade(Hero hero, int cell){
		Camera.main.shake(3f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
		HashSet<Char> hit = new HashSet<>();
		for (int c : new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).path){
			if (c == hero.pos) continue;
			if (Dungeon.level.solid[c]) break;
			Fx.slash(c, 0x33FF88);
			Fx.slash(c, 0xCCFFDD);
			hit.addAll(Hit.enemiesNear(c, 1));
		}
		for (Char ch : hit){
			ch.damage(punch(hero) * 2, this);
		}
	}

	private boolean summon(Hero hero, int amount){
		int made = PactCopy.create(hero, amount);
		if (made == 0) GLog.w("Não há espaço para invocar.");
		return made > 0;
	}

	private void aura(Hero hero){
		Buff.prolong(hero, Aura.class, 15f);
		Buff.prolong(hero, Adrenaline.class, 15f);
		Fx.ring(hero.pos, 0xFFDD33, 2f);
		Fx.vortex(hero.pos, 0xFFEE88, 2f);
		Camera.main.shake(4f, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		GLog.p("Aura Suprema! Mais dano e velocidade por 15 turnos.");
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
