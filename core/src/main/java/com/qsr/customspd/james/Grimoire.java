package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.npcs.MirrorImage;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Pushing;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/** Um único item com as quatro magias novas. */
public class Grimoire extends Item {

	private static final String AC_CAST = "CAST";
	private static final String[] SPELLS = {"Chuva de meteoros", "Buraco negro", "Nova de gelo", "Invocar aliado"};

	{
		image = GeneralAsset.ARTIFACT_SPELLBOOK;
		defaultAction = AC_CAST;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	public static class Cooldown extends FlavourBuff {}

	@Override public String name() { return "Grimório"; }
	@Override public String desc() { return "Contém quatro magias. Depois de usar uma, precisa descansar alguns turnos."; }
	@Override public String actionName(String action, Hero hero) {
		return AC_CAST.equals(action) ? "CONJURAR" : super.actionName(action, hero);
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0x8844FF); }

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_CAST);
		return actions;
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_CAST.equals(action)) return;

		if (hero.buff(Cooldown.class) != null){
			GLog.w("O grimório ainda está se recuperando.");
			return;
		}
		GameScene.show(new WndOptions("Grimório", "Escolha a magia:", SPELLS){
			@Override
			protected void onSelect(int index) {
				if (index == 2) {
					frostNova(hero);
					finish(hero);
				} else {
					aim(hero, index);
				}
			}
		});
	}

	private void aim(final Hero hero, final int spell){
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				if (!Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell]){
					GLog.w("Escolha um lugar livre que você esteja vendo.");
					return;
				}
				hero.sprite.zap(cell);
				if (spell == 0) meteors(cell);
				else if (spell == 1) blackHole(cell);
				else if (!summon(hero, cell)) return;
				finish(hero);
			}

			@Override
			public String prompt() {
				return "Escolha o alvo";
			}
		});
	}

	private void finish(Hero hero){
		Buff.affect(hero, Cooldown.class, 10f);
		hero.spendAndNext(1f);
	}

	private void meteors(int cell){
		for (int n : PathFinder.NEIGHBOURS9){
			if (!Dungeon.level.solid[cell + n]) Fx.meteor(cell + n);
		}
		Fx.ring(cell, 0xFF8833, 2f);
		Camera.main.shake(5f, 0.6f);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		for (Char ch : Hit.enemiesNear(cell, 1)){
			Fx.burst(ch.pos, 0xFF5500, 25);
			ch.damage(20 + 2*Dungeon.depth, this);
		}
	}

	private void blackHole(int cell){
		Fx.vortex(cell, 0x9944FF, 4f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		for (Char ch : Hit.enemiesNear(cell, 4)){
			if (!Char.hasProp(ch, Char.Property.IMMOVABLE) && !Char.hasProp(ch, Char.Property.BOSS)){
				//puxa até duas casas em direção ao centro
				for (int step = 0; step < 2; step++){
					int w = Dungeon.level.width();
					int dx = Integer.signum(cell % w - ch.pos % w);
					int dy = Integer.signum(cell / w - ch.pos / w);
					int next = ch.pos + dx + dy * w;
					if (next == ch.pos || !Dungeon.level.passable[next] || Actor.findChar(next) != null) break;
					Actor.addDelayed(new Pushing(ch, ch.pos, next), -1);
					ch.pos = next;
					Dungeon.level.occupyCell(ch);
				}
			}
			if (ch.isAlive()) ch.damage(8 + Dungeon.depth, this);
		}
		Dungeon.observe();
	}

	private void frostNova(Hero hero){
		Fx.ring(hero.pos, 0x99EEFF, 3f);
		Fx.ring(hero.pos, 0xFFFFFF, 1.5f);
		Camera.main.shake(2f, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		for (Char ch : Hit.enemiesNear(hero.pos, 3)){
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			Fx.burst(ch.pos, 0xCCF4FF, 15);
			ch.damage(5 + Dungeon.depth, this);
			if (ch.isAlive()) Buff.affect(ch, Frost.class, 5f);
		}
	}

	private boolean summon(Hero hero, int cell){
		if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null){
			GLog.w("Escolha uma casa vazia.");
			return false;
		}
		MirrorImage ally = new MirrorImage();
		ally.duplicate(hero);
		GameScene.add(ally);
		ScrollOfTeleportation.appear(ally, cell);
		Dungeon.level.occupyCell(ally);
		Fx.vortex(cell, 0x66FFCC, 1.5f);
		return true;
	}
}
