package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Powers;
import com.qsr.customspd.james.Scaling;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.Greataxe;
import com.qsr.customspd.items.weapon.melee.Katana;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Teste de dano (teste automático com JAMES_VITRINE=dano): monta um herói de nível 50, com armadura,
 * talentos gastos em todas as faixas liberadas e armas +15, e mede o dano dos golpes e a força
 * dos inimigos do andar em que ele estiver.
 */
public class DanoShow {

	public static final boolean ON = "dano".equals(System.getenv("JAMES_VITRINE"));

	private static final int ROLLS = 3000, LEVEL = 50, WEAPON = 15;
	/**
	 * escolhe 10 andares: os 2 mais fundos do caminho principal (o fim de verdade, não as missões
	 * que ficam no fim da lista) e 8 sorteados entre os demais
	 */
	public static ArrayList<String> pick(ArrayList<String> all) {
		if (all.size() <= 10) return all;
		ArrayList<String> deep = new ArrayList<>(all);
		java.util.Collections.sort(deep, new java.util.Comparator<String>() {
			@Override public int compare(String a, String b) { return Floors.number(b) - Floors.number(a); }
		});
		ArrayList<String> chosen = new ArrayList<>();
		chosen.add(deep.get(1));
		chosen.add(deep.get(0));
		ArrayList<String> rest = new ArrayList<>(all);
		rest.removeAll(chosen);
		java.util.Collections.shuffle(rest, new java.util.Random());
		ArrayList<String> out = new ArrayList<>(rest.subList(0, 8));
		out.addAll(chosen);
		return out;
	}

	/** chamado em cada andar escolhido, depois que o herói chega nele */
	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		if (hero == null) {
			AutoTest.log("FALHA dano: sem herói");
			return;
		}
		try {
			AutoTest.log("DANO andar " + Dungeon.levelName + " (número " + Floors.number(Dungeon.levelName) + " no caminho)");
			run(hero);
		} catch (Throwable e) {
			AutoTest.log("FALHA dano " + Dungeon.levelName + ": " + e);
		}
	}

	private static void run(Hero hero) {
		hero.lvl = LEVEL;
		hero.HT = Math.max(hero.HT, 40 + 12 * LEVEL);
		hero.HP = hero.HT;

		// armadura de tier 5 com +15 (só para o herói ficar como num jogo normal)
		Armor armor = new Armor(5);
		armor.level(WEAPON);
		hero.belongings.armor = armor;

		// subclasse Pugilista (faixa 3 e 5) e habilidade de armadura Pisão Sísmico (faixa 4)
		if (hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.NONE) {
			hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.PUGILIST;
			com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
			hero.armorAbility = new Powers.QuakeStomp();
			com.qsr.customspd.actors.hero.Talent.initArmorTalents(hero);
		}

		// talentos: gasta todos os pontos nas faixas liberadas (até o máximo de cada talento)
		StringBuilder tiers = new StringBuilder();
		for (int tier = 1; tier <= hero.talents.size(); tier++) {
			for (Talent t : new LinkedHashMap<>(hero.talents.get(tier - 1)).keySet()) {
				while (hero.talentPointsAvailable(tier) > 0 && hero.pointsInTalent(t) < t.maxPoints) {
					hero.upgradeTalent(t);
				}
			}
			tiers.append(" faixa").append(tier).append("=").append(hero.talentPointsSpent(tier));
		}
		AutoTest.log("DANO nivel " + hero.lvl + " HT " + hero.HT + " STR " + hero.STR() + " talentos:" + tiers);

		// armas +15 para medir cada golpe, com a força de agora e com força de meio e de fim de jogo
		Weapon gloves = new Weapons.CombatGloves();
		gloves.level(WEAPON);
		int str = hero.STR;
		for (int s : new int[]{10, 18, 26}) {
			hero.STR = s;
			String tag = " (força " + hero.STR() + ")";
			hero.belongings.weapon = gloves;
			AutoTest.log("DANO soco (luvas +15)" + tag + ": " + sample(hero, "soco", 0));
			measure(hero, new Weapons.IceKatana(), "Katana de Gelo +15 (inicial)" + tag);
			measure(hero, new Weapons.HunterDagger(), "Adaga de Caça +15 (inicial)" + tag);
			measure(hero, new Katana(), "katana comum +15 (achada, tier 4)" + tag);
			measure(hero, new Greataxe(), "machado grande +15 (achado, tier 5)" + tag);
			SpiritBow bow = new SpiritBow();
			for (int i = 0; i < WEAPON; i++) bow.upgrade();
			hero.belongings.weapon = bow;
			AutoTest.log("DANO arco espiritual +15" + tag + ": " + sample(hero, "arco", 2));
		}
		hero.STR = str;

		hero.belongings.weapon = gloves;
		AutoTest.log("DANO multiplicador do talento/raridade (boost de 100): " + Fists.boost(100));
		AutoTest.log("DANO escala por andares extras (" + Scaling.extra() + "): vida x" + String.format("%.2f", 1f + Scaling.HP * Scaling.extra())
			+ " dano x" + String.format("%.2f", 1f + Scaling.DMG * Scaling.extra()));

		// inimigos do andar atual
		if (Dungeon.level == null) return;
		HashMap<String, Integer> count = new HashMap<>();
		for (Mob m : Dungeon.level.mobs) {
			String n = m.name();
			count.put(n, count.getOrDefault(n, 0) + 1);
		}
		for (Mob m : Dungeon.level.mobs) {
			String n = m.name();
			if (count.get(n) == null) continue;
			int hits = 0, max = -1, min = Integer.MAX_VALUE;
			for (int i = 0; i < ROLLS; i++) {
				int d = m.damageRoll();
				min = Math.min(min, d);
				max = Math.max(max, d);
				hits++;
			}
			if (min < 0) AutoTest.log("AVISO " + n + " rola dano negativo (" + min + "): vem do próprio mod; no combate vira 0");
			AutoTest.log("INIMIGO " + n + " vida " + m.HT + " dano " + min + " a " + max
				+ " (" + count.get(n) + "x no andar, " + hits + " rolagens) escala vida x"
				+ String.format("%.2f", Scaling.hp(m)) + " dano x" + String.format("%.2f", Scaling.damage(m)));
			count.remove(n);
		}
	}

	private static void measure(Hero hero, Weapon w, String name) {
		w.level(WEAPON);
		hero.belongings.weapon = w;
		AutoTest.log("DANO " + name + ": " + sample(hero, "golpe", 1));
	}

	private static String sample(Hero hero, String name, int kind) {
		int min = Integer.MAX_VALUE, max = -1;
		long sum = 0;
		for (int i = 0; i < ROLLS; i++) {
			int d = kind == 0 ? Fists.punch(hero) : hero.damageRoll();
			if (kind == 2) d = hero.belongings.weapon.damageRoll(hero);
			min = Math.min(min, d);
			max = Math.max(max, d);
			sum += d;
		}
		return name + " min " + min + " media " + (sum / ROLLS) + " max " + max;
	}
}
