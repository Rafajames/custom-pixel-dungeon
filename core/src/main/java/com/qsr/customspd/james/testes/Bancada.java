package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.AncestralArmor;
import com.qsr.customspd.james.Weapons;
import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Reflection;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Locale;

/**
 * Bancada de números (roda no fim da partida registrada): mede cada arma, armadura, arma de arremesso
 * e varinha do jogo em +0, +5 e +10, com a força que ela pede, e grava numeros.csv.
 * Arma: dano mínimo/médio/máximo, acerto, tempo do golpe e "dano por turno" (médio x acerto / tempo).
 * Armadura: defesa mínima/máxima e força pedida. Varinha: dano e cargas.
 * Também marca (linha ACHADO) itens muito fora da média do mesmo tier.
 */
public class Bancada {

	private static final int[] LEVELS = {0, 5, 10};
	private static final int ROLLS = 400;

	public static void run(String dir) {
		Hero old = Dungeon.hero;
		Hero hero = new Hero();
		Dungeon.hero = hero;
		hero.live();
		HeroClass.WARRIOR.initHero(hero);
		StringBuilder out = new StringBuilder("tipo,item,tier,nivel,forca_pedida,min,media,max,acerto,tempo,dano_por_turno,cargas,dano_por_turno_forca18\n");
		ArrayList<String[]> weaponRows = new ArrayList<>();
		try {
			for (Class<?> c : classes()) {
				Item it;
				try {
					it = (Item) Reflection.newInstance(c);
				} catch (Throwable e) {
					continue;
				}
				if (it == null) continue;
				for (int lvl : LEVELS) {
					try {
						row(hero, it, c, lvl, out, weaponRows);
					} catch (Throwable e) {
						AutoTest.log("ACHADO bancada: " + c.getSimpleName() + " +" + lvl + " deu erro: " + e);
					}
				}
			}
		} finally {
			Dungeon.hero = old;
		}
		Gdx.files.absolute(dir + "/numeros.csv").writeString(out.toString(), false, "UTF-8");
		outliers(weaponRows);
		AutoTest.log("OK bancada de números: " + (out.toString().split("\n").length - 1) + " linhas em numeros.csv");
	}

	private static LinkedHashSet<Class<?>> classes() {
		LinkedHashSet<Class<?>> set = new LinkedHashSet<>();
		Generator.Category[] cats = {Generator.Category.WEP_T1, Generator.Category.WEP_T2, Generator.Category.WEP_T3,
				Generator.Category.WEP_T4, Generator.Category.WEP_T5, Generator.Category.ARMOR,
				Generator.Category.MIS_T1, Generator.Category.MIS_T2, Generator.Category.MIS_T3,
				Generator.Category.MIS_T4, Generator.Category.MIS_T5, Generator.Category.WAND};
		for (Generator.Category cat : cats) {
			if (cat.classes == null) continue;
			for (Class<?> c : cat.classes) set.add(c);
		}
		//armas próprias dos personagens novos e o arco
		for (Class<?> c : Weapons.class.getDeclaredClasses()) {
			if (Item.class.isAssignableFrom(c) && !Modifier.isAbstract(c.getModifiers())) set.add(c);
		}
		set.add(SpiritBow.class);
		set.add(AncestralArmor.class);
		set.add(com.qsr.customspd.items.weapon.melee.MagesStaff.class);
		return set;
	}

