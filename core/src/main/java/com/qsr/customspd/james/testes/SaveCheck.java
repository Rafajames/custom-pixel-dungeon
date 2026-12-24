package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.GamesInProgress;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.utils.FileUtils;

import java.util.Arrays;
import java.util.List;

/**
 * Sair do jogo no meio de um turno (botão Home, tela bloqueada, janela fechada) não pode perder item.
 * Roda no começo do teste automático: um turno de mentira tira um item da mochila, demora, e devolve.
 * Quem sai no meio disso tem de achar o item na gravação, ou a gravação anterior intacta.
 */
class SaveCheck {

	private static final int SHORT = 400, LONG = 3000;

	private static int step = 0, frames = 0;
	private static volatile boolean acting, done;
	private static byte[] before;
	/** itens na mochila antes do turno de mentira */
	private static int full;

	/** um turno que deixa a mochila pela metade por um tempo */
	private static class HalfDone extends Actor {
		private final int ms;

		HalfDone(int ms) {
			this.ms = ms;
			actPriority = VFX_PRIO; //age antes do herói
		}

		@Override
		protected boolean act() {
			List<Item> bag = Dungeon.hero.belongings.backpack.items;
			Item item = bag.remove(0);
			acting = true;
			try {
				Thread.sleep(ms);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			bag.add(0, item);
			Actor.remove(this);
			acting = false;
			done = true;
			return true;
		}
	}

	private static void start(int ms) {
		acting = done = false;
		full = Dungeon.hero.belongings.backpack.items.size();
		Actor.add(new HalfDone(ms));
		Dungeon.hero.next(); //passa a vez
	}

	private static byte[] file() {
		return FileUtils.getFileHandle(GamesInProgress.gameFile(GamesInProgress.curSlot)).readBytes();
	}

	private static int savedItems() throws Exception {
		return FileUtils.bundleFromFile(GamesInProgress.gameFile(GamesInProgress.curSlot))
				.getBundle("hero").getCollection("inventory").size();
	}

	/** sai do jogo pelo mesmo caminho do sistema; devolve quanto demorou */
	private static long leave() {
		long t = System.nanoTime();
		((GameScene) Game.scene()).onPause();
		return (System.nanoTime() - t) / 1_000_000L;
	}

	private static void result(boolean ok, String what) {
		AutoTest.log((ok ? "OK" : "FALHA") + " " + what);
		step++;
		frames = 0;
	}

	/** devolve true enquanto ainda está conferindo; chamado a cada quadro, com a tela entre um quadro e outro */
	static boolean frame() {
		if (step > 3) return false;
		if (++frames > 900) {
			result(false, "sair do jogo no meio do turno: a etapa " + step + " não terminou");
			return true;
		}
		try {
			int items = Dungeon.hero.belongings.backpack.items.size();
			switch (step) {
				case 0: //turno curto: a saída espera e grava tudo
					if (frames == 1) {
						before = null;
						start(SHORT);
					} else if (acting) {
						long ms = leave();
						int saved = savedItems();
						result(done && saved == full && ms < 1500, "sair no meio do turno: itens " + full + ", na gravação " + saved + ", " + ms + " ms");
					}
					break;
				case 1: //turno longo demais: desiste antes dos 4 segundos do Android e não toca na gravação
					if (frames == 1) {
						start(LONG);
					} else if (acting && before == null) {
						before = file();
						long ms = leave();
						result(acting && ms < 2500 && Arrays.equals(before, file()), "sair com turno longo: gravação anterior intacta, " + ms + " ms");
					}
					break;
				case 2: //e o jogo continua: terminado o turno, sair grava de novo
					if (!done || !Dungeon.hero.ready) break;
					leave();
					result(savedItems() == items, "sair depois do turno longo: itens " + items + ", na gravação " + savedItems());
					break;
				case 3: //animação: quem a move é a tela, então a saída não pode esperar por ela
					if (frames == 1) {
						Dungeon.hero.sprite.isMoving = true;
						Dungeon.hero.next();
					} else if (frames == 20) {
						long ms = leave();
						int saved = savedItems();
						synchronized (Dungeon.hero.sprite) {
							Dungeon.hero.sprite.isMoving = false;
							Dungeon.hero.sprite.notifyAll();
						}
						result(ms < 1000 && saved == items, "sair durante animação: itens " + items + ", na gravação " + saved + ", " + ms + " ms");
					}
					break;
			}
		} catch (Throwable e) {
			result(false, "sair do jogo no meio do turno: " + e);
		}
		return true;
	}
}
