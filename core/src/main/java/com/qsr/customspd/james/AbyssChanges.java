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
 * Tela de Mudanças: as mudanças do Abyss Pixel Dungeon, lidas de novidades.md
 * (cópia de docs/CHANGELOG.md feita pelo CI e pelo build.gradle antes de compilar).
 * Cada seção "## título" vira um botão; o texto aparece ao tocar.
 */
public class AbyssChanges {

	public static final String FILE = "novidades.md";

	static final String ORIGIN =
			"_Abyss Pixel Dungeon_ é a versão do _Rafajames_ (James).\n\n" +
			"Ele vem de uma família de jogos de código aberto:\n" +
			"_-_ _Pixel Dungeon_, de Watabou: o jogo original.\n" +
			"_-_ _Shattered Pixel Dungeon_, de Evan Debenham: a versão mais conhecida, com classes, itens e chefes refeitos.\n" +
			"_-_ _Custom Pixel Dungeon_, de QuasiStellar: o Shattered com suporte a mods.\n" +
			"_-_ _Abyss Pixel Dungeon_: este jogo, feito em cima do Custom Pixel Dungeon, com muita coisa nova e partes trazidas do Shattered mais recente.\n\n" +
			"Os créditos de todos estão na tela Sobre.";

	static final String DIFF =
			"_-_ _Masmorra muito maior_: 136 andares, com inimigos por tema que ficam mais fortes dentro de cada região, e uma aldeia.\n" +
			"_-_ _7 classes novas_: Lutador, Arqueiro, Espectral, Invocador, Elemental, Clérigo e Necromante, cada uma com suas subclasses.\n" +
			"_-_ _Elementos_: fogo, gelo, raio, água, vapor e gás que se misturam (o fogo derrete o gelo, o raio corre na água, o gelo faz escorregar).\n" +
			"_-_ _17 chefes novos_, cada um com arena própria e três fases.\n" +
			"_-_ _Armas mágicas_: Varinha do Vento, Varinha de Terra com pedras, cajados de Meteoro, Vampiro, Tempestade e Vazio, arcos novos e o Orbe dos Elementos.\n" +
			"_-_ _Do Shattered recente_: bugigangas, o Clérigo do Shattered e encantamentos e maldições novos.\n" +
			"_-_ _Progressão_: nível máximo 50 com todos os talentos, evolução de itens com fragmentos, raridades e a Chave Esqueleto.\n" +
			"_-_ _Visual_: nome, logo e tela de título novos.";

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

		ChangeInfo about = new ChangeInfo("Sobre o jogo", false, null);
		about.hardlight(Window.TITLE_COLOR);
		infos.add(about);
		about.addButton(new ChangeButton(new Image(Asset.getAssetFilePath(GeneralAsset.JAMES_AVATAR_SMALL)),
				"De onde veio", ORIGIN));
		about.addButton(new ChangeButton(new Image(Asset.getAssetFilePath(GeneralAsset.JAMES_ABYSS_ICON)),
				"O que muda", DIFF));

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
