package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.tiles.CustomTilemap;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.ScrollPane;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * Quadro de avisos de cada vila (James, 31/12): todas as missões de {@link QuestLine} num lugar só. Dá para ver o
 * pedido, a recompensa e o andamento, e aceitar ali mesmo; a entrega continua com quem pediu.
 */
public class WndQuestBoard extends Window {

	/** onde o quadro está no mapa da vila inicial (tools/make_quadro_vila.py); nos povoados é o Q do mapa (PovoadoLevel) */
	private static final int X = 29, Y = 16, SIZE = 2;

	private static final int READY = 0, TAKEN = 1, OPEN = 2, DONE = 3;
	private static final int[] COLORS = {0x44FF44, 0xFFDD55, 0xCCCCCC, 0x888888};
	/** nomes dos avisos dos povoados, pelo número da missão em Towns */
	private static final String[] TITLES = {Tr.n("The restless dead"), Tr.n("The cursed chapel"), Tr.n("15 fragments"), Tr.n("Gnoll brute hunt"),
			Tr.n("3 seeds"), Tr.n("Monks at the walls"), Tr.n("3 scrolls"), Tr.n("The clock tower"), Tr.n("The edge of the abyss"), Tr.n("3 potions"),
			Tr.n("The master's challenge")};
	private static final int ROW = 21, TOP = 14;

	public static boolean at(int x, int y) {
		int left, top;
		if (Dungeon.level instanceof PovoadoLevel) {
			int cell = ((PovoadoLevel) Dungeon.level).cellOf('Q');
			left = cell % Dungeon.level.width();
			top = cell / Dungeon.level.width();
		} else if (Towns.KEYS[QuestLine.VILLAGE].equals(Dungeon.levelName)) {
			left = X;
			top = Y;
		} else return false;
		return x >= left && x < left + SIZE && y >= top && y < top + SIZE;
	}

	public static boolean at(int cell) {
		return at(cell % Dungeon.level.width(), cell / Dungeon.level.width());
	}

	/** a vila onde o herói está */
	private static int town() {
		for (int i = 0; i < Towns.KEYS.length; i++) if (Towns.KEYS[i].equals(Dungeon.levelName)) return i;
		return QuestLine.VILLAGE;
	}

	/** o morador do povoado que dá a missão */
	private static Towns.Folk folk(int town, int id) {
		for (Towns.Folk f : Towns.FOLK) if (f.town == town && f.quest != null && f.quest.id == id) return f;
		throw new IllegalArgumentException("no quest " + id + " in town " + town);
	}

	/** o desenho do quadro nos povoados (na vila inicial ele já vem no mapa) */
	public static class Tiles extends CustomTilemap {
		{ tileW = tileH = WndQuestBoard.SIZE; }

