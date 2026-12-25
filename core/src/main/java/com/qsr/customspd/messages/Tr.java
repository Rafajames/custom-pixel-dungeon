package com.qsr.customspd.messages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.PropertiesUtils;

import java.io.IOException;
import java.io.Reader;

/**
 * Textos próprios deste jogo (tudo que não veio do Shattered).
 *
 * O código guarda o texto em INGLÊS e a tradução fica em assets/messages/custom/custom_pt.properties,
 * com o próprio texto em inglês como chave. Sem tradução, aparece o inglês.
 *
 * - Tr.t("Choose an enemy."): mostra o texto no idioma escolhido.
 * - Tr.n("Fire Fist"): só marca o texto (tabelas static, que são criadas uma vez só); quem mostra chama
 *   Tr.t(TABELA[i]). Assim trocar o idioma no meio do jogo também troca as tabelas.
 * - "Texto##algo": o que vem depois de ## não aparece; separa textos iguais em inglês e diferentes em português.
 *
 * tools/idiomas.py (roda no scripts/check.sh) acusa texto sem tradução ou em português solto no código.
 */
public class Tr {

	private static final ObjectMap<String, String> table = new ObjectMap<>();
	private static Languages loaded = null;

	/** marca o texto para tradução sem traduzir agora */
	public static String n(String english) {
		return english;
	}

	/** o texto no idioma escolhido */
	public static String t(String english) {
		if (english == null || english.isEmpty()) return english;
		load();
		String text;
		synchronized (table) {
			text = table.get(english);
		}
		if (text != null) return text;
		int mark = english.indexOf("##");
		return mark < 0 ? english : english.substring(0, mark);
	}

	/** a tabela inteira no idioma escolhido */
	public static String[] all(String... english) {
		String[] out = new String[english.length];
		for (int i = 0; i < english.length; i++) out[i] = t(english[i]);
		return out;
	}

	/** o texto no idioma escolhido, com %s, %d etc. preenchidos */
	public static String t(String english, Object... args) {
		return Messages.format(t(english), args);
	}

	/** número com casas depois da vírgula: 2,5 em português e 2.5 em inglês */
	public static String num(float value, int digits) {
		String text = String.format(java.util.Locale.ROOT, "%." + digits + "f", value);
		return Messages.lang() == Languages.PORTUGUESE ? text.replace('.', ',') : text;
	}

	private static void load() {
		if (Gdx.files == null) return; //testes sem o jogo aberto: fica em inglês
		Languages lang = Messages.lang();
		if (lang == null || lang == loaded) return;
		synchronized (table) {
			if (lang == loaded) return;
			table.clear();
			FileHandle file = Gdx.files.internal("messages/custom/custom_" + lang.code() + ".properties");
			if (lang != Languages.ENGLISH && file.exists()) {
				try (Reader reader = file.reader("UTF-8")) {
					PropertiesUtils.load(table, reader);
				} catch (IOException e) {
					com.watabou.noosa.Game.reportException(e);
				}
			}
			loaded = lang;
		}
	}
}
