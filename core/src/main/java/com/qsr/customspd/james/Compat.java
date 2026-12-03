package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.scrolls.Scroll;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.missiles.darts.*;
import com.qsr.customspd.journal.Catalog;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Pontes entre o código do Shattered 3.0+ (Clérigo) e a base 2.1 deste jogo:
 * listas que no Shattered vêm do diário novo, e efeitos de artefatos imitados pela Trindade.
 */
public class Compat {

	public static boolean[] notSolid(){
		boolean[] solid = Dungeon.level.solid;
		boolean[] result = new boolean[solid.length];
		for (int i = 0; i < solid.length; i++) result[i] = !solid[i];
		return result;
	}

	private static ArrayList<Class<?>> join(Class<?>[]... arrays){
		ArrayList<Class<?>> list = new ArrayList<>();
		for (Class<?>[] a : arrays) list.addAll(Arrays.asList(a));
		return list;
	}

	public static ArrayList<Class<?>> enchantments(){
		return join(Weapon.Enchantment.common, Weapon.Enchantment.uncommon, Weapon.Enchantment.rare);
	}

	public static ArrayList<Class<?>> glyphs(){
		return join(Armor.Glyph.common, Armor.Glyph.uncommon, Armor.Glyph.rare);
	}

	public static Class<?>[] rareEnchants(){ return Weapon.Enchantment.rare; }
	public static Class<?>[] rareGlyphs(){ return Armor.Glyph.rare; }

	public static ArrayList<Class<?>> wands(){ return join(Generator.Category.WAND.classes); }

	public static ArrayList<Class<?>> thrownWeapons(){
		return join(Generator.Category.MIS_T1.classes, Generator.Category.MIS_T2.classes, Generator.Category.MIS_T3.classes,
				Generator.Category.MIS_T4.classes, Generator.Category.MIS_T5.classes);
	}

	public static ArrayList<Class<?>> tippedDarts(){
		return join(new Class<?>[]{AdrenalineDart.class, BlindingDart.class, ChillingDart.class, CleansingDart.class,
				DisplacingDart.class, HealingDart.class, HolyDart.class, IncendiaryDart.class, ParalyticDart.class,
				PoisonDart.class, RotDart.class, ShockingDart.class});
	}

	public static ArrayList<Class<?>> rings(){ return join(Generator.Category.RING.classes); }

	public static ArrayList<Class<?>> artifacts(){ return join(Generator.Category.ARTIFACT.classes); }

	/** no Shattered só aparecem tipos já descobertos; aqui encantamentos e glifos valem sempre */
	@SuppressWarnings("unchecked")
	public static boolean discovered(Class<?> cls){
		if (Weapon.Enchantment.class.isAssignableFrom(cls) || Armor.Glyph.class.isAssignableFrom(cls)) return true;
		if (Item.class.isAssignableFrom(cls)) return Catalog.isSeen((Class<? extends Item>) cls);
		return true;
	}

	/** Forma Espiritual imitando o Chifre da Fartura */
	public static void hornEat(Hero hero){
		Buff.affect(hero, Hunger.class).satisfy(Hunger.HUNGRY / 3f);
		hero.spendAndNext(1f);
	}

	/** Forma Espiritual imitando o Grimório Instável: lê um pergaminho aleatório */
	public static void spellbookRead(Hero hero){
		Scroll scroll = (Scroll) Generator.randomUsingDefaults(Generator.Category.SCROLL);
		scroll.anonymize();
		Item.curUser = hero;
		Item.curItem = scroll;
		scroll.doRead();
	}
}
