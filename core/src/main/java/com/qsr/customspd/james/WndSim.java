package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.CheckBox;
import com.qsr.customspd.ui.HeroIcon;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Map;

/** Menu da sala de simulação (james/Sim.java): personagem, itens, inimigos, chefes, andar e os botões da luta. */
public class WndSim extends Window {

	private static final int WIDTH = 126, GAP = 2;
	private float pos;

	private static int line() {
		return PixelScene.landscape() ? 15 : 18;
	}

	private void title(String text) {
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 9);
		t.hardlight(TITLE_COLOR);
		t.maxWidth(WIDTH);
		t.setPos((WIDTH - t.width()) / 2, 2);
		PixelScene.align(t);
		add(t);
		pos = t.bottom() + 4;
	}

	private RedButton button(String text, float x, float width, Runnable action) {
		RedButton b = new RedButton(text, 7) {
			@Override
			protected void onClick() {
				action.run();
			}
		};
		b.setRect(x, pos, width, line());
		add(b);
		return b;
	}

	private void row(String text, Runnable action) {
		button(text, 0, WIDTH, action);
		pos += line() + 1;
	}

	private void pair(String a, Runnable actA, String b, Runnable actB) {
		float half = (WIDTH - GAP) / 2f;
		button(a, 0, half, actA);
		button(b, half + GAP, half, actB);
		pos += line() + 1;
	}

	private void check(String text, boolean value, Check action) {
		CheckBox c = new CheckBox(text) {
			@Override
			protected void onClick() {
				super.onClick();
				action.accept(checked());
			}
		};
		c.checked(value);
		c.setRect(0, pos, WIDTH, 14);
		add(c);
		pos += 15;
	}

	//as interfaces prontas do Java só existem do Android 7 em diante
	private interface Check { void accept(boolean value); }
	private interface Number { void accept(int value); }

	private void close(Runnable then) {
		hide();
		then.run();
	}

	private static void show(Window w) {
		GameScene.show(w);
	}

	public WndSim() {
		super();
		final Hero hero = Dungeon.hero;
		title(Tr.t("Simulation room"));
		row(Tr.t("Hero: %1$s, level %2$d", Messages.titleCase(hero.className()), hero.lvl), () -> close(() -> show(new HeroPage())));
		row(Tr.t("Items"), () -> close(() -> show(new Categories())));
		pair(Tr.t("Enemies"), () -> close(() -> show(new Enemies())), Tr.t("Bosses"), () -> close(() -> show(new BossList())));
		row(Tr.t("Strength of floor %d", Sim.floor()), () -> close(() -> show(new FloorPage(Sim.floor()))));
		pos += 2;
		RedButton again = button(Tr.t("Repeat the fight"), 0, (WIDTH - GAP) / 2f, () -> close(Sim::repeat));
		again.enable(Sim.canRepeat());
		button(Sim.arena() != null ? Tr.t("Back to the room") : Tr.t("Clear the room"), (WIDTH + GAP) / 2f, (WIDTH - GAP) / 2f, () -> close(() -> Sim.setArena(null)));
		pos += line() + 1;
		pair(Tr.t("Fill health and charges"), () -> close(Sim::heal), Tr.t("Reset the counter"), () -> close(Sim::clearMeter));
		pos += 2;
		check(Tr.t("Hero takes no damage"), Cheats.get(Cheats.GOD), v -> Cheats.set(Cheats.GOD, v));
		check(Tr.t("Infinite charges"), Cheats.get(Cheats.CHARGES), v -> Cheats.set(Cheats.CHARGES, v));
		check(Tr.t("Enemies never die"), Sim.state().undying, v -> Sim.state().undying = v);
		resize(WIDTH, (int) pos);
	}

	// ---------------- o herói ----------------

	private static class HeroPage extends WndSim {
		HeroPage() {
			super(true);
			final Hero hero = Dungeon.hero;
			super.title(Tr.t("Hero"));
			super.pair(Messages.titleCase(hero.heroClass.title()), () -> super.close(() -> show(new Classes())),
					hero.subClass == HeroSubClass.NONE ? Tr.t("No subclass") : Messages.titleCase(hero.subClass.title()), () -> super.close(() -> show(new Subclasses(hero.heroClass))));
			super.row(Tr.t("Ready for floor %d", Sim.floor()), () -> { Sim.readyForFloor(); again(); });
			stepper(Tr.t("Level"), hero.lvl, 5, v -> { Sim.setLevel(v); again(); });
			stepper(Tr.t("Strength"), hero.STR, 2, v -> { Sim.setStrength(v); again(); });
			final Item weapon = Sim.weapon(), armor = Sim.armor();
			if (weapon != null) stepper(Tr.t("Weapon"), weapon.level(), 5, v -> { Sim.setUpgrade(weapon, v); again(); });
			if (armor != null) stepper(Tr.t("Armor"), armor.level(), 5, v -> { Sim.setUpgrade(armor, v); again(); });
			super.row(Tr.t("All talents at maximum"), () -> { Sim.fillTalents(); again(); });
			super.row(Tr.t("Clear the talents"), () -> { Sim.resetTalents(); again(); });
			super.row(Tr.t("Back"), () -> super.close(() -> show(new WndSim())));
			resize(WIDTH, (int) super.pos);
		}

		private void again() {
			hide();
			show(new HeroPage());
		}

		private void stepper(String name, int value, int big, Number set) {
			super.numbers(name + ": " + value, value, big, set);
		}
	}

	/** página vazia, para as outras janelas daqui usarem as mesmas peças */
	private WndSim(boolean empty) {
		super();
	}

	/** nome no meio e botões de menos e mais dos lados */
	private void numbers(String text, int value, int big, Number set) {
		final int b = 18;
		button("-" + big, 0, b, () -> set.accept(value - big));
		button("-1", b, b, () -> set.accept(value - 1));
		button("+1", WIDTH - 2 * b, b, () -> set.accept(value + 1));
		button("+" + big, WIDTH - b, b, () -> set.accept(value + big));
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 7);
		t.setPos((WIDTH - t.width()) / 2, pos + (line() - t.height()) / 2);
		PixelScene.align(t);
		add(t);
		pos += line() + 1;
	}

	private static class Classes extends WndSimList {
		Classes() {
			super(Tr.t("Which hero?"), rows());
		}

		private static ArrayList<Row> rows() {
			ArrayList<Row> out = new ArrayList<>();
			for (HeroClass c : HeroClass.values()) out.add(new Row(HeroSprite.avatar(c, 1), Messages.titleCase(c.title()), null, c));
			return out;
		}

		@Override
		protected void pick(Object value) {
			Sim.enter((HeroClass) value, HeroSubClass.NONE, Dungeon.hero.lvl, Sim.floor());
		}
	}

	private static class Subclasses extends WndSimList {
		private final HeroClass cls;

		Subclasses(HeroClass cls) {
			super(Tr.t("Which subclass?"), rows(cls));
			this.cls = cls;
		}

		private static ArrayList<Row> rows(HeroClass cls) {
			ArrayList<Row> out = new ArrayList<>();
			for (HeroSubClass s : cls.subClasses()) out.add(new Row(new HeroIcon(s), Messages.titleCase(s.title()), null, s));
			return out;
		}

		@Override
		protected void pick(Object value) {
			Sim.enter(cls, (HeroSubClass) value, Dungeon.hero.lvl, Sim.floor());
		}
	}

	// ---------------- os itens ----------------

	private static final Object[][] GROUPS = {
			{Tr.n("Tier 1 weapons"), Generator.Category.WEP_T1}, {Tr.n("Tier 2 weapons"), Generator.Category.WEP_T2},
			{Tr.n("Tier 3 weapons"), Generator.Category.WEP_T3}, {Tr.n("Tier 4 weapons"), Generator.Category.WEP_T4},
			{Tr.n("Tier 5 weapons"), Generator.Category.WEP_T5}, {Tr.n("Special weapons"), null},
			{Tr.n("Armors"), Generator.Category.ARMOR},
			{Tr.n("Thrown weapons"), Generator.Category.MIS_T1, Generator.Category.MIS_T2, Generator.Category.MIS_T3, Generator.Category.MIS_T4, Generator.Category.MIS_T5},
			{Tr.n("Wands"), Generator.Category.WAND}, {Tr.n("Rings"), Generator.Category.RING}, {Tr.n("Artifacts"), Generator.Category.ARTIFACT},
			{Tr.n("Trinkets"), Generator.Category.TRINKET}, {Tr.n("Potions"), Generator.Category.POTION}, {Tr.n("Scrolls"), Generator.Category.SCROLL},
			{Tr.n("Seeds"), Generator.Category.SEED}, {Tr.n("Runestones"), Generator.Category.STONE}};

	/** armas e armadura próprias do jogo, que não saem do sorteio comum. Item novo desses entra aqui. */
	private static final Class<?>[] SPECIAL = {Weapons.ThunderBlade.class, Weapons.VampireScythe.class, Weapons.SeismicHammer.class,
			Weapons.IceKatana.class, AncestralArmor.class, Arrows.class, SharpenRune.class};

	private static ArrayList<Class<?>> classes(Object[] group) {
		ArrayList<Class<?>> out = new ArrayList<>();
		for (int i = 1; i < group.length; i++) {
			java.util.Collections.addAll(out, group[i] == null ? SPECIAL : ((Generator.Category) group[i]).classes);
		}
		return out;
	}

	private static Item make(Class<?> c) {
		try {
			return (Item) Reflection.newInstanceUnhandled(c);
		} catch (Exception e) {
			Game.reportException(e);
			return null;
		}
	}

	private static class Categories extends WndSimList {
		Categories() {
			super(Tr.t("Items"), rows());
		}

		private static ArrayList<Row> rows() {
			ArrayList<Row> out = new ArrayList<>();
			for (Object[] g : GROUPS) {
				Item first = make(classes(g).get(0));
				out.add(new Row(first == null ? null : new ItemSprite(first), Tr.t((String) g[0]), null, g));
			}
			return out;
		}

		@Override
		protected void pick(Object value) {
			hide();
			show(new Items((Object[]) value));
		}
	}

	private static class Items extends WndSimList {
		private static final int[] LEVELS = {0, 1, 3, 5, 10, 15, 20};
		private static int chosen = 0;

		Items(Object[] group) {
			super(Tr.t((String) group[0]), rows(group));
		}

		private static ArrayList<Row> rows(Object[] group) {
			ArrayList<Row> out = new ArrayList<>();
			for (Class<?> c : classes(group)) {
				Item i = make(c);
				if (i != null) out.add(new Row(new ItemSprite(i), Messages.titleCase(i.trueName()), null, c));
			}
			return out;
		}

		@Override protected String option() { return Tr.t("Upgrade: +%d (tap to change)", LEVELS[chosen]); }
		@Override protected void nextOption() { chosen = (chosen + 1) % LEVELS.length; }

		@Override
		protected void pick(Object value) {
			Item i = make((Class<?>) value);
			if (i == null) return;
			if (i.isUpgradable()) {
				if (LEVELS[chosen] > 0) i.level(LEVELS[chosen]);
				if (i instanceof Wand) {
					((Wand) i).updateLevel();
					((Wand) i).curCharges = ((Wand) i).maxCharges;
				}
			} else if (i.stackable) {
				i.quantity(5);
			}
			Sim.give(i);
			retitle(Messages.titleCase(i.title()) + " ✓");
		}
	}

	// ---------------- os inimigos ----------------

	private static class Enemies extends WndSimList {
		private static final int[] COUNTS = {1, 2, 3, 5, 10};
		private static int chosen = 0;

		Enemies() {
			super(Tr.t("Enemies"), rows());
		}

		private static ArrayList<Row> rows() {
			ArrayList<Row> out = new ArrayList<>();
			for (String kind : Sim.kinds()) {
				try {
					Mob m = Sim.create(kind);
					if (m == null) continue;
					if (m.alignment == com.qsr.customspd.actors.Char.Alignment.NEUTRAL) m.alignment = com.qsr.customspd.actors.Char.Alignment.ENEMY;
					out.add(new Row(m.sprite(), Messages.titleCase(m.name()), Tr.t("%d health", Math.max(1, Math.round(m.HT * Scaling.hp(m)))), kind));
				} catch (Exception e) {
					Game.reportException(e);
				}
			}
			return out;
		}

		@Override
		protected String option() {
			return Sim.state().still ? Tr.t("%d at a time, standing still (tap to change)", COUNTS[chosen])
					: Tr.t("%d at a time, fighting (tap to change)", COUNTS[chosen]);
		}

		@Override
		protected void nextOption() {
			if (++chosen < COUNTS.length) return;
			chosen = 0;
			Sim.state().still = !Sim.state().still;
		}

		@Override
		protected void pick(Object value) {
			Sim.add((String) value, COUNTS[chosen]);
			retitle(Tr.t("Enemies in the room: %d", Sim.foes()));
		}
	}

	private static class BossList extends WndSimList {
		BossList() {
			super(Tr.t("Bosses"), rows());
		}

		private static ArrayList<Row> rows() {
			ArrayList<Row> out = new ArrayList<>();
			for (Map.Entry<String, String> b : Sim.bosses().entrySet()) out.add(new Row(icon(b.getKey()), b.getValue(), Tr.t("In its own arena"), b.getKey()));
			return out;
		}

		private static Image icon(String id) {
			try {
				return Sim.face(id).sprite();
			} catch (Exception e) {
				Game.reportException(e);
				return null;
			}
		}

		@Override
		protected void pick(Object value) {
			Sim.setArena((String) value);
		}
	}

	private static class FloorPage extends WndSim {
		FloorPage(final int floor) {
			super(true);
			super.title(Tr.t("Strength of floor %d", floor));
			RenderedTextBlock t = PixelScene.renderTextBlock(Tr.t("Enemies get the health and damage they have on this floor, and the room takes its look."), 6);
			t.maxWidth(WIDTH);
			t.setPos(0, super.pos);
			add(t);
			super.pos = t.bottom() + 4;
			super.numbers(Tr.t("Floor##sim") + " " + floor, floor, 10, v -> {
				hide();
				show(new FloorPage(Math.max(Sim.FIRST, Math.min(Sim.lastFloor(), v))));
			});
			super.row(Tr.t("Use this floor"), () -> super.close(() -> {
				Sim.setFloor(floor);
				Sim.setArena(null);
			}));
			super.row(Tr.t("Use it and prepare the hero"), () -> super.close(() -> {
				Sim.setFloor(floor);
				Sim.readyForFloor();
				Sim.setArena(null);
			}));
			super.row(Tr.t("Back"), () -> super.close(() -> show(new WndSim())));
			resize(WIDTH, (int) super.pos);
		}
	}
}
