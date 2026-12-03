package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.Scroll;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.windows.WndUseItem;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

/**
 * Uso em sequência: depois de ler um pergaminho ou beber uma poção, se ainda houver outro
 * igual na mochila, a janela volta sozinha quando o herói fica livre.
 * Pergaminhos que pedem um item (melhoria, identificação...) reabrem direto a escolha do item;
 * os outros reabrem a janela do próprio item. Para parar, basta fechar a janela.
 * Não reabre com inimigos à vista.
 */
public class RepeatUse {

	private static Class<? extends Item> pending;
	private static boolean pickItem;

	/** chamado logo depois do uso; a reabertura acontece no próximo ready() do herói */
	public static void mark(Item used, boolean reopenItemPicker) {
		pending = used.getClass();
		pickItem = reopenItemPicker;
	}

	public static void cancel() {
		pending = null;
	}

	/** chamado em Hero.ready() */
	public static void onReady(final Hero hero) {
		if (pending == null) return;
		final Class<? extends Item> type = pending;
		final boolean picker = pickItem;
		pending = null;
		//com inimigo à vista não reabre nada, para não tapar a tela no meio da luta
		if (!hero.isAlive() || hero.visibleEnemies() > 0) return;

		final Item next = hero.belongings.getItem(type);
		if (next == null || next.quantity() <= 0) return;

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (!hero.isAlive() || !hero.ready) return;
				if (picker && next instanceof Scroll) {
					//lê o próximo pergaminho: já abre a escolha do item; cancelar devolve o pergaminho
					next.execute(hero, Scroll.AC_READ);
				} else {
					GameScene.show(new WndUseItem(null, next));
				}
			}
		});
	}
}
