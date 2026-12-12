package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.ui.changelist.ChangeButton;
import com.qsr.customspd.ui.changelist.ChangeInfo;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * Tela de Mudanças: as mudanças do Abyss Pixel Dungeon, lidas de changelog.md
 * (cópia de docs/CHANGELOG.md; o CI copia de novo antes de compilar).
 * Cada seção "## título" vira um botão; o texto aparece ao tocar.
 */
public class AbyssChanges {

	public static final String FILE = "changelog.md";

	public static void addAllChanges(ArrayList<ChangeInfo> infos) {
		String md;
		try {
			md = Gdx.files.internal(FILE).readString("UTF-8");
		} catch (Exception e) {
			return;
		}

		ChangeInfo head = new ChangeInfo("Abyss Pixel Dungeon", true, "");
		head.hardlight(0xB08AFF);
		infos.add(head);

		ChangeInfo group = new ChangeInfo("Mudanças", false, null);
		group.hardlight(Window.TITLE_COLOR);
		infos.add(group);

		String title = null;
		StringBuilder body = new StringBuilder();
		for (String raw : md.split("\n")) {
			String line = raw.replace("\r", "");
			if (line.startsWith("## ")) {
				if (title != null) group.addButton(button(title, body.toString()));
				title = clean(line.substring(3).trim());
				body.setLength(0);
			} else if (title != null) {
				String t = line.trim();
				if (t.isEmpty()) {
					if (body.length() > 0 && !body.toString().endsWith("\n\n")) body.append("\n");
				} else if (t.startsWith("- ") || t.startsWith("* ")) {
					if (body.length() > 0 && !body.toString().endsWith("\n")) body.append("\n");
					body.append("_-_ ").append(clean(t.substring(2)));
				} else if (t.startsWith("#")) {
					if (body.length() > 0 && !body.toString().endsWith("\n")) body.append("\n");
					body.append("_").append(clean(t.replaceAll("^#+\\s*", ""))).append("_");
				} else {
					// continuação da linha anterior
					if (body.length() > 0 && !body.toString().endsWith("\n")) body.append(" ");
					body.append(clean(t));
				}
			}
		}
		if (title != null) group.addButton(button(title, body.toString()));
	}

	/** markdown simples -> texto do jogo (_destaque_) */
	static String clean(String s) {
		return s.replace("**", "_").replace("`", "").replace("\\_", " ");
	}

	private static ChangeButton button(String title, String body) {
		return new ChangeButton(new Image(Asset.getAssetFilePath(icon(title))), title, body.trim());
	}

	private static GeneralAsset icon(String title) {
		String t = title.toLowerCase();
		if (t.contains("abyss")) return GeneralAsset.JAMES_ABYSS_ICON;
		if (t.contains("vento")) return GeneralAsset.JAMES_WAND_WIND;
		if (t.contains("terra")) return GeneralAsset.WAND_LIVING_EARTH;
		if (t.contains("cajado")) return GeneralAsset.MAGES_STAFF;
		if (t.contains("arco")) return GeneralAsset.SPIRIT_BOW;
		if (t.contains("chave")) return GeneralAsset.SKELETON_KEY;
		if (t.contains("chefe")) return GeneralAsset.BOSS_SKULL;
		if (t.contains("abertura")) return GeneralAsset.TORCH;
		if (t.contains("bugiganga")) return GeneralAsset.TRINKET_HOLDER;
		if (t.contains("talento") || t.contains("nível")) return GeneralAsset.ICON_TALENT;
		if (t.contains("pergaminho") || t.contains("poç")) return GeneralAsset.SCROLL_HOLDER;
		if (t.contains("auditoria") || t.contains("correç")) return GeneralAsset.ICON_PREFS;
		return GeneralAsset.ICON_CHANGES;
	}
}
