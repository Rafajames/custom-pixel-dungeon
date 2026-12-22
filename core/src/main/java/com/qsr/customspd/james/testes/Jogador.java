package com.qsr.customspd.james.testes;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.potions.PotionOfExperience;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.potions.PotionOfStrength;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Jogador automático da partida registrada: pega os itens que caem nos andares (com o sorteio de
 * verdade do jogo, Generator), troca de arma e armadura quando acha coisa melhor, usa anéis, varinhas,
 * armas de arremesso e Poções de Cura, e gasta as melhorias como um jogador. Ao trocar de arma ou
 * armadura leva as melhorias junto (o ferreiro faz isso):
 * na arma e na armadura que está usando (a que bate mais recebe mais).
 */
public class Jogador {

	final Hero hero;
	final HeroClass cls;
	final ArrayList<DamageWand> wands = new ArrayList<>();
	final ArrayList<Ring> rings = new ArrayList<>();
	MissileWeapon missile;
	int potions, upgrades;
	int weaponSwaps, armorSwaps, ringSwaps, cursedSkipped;
	final HashMap<String, Integer> charges = new HashMap<>();
	/** nomes das armas usadas na partida, na ordem (para o relatório) */
	final ArrayList<String> weaponsUsed = new ArrayList<>();

	Jogador(Hero hero, HeroClass cls) {
		this.hero = hero;
		this.cls = cls;
		try { Generator.fullReset(); } catch (Throwable ignored) {}
		note();
	}

	private void note() {
		String n = hero.belongings.weapon == null ? "nenhuma" : ((Item) hero.belongings.weapon).name();
		if (weaponsUsed.isEmpty() || !weaponsUsed.get(weaponsUsed.size() - 1).equals(n)) weaponsUsed.add(n);
	}

	// ---------- itens ----------

	/** itens do chão de um andar: 3 ou 4 nos andares comuns, 1 nos de chefe */
	void loot(boolean boss) {
		int count = boss ? 1 : 3 + Random.Int(2);
		for (int i = 0; i < count; i++) take(Generator.random());
	}

	/** inimigo morto: às vezes deixa um item */
	void drop() {
		if (Random.Float() < 0.15f) take(Generator.random());
	}

	void take(Item it) {
		if (it == null) return;
		try {
			it.identify();
		} catch (Throwable ignored) {}
		if (it.cursed || it.level() < 0) {
			cursedSkipped++;
			return;
		}
		if (it instanceof ScrollOfUpgrade) { for (int i = 0; i < it.quantity(); i++) upgrade(); return; }
		if (it instanceof PotionOfStrength) { hero.STR += it.quantity(); return; }
		if (it instanceof PotionOfHealing) { potions += it.quantity(); return; }
		if (it instanceof PotionOfExperience) { hero.earnExp(hero.maxExp(), PotionOfExperience.class); return; }
		if (it instanceof MeleeWeapon) { offerWeapon((KindOfWeapon) it); return; }
		if (it instanceof Armor) { offerArmor((Armor) it); return; }
		if (it instanceof MissileWeapon) {
			MissileWeapon m = (MissileWeapon) it;
			if (missile == null || missile.quantity() <= 0 || avg(m) * m.quantity() > avg(missile) * missile.quantity()) missile = m;
			return;
		}
		if (it instanceof DamageWand) {
			wands.add((DamageWand) it);
			//fica com as 3 varinhas que mais machucam
			java.util.Collections.sort(wands, new java.util.Comparator<DamageWand>() {
				@Override public int compare(DamageWand a, DamageWand b) { return wandPower(b) - wandPower(a); }
			});
			while (wands.size() > 3) wands.remove(wands.size() - 1);
			return;
		}
		if (it instanceof Ring) offerRing((Ring) it);
	}

