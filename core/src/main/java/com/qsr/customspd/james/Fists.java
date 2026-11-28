package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Adrenaline;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.npcs.MirrorImage;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.effects.Pushing;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Blindness;

import java.util.ArrayList;
import java.util.HashSet;

/** Marca o personagem Lutador e guarda a energia e os poderes dele. */
public class Fists extends Item {

	private static final String AC_USE = "USE";
	private static final String ENERGY = "energy";

	private static final String[] NAMES = {"Punho de Fogo", "Rajada", "Palma do Trovão", "Chute Tornado",
			"Onda de Impacto", "Passo Sombra", "Onda Ancestral", "Lâmina Esmeralda", "Aura Suprema",
			"Invocar Aliado", "Exército", "Golpe de Gelo",
			"Teleporte", "Curar", "Luz Guia", "Escudo Sagrado", "Luz Sagrada"};
	static final String[] INFO = {
			"Soco em chamas num inimigo ao lado: dano dobrado e fogo.", "Cinco golpes seguidos num inimigo ao lado.",
			"Raio que atinge o alvo e os inimigos próximos.", "Joga o inimigo ao lado para longe e paralisa.",
			"Onda ao seu redor: empurra e machuca todos perto.", "Aparece ao lado do inimigo e ataca.",
			"Feixe de energia em linha reta, dano enorme.", "Corte à distância que atinge tudo no caminho.",
			"Mais dano e velocidade por 15 turnos.", "Chama um aliado.", "Chama três aliados.",
			"Golpe que congela o inimigo ao lado.", "Vá para qualquer lugar que você já explorou.",
			"Recupera metade da vida.", "Disparo de luz à distância que cega o inimigo.",
			"Cria um escudo que absorve dano.", "Todos os inimigos à vista tomam dano e ficam cegos."};
	private static final int[] LEVELS = {1, 1, 4, 6, 8, 10, 12, 12, 15, 1, 8, 4, 1, 1, 1, 1, 1};
	private static final int[] COSTS  = {20, 30, 30, 25, 40, 30, 60, 50, 70, 40, 80, 25, 20, 35, 20, 30, 60};

	private int energy = 100;

	/** poder sempre liberado de cada personagem (os outros também vêm pelo kit ou pelo nível) */
	private static int signature(){
		HeroClass cls = Dungeon.hero == null ? HeroClass.FIGHTER : Dungeon.hero.heroClass;
		if (cls == HeroClass.SPECTRAL) return 5;
		if (cls == HeroClass.SUMMONER) return 9;
		if (cls == HeroClass.CLERIC) return 13;
		return 0;
	}

