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
import com.qsr.customspd.james.Melting;
import com.qsr.customspd.james.Mixtures;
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
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Vitrine "pocoes": o Alquimista. Primeiro a cena do vídeo (frasco surpresa, beber fogo, bater), depois cada uma das 12
 * poções bebida e jogada, conferindo o efeito. Câmera parada, no zoom do celular.
 */
public class PotionShow {

	public static final boolean ON = "pocoes".equals(System.getenv("JAMES_VITRINE")) || AlchemyShow.ON;
	private static final int VIDEO = 210, DRINK = 44, THROW = 110;

	private static boolean burned = false;
	private static int waited = 0;
	private static int frame = -170, start = VIDEO + Alchemist.KINDS * DRINK, kind = 0, wait = 0, failed = 0;
	static final ArrayList<Mob> foes = new ArrayList<>();

	static void check(boolean ok, String what) {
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
			//cena nova só na vez do herói: preparar com os turnos andando mexe na lista de atores enquanto ela é lida
			if (!AlchemyShow.ON && (frame == start || kind == 2 * Alchemist.KINDS + 2) && !(h.ready && com.qsr.customspd.actors.Actor.isActing(h)) && ++waited < 900) return;
			h.HP = h.HT;
			h.exp = 0;
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof com.qsr.customspd.effects.BadgeBanner) g.killAndErase();
			if (AlchemyShow.ON) {
				if (AlchemyShow.frame(dir, h, l, frame)) {
					Game.fixedStep = 0;
					AutoTest.log((failed == 0 ? "OK" : "FALHA") + " vitrine alquimia ou frasco, falhas: " + failed);
					AutoTest.finish();
					return;
				}
			} else if (frame < VIDEO) video(dir, h, l);
			else if (kind < Alchemist.KINDS) drinks(dir, h, l, (frame - VIDEO) % DRINK);
			else if (kind < 2 * Alchemist.KINDS) shatters(dir, h, l, frame - start);
			else if (kind == 2 * Alchemist.KINDS) wands(dir, h, l, frame - start);
			else if (kind == 2 * Alchemist.KINDS + 1) talent(dir, h, frame - start);
			else if (kind == 2 * Alchemist.KINDS + 2) rules(h, l);
			else if (kind <= 2 * Alchemist.KINDS + 2 + Mixtures.COUNT) mixture(dir, h, l, frame - start);
			else if (kind == 2 * Alchemist.KINDS + 3 + Mixtures.COUNT) melting(dir, h, l, frame - start);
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

	static int cell(int x) {
		return Vitrine.cell(Vitrine.x0 + x, row());
	}

	static void clear(Level l) {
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

	static Mob foe(Level l, Mob m, int at) {
		m.HP = m.HT = 5000;
		m.EXP = 0;
		m.pos = at;
		m.state = m.PASSIVE;
		GameScene.add(m);
		l.occupyCell(m);
		foes.add(m);
		return m;
	}

	static void stand(Hero h, Level l, int x) {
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

	static void hide() {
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
			check(h.buff(Tonic.class) == null && Tonic.wand(h, new WandOfFireblast(), 10) == 10, "sem o talento o elemento não gira");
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
			check(Tonic.has(h, Alchemist.FIRE), "bebeu fogo e ficou fortalecido");
		}
		if (frame == 95 && h.pos == cell(1) && ++wait < 300) {
			if (h.ready && h.handle(cell(5))) h.next();
			return;
		}
		//o golpe pode errar e o fogo pode apagar antes do fim: vale ter queimado alguma vez
		if (frame >= 125 && foes.get(0).buff(com.qsr.customspd.actors.buffs.Burning.class) != null) burned = true;
		if (frame >= 125 && frame < 166 && (frame < 160 || !burned) && frame % 5 == 0 && h.ready && h.handle(foes.get(0).pos)) h.next();
		if (frame == 170) check(burned, "golpe com fogo queima o inimigo");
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
			check(Alchemist.drink(h, p) && Tonic.has(h, kind), "beber " + p.name());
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
			start = frame + 1;
			kind++;
		}
	}

	static void points(Hero h, Talent t, int points) {
		for (java.util.LinkedHashMap<Talent, Integer> tier : h.talents) if (tier.containsKey(t)) tier.put(t, points);
		if (h.pointsInTalent(t) != points) h.talents.get(2).put(t, points);
	}

