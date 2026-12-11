package com.qsr.customspd.james;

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
 * "O que há de novo": na primeira abertura depois de atualizar, mostra a parte mais nova do docs/CHANGELOG.md.
 * O CI copia o CHANGELOG para assets/novidades.md na hora de gerar o APK (o arquivo não fica no repositório).
 */
public class News {

	private static final String KEY = "james_news_build";
	private static final int MAX_LINES = 9, MAX_CHARS = 150;

	/** chama na tela de título: mostra só uma vez por versão nova */
	public static void maybeShow() {
		if (AutoTest.active()) return;
		int build = ShatteredPixelDungeon.platform.buildNumber();
		if (build <= 0 || GameSettings.getInt(KEY, 0) >= build) return;
		GameSettings.put(KEY, build);
		Window w = window();
		if (w != null) Game.scene().addToFront(w);
	}

	/** a janela com as novidades, ou null se não houver CHANGELOG no APK */
	public static Window window() {
		String[] section = latest();
		if (section == null) return null;
		return new WndTitledMessage(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_NEWS)), "Novidades: " + section[0], section[1]);
	}

	/** [título, texto] da seção mais nova do CHANGELOG */
	static String[] latest() {
		FileHandle f = Gdx.files.internal("novidades.md");
		if (!f.exists()) return null;
		String title = null;
		StringBuilder text = new StringBuilder();
		int lines = 0;
		boolean cut = false;
		for (String raw : f.readString("UTF-8").split("\n")) {
			String line = raw.trim();
			if (line.startsWith("## ")) {
				if (title != null) break;
				title = clean(line.substring(3));
				continue;
			}
			if (title == null || line.isEmpty()) continue;
			if (raw.startsWith("  ") && !line.startsWith("-")) continue; //continuação de item longo
			if (lines >= MAX_LINES) { cut = true; continue; }
			String t = clean(line.startsWith("- ") ? line.substring(2) : line);
			if (t.length() > MAX_CHARS) t = t.substring(0, MAX_CHARS - 3).trim() + "...";
			if (text.length() > 0) text.append("\n");
			text.append("- ").append(t);
			lines++;
		}
		if (title == null) return null;
		if (cut) text.append("\n\n...e mais coisas.");
		return new String[]{title, text.toString()};
	}

	private static String clean(String s) {
		return s.replace("**", "").replace("`", "").replace("_", " ").trim();
	}
}