	/** melhoria: vai para o que mais ajuda agora (arma se ela bate pouco perto da vida do herói, senão armadura) */
	void upgrade() {
		upgrades++;
		Item w = hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
		Armor a = hero.belongings.armor;
		boolean toWeapon = a == null || (w != null && w.level() <= a.level());
		if (toWeapon && w != null) w.upgrade();
		else if (a != null) a.upgrade();
		else if (w != null) w.upgrade();
	}

	private static int avg(MissileWeapon m) {
		return (m.min() + m.max()) / 2;
	}

	private static int wandPower(DamageWand w) {
		return w.min(w.level()) + w.max(w.level());
	}

	/** golpe médio x acerto / tempo do golpe, com a força de agora */
	float weaponScore(KindOfWeapon w) {
		KindOfWeapon old = hero.belongings.weapon;
		hero.belongings.weapon = w;
		float sum = 0;
		try {
			for (int i = 0; i < 40; i++) sum += hero.damageRoll();
		} catch (Throwable e) {
			sum = 0;
		}
		float acc = 1f, dly = 1f;
		try { acc = w.accuracyFactor(hero, null); } catch (Throwable ignored) {}
		try { dly = Math.max(0.2f, w.delayFactor(hero)); } catch (Throwable ignored) {}
		hero.belongings.weapon = old;
		return sum / 40f * acc / dly;
	}

	/**
	 * troca de arma como um jogador: compara a arma achada com as mesmas melhorias da atual
	 * (o ferreiro passa as melhorias de um item para outro) e troca se bater mais
	 */
	void offerWeapon(KindOfWeapon w) {
		KindOfWeapon now = hero.belongings.weapon;
		if (now == null) {
			hero.belongings.weapon = w;
			note();
			return;
		}
		int keep = ((Item) now).level();
		int own = ((Item) w).level();
		setLevel((Item) w, Math.max(own, keep));
		if (weaponScore(w) > weaponScore(now) * 1.1f) {
			hero.belongings.weapon = w;
			weaponSwaps++;
			note();
		} else {
			setLevel((Item) w, own);
		}
	}

	private static void setLevel(Item it, int lvl) {
		if (it instanceof SpiritBow) {
			while (it.level() < lvl) it.upgrade();
		} else {
			it.level(lvl);
		}
	}

	/** quem tem arco espiritual compara o arco com a arma da mão a cada andar */
	void checkBow() {
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		if (bow != null && hero.belongings.weapon != bow) offerWeapon(bow);
	}

	float armorScore(Armor a) {
		Armor old = hero.belongings.armor;
		hero.belongings.armor = a;
		float sum = 0;
		try {
			for (int i = 0; i < 40; i++) sum += hero.drRoll();
		} catch (Throwable ignored) {}
		hero.belongings.armor = old;
		int lack = Math.max(0, a.STRReq() - hero.STR());
		return sum / 40f - 2f * lack;
	}

	void offerArmor(Armor a) {
		Armor now = hero.belongings.armor;
		int own = a.level();
		if (now != null) a.level(Math.max(own, now.level()));
		if (now == null || armorScore(a) > armorScore(now) + 0.5f) {
			hero.belongings.armor = a;
			armorSwaps++;
		} else {
			a.level(own);
		}
	}

	private float ringValue(Ring r) {
		String n = r.getClass().getSimpleName();
		boolean bow = hero.belongings.weapon instanceof SpiritBow;
		float w;
		switch (n) {
			case "RingOfForce": w = bow ? 0.5f : 3f; break;
			case "RingOfFuror": w = 3f; break;
			case "RingOfSharpshooting": w = bow ? 3f : 0.8f; break;
			case "RingOfAccuracy": case "RingOfEvasion": case "RingOfTenacity": w = 2.5f; break;
			case "RingOfMight": w = 2f; break;
			case "RingOfElements": w = 1.5f; break;
			case "RingOfArcana": case "RingOfEnergy": w = wands.isEmpty() ? 0.3f : 1.2f; break;
			default: w = 0.3f;
		}
		return w * (1 + Math.max(0, r.level()));
	}