	/** os 14 talentos (James, 27/12), um por um, pela conta */
	private static void rules(Hero h, Level l) {
		clear(l);
		stand(h, l, 1);
		Alembic a = Alchemist.alembic(h);
		for (int k = 0; k < Alchemist.KINDS; k++) while (a.take(k)) ;
		for (Talent t : Alchemist.OWN) check(h.talents.get(0).containsKey(t) || h.talents.get(1).containsKey(t), "na árvore: " + t.title());

		a.essence = 0;
		points(h, Talent.AL_HERB_MEAL, 2);
		Talent.onFoodEaten(h, 0, null);
		check(a.essence == 20, "Refeição de Ervas: " + a.essence);

		points(h, Talent.AL_NOSE, 2);
		int known = 0;
		for (int i = 0; i < 400; i++) if (Random.Int(100) < 25 * h.pointsInTalent(Talent.AL_NOSE)) known++;
		check(known > 150 && known < 250, "Olfato Apurado: " + known + " de 400");
		com.qsr.customspd.items.potions.Potion p = new com.qsr.customspd.items.potions.PotionOfPurity();
		check(p.doPickUp(h, h.pos), "poção apanhada");
		h.ready = true;
		p.detachAll(h.belongings.backpack);

		h.HP = h.HT / 5;
		int before = h.HP;
		points(h, Talent.AL_EMERGENCY, 2);
		points(h, Talent.AL_GOOD_DRAUGHT, 3);
		Mixtures.drink(h, Mixtures.SHELL);
		check(h.shielding() == 8, "Gole de Emergência: escudo " + h.shielding());
		check(h.HP - before == Math.round(h.HT * 0.09f), "Bom Trago: curou " + (h.HP - before) + " de " + h.HT);
		check(Tonic.has(h, Alchemist.HEALING) && Tonic.has(h, Alchemist.PARALYTIC) && Tonic.taken(h, 10) == 5, "Casca Viva: os dois efeitos");

		points(h, Talent.AL_DOUBLE_SIP, 0);
		Tonic.start(h, Alchemist.STRENGTH);
		check(h.buffs(Tonic.class).size() == 1, "sem Gole Duplo, um efeito só");
		points(h, Talent.AL_DOUBLE_SIP, 3);
		Tonic.start(h, Alchemist.MIND);
		check(h.buffs(Tonic.class).size() == 2 && Tonic.has(h, Alchemist.STRENGTH), "Gole Duplo: dois efeitos");
		for (Tonic t : h.buffs(Tonic.class)) if (t.kind == Alchemist.STRENGTH) check(t.left == 7, "a sobra dura 7 turnos: " + t.left);
		Tonic.start(h, Alchemist.PURITY);
		check(h.buffs(Tonic.class).size() == 2 && !Tonic.has(h, Alchemist.STRENGTH), "nunca passa de dois");
		points(h, Talent.AL_DOUBLE_SIP, 0);

		Tonic.start(h, Alchemist.INVISIBILITY);
		check(Alembic.cost(h, Alchemist.FROST) == 10 && Tonic.damage(h, 10) == 10, "escondido: preparar custa metade e o golpe é normal");
		Tonic.reveal(h);
		check(Alembic.cost(h, Alchemist.FROST) == 20, "atacar acaba com a oficina escondida");

		points(h, Talent.AL_BIG_ALEMBIC, 3);
		int put = 0;
		while (a.fill(Alchemist.FIRE)) put++;
		check(put == 9, "Alambique Maior: " + put);
		points(h, Talent.AL_STEADY_HAND, 2);
		int kept = 0;
		for (int i = 0; i < 1000; i++) if (Random.Int(100) < 10 * h.pointsInTalent(Talent.AL_STEADY_HAND)) kept++;
		check(kept > 150 && kept < 250, "Mão Firme: " + kept + " de 1000");
		points(h, Talent.AL_STEADY_HAND, 0);

		float weak = 0, strong = 0;
		for (int i = 0; i < 4000; i++) weak += a.acidRoll(h) / 4000f;
		points(h, Talent.AL_REINFORCED, 3);
		for (int i = 0; i < 4000; i++) strong += a.acidRoll(h) / 4000f;
		check(strong / weak > 1.08f && strong / weak < 1.22f, "Frasco Reforçado: " + weak + " vira " + strong);

		points(h, Talent.AL_HARVEST, 2);
		points(h, Talent.AL_NO_WASTE, 3);
		Mob dead = foe(l, new Gnoll(), cell(5));
		a.essence = 0;
		dead.die(null);
		check(a.essence == 14, "Colheita de Essência: " + a.essence);
		dead = foe(l, new Gnoll(), cell(5));
		dead.HP = 1;
		a.essence = 0;
		Alchemist.hurt(h, dead, 5);
		check(!dead.isAlive() && a.essence == 29, "Nada se Perde: " + a.essence);

		points(h, Talent.AL_TANNED, 2);
		Alchemist.fumes(h);
		check(h.isImmune(com.qsr.customspd.actors.buffs.Burning.class) && h.isImmune(com.qsr.customspd.actors.blobs.ToxicGas.class), "Pele Curtida: imune com 2 pontos");
		points(h, Talent.AL_TANNED, 1);
		check(!h.isImmune(com.qsr.customspd.actors.buffs.Burning.class) && h.resist(com.qsr.customspd.actors.buffs.Burning.class) < 0.6f, "Pele Curtida: metade com 1 ponto");
		Buff.detach(h, Alchemist.Fumes.class);

		points(h, Talent.AL_LIVING_ELEMENT, 3);
		Mob foe = foe(l, new Gnoll(), cell(2));
		Tonic.start(h, Alchemist.TOXIC);
		int touched = 0;
		for (int i = 0; i < 400; i++) {
			Tonic.onDefend(h, foe);
			if (foe.buff(com.qsr.customspd.actors.buffs.Poison.class) != null) touched++;
			Buff.detach(foe, com.qsr.customspd.actors.buffs.Poison.class);
		}
		check(touched > 80 && touched < 160, "Elemento Vivo: " + touched + " de 400");
		points(h, Talent.AL_LIVING_ELEMENT, 0);

		points(h, Talent.AL_STICKY_ACID, 2);
		points(h, Talent.AL_UNSTABLE, 1);
		check(Mixtures.unlocked(h, Mixtures.STEAM) && !Mixtures.unlocked(h, Mixtures.SHARDS), "1 ponto: 2 misturas");
		points(h, Talent.AL_UNSTABLE, 3);
		check(Mixtures.unlocked(h, Mixtures.GIANT), "3 pontos: 6 misturas");
		while (a.take(Alchemist.FIRE)) ;
		a.fill(Alchemist.FIRE);
		a.fill(Alchemist.TOXIC);
		a.fill(Alchemist.FROST);
		a.fill(Alchemist.STRENGTH);
		a.fill(Alchemist.HEALING);
		a.fill(Alchemist.PARALYTIC);
		kind++;
		start = frame + 1;
	}

