package com.qsr.customspd.james;

import com.qsr.customspd.items.Item;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

/** Raridade de cajados e arcos: 0 comum, 1 raro (+15%), 2 épico (+30%), 3 lendário (+50%). */
public class Rarity {

	private static final float[] BONUS = {1f, 1.35f, 1.75f, 2.5f};
	private static final String[] NAMES = {"Comum", "Raro", "Épico", "Lendário"};
	private static final int[] COLORS = {0xFFFFFF, 0x3388FF, 0xAA44FF, 0xFFBB22};

	public static int roll() {
		int n = Random.Int(100);
		return n < 60 ? 0 : n < 85 ? 1 : n < 96 ? 2 : 3;
	}

	public static int apply(Item item, int value) {
		return Math.round(value * mult(item));
	}

	/** multiplicador de dano da raridade; o Grande Cajado ganha 10% a mais */
	public static float mult(Item item) {
		float m = BONUS[item.rarity];
		return item instanceof GreatStaff && item.rarity > 0 ? m * 1.1f : m;
	}

	public static String nameOf(int rarity) {
		return NAMES[rarity];
	}

	public static String title(Item item, String name) {
		return item.rarity == 0 ? name : name + " [" + NAMES[item.rarity] + "]";
	}

	public static ItemSprite.Glowing glow(Item item) {
		return item.rarity == 0 ? null : new ItemSprite.Glowing(COLORS[item.rarity]);
	}

	public static String info(Item item) {
		if (item.rarity == 0) return "";
		String text = "\n\nRaridade " + NAMES[item.rarity] + ": +" + Math.round((BONUS[item.rarity] - 1) * 100) + "% de dano";
		if (item instanceof Bows.Base) {
			if (item.rarity >= 2) text += " e " + (item.rarity == 2 ? 15 : 30) + "% de chance de ricochetear";
		} else {
			text += ", " + item.rarity + " carga(s) a mais";
			if (item.rarity >= 2) text += " e " + (item.rarity == 2 ? 15 : 30) + "% de chance de não gastar carga";
		}
		return text + ".";
	}

	/** épico e lendário: às vezes o efeito extra acontece */
	public static boolean proc(Item item) {
		return item.rarity >= 2 && Random.Int(100) < (item.rarity == 2 ? 15 : 30);
	}
}
