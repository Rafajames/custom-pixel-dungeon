package com.qsr.customspd.james.testes;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.LavaSpikes;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.StaffFx;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;

import java.util.Arrays;

/** Vitrine "espinhos": só o DESENHO dos espinhos de lava da Druida (ainda não é um poder), em três direções. */
public class SpikeShow {

	private static final String VITRINE = System.getenv("JAMES_VITRINE");
	/** "elementos": os quatro tipos de espinho (lava, gelo, ar, grama), um por cena */
	private static final boolean ELEM = "elementos".equals(VITRINE);
	/** "animais": o especial de cada animal da Metamorfa, com os turnos correndo */
	private static final boolean ANIMAL = "animais".equals(VITRINE);
	public static final boolean ON = "espinhos".equals(VITRINE) || ELEM || ANIMAL;
	private static boolean spike() { return ELEM || ANIMAL || scene < 3; }
	/** alvo de cada cena, em casas a partir da Druida; {0,0} = as quatro transformações da Elemental */
	private static final int[][] TARGET = ANIMAL ? new int[][]{{6, 0}, {6, 0}, {7, 0}} : ELEM ? new int[][]{{6, 0}, {6, 0}, {6, 0}, {6, 0}} : new int[][]{{6, 0}, {5, -2}, {-6, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}};
	private static final int SHOT = 10, LENGTH = ANIMAL ? 170 : 90;
	private static int scene = 0, frame = 0;

	private static com.qsr.customspd.plants.Plant.Seed seed(int element) {
		com.qsr.customspd.plants.Plant.Seed s = element == 0 ? new com.qsr.customspd.plants.Firebloom.Seed() : element == 1 ? new com.qsr.customspd.plants.Icecap.Seed()
				: element == 2 ? new com.qsr.customspd.plants.Stormvine.Seed() : new com.qsr.customspd.plants.Sungrass.Seed();
		s.collect();
		return s;
	}

	/** cada especial só vale na forma dele e com a energia cheia */
	private static void rules(Hero hero) {
		boolean ok = true;
		hero.subClass = ElementalForm.SUBCLASS;
		for (int el = 0; el < 4; el++) {
			ElementalForm.eat(hero, seed(el));
			for (int p = com.qsr.customspd.james.Fists.LAVA; p <= com.qsr.customspd.james.Fists.THICKET; p++) {
				ok &= (com.qsr.customspd.james.Fists.formBlock(hero, p, 100) == null) == (el == p - com.qsr.customspd.james.Fists.LAVA);
				ok &= com.qsr.customspd.james.Fists.formBlock(hero, p, 99) != null;
			}
		}
		AutoTest.log((ok ? "OK" : "FALHA") + " especiais da Druida: forma certa e energia cheia");
	}

