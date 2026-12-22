package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Belongings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.items.EquipableItem;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Bundle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Conferência automática de TODOS os itens do jogo (roda no fim do teste dos andares).
 * Acha sozinho toda classe de item (arma, armadura, artefato, anel, varinha, tesouro...) e confere:
 * nome e descrição com texto, desenho existente, salvar e carregar, ações e equipar/desequipar.
 * Item novo entra aqui sem precisar escrever teste.
 */
public class ItemCheck {

	/** onde escrever cada linha do relatório */
	public interface Log { void line(String line); }

	public static void run(ItemCheck.Log log) {
		ArrayList<Class<?>> classes = find(log);
		if (classes.isEmpty()) {
			log.line("FALHA itens: não achei as classes do jogo");
			return;
		}
		Hero hero = Dungeon.hero;
		Belongings b = hero.belongings;
		//guarda o equipamento do herói e libera as vagas, para equipar sem abrir janela de troca
		com.qsr.customspd.items.KindOfWeapon w = b.weapon;
		com.qsr.customspd.items.armor.Armor a = b.armor;
		com.qsr.customspd.items.artifacts.Artifact art = b.artifact;
		com.qsr.customspd.items.KindofMisc misc = b.misc;
		com.qsr.customspd.items.rings.Ring ring = b.ring;
		b.weapon = null; b.armor = null; b.artifact = null; b.misc = null; b.ring = null;

		HashSet<Class<?>> generated = new HashSet<>();
		for (Generator.Category c : Generator.Category.values()) {
			if (c.classes != null) Collections.addAll(generated, c.classes);
		}

		int ok = 0, fail = 0, skipped = 0;
		ArrayList<String> loose = new ArrayList<>();
		for (Class<?> type : classes) {
			Item item;
			try {
				Constructor<?> k = type.getDeclaredConstructor();
				k.setAccessible(true);
				item = (Item) k.newInstance();
			} catch (NoSuchMethodException e) {
				skipped++;
				continue;
			} catch (Throwable e) {
				fail++;
				log.line("FALHA item " + label(type) + ": não cria (" + root(e) + ")");
				continue;
			}
			String problem = check(item, hero);
			if (problem == null) ok++;
			else {
				fail++;
				log.line("FALHA item " + label(type) + ": " + problem);
			}
			if (!generated.contains(type)) loose.add(type.getSimpleName());
		}

		b.weapon = w; b.armor = a; b.artifact = art; b.misc = misc; b.ring = ring;
		try {
			Balance.write(classes, log);
		} catch (Throwable e) {
			log.line("FALHA tabela de equilíbrio: " + root(e));
		}
		log.line("OK itens conferidos=" + ok + " falhas=" + fail + " sem_construtor=" + skipped);
		//informativo: itens que não saem no sorteio normal (podem vir de loja, missão, receita...)
		log.line("INFO itens fora do sorteio (" + loose.size() + "): " + String.join(", ", loose));
	}

	/** devolve null se o item passou, ou o problema encontrado */
	private static String check(Item item, Hero hero) {
		String step = "sortear";
		try {
			item.random();
			step = "nome";
			String name = item.name();
			if (name == null || name.trim().isEmpty() || name.contains(Messages.NO_TEXT_FOUND)) return "sem nome";
			step = "descrição";
			String info = item.info();
			if (info == null || info.contains(Messages.NO_TEXT_FOUND)) return "sem descrição";
			item.title();
			step = "desenho";
			Asset image = item.image();
			if (image == null) return "sem desenho";
			String path = Asset.getAssetFilePath(image);
			if (!Gdx.files.internal(path).exists() && !Gdx.files.local(path).exists() && !Gdx.files.absolute(path).exists()) return "desenho não existe: " + path;
			new ItemSprite().view(item).destroy();
			step = "salvar e carregar";
			Bundle bundle = new Bundle();
			bundle.put("item", item);
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			if (!Bundle.write(bundle, out)) return "não salva";
			Bundle back = Bundle.read(new ByteArrayInputStream(out.toByteArray()));
			Object loaded = back.get("item");
			if (loaded == null || loaded.getClass() != item.getClass()) return "salva mas não carrega";
			step = "ações";
			item.actions(hero);
			if (item instanceof EquipableItem) {
				EquipableItem eq = (EquipableItem) item;
				eq.cursed = false;
				step = "equipar";
				if (eq.doEquip(hero)) {
					step = "desequipar";
					eq.doUnequip(hero, false);
				}
			}
			return null;
		} catch (Throwable e) {
			return "trava ao " + step + " (" + root(e) + ")";
		}
	}