	/** armas: a leve se equipa, a pesada só derrete */
	private static void melting(String dir, Hero h, Level l, int f) {
		Alembic a = Alchemist.alembic(h);
		if (f == 0) {
			clear(l);
			stand(h, l, 1);
			h.sprite.scale.set(1);
			for (Class<?> c : com.qsr.customspd.items.Generator.Category.WEP_T1.classes) melee(h, c);
			for (Class<?> c : com.qsr.customspd.items.Generator.Category.WEP_T2.classes) melee(h, c);
			for (Class<?> c : com.qsr.customspd.items.Generator.Category.WEP_T3.classes) melee(h, c);
			for (Class<?> c : com.qsr.customspd.items.Generator.Category.WEP_T4.classes) melee(h, c);
			for (Class<?> c : com.qsr.customspd.items.Generator.Category.WEP_T5.classes) melee(h, c);
			com.qsr.customspd.items.weapon.melee.MeleeWeapon axe = new com.qsr.customspd.items.weapon.melee.Greataxe();
			axe.identify();
			axe.collect(h.belongings.backpack);
			com.qsr.customspd.items.weapon.melee.MeleeWeapon sword = new com.qsr.customspd.items.weapon.melee.Sword();
			sword.upgrade();
			sword.identify();
			sword.collect(h.belongings.backpack);
			check(Melting.inBag(h).size() == 2 && Melting.worth(axe) == 50 && Melting.worth(sword) == 35, "duas pesadas na mochila: 50 e 35");
			a.essence = 10;
			GameScene.show(new com.qsr.customspd.windows.WndUseItem(null, axe));
		}
		if (f == 8) {
			shot(dir, "arma_pesada");
			hide();
			GameScene.show(new WndAlembic(a, h));
		}
		if (f == 16) {
			shot(dir, "menu_derreter");
			hide();
			Melting.ask(h, Melting.inBag(h).get(0));
		}
		if (f == 24) {
			shot(dir, "derreter_pergunta");
			hide();
		}
		if (f == 30) check(Melting.melt(h, Melting.inBag(h).get(0)) && a.essence > 10 && Melting.inBag(h).size() == 1, "derreteu: essência " + a.essence);
		if (f >= 28 && f < 80 && f % 2 == 0) shot(dir, String.format("derrete_%02d", f));
		if (f == 80) {
			a.essence = Alembic.MAX;
			check(!Melting.melt(h, Melting.inBag(h).get(0)) && Melting.inBag(h).size() == 1, "cheio: não gasta a arma");
			kind++;
			start = frame + 1;
		}
	}

