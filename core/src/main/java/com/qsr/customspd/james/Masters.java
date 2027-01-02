package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Flare;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.ui.StatusPane;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndHero;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * O Pergaminho dos Três Mestres (James 24/12): missão que dá 3 pontos de talento por fora do teto de 50.
 *
 * O Taverneiro de Camulodun conta que três mestres rasgaram o pergaminho deles e desceram. Com a missão aceita,
 * o eco de um mestre aparece em cada um dos andares 85, 91 e 96 (começo das Torres, dos Templos e dos Castelos).
 * Cada eco vencido deixa uma parte. Com as 3, o Taverneiro costura o pergaminho; ler dá os 3 pontos.
 */
public class Masters {

	/** pontos dados pelo pergaminho, somados depois do teto */
	public static final int POINTS = 3;
	private static final int ALL = 7;

	public static final int FORCE = 0, CUNNING = 1, MIND = 2;
	private static final HeroClass[] LOOK = {HeroClass.WARRIOR, HeroClass.ROGUE, HeroClass.MAGE};
	/** cor da luz em volta: vermelho na força, roxo na astúcia, azul na mente */
	private static final int[] AURA = {0xFF5533, 0xBB55FF, 0x44AAFF};
	private static final String[] NAME = {Tr.n("Echo of the Master of Force"), Tr.n("Echo of the Master of Cunning"), Tr.n("Echo of the Master of Mind")};
	private static final String[] DESC = {
			Tr.n("What is left of a warrior who never lost an argument. One in three of his blows throws you back."),
			Tr.n("What is left of a thief who was never caught. When wounded he vanishes and comes back from another side."),
			Tr.n("What is left of a mage who never stopped studying. He attacks from afar with magic.")};

	/** número (mostrado) do andar de cada eco */
	public static int floorNumber(int who) {
		return Regions.FIRST[3][who + 1];
	}

	/** o mapa é o do jogo (mapas de mod não têm os andares nem o Taverneiro) */
	public static boolean available() {
		return Regions.fits() && Dungeon.layout.getDungeon().containsKey(Towns.KEYS[3]);
	}

	// ---------------- estado ----------------

