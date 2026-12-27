package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.buffs.Levitation;
import com.qsr.customspd.actors.buffs.MindVision;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.james.Alchemist;
import com.qsr.customspd.james.Alembic;
import com.qsr.customspd.james.Tonic;
import com.qsr.customspd.james.WndAlembic;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Vitrine "pocoes": o Alquimista. Primeiro a cena do vídeo (frasco ácido, beber fogo, bater), depois cada uma das 12
 * poções bebida e jogada, conferindo o efeito. Câmera parada, no zoom do celular.
 */
public class PotionShow {

	public static final boolean ON = "pocoes".equals(System.getenv("JAMES_VITRINE"));
	private static final int VIDEO = 210, DRINK = 44, THROW = 110;

	private static int frame = -170, start = VIDEO + Alchemist.KINDS * DRINK, kind = 0, wait = 0, failed = 0;
	private static final ArrayList<Mob> foes = new ArrayList<>();

	private static void check(boolean ok, String what) {
		if (!ok) failed++;
		AutoTest.log((ok ? "OK" : "FALHA") + " alquimista: " + what);
	}

	public static void frame(String dir) {
		Hero h = Dungeon.hero;
		Level l = Dungeon.level;
		try {
			if (Vitrine.x0 < 0) {
				Game.fixedStep = 1 / 30f;
				Vitrine.findArea(l);
				clear(l);
				floor(l);
			}
			HeroSprite.followCamera = false;
			Camera.main.zoom(7);
			Camera.main.snapTo((Vitrine.x0 + 4) * 16, (row() + 0.5f) * 16);
			if (frame < 0) {
				frame++;
				return;
			}
			h.HP = h.HT;
			h.exp = 0;
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof com.qsr.customspd.effects.BadgeBanner) g.killAndErase();
			if (frame < VIDEO) video(dir, h, l);
			else if (kind < Alchemist.KINDS) drinks(dir, h, l, (frame - VIDEO) % DRINK);
			else if (kind < 2 * Alchemist.KINDS) shatters(dir, h, l, frame - start);
			else if (kind == 2 * Alchemist.KINDS) wands(dir, h, l, frame - start);
			else if (kind == 2 * Alchemist.KINDS + 1) talent(dir, h, frame - start);
			else {
				Game.fixedStep = 0;
				AutoTest.log((failed == 0 ? "OK" : "FALHA") + " vitrine pocoes, falhas: " + failed);
				AutoTest.finish();
				return;
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA vitrine pocoes quadro " + frame + " tipo " + kind + ": " + e);
			for (int i = 0; i < Math.min(8, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			frame = 1_000_000;
			kind = 99;
		}
		frame++;
	}

	private static int row() {
		return Vitrine.y0 + Vitrine.H / 2;
	}

	private static int cell(int x) {
		return Vitrine.cell(Vitrine.x0 + x, row());
	}

	private static void clear(Level l) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		foes.clear();
		for (Heap p : new ArrayList<>(l.heaps.valueList())) p.destroy();
		for (Blob b : l.blobs.values()) b.fullyClear();
	}

	private static void floor(Level l) {
		for (int y = 0; y < Vitrine.H; y++) for (int x = 0; x < Vitrine.W; x++) {
			int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
			if (l.traps.get(c) != null) l.traps.remove(c);
			if (l.map[c] != Terrain.EMPTY && l.map[c] != Terrain.EMPTY_DECO) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
	}

	private static Mob foe(Level l, Mob m, int at) {
		m.HP = m.HT = 5000;
		m.EXP = 0;
		m.pos = at;
		m.state = m.PASSIVE;
		GameScene.add(m);
		l.occupyCell(m);
		foes.add(m);
		return m;
	}

	private static void stand(Hero h, Level l, int x) {
		for (Tonic t : h.buffs(Tonic.class)) t.detach();
		for (Class c : new Class[]{Haste.class, Invisibility.class, Levitation.class, MindVision.class,
				com.qsr.customspd.actors.buffs.Healing.class}) Buff.detach(h, c);
		h.pos = cell(x);
		h.sprite.place(h.pos);
		h.sprite.turnTo(h.pos, h.pos + 1);
		h.sprite.idle();
		Arrays.fill(l.discoverable, true);
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
	}

	private static void hide() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void video(String dir, Hero h, Level l) {
		Alembic a = Alchemist.alembic(h);
		if (frame == 0) {
			clear(l);
			stand(h, l, 1);
			foe(l, new Gnoll(), cell(6));
			check(a != null && a.count() == 2, "começa com o alambique e 2 frascos");
			check(h.belongings.weapon instanceof com.qsr.customspd.items.weapon.melee.Dagger, "começa com a adaga");
			AutoTest.log("alquimista zoom " + PixelScene.defaultZoom + "/" + PixelScene.maxDefaultZoom);
		}
		if (frame == 1) {
			h.talents.get(1).put(Talent.AL_MANIFEST, 0);
			Tonic.start(h, Alchemist.FIRE);
			check(Tonic.current(h) < 0 && Tonic.wand(h, new WandOfFireblast(), 10) == 10, "sem o talento o elemento não gira");
			a.drink(h, Alchemist.FIRE);
			check(a.count(Alchemist.FIRE) == 1, "sem o talento o frasco de fogo não é gasto à toa");
			h.talents.get(1).put(Talent.AL_MANIFEST, 1);
			check(Tonic.turns(h, Alchemist.FIRE) == 10, "um ponto: 10 turnos");
			h.talents.get(1).put(Talent.AL_MANIFEST, 2);
			check(Tonic.turns(h, Alchemist.FIRE) == 15, "dois pontos: 15 turnos");
			h.lvl = Math.max(h.lvl, 12);
		}
		if (frame == 2) GameScene.show(new WndAlembic(a, h));
		if (frame == 10) shot(dir, "menu");
		if (frame == 11) hide();
		if (frame == 20 || frame == 45) a.new Acid().cast(h, foes.get(0).pos);
		if (frame == 70) {
			check(foes.get(0).HP < 5000, "frasco ácido machuca: " + (5000 - foes.get(0).HP));
			a.drink(h, Alchemist.FIRE);
			check(a.count(Alchemist.FIRE) == 0, "beber gasta o frasco");
			check(Tonic.current(h) == Alchemist.FIRE, "bebeu fogo e ficou fortalecido");
		}
		if (frame == 95 && h.pos == cell(1) && ++wait < 300) {
			if (h.ready && h.handle(cell(5))) h.next();
			return;
		}
		if ((frame >= 125 && frame < 160 && frame % 9 == 0) && h.ready && h.handle(foes.get(0).pos)) h.next();
		if (frame == 170) check(foes.get(0).buff(com.qsr.customspd.actors.buffs.Burning.class) != null, "golpe com fogo queima o inimigo");
		if (frame == 175) {
			int before = a.essence = 60;
			check(a.brew(h, Alchemist.FROST) && a.essence == before - Alembic.COST && a.count(Alchemist.FROST) == 2, "essência vira frasco");
			Bundle b = new Bundle();
			b.put("a", a);
			Alembic back = (Alembic) b.get("a");
			check(back.essence == a.essence && back.count() == a.count(), "alambique salvo e aberto igual");
			Tonic t = h.buff(Tonic.class);
			b.put("t", t);
			Tonic same = (Tonic) b.get("t");
			check(same.kind == t.kind && same.left == t.left && same.immunities().size() == t.immunities().size(), "efeito salvo e aberto igual");
		}
		if (frame == 176 || frame == 183) new WndAlembic(a, h).choose(frame == 176 ? Alchemist.INVISIBILITY : Alchemist.FIRE);
		if (frame == 182 || frame == 189) {
			shot(dir, frame == 182 ? "menu_beber" : "menu_dois");
			hide();
		}
		if (frame == 190 && !h.ready && ++wait < 600) {
			frame--;
			return;
		}
		if (frame == 190) {
			Firebloom.Seed seeds = h.belongings.getItem(Firebloom.Seed.class);
			check(Alembic.pairs(h).contains(seeds), "2 sementes iguais aparecem no menu");
			Alembic.distill(h, seeds);
			check(h.belongings.getItem(com.qsr.customspd.items.potions.PotionOfLiquidFlame.class) != null, "2 sementes viraram a poção");
		}
		if (frame >= 12 && frame < 172 && frame % 2 == 0) shot(dir, String.format("video_%03d", frame));
	}

	private static void drinks(String dir, Hero h, Level l, int f) {
		if (f == 0) {
			clear(l);
			stand(h, l, 4);
			h.HP = h.HT / 2;
			Alchemist.potion(kind).identify();
			com.qsr.customspd.items.potions.Potion p = Alchemist.potion(kind);
			check(Alchemist.drink(h, p) && Tonic.current(h) == kind, "beber " + p.name());
			int d = Tonic.damage(h, 10), t = Tonic.taken(h, 10);
			AutoTest.log("  dano 10 vira " + d + ", recebe " + t + ", velocidade " + h.speed() + ", espera do golpe " + h.attackDelay());
		}
		if (f == 1 && kind == Alchemist.EXPERIENCE) {
			h.exp = 0;
			h.earnExp(4, PotionShow.class);
			check(h.exp >= 6, "Experiência bebida: 4 de experiência viram " + h.exp);
		}
		if (f == 30) shot(dir, String.format("bebe_%02d", kind));
		if (f == DRINK - 1) kind++;
	}

	private static void shatters(String dir, Hero h, Level l, int f) {
		int k = kind - Alchemist.KINDS;
		if (!Alchemist.throwable(k)) {
			kind++;
			start = frame + 1;
			return;
		}
		if (f == 0) {
			clear(l);
			stand(h, l, 1);
			foe(l, new Gnoll(), cell(6));
			foe(l, new Gnoll(), cell(6) - l.width());
			foe(l, new Gnoll(), cell(7));
		}
		if (f == 3) new Alembic.Flask(k).cast(h, cell(6));
		boolean film = k == Alchemist.FIRE || k == Alchemist.FROST || k == Alchemist.TOXIC || k == Alchemist.LEVITATION;
		if (f == 24 || f == 34 || film && f < 54 && f % 2 == 0) shot(dir, String.format("joga_%02d_%02d", k, f));
		if (f == 56) for (Blob b : l.blobs.values()) b.fullyClear();
		if (f == THROW - 1) {
			int hurt = 0;
			StringBuilder buffs = new StringBuilder();
			for (Mob m : foes) {
				hurt += 5000 - m.HP;
				for (Buff b : m.buffs()) buffs.append(" ").append(b.getClass().getSimpleName());
			}
			check(hurt > 0 || buffs.length() > 0, "jogar " + Alchemist.potion(k).name() + ": dano " + hurt + "," + buffs);
			kind++;
			start = frame + 1;
		}
	}

	/** a varinha do mesmo elemento: mede o reforço das seis e filma a de fogo sem e com a poção */
	private static void wands(String dir, Hero h, Level l, int f) {
		if (f == 0) {
			clear(l);
			stand(h, l, 1);
			foe(l, new Gnoll(), cell(5));
			for (int k = 0; k < Alchemist.KINDS; k++) {
				if (Tonic.wandOf(k) == null) continue;
				Wand w = Reflection.newInstance(Tonic.wandOf(k));
				float[] sum = new float[2];
				for (int with = 0; with < 2; with++) {
					if (with == 1) Tonic.start(h, k);
					if (w instanceof DamageWand) for (int i = 0; i < 4000; i++) sum[with] += ((DamageWand) w).damageRoll(3) / 4000f;
					else for (int i = 0; i < 4000; i++) sum[with] += Tonic.wand(h, w, 6) / 4000f;
				}
				check(sum[1] / sum[0] > 1.2f && sum[1] / sum[0] < 1.4f, w.name() + ": " + sum[0] + " vira " + sum[1]);
				Tonic.start(h, Alchemist.PURITY);
				check(Tonic.wand(h, w, 10) == 10, "outra poção não reforça " + w.name());
				for (Tonic t : h.buffs(Tonic.class)) t.detach();
			}
			AutoTest.log("  " + Tonic.about(Alchemist.FIRE));
		}
		if (f == 60) {
			foes.get(0).HP = 5000;
			Buff.detach(foes.get(0), com.qsr.customspd.actors.buffs.Burning.class);
			for (Blob b : l.blobs.values()) b.fullyClear();
			Tonic.start(h, Alchemist.FIRE);
		}
		if (f == 10 || f == 90) zap(h, new WandOfFireblast(), foes.get(0).pos);
		if (f >= 4 && f < 130 && f % 2 == 0) shot(dir, String.format("varinha_%03d", f));
		if (f == 131) {
			start = frame + 1;
			kind++;
		}
	}

	private static void talent(String dir, Hero h, int f) {
		if (f == 0) GameScene.show(new com.qsr.customspd.windows.WndInfoTalent(Talent.AL_MANIFEST, 2, null));
		if (f == 8) shot(dir, "talento");
		if (f == 9) {
			hide();
			com.qsr.customspd.windows.WndHero.lastIdx = 1;
			GameScene.show(new com.qsr.customspd.windows.WndHero());
		}
		if (f == 18) shot(dir, "arvore");
		if (f == 19) {
			hide();
			kind++;
		}
	}

	private static void zap(final Hero h, final Wand w, int target) {
		w.level(3);
		com.qsr.customspd.items.Item.curUser = h;
		final Ballistica bolt = new Ballistica(h.pos, target, w.collisionProperties(target));
		h.sprite.zap(target);
		w.fx(bolt, new Callback() {
			@Override
			public void call() {
				w.onZap(bolt);
			}
		});
	}

	private static void shot(String dir, String name) {
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/alq_" + name + ".png"), p, 1, true);
		p.dispose();
	}
}
