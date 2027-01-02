package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * O menu dos ferreiros, igual em todos (James, 02/01): primeiro os assuntos próprios de cada um (missões, mina) e depois os
 * mesmos serviços: trocar itens por fragmentos, forja e juntar itens. Ferreiro novo deve abrir este menu.
 */
public class Smithy {

	private final ArrayList<String> names = new ArrayList<>();
	private final ArrayList<Runnable> actions = new ArrayList<>();

	/** um assunto só deste ferreiro */
	public Smithy add(String name, Runnable action) {
		names.add(name);
		actions.add(action);
		return this;
	}

	/** abre o menu (na linha de desenho) */
	public void open(final Hero hero, Image icon, String label, String text) {
		add(Tr.t("Trade for fragments"), () -> SalvageBench.openSelector(hero));
		add(Tr.t("Forge"), () -> Forja.open(hero));
		add(Tr.t("Merge items"), () -> Merge.open(hero));
		add(Tr.t("Nothing"), () -> { });
		GameScene.show(new WndOptions(icon, label, text, names.toArray(new String[0])) {
			@Override protected void onSelect(int index) {
				if (index >= 0) actions.get(index).run();
			}
		});
	}
}
