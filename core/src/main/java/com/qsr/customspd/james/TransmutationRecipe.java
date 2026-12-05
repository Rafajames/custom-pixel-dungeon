package com.qsr.customspd.james;

import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.Recipe;
import com.qsr.customspd.items.scrolls.ScrollOfTransmutation;
import com.qsr.customspd.items.stones.Runestone;

import java.util.ArrayList;

/** 3 pedras rúnicas (quaisquer) + 10 de energia = Pergaminho da Transmutação. */
public class TransmutationRecipe extends Recipe {

	@Override
	public boolean testIngredients(ArrayList<Item> ingredients) {
		int total = 0;
		for (Item i : ingredients) {
			if (!(i instanceof Runestone)) return false;
			total += i.quantity();
		}
		//pilhas maiores servem; o que sobra volta para a mochila
		return total >= 3;
	}

	@Override public int cost(ArrayList<Item> ingredients) { return 10; }

	@Override
	public Item brew(ArrayList<Item> ingredients) {
		if (!testIngredients(ingredients)) return null;
		int needed = 3;
		for (Item i : ingredients) {
			int used = Math.min(needed, i.quantity());
			i.quantity(i.quantity() - used);
			needed -= used;
		}
		return sampleOutput(null);
	}

	@Override
	public Item sampleOutput(ArrayList<Item> ingredients) {
		ScrollOfTransmutation s = new ScrollOfTransmutation();
		return s;
	}
}
