package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.mobs.Mimic;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.journal.Creatures;
import com.qsr.customspd.journal.Notes;
import com.qsr.customspd.levels.traps.Trap;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.ui.ScrollingListPane;
import com.qsr.customspd.windows.WndOptions;
import com.qsr.customspd.windows.WndTextInput;
import com.qsr.customspd.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

/** as páginas de inimigos, plantas e armadilhas do diário, e as anotações do jogador */
public class CreatureList {

	private static final String HIDDEN = "???";
	private static final int ICON = 16;

	public static void fill(ScrollingListPane list, int kind) {
		for (Creatures.Group group : Creatures.GROUPS) {
			if (group.kind != kind) continue;
			java.util.List<Class<?>> all = Creatures.list(group);
			if (all.isEmpty()) continue;
			int seen = 0;
			for (Class<?> c : all) if (Creatures.isSeen(c)) seen++;
			list.addTitle(Tr.t(group.title) + " (" + seen + "/" + all.size() + ")");
			for (Class<?> c : all) {
				ScrollingListPane.ListItem item = item(c);
				if (item != null) list.addItem(item);
			}
		}
	}

	/** para o teste: null = a criatura aparece certa no diário */
	public static String problem(Class<?> type) {
		try {
			if (!Mob.class.isAssignableFrom(type)) return item(type) == null ? "closed" : null;
			Mob mob = (Mob) Reflection.newInstance(type);
			mob.sprite().idle();
			return mob.name().isEmpty() || mob.description().startsWith("!!!") || mob.name().startsWith("!!!") ? "no text" : null;
		} catch (Throwable e) {
			return e.toString();
		}
	}

	private static ScrollingListPane.ListItem item(Class<?> type) {
		final boolean seen = Creatures.isSeen(type);
		final Image icon;
		final String name, about;
		final int times = Creatures.times(type);
		try {
			if (Mob.class.isAssignableFrom(type)) {
				Mob mob = (Mob) Reflection.newInstance(type);
				if (mob instanceof Mimic) mob.alignment = Char.Alignment.ENEMY;
				CharSprite sprite = mob.sprite();
				sprite.idle();
				icon = crop(new Image(sprite));
				name = mob.name();
				about = !seen ? "" : mob.description() + (times == 0 ? "" : "\n\n" + Tr.t("Times you defeated it: %d.", times));
			} else if (Plant.class.isAssignableFrom(type)) {
				Plant plant = (Plant) Reflection.newInstance(type);
				icon = terrain(plant.image + 7*16);
				name = plant.name();
				about = !seen ? "" : plant.desc() + (times == 0 ? "" : "\n\n" + Tr.t("Times it was stepped on: %d.", times));
			} else {
				Trap trap = (Trap) Reflection.newInstance(type);
				icon = terrain(trap.color + trap.shape*16);
				name = trap.name();
				about = !seen ? "" : trap.desc() + (times == 0 ? "" : "\n\n" + Tr.t("Times it was triggered: %d.", times));
			}
		} catch (Throwable e) {
			return null; //criatura que só existe dentro da luta dela
		}
		if (!seen) icon.lightness(0f);
		ScrollingListPane.ListItem item = new ScrollingListPane.ListItem(icon, null, seen ? Messages.titleCase(name) : HIDDEN) {
			@Override
			public boolean onClick(float x, float y) {
				if (!seen || !inside(x, y)) return false;
				GameScene.show(new WndTitledMessage(new Image(icon), Messages.titleCase(name), about));
				return true;
			}
		};
		if (!seen) item.hardlight(0x999999);
		return item;
	}

	private static Image terrain(int index) {
		Image img = new Image(Assets.Environment.TERRAIN_FEATURES);
		img.frame(new TextureFilm(Assets.Environment.TERRAIN_FEATURES, 16, 16).get(index));
		return img;
	}

	/** corta as bordas do desenho grande para caber na linha */
	private static Image crop(Image img) {
		RectF f = img.frame();
		if (img.width() > ICON) {
			float cut = f.width() * (1f - ICON / img.width()) / 2f;
			f.left += cut;
			f.right -= cut;
		}
		if (img.height() > ICON) {
			float cut = f.height() * (1f - ICON / img.height()) / 2f;
			f.top += cut;
			f.bottom -= cut;
		}
		img.frame(f);
		return img;
	}

	/** escreve uma anotação nova (note = null) ou mexe numa que já existe; done atualiza a lista */
	public static void note(final Notes.TextRecord note, final Runnable done) {
		if (note == null) {
			write(null, done);
			return;
		}
		GameScene.show(new WndOptions(Tr.t("Your note"), note.desc(), Tr.t("Edit##Editar"), Tr.t("Delete##Apagar")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					write(note, done);
				} else if (index == 1) {
					Notes.remove(note);
					done.run();
				}
			}
		});
	}

	private static void write(final Notes.TextRecord note, final Runnable done) {
		GameScene.show(new WndTextInput(Tr.t("Your note"), null, note == null ? "" : note.desc(), 300, true, Tr.t("Save##Guardar"), Tr.t("Cancel##Cancelar")) {
			@Override
			public void onSelect(boolean positive, String text) {
				if (!positive || text.trim().isEmpty()) return;
				if (note == null) Notes.add(new Notes.TextRecord(text.trim()));
				else note.text(text.trim());
				done.run();
			}
		});
	}
}
