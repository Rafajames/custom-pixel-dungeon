package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.badlogic.gdx.Gdx;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.ui.changelist.ChangeButton;
import com.qsr.customspd.ui.changelist.ChangeInfo;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * Tela de Mudanças: as mudanças do Abyss Pixel Dungeon, lidas de novidades.md
 * (cópia de docs/CHANGELOG.md feita pelo CI e pelo build.gradle antes de compilar).
 * Cada seção "## título" vira um botão; o texto aparece ao tocar.
 */
public class AbyssChanges {

	public static final String FILE = "novidades.md";

	static final String ORIGIN =
			Tr.n("_Abyss Pixel Dungeon_ is _Rafajames_' (James) version.\n\nIt comes from a family of open source games:\n_-_ _Pixel Dungeon_, by Watabou: the original game.\n_-_ _Shattered Pixel Dungeon_, by Evan Debenham: the best known version, with reworked classes, items and bosses.\n_-_ _Custom Pixel Dungeon_, by QuasiStellar: Shattered with mod support.\n_-_ _Abyss Pixel Dungeon_: this game, built on top of Custom Pixel Dungeon, with a lot of new content and parts brought from the latest Shattered.\n\nEveryone's credits are on the About screen.");

	static final String DIFF =
			Tr.n("_-_ _A much bigger dungeon_: 136 floors, with themed enemies that grow stronger within each region, and a village.\n_-_ _6 new classes_: Fighter, Crossbowman, Spectral, Summoner, Druid and Cleric, each with its own subclasses.\n_-_ _Elements_: fire, ice, lightning, water, steam and gas that mix together (fire melts ice, lightning runs through water, ice makes you slip).\n_-_ _17 new bosses_, each with its own arena and three phases.\n_-_ _Magic weapons_: Wand of Wind, Wand of Earth with rocks, Wands of Meteors, Storms and the Void, the Vampiric Wand, new bows and the Orb of Elements.\n_-_ _From recent Shattered_: trinkets, the Shattered Cleric and new enchantments and curses.\n_-_ _Progression_: maximum level 50 with every talent, item evolution with fragments, rarities and the Bone Key.\n_-_ _Visuals_: new name, logo and title screen.");

	public static void addAllChanges(ArrayList<ChangeInfo> infos) {
		String md;
		try {
			md = Gdx.files.internal(FILE).readString("UTF-8");
		} catch (Exception e) {
			com.watabou.noosa.Game.reportException(e);
			return;
		}

		ChangeInfo head = new ChangeInfo("Abyss Pixel Dungeon", true, "");
		head.hardlight(0xB08AFF);
		infos.add(head);

		ChangeInfo about = new ChangeInfo(Tr.t("About the game"), false, null);
		about.hardlight(Window.TITLE_COLOR);
		about.named = true;
		infos.add(about);
		about.addButton(new ChangeButton(new Image(Asset.getAssetFilePath(GeneralAsset.JAMES_AVATAR_SMALL)),
				Tr.t("Where it came from"), Tr.t(ORIGIN)));
		about.addButton(new ChangeButton(new Image(Asset.getAssetFilePath(GeneralAsset.JAMES_ABYSS_ICON)),
				Tr.t("What's different"), Tr.t(DIFF)));

		ChangeInfo group = new ChangeInfo(Tr.t("Changes"), false, null);
		group.hardlight(Window.TITLE_COLOR);
		group.named = true;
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
