package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndTitledMessage;
import com.watabou.utils.GameSettings;

/**
 * "O que há de novo": o botão Mudanças do menu ganha um asterisco quando há novidade não vista; clicando, mostra
 * a parte mais nova do docs/CHANGELOG.md.
 * O CI copia o CHANGELOG para assets/novidades.md na hora de gerar o APK (o arquivo não fica no repositório).
 */
public class News {

	private static final String KEY = "james_news_build";
	private static final int MAX_LINES = 9, MAX_CHARS = 150;

	/** só para a prévia do teste automático: finge que há novidade não vista */
	public static boolean force = false;

	/** há novidades desta versão que a pessoa ainda não abriu? (o botão Mudanças ganha um asterisco) */
	public static boolean unseen() {
		if (latest() == null) return false;
		if (force) return true;
		int build = ShatteredPixelDungeon.platform.buildNumber();
		return build > 0 && GameSettings.getInt(KEY, 0) < build;
	}

	/** abre a janela e marca como vista (null se não há novidades no APK) */
	public static Window open() {
		Window w = window();
		if (w == null) return null;
		force = false;
		int build = ShatteredPixelDungeon.platform.buildNumber();
		if (build > 0) GameSettings.put(KEY, build);
		Game.scene().addToFront(w);
		return w;
	}

	/** a janela com as novidades, ou null se não houver CHANGELOG no APK */
	public static Window window() {
		String[] section = latest();
		if (section == null) return null;
		return new WndTitledMessage(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_NEWS)), Tr.t("What's new: ") + section[0], section[1]);
	}

	private static String[] cache;
	private static boolean loaded = false;

	/** [título, texto] da seção mais nova do CHANGELOG (lido uma vez só) */
	static String[] latest() {
		if (!loaded) {
			loaded = true;
			try {
				cache = read();
			} catch (Throwable e) {
				com.watabou.noosa.Game.reportException(e);
				cache = null;
			}
		}
		return cache;
	}

	private static String[] read() {
		FileHandle f = Gdx.files.internal("novidades.md");
		if (!f.exists()) return null;
		String title = null;
		java.util.ArrayList<String> items = new java.util.ArrayList<>();
		for (String raw : f.readString("UTF-8").split("\n")) {
			String line = raw.trim();
			if (line.startsWith("## ")) {
				if (title != null) break;
				title = clean(line.substring(3));
				continue;
			}
			if (title == null || line.isEmpty()) continue;
			if (line.startsWith("- ")) items.add(clean(line.substring(2)));
			else if (!items.isEmpty() && raw.startsWith(" ")) items.set(items.size() - 1, items.get(items.size() - 1) + " " + clean(line)); //continuação do item
			else items.add(clean(line));
		}
		if (title == null) return null;
		StringBuilder text = new StringBuilder();
		for (int i = 0; i < items.size() && i < MAX_LINES; i++) {
			String t = items.get(i);
			if (t.length() > MAX_CHARS) t = t.substring(0, MAX_CHARS - 3).trim() + "...";
			if (text.length() > 0) text.append("\n");
			text.append("- ").append(t);
		}
		if (items.size() > MAX_LINES) text.append(Tr.t("\n\n...and more."));
		return new String[]{title, text.toString()};
	}

	private static String clean(String s) {
		return s.replace("**", "").replace("`", "").replace("_", " ").trim();
	}
}
