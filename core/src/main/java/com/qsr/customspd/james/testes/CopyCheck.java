package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.potions.PotionOfStrength;
import com.qsr.customspd.items.weapon.melee.WornShortsword;
import com.qsr.customspd.james.PactCopy;

import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * Entrega da Cópia do Pacto: enquanto ela passa os itens, o herói tem de estar ocupado. Se estiver livre, a tela
 * anda com a cópia ou aceita um toque no meio da entrega, e o jogo fecha ou perde um item.
 */
public class CopyCheck {

	private static int step = 0, frames = 0;
	private static PactCopy copy;
	private static Item sword;
	private static volatile boolean delivered, freeHero;

	/** imita um aparelho lento: segura a entrega por mais que um passo livre da cópia (0,3 s). Pública: o ItemCheck cria todo item */
	public static class Slow extends PotionOfStrength {
		@Override
		public boolean collect(Bag container) {
			freeHero = Dungeon.hero.ready;
			delivered = true;
			//com o herói livre a falha já está provada; esperar aqui só fecharia o jogo
			if (!freeHero) {
				try {
					Thread.sleep(700);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			return true; //não entra na mochila: só existe para o teste
		}
	}

	@SuppressWarnings("unchecked")
	private static ArrayList<Item> carried() throws Exception {
		Field f = PactCopy.class.getDeclaredField("carried");
		f.setAccessible(true);
		return (ArrayList<Item>) f.get(copy);
	}

	private static void result(boolean ok, String what) {
		AutoTest.log((ok ? "OK" : "FALHA") + " entrega da cópia: " + what);
		if (copy != null) {
			copy.destroy();
			if (copy.sprite != null) copy.sprite.killAndErase();
		}
		if (sword != null) Dungeon.hero.belongings.backpack.items.remove(sword);
		step = 2;
	}

	/** devolve true enquanto ainda está conferindo; chamado a cada quadro */
	static boolean frame() {
		if (step > 1) return false;
		Hero hero = Dungeon.hero;
		try {
			if (++frames > 900) {
				result(false, "não terminou");
			} else if (step == 0) {
				if (!hero.ready || hero.sprite.isMoving) return true;
				if (PactCopy.create(hero, 1) == 0) {
					result(false, "sem lugar para a cópia");
					return true;
				}
				for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy) copy = (PactCopy) m;
				sword = new WornShortsword();
				carried().add(new Slow());
				carried().add(sword);
				//algo no chão para a cópia pegar, se a tela deixar
				Dungeon.level.drop(new PotionOfStrength(), copy.pos).sprite.drop();
				step = 1;
				if (hero.handle(copy.pos)) hero.next();
			} else if (delivered && hero.ready) {
				int bag = 0;
				for (Item i : hero.belongings.backpack.items) if (i == sword) bag++;
				result(!freeHero && bag == 1 && !carried().contains(sword),
						"herói " + (freeHero ? "livre" : "ocupado") + ", espada na mochila " + bag + " vez");
			}
		} catch (Throwable e) {
			result(false, e.toString());
		}
		return true;
	}
}