	private static void row(Hero hero, Item it, Class<?> c, int lvl, StringBuilder out, ArrayList<String[]> weaponRows) {
		Item item = (Item) Reflection.newInstance(c);
		if (item instanceof SpiritBow) {
			for (int i = 0; i < lvl; i++) item.upgrade();
		} else {
			item.level(lvl);
		}
		if (item instanceof Wand) ((Wand) item).updateLevel();
		String name = item.name().replace(',', ' ');
		if (item instanceof KindOfWeapon) {
			KindOfWeapon w = (KindOfWeapon) item;
			int req = item instanceof Weapon ? ((Weapon) item).STRReq() : 10;
			hero.STR = Math.max(10, req);
			KindOfWeapon oldW = hero.belongings.weapon;
			hero.belongings.weapon = w;
			int min = Integer.MAX_VALUE, max = 0;
			long sum = 0;
			for (int i = 0; i < ROLLS; i++) {
				int d = w.damageRoll(hero);
				min = Math.min(min, d);
				max = Math.max(max, d);
				sum += d;
			}
			float acc = 1f, dly = 1f;
			try { acc = w.accuracyFactor(hero, null); } catch (Throwable ignored) {}
			try { dly = w.delayFactor(hero); } catch (Throwable ignored) {}
			//com força 18 (meio do jogo): as armas dos personagens novos crescem com a força
			hero.STR = Math.max(18, req);
			long sum18 = 0;
			for (int i = 0; i < ROLLS; i++) sum18 += w.damageRoll(hero);
			float acc18 = acc;
			try { acc18 = w.accuracyFactor(hero, null); } catch (Throwable ignored) {}
			float dpt18 = sum18 / (float) ROLLS * acc18 / Math.max(0.1f, dly);
			hero.belongings.weapon = oldW;
			float avg = sum / (float) ROLLS;
			float dpt = avg * acc / Math.max(0.1f, dly);
			int tier = item instanceof com.qsr.customspd.items.weapon.melee.MeleeWeapon ? ((com.qsr.customspd.items.weapon.melee.MeleeWeapon) item).tier
					: item instanceof MissileWeapon ? ((MissileWeapon) item).tier : 0;
			String type = item instanceof MissileWeapon ? "arremesso" : "arma";
			out.append(type).append(',').append(name).append(',').append(tier).append(',').append(lvl).append(',').append(req).append(',')
					.append(min).append(',').append(fmt(avg)).append(',').append(max).append(',').append(fmt(acc)).append(',')
					.append(fmt(dly)).append(',').append(fmt(dpt)).append(",,").append(fmt(dpt18)).append('\n');
			if (type.equals("arma")) weaponRows.add(new String[]{name, String.valueOf(tier), String.valueOf(lvl), fmt(dpt)});
		} else if (item instanceof Armor) {
			Armor a = (Armor) item;
			out.append("armadura,").append(name).append(',').append(a.tier).append(',').append(lvl).append(',').append(a.STRReq()).append(',')
					.append(a.DRMin(lvl)).append(',').append(fmt((a.DRMin(lvl) + a.DRMax(lvl)) / 2f)).append(',').append(a.DRMax(lvl)).append(",,,,,\n");
		} else if (item instanceof DamageWand) {
			DamageWand d = (DamageWand) item;
			out.append("varinha,").append(name).append(",,").append(lvl).append(",,").append(d.min(lvl)).append(',')
					.append(fmt((d.min(lvl) + d.max(lvl)) / 2f)).append(',').append(d.max(lvl)).append(",,,,").append(d.maxCharges).append(",\n");
		} else if (item instanceof Wand) {
			out.append("varinha,").append(name).append(",,").append(lvl).append(",,,,,,,,").append(((Wand) item).maxCharges).append(",\n");
		}
	}

	/** armas com dano por turno muito acima ou abaixo das outras do mesmo tier e nível */
	private static void outliers(ArrayList<String[]> rows) {
		for (String[] r : rows) {
			float sum = 0;
			int n = 0;
			for (String[] o : rows) {
				if (o[1].equals(r[1]) && o[2].equals(r[2])) {
					sum += Float.parseFloat(o[3]);
					n++;
				}
			}
			if (n < 3) continue;
			float mean = sum / n, v = Float.parseFloat(r[3]);
			if (v > mean * 1.35f || v < mean * 0.65f) {
				AutoTest.log("ACHADO bancada: " + r[0] + " (tier " + r[1] + " +" + r[2] + ") bate " + r[3]
						+ " por turno; a média do tier é " + fmt(mean));
			}
		}
	}

	private static String fmt(float f) {
		return String.format(Locale.ROOT, "%.2f", f);
	}
}