	void offerRing(Ring r) {
		rings.add(r);
		java.util.Collections.sort(rings, new java.util.Comparator<Ring>() {
			@Override public int compare(Ring a, Ring b) { return Float.compare(ringValue(b), ringValue(a)); }
		});
		while (rings.size() > 2) rings.remove(rings.size() - 1);
		if (rings.contains(r)) {
			ringSwaps++;
			wearRings();
		}
	}

	void wearRings() {
		for (Buff b : new ArrayList<>(hero.buffs())) if (b instanceof Ring.RingBuff) b.detach();
		hero.belongings.ring = rings.size() > 0 ? rings.get(0) : null;
		hero.belongings.misc = rings.size() > 1 ? rings.get(1) : null;
		for (Ring r : rings) {
			try { r.activate(hero); } catch (Throwable ignored) {}
		}
	}

	// ---------- no começo de cada andar ----------

	/** as varinhas recarregam enquanto o herói anda pelo andar */
	void recharge(int number) {
		charges.clear();
		for (DamageWand w : wands) {
			w.updateLevel();
			charges.put(w.getClass().getName() + "@" + System.identityHashCode(w), w.maxCharges);
		}
	}

	// ---------- na luta ----------

	/**
	 * enquanto o inimigo se aproxima (2 ações) e, nos chefes, sempre que houver: usa varinha ou arma de arremesso.
	 * Devolve true se usou alguma coisa (a vez do herói acabou).
	 */
	boolean ranged(Mob m, int approach, boolean boss) {
		if (approach >= 2 && !boss) return false;
		for (DamageWand w : wands) {
			String key = w.getClass().getName() + "@" + System.identityHashCode(w);
			Integer c = charges.get(key);
			if (c == null || c <= 0) continue;
			charges.put(key, c - 1);
			m.damage(w.damageRoll(w.level()), w);
			return true;
		}
		if (approach < 2 && missile != null && missile.quantity() > 0) {
			if (Char.hit(hero, m, false)) {
				int dmg = Math.max(0, missile.damageRoll(hero) - m.drRoll());
				m.damage(dmg, missile);
			}
			if (Random.Int(4) == 0) missile.quantity(missile.quantity() - 1);
			return true;
		}
		return false;
	}

	/** bebe Poção de Cura abaixo de 30% da vida */
	boolean heal() {
		if (potions > 0 && hero.HP < hero.HT * 0.3f) {
			potions--;
			hero.HP = Math.min(hero.HT, hero.HP + Math.round(hero.HT * 0.8f + 14));
			return true;
		}
		return false;
	}

	String build() {
		StringBuilder b = new StringBuilder();
		Item w = hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
		b.append(w == null ? "-" : w.name() + " +" + w.level());
		b.append(" | ").append(hero.belongings.armor == null ? "-" : hero.belongings.armor.name() + " +" + hero.belongings.armor.level());
		for (Ring r : rings) b.append(" | ").append(r.name()).append(" +").append(r.level());
		for (DamageWand d : wands) b.append(" | ").append(d.name()).append(" +").append(d.level());
		if (missile != null && missile.quantity() > 0) b.append(" | ").append(missile.name()).append(" x").append(missile.quantity());
		return b.toString().replace(',', ' ');
	}

	static String staffName(Item w) {
		return w instanceof MagesStaff ? "cajado" : "";
	}

	/** resumo das escolhas */
	Map<String, Integer> counts() {
		HashMap<String, Integer> m = new HashMap<>();
		m.put("trocas_de_arma", weaponSwaps);
		m.put("trocas_de_armadura", armorSwaps);
		m.put("aneis_trocados", ringSwaps);
		m.put("itens_amaldicoados_largados", cursedSkipped);
		m.put("melhorias", upgrades);
		return m;
	}
}