	/** os ratos de dentro da área apanham e param; o último, de fora, não sofre nada */
	private static void check(Class<? extends com.qsr.customspd.actors.buffs.FlavourBuff> stop) {
		int in = 0, out = 0;
		for (Mob m : Dungeon.level.mobs) {
			if (m.HP < m.HT && m.buff(stop) != null) in++;
			else if (m.HP == m.HT && m.buff(stop) == null) out++;
		}
		AutoTest.log((in == 4 && out == 1 ? "OK" : "FALHA") + " area do especial " + scene + ": " + in + " dentro, " + out + " fora");
	}

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 30f;
			if (!Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine espinhos: area");
				AutoTest.finish();
				return;
			}
		}
		if (scene >= TARGET.length) {
			if (ELEM) rules(hero);
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine espinhos " + TARGET.length + " cenas");
			AutoTest.finish();
			return;
		}
		Vitrine.hideUi();
		hero.HP = hero.HT;
		int left = TARGET[scene][0] < 0 ? 7 : !spike() ? 4 : 0, row = Vitrine.y0 + Vitrine.H / 2;
		int target = Vitrine.cell(Vitrine.x0 + left + TARGET[scene][0], row + TARGET[scene][1]);
		if (frame == 0) {
			for (Mob m : l.mobs.toArray(new Mob[0])) {
				m.destroy();
				if (m.sprite != null) m.sprite.killAndErase();
			}
			for (com.qsr.customspd.items.Heap h : new java.util.ArrayList<>(l.heaps.valueList())) h.destroy();
			for (int y = -2; y < Vitrine.H + 2; y++) for (int x = -1; x < Vitrine.W + 1; x++) {
				int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.map[c] != Terrain.EMPTY && (y >= 0 && y < Vitrine.H && x >= 0 && x < Vitrine.W || !l.solid[c] && !l.water[c])) {
					Level.set(c, Terrain.EMPTY);
					GameScene.updateMap(c);
				}
			}
			hero.pos = Vitrine.cell(Vitrine.x0 + (ANIMAL && scene < 2 ? 5 : left), row);
			hero.sprite.place(hero.pos);
			if (spike()) hero.sprite.turnTo(hero.pos, target);
			else hero.sprite.turnTo(hero.pos, hero.pos + 1);
			hero.sprite.idle();
			if (ELEM) {
				//cada especial com a Druida já na forma dele
				ElementalForm old = hero.buff(ElementalForm.class);
				if (old != null) old.detachQuiet();
				hero.subClass = ElementalForm.SUBCLASS;
				ElementalForm f = com.qsr.customspd.actors.buffs.Buff.affect(hero, ElementalForm.class);
				f.element = scene;
				f.left = 30;
				f.setImmunities();
				((com.qsr.customspd.sprites.HeroSprite) hero.sprite).updateArmor();
			}
			if (ANIMAL) {
				MetaForm old = hero.buff(MetaForm.class);
				if (old != null) old.detach();
				MetaForm m = com.qsr.customspd.actors.buffs.Buff.affect(hero, MetaForm.class);
				m.form = scene == 0 ? MetaForm.LOBO : scene == 1 ? MetaForm.URSO : MetaForm.PASSARO;
				m.enter(hero);
				int w = l.width();
				//urso: três colados, um a 2 casas e um a 4, fora do alcance
				for (int c : scene == 0 ? new int[]{hero.pos + 2, hero.pos - 2, hero.pos + 1 - 2 * w, hero.pos - 1 + 2 * w}
						//pássaro: três na linha (um no próprio alvo) e um fora dela
						: scene == 2 ? new int[]{hero.pos + 2, hero.pos + 4, hero.pos + 6, hero.pos + 3 + 2 * w} : new int[]{hero.pos + 1, hero.pos - 1, hero.pos + w, hero.pos + 2 - w, hero.pos - 4 - w}) Vitrine.rat(c);
				for (Mob r : l.mobs) r.HP = r.HT = 5000;
			} else if (ELEM && scene == 1) {
				//quatro dentro do cone, em distâncias e lados diferentes, e um fora dele, que não pode congelar
				for (int c : new int[]{target - 1, target - 3, target - 2 - l.width(), target - 1 + l.width(), hero.pos + 2 + 2 * l.width()}) Vitrine.rat(c);
				for (Mob m : l.mobs) m.HP = m.HT = 5000;
			} else if (ELEM && scene == 3) {
				for (int c : new int[]{target, target - 2, target - 1 - 2 * l.width(), target + 1 + 2 * l.width(), target - 4 + l.width()}) Vitrine.rat(c);
				for (Mob m : l.mobs) m.HP = m.HT = 5000;
			} else if (spike()) {
				Vitrine.rat(target);
				int back = TARGET[scene][0] < 0 ? -1 : 1;
				Vitrine.rat(target - 2 * back + (scene == 1 ? l.width() : 0));
			}
			Arrays.fill(l.discoverable, true);
			Dungeon.observe();
			Arrays.fill(l.visited, true);
			GameScene.updateFog();
		}
		if (!spike()) {
			if (frame == 0) {
				ElementalForm old = hero.buff(ElementalForm.class);
				if (old != null) old.detach();
				hero.subClass = ElementalForm.SUBCLASS;
			}
			if (frame == SHOT) ElementalForm.eat(hero, seed(scene - 3));
		} else if (ANIMAL) {
			if (frame == SHOT) {
				hero.busy();
				if (scene == 0) com.qsr.customspd.james.AnimalPowers.howl(hero, hero, () -> hero.spendAndNext(1f));
				else if (scene == 2) com.qsr.customspd.james.AnimalPowers.showDive(hero, hero.pos + 6, () -> hero.spendAndNext(1f));
				else com.qsr.customspd.james.AnimalPowers.slam(hero, hero, () -> hero.spendAndNext(1f));
			}
			//depois do uivo o tempo do jogo anda, para ver os inimigos fugirem
			if (scene == 0 && frame > SHOT + 40 && frame < LENGTH - 40 && frame % 16 == 0 && hero.ready) hero.spendAndNext(1f);
		} else if (frame == SHOT && ELEM && scene == 1) {
			//o ataque de verdade: quem congela aqui é o próprio poder
			com.qsr.customspd.james.ElementalPowers.iceCone(hero, hero, target, () -> Camera.main.shake(2f, 0.2f));
		} else if (frame == SHOT && ELEM && scene == 3) {
			com.qsr.customspd.james.ElementalPowers.thicket(hero, hero, target, () -> {});
		} else if (frame == SHOT) {
			hero.sprite.zap(target);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			StaffFx.spikes(hero.sprite.parent, hero.pos, target, () -> Camera.main.shake(3f, 0.25f), ELEM ? scene : 0);
		}
		//segundo empurrão das mãos, que chama a pedra grande
		if (spike() && !ANIMAL && !(ELEM && scene % 2 == 1) && frame == SHOT + Math.round(LavaSpikes.secondPush() * 30)) hero.sprite.zap(target);
		if (!ANIMAL && (!ELEM || scene % 2 == 0)) for (Mob m : l.mobs) {
			boolean main = m.pos == target;
			if (m.sprite != null && (main && frame == SHOT + 26 || !main && frame == SHOT + 17)) {
				m.sprite.flash();
				m.sprite.bloodBurstA(hero.sprite.center(), 12);
			}
		}
		Vitrine.camera();
		Vitrine.capture(dir, String.format("espinhos_%d_%03d", scene, frame));
		if (ANIMAL && scene == 2 && frame == SHOT + 40) {
			int hurt = 0;
			for (Mob m : l.mobs) if (m.HP < m.HT) hurt++;
			AutoTest.log((hurt == 3 && hero.pos == target ? "OK" : "FALHA") + " especial 2: " + hurt + " atingidos, pousou " + (hero.pos == target ? "no fim" : "no lugar errado"));
		}
		if (ANIMAL && scene == 1 && frame == SHOT + 14) check(com.qsr.customspd.actors.buffs.Paralysis.class);
		if (ELEM && frame == LENGTH && scene == 1) check(com.qsr.customspd.actors.buffs.Frost.class);
		if (ELEM && frame == LENGTH && scene == 3) check(com.qsr.customspd.actors.buffs.Roots.class);
		if (++frame > LENGTH) {
			scene++;
			frame = 0;
		}
	}
}