	/**
	 * Itens mudados neste branch (para a prévia): JAMES_FICHAS traz os nomes dos arquivos .java e os caminhos
	 * dos .png que mudaram, separados por vírgula. Entra o item cuja classe (ou a classe de fora) tem um desses
	 * nomes, ou cujo desenho é um desses .png.
	 */
	public static ArrayList<Item> changed(ItemCheck.Log log) {
		ArrayList<Item> out = new ArrayList<>();
		String env = System.getenv("JAMES_FICHAS");
		if (env == null || env.trim().isEmpty()) return out;
		HashSet<String> keys = new HashSet<>();
		for (String k : env.split(",")) if (!k.trim().isEmpty()) keys.add(k.trim());
		for (Class<?> type : find(log)) {
			Class<?> top = type;
			while (top.getEnclosingClass() != null) top = top.getEnclosingClass();
			boolean pick = keys.contains(type.getSimpleName()) || keys.contains(top.getSimpleName());
			Item item;
			try {
				Constructor<?> k = type.getDeclaredConstructor();
				k.setAccessible(true);
				item = (Item) k.newInstance(); //sem sortear: a prévia mostra o item limpo, sem maldição
				item.identify();
			} catch (Throwable e) {
				continue;
			}
			if (!pick) {
				try {
					String path = Asset.getAssetFilePath(item.image());
					for (String key : keys) if (key.endsWith(".png") && key.endsWith(path)) pick = true;
				} catch (Throwable ignored) {
				}
			}
			if (pick && out.size() < 30) out.add(item);
		}
		return out;
	}

	private static String label(Class<?> type) {
		String n = type.getName();
		return n.substring(n.lastIndexOf('.') + 1).replace('$', '.');
	}

	private static String root(Throwable e) {
		while (e.getCause() != null && e.getCause() != e) e = e.getCause();
		StackTraceElement[] st = e.getStackTrace();
		return e + (st.length > 0 ? " em " + st[0].getFileName() + ":" + st[0].getLineNumber() : "");
	}

	/** acha todas as classes concretas de item, lendo a pasta ou o .jar onde o jogo foi compilado */
	static ArrayList<Class<?>> find(ItemCheck.Log log) {
		ArrayList<String> names = new ArrayList<>();
		try {
			URL where = Item.class.getProtectionDomain().getCodeSource().getLocation();
			File root = new File(where.toURI());
			if (root.isDirectory()) walk(root, root, names);
			else try (JarFile jar = new JarFile(root)) {
				Enumeration<JarEntry> e = jar.entries();
				while (e.hasMoreElements()) {
					String n = e.nextElement().getName();
					if (n.endsWith(".class")) names.add(n.substring(0, n.length() - 6).replace('/', '.'));
				}
			}
		} catch (Throwable e) {
			log.line("FALHA itens: não li as classes (" + e + ")");
		}
		Collections.sort(names);
		ArrayList<Class<?>> out = new ArrayList<>();
		for (String n : names) {
			if (!n.startsWith("com.qsr.customspd.")) continue;
			if (n.matches(".*\\$\\d.*")) continue; //classes anônimas
			try {
				Class<?> c = Class.forName(n, false, Item.class.getClassLoader());
				if (!Item.class.isAssignableFrom(c)) continue;
				int m = c.getModifiers();
				if (Modifier.isAbstract(m) || c.isInterface()) continue;
				if (c.getEnclosingClass() != null && !Modifier.isStatic(m)) continue;
				out.add(c);
			} catch (Throwable ignored) {
			}
		}
		//classes-base (Ring, Artifact, ExoticPotion...) não são itens de verdade: só as que ninguém estende
		HashSet<Class<?>> parents = new HashSet<>();
		for (Class<?> c : out) parents.add(c.getSuperclass());
		for (int i = out.size() - 1; i >= 0; i--) if (parents.contains(out.get(i))) out.remove(i);
		return out;
	}

	private static void walk(File root, File dir, ArrayList<String> names) {
		File[] files = dir.listFiles();
		if (files == null) return;
		for (File f : files) {
			if (f.isDirectory()) walk(root, f, names);
			else if (f.getName().endsWith(".class")) {
				String rel = root.toURI().relativize(f.toURI()).getPath();
				names.add(rel.substring(0, rel.length() - 6).replace('/', '.'));
			}
		}
	}
}