	private static void melee(Hero h, Class<?> c) {
		com.qsr.customspd.items.weapon.melee.MeleeWeapon w = (com.qsr.customspd.items.weapon.melee.MeleeWeapon) Reflection.newInstance(c);
		if (w instanceof com.qsr.customspd.items.weapon.melee.MagesStaff) return;
		boolean heavy = Melting.heavy(h, w);
		java.util.ArrayList<String> actions = w.actions(h);
		check(actions.contains("EQUIP") && heavy == actions.contains(Melting.AC_MELT), (heavy ? "pesada, equipa e derrete: " : "leve, equipa: ") + w.name() + " (" + w.tier + ")");
	}

	/** cada mistura filmada; a primeira começa pelo menu e por um frasco ácido */
	private static void mixture(String dir, Hero h, Level l, int f) {
		int mix = kind - 2 * Alchemist.KINDS - 3;
		Alembic a = Alchemist.alembic(h);
		if (f == 0) {
			clear(l);
			stand(h, l, mix == Mixtures.GIANT ? 4 : 1);
			h.sprite.scale.set(1);
			for (com.qsr.customspd.actors.buffs.ShieldBuff b : h.buffs(com.qsr.customspd.actors.buffs.ShieldBuff.class)) b.detach();
			foe(l, new Gnoll(), cell(mix == Mixtures.GIANT ? 5 : 6));
			if (Mixtures.thrown(mix)) {
				foe(l, new Gnoll(), cell(6) - l.width());
				foe(l, new Gnoll(), cell(7));
				if (mix == 0) GameScene.show(new WndAlembic(a, h));
			}
		}
		if (mix == 0 && f == 8) {
			shot(dir, "menu_misturas");
			hide();
			new WndAlembic(a, h).mixture(0);
		}
		if (mix == 0 && f == 14) {
			shot(dir, "menu_nuvem");
			hide();
		}
		if (f == 20) {
			if (Mixtures.thrown(mix)) new Mixtures.Flask(mix).cast(h, cell(6));
			else Mixtures.drink(h, mix);
		}
		if (mix == Mixtures.GIANT && (f == 50 || f == 62 || f == 74) && h.ready && h.handle(foes.get(0).pos)) h.next();
		if (f >= 16 && f < 90 && f % 2 == 0) shot(dir, String.format("mistura_%d_%02d", mix, f));
		if (f == 100) {
			if (Mixtures.thrown(mix)) {
				StringBuilder what = new StringBuilder();
				int hurt = 0;
				for (Mob m : foes) {
					hurt += 5000 - m.HP;
					for (Buff b : m.buffs()) what.append(" ").append(b.getClass().getSimpleName());
				}
				check(hurt > 0 && foes.get(0).HP < 5000 && foes.get(2).HP < 5000, Mixtures.name(mix) + ": dano " + hurt + "," + what);
			} else {
				check(h.buffs(Tonic.class).size() == 2, Mixtures.name(mix) + ": dois efeitos juntos");
				if (mix == Mixtures.GIANT) {
					check(h.sprite.scale.x > 1.2f, "Sangue de Gigante: cresceu");
					Bundle b = new Bundle();
					b.put("t", h.buff(Tonic.class));
					check(((Tonic) b.get("t")).kind == h.buff(Tonic.class).kind, "mistura salva igual");
					for (Tonic t : h.buffs(Tonic.class)) t.detach();
					check(h.sprite.scale.x == 1f, "Sangue de Gigante: voltou ao tamanho");
				}
			}
			kind++;
			start = frame + 1;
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

	static void shot(String dir, String name) {
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/alq_" + name + ".png"), p, 1, true);
		p.dispose();
	}
}