	{
		image = GeneralAsset.MASTERY;
		defaultAction = AC_USE;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	/** transformação temporária */
	public static class Aura extends FlavourBuff {}

	public static Fists of(Hero hero){
		return hero == null || hero.belongings == null ? null : hero.belongings.getItem(Fists.class);
	}

	/** dano do soco desarmado, cresce com o nível */
	public static int punch(Hero hero){
		int dmg = Random.NormalIntRange(2 + hero.lvl, 8 + 2 * hero.lvl);
		return hero.buff(Aura.class) != null ? Math.round(dmg * 1.5f) : dmg;
	}

	/** chamado quando um golpe comum do herói acerta */
	public static void onHit(Hero hero, Char enemy){
		Fists f = of(hero);
		if (f == null) return;
		f.energy = Math.min(100, f.energy + 12);
		if (hero.heroClass == HeroClass.FIGHTER && hero.belongings.weapon() == null) Fx.burst(enemy.pos, hero.buff(Aura.class) != null ? 0xFFDD33 : 0x66CCFF, 6);
		updateQuickslot();
	}

	@Override public String name() { return "Livro de Poderes"; }
	@Override public String desc() {
		return "Abra para usar os poderes. Energia: " + energy + "/100. Cada golpe acertado recupera energia. "
				+ "Com o kit inicial ligado todos já vêm liberados; sem ele, aparecem conforme o nível.";
	}
	@Override public String status() { return energy + "%"; }
	@Override public String actionName(String action, Hero hero) {
		return AC_USE.equals(action) ? "ABRIR" : super.actionName(action, hero);
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0x33CCFF); }

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_USE.equals(action)) return;

		ArrayList<Integer> known = new ArrayList<>();
		//teleporte, cura e os poderes sagrados primeiro
		for (int n = 0; n < NAMES.length; n++){
			int i = (n + 12) % NAMES.length;
			if (Cheats.startKit() || hero.lvl >= LEVELS[i] || i == signature() || i == 12){
				known.add(i);
			}
		}
		GameScene.show(new WndTome(energy, known){
			@Override
			protected void onPick(int power) {
				choose(hero, power);
			}
		});
	}

	static String label(int power){ return NAMES[power] + " " + COSTS[power]; }
	static String title(int power){ return NAMES[power]; }

	private void choose(final Hero hero, final int power){
		if (!Cheats.charges() && energy < COSTS[power]){
			GLog.w("Energia insuficiente.");
			return;
		}
		if (power == 12){
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell != null) teleport(hero, cell);
				}

				@Override
				public String prompt() {
					return "Teleportar para onde?";
				}
			});
		} else if (power == 13){
			int heal = Math.max(1, hero.HT / 2);
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			hero.sprite.showStatus(0x00FF00, "+" + heal);
			Fx.ring(hero.pos, 0x66FF66, 1.2f);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			finish(hero, power, 1f);
		} else if (power == 15){
			Buff.affect(hero, Barrier.class).setShield(10 + hero.lvl * 3);
			Fx.ring(hero.pos, 0xFFEE88, 1.2f);
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
			finish(hero, power, 1f);
		} else if (power == 16){
			Camera.main.shake(4f, 0.5f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Fx.ring(hero.pos, 0xFFFFDD, 3f);
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])){
				if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos]) continue;
				Fx.burst(ch.pos, 0xFFFFAA, 20);
				ch.damage(punch(hero) * 2, this);
				if (ch.isAlive()) Buff.prolong(ch, Blindness.class, 5f);
			}
			finish(hero, power, 1f);
		} else if (power == 4){
			shockwave(hero);
			finish(hero, power, 1f);
		} else if (power == 8){
			aura(hero);
			finish(hero, power, 1f);
		} else if (power == 9 || power == 10){
			if (summon(hero, power == 9 ? 1 : 3)) finish(hero, power, 1f);
		} else {
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell != null) aimed(hero, power, cell);
				}

				@Override
				public String prompt() {
					return "Escolha o alvo";
				}
			});
		}
	}

	private void finish(Hero hero, int power, float time){
		if (!Cheats.charges()) energy -= COSTS[power];
		updateQuickslot();
		hero.spendAndNext(time);
	}

	private void aimed(Hero hero, int power, int cell){
		if (cell == hero.pos || !Dungeon.level.heroFOV[cell]){
			GLog.w("Escolha um alvo que você esteja vendo.");
			return;
		}
		if (power == 6 || power == 7){
			hero.sprite.zap(cell);
			if (power == 6) beam(hero, cell);
			else blade(hero, cell);
			finish(hero, power, power == 6 ? 2f : 1f);
			return;
		}

		Char target = Actor.findChar(cell);
		if (target == null || target.alignment != Char.Alignment.ENEMY){
			GLog.w("Escolha um inimigo.");
			return;
		}
		if (power == 14){
			hero.sprite.zap(target.pos);
			Fx.burst(target.pos, 0xFFFFAA, 25);
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			target.damage(punch(hero) * 2, this);
			if (target.isAlive()) Buff.prolong(target, Blindness.class, 5f);
			finish(hero, power, 1f);
			return;
		}
		if (power == 5){
			if (!shadowStep(hero, target)) return;
		} else if (power != 2 && power != 14 && !Dungeon.level.adjacent(hero.pos, target.pos)){
			GLog.w("Esse poder só alcança um inimigo ao seu lado.");
			return;
		}

		hero.sprite.zap(target.pos);
		if (power == 0){
			Fx.burst(target.pos, 0xFF6600, 30);
			Fx.ring(target.pos, 0xFFAA22, 1f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			target.damage(punch(hero) * 2, this);
			if (target.isAlive()) Buff.affect(target, Burning.class).reignite(target);
		} else if (power == 1){
			for (int i = 0; i < 5 && target.isAlive(); i++){
				Fx.slash(target.pos, i % 2 == 0 ? 0xFFFFFF : 0x66CCFF);
				target.damage(Math.max(1, punch(hero) * 3 / 5), this);
			}
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
		} else if (power == 2){
			hero.sprite.parent.addToFront(new Lightning(hero.pos, target.pos, null));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			for (Char ch : Hit.enemiesNear(target.pos, 3)){
				if (!Dungeon.level.heroFOV[ch.pos]) continue;
				if (ch != target) hero.sprite.parent.addToFront(new Lightning(target.pos, ch.pos, null));
				Fx.burst(ch.pos, 0xFFFF66, 12);
				ch.damage(punch(hero), this);
			}
		} else if (power == 11){
			Fx.burst(target.pos, 0xCCF4FF, 30);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			target.damage(punch(hero) * 3 / 2, this);
			if (target.isAlive()) Buff.affect(target, Frost.class, 5f);
		} else if (power == 3){
			Fx.vortex(target.pos, 0xAAEEFF, 1.5f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
			push(target, hero.pos, 4);
			target.damage(punch(hero) * 2, this);
			if (target.isAlive()) Buff.affect(target, Paralysis.class, 2f);
		} else {
			Fx.vortex(target.pos, 0x7733AA, 1.2f);
			target.damage(punch(hero) * 2, this);
		}
		Camera.main.shake(3f, 0.25f);
		finish(hero, power, 1f);
	}

	private void teleport(Hero hero, int cell){
		boolean known = Dungeon.level.visited[cell] || Dungeon.level.mapped[cell];
		if (!known || !Dungeon.level.passable[cell] || Actor.findChar(cell) != null){
			GLog.w("Escolha um lugar livre que você já conheça.");
			return;
		}
		Fx.vortex(hero.pos, 0x66CCFF, 1f);
		ScrollOfTeleportation.appear(hero, cell);
		Dungeon.level.occupyCell(hero);
		Dungeon.observe();
		GameScene.updateFog();
		finish(hero, 12, 1f);
	}

	private void push(Char ch, int from, int cells){
		if (Char.hasProp(ch, Char.Property.IMMOVABLE) || Char.hasProp(ch, Char.Property.BOSS)) return;
		int w = Dungeon.level.width();
		int dx = Integer.signum(ch.pos % w - from % w);
		int dy = Integer.signum(ch.pos / w - from / w);
		for (int i = 0; i < cells; i++){
			int next = ch.pos + dx + dy * w;
			if (next == ch.pos || !Dungeon.level.passable[next] || Actor.findChar(next) != null) break;
			Actor.addDelayed(new Pushing(ch, ch.pos, next), -1);
			ch.pos = next;
			Dungeon.level.occupyCell(ch);
		}
	}

	private void shockwave(Hero hero){
		Fx.ring(hero.pos, 0xFFFFFF, 2.5f);
		Fx.ring(hero.pos, 0x66CCFF, 1.5f);
		Camera.main.shake(5f, 0.4f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		for (Char ch : Hit.enemiesNear(hero.pos, 2)){
			push(ch, hero.pos, 2);
			ch.damage(punch(hero) * 3 / 2, this);
		}
		Dungeon.observe();
	}

	private boolean shadowStep(Hero hero, Char target){
		for (int n : PathFinder.NEIGHBOURS8){
			int c = target.pos + n;
			if (c == hero.pos) return true;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null){
				Fx.vortex(hero.pos, 0x7733AA, 1f);
				ScrollOfTeleportation.appear(hero, c);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
				return true;
			}
		}
		GLog.w("Não há espaço ao lado do alvo.");
		return false;
	}

	private void beam(Hero hero, int cell){
		Camera.main.shake(6f, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		Fx.vortex(hero.pos, 0xFFDD44, 2f);
		int dmg = punch(hero) * 4;
		for (int c : new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).path){
			if (c == hero.pos) continue;
			if (Dungeon.level.solid[c]) break;
			Fx.burst(c, 0xFFD633, 16);
			Fx.ring(c, 0xFFFFCC, 0.6f);
			Char ch = Actor.findChar(c);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) ch.damage(dmg, this);
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
	}

	private void blade(Hero hero, int cell){
		Camera.main.shake(3f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
		HashSet<Char> hit = new HashSet<>();
		for (int c : new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID).path){
			if (c == hero.pos) continue;
			if (Dungeon.level.solid[c]) break;
			Fx.slash(c, 0x33FF88);
			Fx.slash(c, 0xCCFFDD);
			hit.addAll(Hit.enemiesNear(c, 1));
		}
		for (Char ch : hit){
			ch.damage(punch(hero) * 2, this);
		}
	}

	private boolean summon(Hero hero, int amount){
		int made = 0;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = hero.pos + n;
			if (made < amount && Dungeon.level.passable[c] && Actor.findChar(c) == null){
				MirrorImage ally = new MirrorImage();
				ally.duplicate(hero);
				GameScene.add(ally);
				ScrollOfTeleportation.appear(ally, c);
				Dungeon.level.occupyCell(ally);
				Fx.vortex(c, 0x66FF99, 1.2f);
				made++;
			}
		}
		if (made == 0) GLog.w("Não há espaço para invocar.");
		return made > 0;
	}

	private void aura(Hero hero){
		Buff.prolong(hero, Aura.class, 15f);
		Buff.prolong(hero, Adrenaline.class, 15f);
		Fx.ring(hero.pos, 0xFFDD33, 2f);
		Fx.vortex(hero.pos, 0xFFEE88, 2f);
		Camera.main.shake(4f, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		GLog.p("Aura Suprema! Mais dano e velocidade por 15 turnos.");
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ENERGY, energy);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		energy = bundle.getInt(ENERGY);
	}
}