	public static class State extends Buff {
		{ revivePersists = true; }
		public boolean taken, done, read;
		/** um bit para cada parte apanhada */
		public int parts;

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("taken", taken);
			b.put("done", done);
			b.put("read", read);
			b.put("parts", parts);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			taken = b.getBoolean("taken");
			done = b.getBoolean("done");
			read = b.getBoolean("read");
			parts = b.getInt("parts");
		}
	}

	public static State state(Hero hero) {
		State s = hero.buff(State.class);
		return s != null ? s : Buff.affect(hero, State.class);
	}

	/** pontos de talento extras já ganhos com o pergaminho */
	public static int points(Hero hero) {
		State s = hero.buff(State.class);
		return s != null && s.read ? POINTS : 0;
	}

	public static boolean complete(State s) {
		return s.parts == ALL;
	}

	// ---------------- o Taverneiro ----------------

	/** conversa do Taverneiro; false = a missão acabou (ou não existe neste mapa) e ele fala o de sempre */
	static boolean talk(final Hero hero, String label) {
		final State s = state(hero);
		if (s.done || !available()) return false;
		if (!s.taken) {
			GameScene.show(new WndOptions(label, Tr.t("Three masters drank here one night: one of force, one of cunning, one of mind. They wrote a scroll with everything they knew, then argued over whose part was best, tore it in three and went down with a piece each. Only their echoes are left, on floors %1$d, %2$d and %3$d. Bring me the three pieces and I'll sew the scroll back together. It teaches 3 talent points.",
					floorNumber(0), floorNumber(1), floorNumber(2)), Tr.t("Accept quest"), Tr.t("Not now")) {
				@Override
				protected void onSelect(int index) {
					if (index != 0) return;
					s.taken = true;
					GLog.p(Tr.t("Quest accepted."));
				}
			});
		} else if (complete(s)) {
			finish(hero);
			GameScene.show(new WndMessage(label + ": " + Tr.t("Look at that, the three of them together again. Here, read it. And next time you pass by, the broth is on me.")));
		} else {
			StringBuilder left = new StringBuilder();
			for (int i = 0; i < 3; i++) if ((s.parts & (1 << i)) == 0) left.append(left.length() == 0 ? "" : ", ").append(floorNumber(i));
			GameScene.show(new WndMessage(label + ": " + Tr.t("You have %d of the 3 pieces. Floors with an echo left: ", Integer.bitCount(s.parts)) + left + "."));
		}
		return true;
	}

	/** troca as três partes pelo pergaminho */
	public static void finish(Hero hero) {
		State s = state(hero);
		if (s.done || !complete(s)) return;
		for (Item i : hero.belongings.backpack.items.toArray(new Item[0])) if (i instanceof Piece) i.detachAll(hero.belongings.backpack);
		s.done = true;
		Item scroll = new MasterScroll();
		GLog.p(Tr.t("You received: ") + scroll.title());
		if (!scroll.collect()) Dungeon.level.drop(scroll, hero.pos).sprite.drop();
	}

	// ---------------- os ecos ----------------

	public static void onArrive(Level level, int heroPos) {
		if (Dungeon.hero == null || Dungeon.levelName == null) return;
		State s = Dungeon.hero.buff(State.class);
		if (s == null || !s.taken || s.done || !available()) return;
		for (int i = 0; i < 3; i++) {
			if ((s.parts & (1 << i)) != 0 || !Dungeon.levelName.equals(Regions.floor(floorNumber(i)))) continue;
			if (!waiting(level, i)) {
				Echo e = new Echo();
				e.who(i);
				e.pos = spot(level, heroPos);
				if (e.pos < 0) return;
				level.mobs.add(e);
			}
			GLog.w(Tr.t("An echo of an old master wanders this floor..."));
		}
	}

	/** o eco (ou a parte que ele deixou) já está neste andar */
	private static boolean waiting(Level level, int who) {
		for (Mob m : level.mobs) if (m instanceof Echo && ((Echo) m).who == who) return true;
		for (Heap h : level.heaps.valueList()) for (Item i : h.items) if (i instanceof Piece && ((Piece) i).who == who) return true;
		return false;
	}

	private static int spot(Level level, int heroPos) {
		for (int t = 0; t < 400; t++) {
			int c = Random.Int(level.length());
			if (level.distance(c, heroPos) >= (t < 300 ? 10 : 4) && good(level, c, heroPos)) return c;
		}
		return Place.near(level, heroPos, 3, 40, c -> good(level, c, heroPos));
	}

	private static boolean good(Level level, int c, int heroPos) {
		return Place.roomy(level, c, heroPos) && level.findMob(c) == null && level.getTransition(c) == null;
	}

	/** eco de um mestre: força empurra, astúcia some e volta por outro lado, mente ataca de longe */
	public static class Echo extends Mob {
		public int who = FORCE;
		private int blinks = 0;

		{
			spriteClass = EchoSprite.class;
			HP = HT = 130;
			defenseSkill = 20;
			EXP = 15;
			maxLvl = 40;
			state = WANDERING;
			properties.add(Property.INORGANIC);
		}

		public void who(int i) {
			who = i;
			if (i != FORCE) HP = HT = 100;
		}

		@Override public String name() { return Tr.t(NAME[who]); }
		@Override public String description() { return Tr.t(DESC[who]); }
		@Override public CharSprite sprite() { return new EchoSprite(LOOK[who]); }
		@Override public float spawningWeight() { return 0; }
		@Override public int attackSkill(Char target) { return 26; }
		@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(0, who == FORCE ? 10 : 6); }

		@Override
		public int damageRoll() {
			return who == FORCE ? Random.NormalIntRange(14, 24) : who == CUNNING ? Random.NormalIntRange(14, 22) : Random.NormalIntRange(12, 20);
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (who == FORCE && Random.Int(3) == 0) {
				Ballistica path = new Ballistica(enemy.pos, enemy.pos + (enemy.pos - pos), Ballistica.MAGIC_BOLT);
				if (Dungeon.level.adjacent(pos, enemy.pos)) WandOfBlastWave.throwChar(enemy, path, 2, false, false, this);
			}
			return damage;
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			//duas vezes na luta: ao perder um terço da vida e depois outro
			if (who == CUNNING && isAlive() && blinks < 2 && HP <= HT * (2 - blinks) / 3) {
				blinks++;
				blink();
			}
		}

		private void blink() {
			int from = enemy != null ? enemy.pos : pos;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				int d = Dungeon.level.distance(c, from);
				if (c != pos && d >= 2 && d <= 4 && Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar(c) == null
						&& new Ballistica(from, c, Ballistica.PROJECTILE).collisionPos == c) cells.add(c);
			}
			if (cells.isEmpty()) return;
			if (sprite != null) CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
			ScrollOfTeleportation.appear(this, Random.element(cells));
		}

		private boolean clear(Char target) {
			return new Ballistica(pos, target.pos, Ballistica.MAGIC_BOLT).collisionPos == target.pos;
		}

		@Override
		protected boolean canAttack(Char target) {
			return super.canAttack(target) || who == MIND && clear(target);
		}

		@Override
		protected boolean doAttack(Char target) {
			if (who != MIND || Dungeon.level.adjacent(pos, target.pos) || !clear(target)) return super.doAttack(target);
			if (sprite != null && (sprite.visible || target.sprite.visible)) {
				sprite.zap(target.pos);
				return false;
			}
			bolt();
			return true;
		}

		private void bolt() {
			spend(TICK);
			Char target = enemy;
			if (target == null) return;
			if (hit(this, target, true)) {
				target.damage(Math.round(damageRoll() * Scaling.damage(this)), new Bolt());
				if (target == Dungeon.hero && !target.isAlive()) Dungeon.fail(this);
			} else {
				target.sprite.showStatus(CharSprite.NEUTRAL, target.defenseVerb());
			}
		}

		void boltDone() {
			bolt();
			next();
		}

		@Override
		public void die(Object cause) {
			super.die(cause);
			if (Dungeon.hero == null || (state(Dungeon.hero).parts & (1 << who)) != 0) return;
			int cell = Dungeon.level.pit[pos] || !Dungeon.level.passable[pos] ? Dungeon.hero.pos : pos;
			Dungeon.level.drop(new Piece(who), cell).sprite.drop();
			GLog.p(Tr.t("The echo fades and leaves a piece of the scroll."));
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("who", who);
			b.put("blinks", blinks);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			who = b.getInt("who");
			blinks = b.getInt("blinks");
		}
	}

	/** dano mágico do Mestre da Mente (as resistências diferenciam do golpe) */
	public static class Bolt {}

	/** o próprio desenho do Guerreiro, do Ladino e do Mago, translúcido, com uma luz de cor própria */
	public static class EchoSprite extends MobSprite {

		public EchoSprite() { this(HeroClass.WARRIOR); }

		public EchoSprite(HeroClass cl) {
			super();
			texture(cl.spritesheet());
			boolean art = HeroArt.is(cl);
			TextureFilm film = HD.film(cl, 5);
			idle = new Animation(4, true);
			idle.frames(film, HeroSprite.box(art ? HeroArt.idle() : new int[]{0, 0, 0, 1}));
			run = new Animation(20, true);
			run.frames(film, HeroSprite.box(art ? HeroArt.RUN : new int[]{2, 3, 4, 5, 6, 7}));
			attack = new Animation(24, false);
			attack.frames(film, HeroSprite.box(art ? HeroArt.ATTACK : new int[]{13, 14, 15, 0}));
			zap = attack.clone();
			die = new Animation(12, false);
			die.frames(film, HeroSprite.box(art ? HeroArt.DIE : new int[]{8, 9, 10, 11}));
			play(idle);
		}

		@Override
		public void frame(com.watabou.utils.RectF frame) {
			super.frame(frame);
			width = HD.WIDTH;
			height = HD.HEIGHT;
			updateVertices();
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
			aura(ch instanceof Echo ? AURA[((Echo) ch).who] : AURA[FORCE]);
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(1.1f, 1.05f, 0.85f);
			alpha(0.7f);
		}

		@Override
		public void zap(int cell) {
			super.zap(cell);
			MagicMissile.boltFromChar(parent, MagicMissile.MAGIC_MISSILE, this, cell, new Callback() {
				@Override
				public void call() { ((Echo) ch).boltDone(); }
			});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) idle();
			super.onComplete(anim);
		}

		@Override
		public void die() {
			clearAura();
			super.die();
		}

		@Override public int blood() { return 0xFFFFDD77; }
	}

	// ---------------- as partes e o pergaminho ----------------

	public static class Piece extends Item {
		public int who;

		{
			image = GeneralAsset.CITY_PAGE;
			unique = true;
		}

		public Piece() {}
		public Piece(int who) { this.who = who; }

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			if (!super.doPickUp(hero, pos)) return false;
			State s = state(hero);
			s.parts |= 1 << who;
			if (complete(s)) GLog.p(Tr.t("You have the three pieces. Take them to Dáire, the Innkeeper of Camulodun."));
			else GLog.p(Tr.t("Pieces of the scroll: %d of 3.", Integer.bitCount(s.parts)));
			return true;
		}

		@Override public String name() { return Tr.t("piece of the masters' scroll"); }
		@Override public String desc() { return Tr.t("A third of a scroll, torn by hand. The Innkeeper of Camulodun can sew the three pieces together."); }
		@Override public boolean isSimilar(Item item) { return false; }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFCC44); }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("who", who);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			who = b.getInt("who");
		}
	}

	public static class MasterScroll extends Item {
		public static final String AC_READ = "READ";

		{
			image = GeneralAsset.SCROLL_SOWILO;
			defaultAction = AC_READ;
			unique = true;
		}

		@Override public String name() { return Tr.t("scroll of the three masters"); }
		@Override public String desc() { return Tr.t("Force, cunning and mind on the same scroll, sewn with the Innkeeper's thread. Reading it gives 3 talent points to spend on any talent. They go beyond the limit of 50 points."); }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFCC44); }

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_READ);
			return actions;
		}

		@Override
		public String actionName(String action, Hero hero) {
			return AC_READ.equals(action) ? Tr.t("READ") : super.actionName(action, hero);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (!AC_READ.equals(action)) return;
			State s = state(hero);
			if (s.read) return;
			s.read = true;
			detach(hero.belongings.backpack);
			Sample.INSTANCE.play(Assets.Sounds.MASTERY);
			new Flare(6, 32).color(0xFFCC44, true).show(hero.sprite, 2f);
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 12);
			hero.sprite.showStatus(0x9FDCFF, "+" + POINTS + Tr.t(" talent points"));
			GLog.p(Tr.t("You learned from the three masters: 3 talent points to spend as you like."));
			StatusPane.talentBlink = 10f;
			WndHero.lastIdx = 1;
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}
	}
}