		@Override
		public Tilemap create() {
			texture = "environment/custom_tiles/james_quadro" + (Dungeon.level instanceof PovoadoLevel.CaerRhew ? "_neve" : "") + ".png";
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 0, tileW * 16), tileW);
			return v;
		}

		@Override public String name(int x, int y) { return Tr.t("Notice board"); }
		@Override public String desc(int x, int y) { return Tr.t("The villagers pin their requests here. Walk up to it to read them."); }
	}

	public WndQuestBoard(final Hero hero) {
		super();
		final int town = town();
		int width = PixelScene.landscape() ? 180 : 126;
		RenderedTextBlock title = PixelScene.renderTextBlock(Tr.t("Notice board"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((width - title.width()) / 2, 2);
		PixelScene.align(title);
		add(title);

		//as prontas para entregar primeiro, depois as aceitas, as abertas e as cumpridas
		final ArrayList<Integer> rows = new ArrayList<>();
		for (int state = READY; state <= DONE; state++) {
			for (int id : QuestLine.all(town)) if (state(hero, town, id) == state) rows.add(id);
		}
		Component content = new Component();
		for (int i = 0; i < rows.size(); i++) row(content, hero, town, rows.get(i), i * ROW, width);
		content.setSize(width, rows.size() * ROW);
		int height = (int) Math.min(rows.size() * ROW, PixelScene.uiCamera.height * 0.8f - TOP);
		ScrollPane pane = new ScrollPane(content) {
			@Override
			public void onClick(float x, float y) {
				int i = (int) (y / ROW);
				if (y < 0 || i >= rows.size()) return;
				Sample.INSTANCE.play(com.qsr.customspd.Assets.Sounds.CLICK);
				WndQuestBoard.this.hide();
				open(hero, town, rows.get(i));
			}
		};
		add(pane);
		resize(width, TOP + height);
		pane.setRect(0, TOP, width, height);
		pane.scrollTo(0, 0);
	}

	private static void row(Component content, Hero hero, int town, int id, float y, int width) {
		int state = state(hero, town, id);
		ColorBlock line = new ColorBlock(width, 1, 0xFF222222);
		line.y = y;
		content.add(line);
		icon(content, face(town, id), 1, y, state);
		icon(content, new ItemSprite(prize(town, id)), width - 19, y, state);
		RenderedTextBlock name = PixelScene.renderTextBlock(title(town, id), 7);
		name.maxWidth(width - 42);
		if (state == DONE) name.hardlight(0x888888);
		name.setPos(20, y + 4);
		PixelScene.align(name);
		content.add(name);
		RenderedTextBlock note = PixelScene.renderTextBlock(note(hero, town, id), 5);
		note.hardlight(COLORS[state]);
		note.setPos(20, name.bottom() + 2);
		PixelScene.align(note);
		content.add(note);
	}

	private static void icon(Component content, Image icon, float x, float y, int state) {
		icon.x = x + (16 - icon.width()) / 2;
		icon.y = y + 3 + (16 - icon.height()) / 2;
		if (state == DONE) icon.alpha(0.4f);
		PixelScene.align(icon);
		content.add(icon);
	}

	/** o aviso aberto: pedido, recompensa e, se ainda não foi aceita, o botão de aceitar */
	public static void open(final Hero hero, final int town, final int id) {
		final int state = state(hero, town, id);
		//nos povoados vale a fala do morador, que já diz a recompensa
		String text = town != QuestLine.VILLAGE ? Tr.t(folk(town, id).quest.ask) : ask(id) + "\n\n" + Tr.t("Reward: %s.", reward(id));
		if (state != OPEN) text += "\n\n" + note(hero, town, id);
		String[] options = state == OPEN ? new String[]{Tr.t("Accept quest"), Tr.t("Back to the board")} : new String[]{Tr.t("Back to the board")};
		GameScene.show(new WndOptions(face(town, id), title(town, id), text, options) {
			@Override
			protected void onSelect(int index) {
				if (state == OPEN && index == 0) {
					if (town == QuestLine.VILLAGE) Ending.state(hero).questsTaken |= 1 << id;
					else Towns.log(hero).taken |= 1 << id;
					GLog.p(Tr.t("Quest accepted."));
				}
				GameScene.show(new WndQuestBoard(hero));
			}
		});
	}

	private static int state(Hero hero, int town, int id) {
		if (QuestLine.done(hero, town, id)) return DONE;
		if (!QuestLine.taken(hero, town, id)) return OPEN;
		return have(hero, town, id) >= amount(town, id) ? READY : TAKEN;
	}

	private static String note(Hero hero, int town, int id) {
		String who = QuestLine.giver(town, id);
		switch (state(hero, town, id)) {
			case READY: return Tr.t("Ready to deliver: %s.", who);
			case TAKEN: return amount(town, id) == 1 ? Tr.t("In progress (%s).", who)
					: Tr.t("In progress: %1$d of %2$d (%3$s).", have(hero, town, id), amount(town, id), who);
			case OPEN: return Tr.t("Request from %s.", who);
			default: return Tr.t("Done.");
		}
	}

	private static int amount(int town, int id) {
		if (town != QuestLine.VILLAGE) return folk(town, id).quest.amount;
		switch (id) {
			case QuestLine.FRAGMENTS: return 10;
			case QuestLine.BAKER: return 3;
			case QuestLine.RUNIST: return 2;
			case QuestLine.CANDLES: return Candles.FLOORS.length;
			case QuestLine.FARMER: return QuestLine.RATS;
			case QuestLine.HUNTER: return QuestLine.GNOLLS;
			case QuestLine.ALCHEMIST_1: case QuestLine.ALCHEMIST_2: case QuestLine.ALCHEMIST_3: return Alquimista.amount(id);
			default: return 1;
		}
	}

	private static int have(Hero hero, int town, int id) {
		if (town != QuestLine.VILLAGE) return Towns.have(hero, Towns.log(hero), folk(town, id).quest);
		switch (id) {
			case QuestLine.FRAGMENTS: return Towns.count(hero, Fragments.class);
			case QuestLine.BAKER: return Towns.count(hero, com.qsr.customspd.items.food.MysteryMeat.class);
			case QuestLine.RUNIST: return Towns.count(hero, com.qsr.customspd.items.stones.Runestone.class);
			case QuestLine.CANDLES: return Towns.count(hero, Candles.Candle.class);
			case QuestLine.FARMER: case QuestLine.HUNTER: return QuestLine.kills(hero, id);
			case QuestLine.HAMMER: return hero.belongings.getItem(HammerQuest.Hammer.class) != null ? 1 : 0;
			case QuestLine.ALCHEMIST_1: case QuestLine.ALCHEMIST_2: case QuestLine.ALCHEMIST_3: return Alquimista.have(hero, id);
			default: return Villager.ready(hero, Ending.state(hero), id) ? 1 : 0;
		}
	}

	private static Image face(int town, int id) {
		if (town != QuestLine.VILLAGE) return com.watabou.utils.Reflection.newInstance(folk(town, id).sprite);
		switch (id) {
			case QuestLine.HAMMER: case QuestLine.FRAGMENTS: return new VillagerSprite.Smith();
			case QuestLine.RUNIST: return new VillagerSprite.Runist();
			case QuestLine.FARMER: return new VillagerSprite.Farmer();
			case QuestLine.BAKER: return new VillagerSprite.Baker();
			case QuestLine.ELDER: return new VillagerSprite.Elder();
			case QuestLine.FISHER: return new VillagerSprite.Fisher();
			case QuestLine.CANDLES: return new VillagerSprite.Priestess();
			case QuestLine.HUNTER: return new VillagerSprite.Man();
			default: return new VillagerSprite.Alchemist();
		}
	}

	private static String title(int town, int id) {
		if (town != QuestLine.VILLAGE) return Tr.t(TITLES[id]);
		switch (id) {
			case QuestLine.HAMMER: return Tr.t("The stolen hammer");
			case QuestLine.FRAGMENTS: return Tr.t("10 fragments");
			case QuestLine.RUNIST: return Tr.t("2 runestones");
			case QuestLine.FARMER: return Tr.t("Rats in the field");
			case QuestLine.BAKER: return Tr.t("3 mystery meats");
			case QuestLine.ELDER: return Tr.t("The terror of the sewers");
			case QuestLine.FISHER: return Tr.t("Eila is missing");
			case QuestLine.CANDLES: return Tr.t("The temple candles");
			case QuestLine.HUNTER: return Tr.t("Gnoll hunt");
			default: return Alquimista.title(id);
		}
	}

	private static String ask(int id) {
		switch (id) {
			case QuestLine.HAMMER: return Tr.t("A gnoll stole the hammer from the forge and hid behind a fake wall, on the first floor of the dungeon. Bring it back.");
			case QuestLine.FRAGMENTS: return Tr.t("The forge needs 10 fragments.");
			case QuestLine.RUNIST: return Tr.t("Bring 2 runestones from the dungeon, of any kind.");
			case QuestLine.FARMER: return Tr.t("Rats are eating everything that is planted. Defeat 8 rats, on the first floors.");
			case QuestLine.BAKER: return Tr.t("The bakery needs 3 mystery meats.");
			case QuestLine.ELDER: return Tr.t("Defeat the mini-boss of the first region, the sewers.");
			case QuestLine.FISHER: return Tr.t("The Fisherman's daughter went down into the dungeon and never came back. They heard her voice on floor 10. Bring her home.");
			case QuestLine.CANDLES: return Tr.t("Three sacred candles were stolen and taken down, to floors 8, 11 and 14. Bring them back to the temple.");
			case QuestLine.HUNTER: return Tr.t("The gnolls are getting bolder. Defeat 15 gnolls, from floor 13 down.");
			default: return Alquimista.ask(id);
		}
	}

	private static String reward(int id) {
		switch (id) {
			case QuestLine.HAMMER: return Tr.t("a wand of your choice: lightning, fire or frost");
			case QuestLine.FRAGMENTS: return Tr.t("a Sharpening Rune");
			case QuestLine.RUNIST: return Tr.t("a Teleport Rune");
			case QuestLine.FARMER: return Tr.t("3 seeds and food");
			case QuestLine.BAKER: return Tr.t("food and a Potion of Healing");
			case QuestLine.ELDER: return Tr.t("a ring");
			case QuestLine.FISHER: return Tr.t("a Rare armor");
			case QuestLine.CANDLES: return Tr.t("an Ankh");
			case QuestLine.HUNTER: return Tr.t("a Scroll of Upgrade");
			case QuestLine.ALCHEMIST_1: return Tr.t("a drink");
			case QuestLine.ALCHEMIST_2: return Tr.t("a page of the alchemy guide");
			default: return Tr.t("a rare recipe and an exotic potion");
		}
	}

	private static GeneralAsset prize(int town, int id) {
		if (town != QuestLine.VILLAGE) {
			switch (folk(town, id).quest.reward) {
				case Towns.R_UPGRADE: return GeneralAsset.SCROLL_KAUNAN;
				case Towns.R_RING: case Towns.R_RING4: return GeneralAsset.RING_GARNET;
				case Towns.R_WAND3: return GeneralAsset.WAND_LIGHTNING;
				case Towns.R_STRENGTH: return GeneralAsset.POTION_GOLDEN;
				case Towns.R_HEALING: return GeneralAsset.POTION_CRIMSON;
				case Towns.R_RARE: return GeneralAsset.LONGSWORD;
				case Towns.R_LEGENDARY: return GeneralAsset.GREATSWORD;
				default: return GeneralAsset.ARTIFACT_CHALICE1;
			}
		}
		switch (id) {
			case QuestLine.HAMMER: return GeneralAsset.WAND_LIGHTNING;
			case QuestLine.FRAGMENTS: return GeneralAsset.JAMES_SHARPEN_RUNE;
			case QuestLine.RUNIST: return GeneralAsset.JAMES_RUNE;
			case QuestLine.FARMER: return GeneralAsset.SEED_SUNGRASS;
			case QuestLine.BAKER: return GeneralAsset.PASTY;
			case QuestLine.ELDER: return GeneralAsset.RING_GARNET;
			case QuestLine.FISHER: return GeneralAsset.ARMOR_MAIL;
			case QuestLine.CANDLES: return GeneralAsset.ANKH;
			case QuestLine.HUNTER: return GeneralAsset.SCROLL_KAUNAN;
			case QuestLine.ALCHEMIST_1: return GeneralAsset.JAMES_DRINK_MILKSHAKE;
			default: return GeneralAsset.ALCH_PAGE;
		}
	}
}
