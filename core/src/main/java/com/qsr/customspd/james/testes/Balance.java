package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;

/**
 * Tabela de equilíbrio (gerada no teste dos andares, arquivo equilibrio.md no resultado):
 * dano, força e defesa de todas as armas, cajados e armaduras, para comparar um item novo com os outros.
 * ⚠ marca quem foge muito (30% ou mais) da mediana do mesmo grupo. ★ = item próprio do jogo do James.
 */
public class Balance {

	private static final int LVL = 3; //compara tudo no +3

	public static void write(ArrayList<Class<?>> classes, ItemCheck.Log log) {
		String dir = System.getenv("JAMES_AUTOTEST");
		if (dir == null) return;
		StringBuilder md = new StringBuilder("# Tabela de equilíbrio\n\nTudo comparado no +" + LVL
				+ ". ★ = item próprio do jogo. ⚠ = item próprio que foge 30% ou mais da mediana do grupo (só esses contam)."
				+ " · = item do Shattered fora da mediana: é o desenho original (escudos bloqueiam, a foice erra mais,"
				+ " o raio se divide, o fogo é por carga), fica só como referência.\n"
				+ "Corpo a corpo: dano por turno já multiplicado pela precisão. Arremesso: comparado dentro do mesmo tier.\n");

		HashMap<Integer, ArrayList<Row>> melee = new HashMap<>();
		HashMap<Integer, ArrayList<Row>> missiles = new HashMap<>();
		ArrayList<Row> wands = new ArrayList<>();
		HashMap<Integer, ArrayList<Row>> armor = new HashMap<>();
		int warn = 0;
		for (Class<?> c : classes) {
			Item item = make(c);
			if (item == null) continue;
			try {
				if (item instanceof MeleeWeapon) {
					MeleeWeapon m = (MeleeWeapon) item;
					float avg = (m.min(LVL) + m.max(LVL)) / 2f / m.DLY * m.ACC;
					Row r = new Row(item, avg, m.min(LVL) + "–" + m.max(LVL), m.STRReq(LVL),
							String.format(Locale.US, "%.1f", 1 / m.DLY) + " | " + String.format(Locale.US, "%.2f", m.ACC) + " | " + m.RCH);
					add(melee, m.tier, r);
				} else if (item instanceof MissileWeapon) {
					MissileWeapon m = (MissileWeapon) item;
					if (m.tier < 1) continue; //classe base, não é um item de verdade
					add(missiles, m.tier, new Row(item, (m.min(LVL) + m.max(LVL)) / 2f, m.min(LVL) + "–" + m.max(LVL), m.STRReq(LVL), "tier " + m.tier));
				} else if (item instanceof DamageWand) {
					DamageWand d = (DamageWand) item;
					wands.add(new Row(item, (d.min(LVL) + d.max(LVL)) / 2f, d.min(LVL) + "–" + d.max(LVL), 0, ""));
				} else if (item instanceof Armor) {
					Armor a = (Armor) item;
					Row r = new Row(item, (a.DRMin(LVL) + a.DRMax(LVL)) / 2f, a.DRMin(LVL) + "–" + a.DRMax(LVL), a.STRReq(LVL), "");
					add(armor, a.tier, r);
				}
			} catch (Throwable ignored) {
			}
		}

		md.append("\n## Armas corpo a corpo (dano por turno = média ÷ tempo do golpe)\n");
		for (int t : sorted(melee)) warn += table(md, "Tier " + t, melee.get(t), "Dano +" + LVL + " | Força | Golpes/turno | Precisão | Alcance", "Dano/turno");
		md.append("\n## Armas de arremesso\n");
		for (int t : sorted(missiles)) warn += table(md, "Tier " + t, missiles.get(t), "Dano +" + LVL + " | Força | Tier", "Dano médio");
		md.append("\n## Varinhas e cajados que causam dano\n");
		warn += table(md, "Todos", wands, "Dano +" + LVL + " | – | –", "Dano médio");
		md.append("\n## Armaduras\n");
		for (int t : sorted(armor)) warn += table(md, "Tier " + t, armor.get(t), "Defesa +" + LVL + " | Força | –", "Defesa média");

		Gdx.files.absolute(dir + "/equilibrio.md").writeString(md.toString(), false, "UTF-8");
		log.line("INFO tabela de equilíbrio: equilibrio.md (" + warn + " fora da curva)");
	}

	private static class Row {
		final String name;
		final boolean mine;
		final float score;
		final String main, extra;
		final int str;

		Row(Item item, float score, String main, int str, String extra) {
			this.name = item.name();
			this.mine = item.getClass().getName().contains(".james.");
			this.score = score;
			this.main = main;
			this.str = str;
			this.extra = extra;
		}
	}

	private static int table(StringBuilder md, String title, ArrayList<Row> rows, String cols, String scoreName) {
		if (rows == null || rows.isEmpty()) return 0;
		Collections.sort(rows, new java.util.Comparator<Row>() {
			@Override public int compare(Row x, Row y) { return Float.compare(y.score, x.score); }
		});
		ArrayList<Float> scores = new ArrayList<>();
		for (Row r : rows) scores.add(r.score);
		Collections.sort(scores);
		float median = scores.get(scores.size() / 2);
		int warn = 0;
		md.append("\n### ").append(title).append(" (mediana ").append(fmt(median)).append(")\n\n");
		md.append("| Item | ").append(scoreName).append(" | ").append(cols).append(" |\n");
		md.append("|---|---|");
		for (int i = cols.split("\\|").length; i > 0; i--) md.append("---|");
		md.append("\n");
		for (Row r : rows) {
			boolean off = median > 0 && Math.abs(r.score - median) / median >= 0.3f;
			if (off && r.mine) warn++;
			md.append("| ").append(r.mine ? "★ " : "").append(r.name).append(" | ").append(off ? (r.mine ? "⚠ " : "· ") : "").append(fmt(r.score))
					.append(" | ").append(r.main).append(" | ").append(r.str == 0 ? "–" : r.str).append(" | ").append(r.extra.isEmpty() ? "–" : r.extra).append(" |\n");
		}
		return warn;
	}

	private static String fmt(float f) {
		return String.format(Locale.US, "%.1f", f);
	}

	private static ArrayList<Integer> sorted(HashMap<Integer, ArrayList<Row>> map) {
		ArrayList<Integer> keys = new ArrayList<>(map.keySet());
		Collections.sort(keys);
		return keys;
	}

	private static void add(HashMap<Integer, ArrayList<Row>> map, int tier, Row r) {
		ArrayList<Row> list = map.get(tier);
		if (list == null) map.put(tier, list = new ArrayList<>());
		list.add(r);
	}

	private static Item make(Class<?> c) {
		try {
			Constructor<?> k = c.getDeclaredConstructor();
			k.setAccessible(true);
			Item item = (Item) k.newInstance();
			item.identify();
			return item;
		} catch (Throwable e) {
			return null;
		}
	}
}
