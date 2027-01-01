package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.artifacts.Artifact;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Chave Esqueleto — artefato do Shattered 4.0, com a abertura automática que já era nossa.
 * Equipada, abre portas trancadas e baús (dourados e de cristal) quando falta a chave do andar,
 * gastando uma carga. As cargas voltam com o tempo; subir de nível dá mais cargas e recarga
 * mais rápida. Não abre a saída do chefe. Usada à mão, tranca portas e ergue uma parede de ar por 10 turnos.
 */
public class MasterKey extends Artifact {

	{
		image = GeneralAsset.SKELETON_KEY;
		levelCap = 10;
		charge = 3;
		chargeCap = 3;
		defaultAction = AC_INSERT;
	}

	public static final String AC_INSERT = "INSERT";

	@Override public String name() { return Tr.t("bone key"); }

	@Override
	public String actionName(String action, Hero hero) {
		return action.equals(AC_INSERT) ? Tr.t("INSERT") : super.actionName(action, hero);
	}

	@Override
	public java.util.ArrayList<String> actions(Hero hero) {
		java.util.ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && hero.buff(MagicImmune.class) == null && !cursed) actions.add(AC_INSERT);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_INSERT) || hero.buff(MagicImmune.class) != null) return;
		curUser = hero;
		if (!isEquipped(hero)) GLog.i(Messages.get(Artifact.class, "need_to_equip"));
		else if (cursed) GLog.w(Tr.t("It doesn't work while cursed.").trim());
		else GameScene.selectCell(targeter);
	}

	@Override
	public String desc() {
		String text = Tr.t("An old bone key that molds itself to any lock. While it is equipped, locked doors and golden or crystal chests open even without the floor's key, spending one charge. Charges return over time.");
		if (isEquipped(com.qsr.customspd.Dungeon.hero)) {
			text += Tr.t("\n\nCharges: ") + charge + "/" + chargeCap + ".";
			if (cursed) text += Tr.t(" It doesn't work while cursed.");
		}
		if (isEquipped(com.qsr.customspd.Dungeon.hero) && !cursed) {
			text += Tr.t("\n\nUse it on a door next to you to lock it (2 charges): only you can open it again. Use it on empty space to lock the air in front of you: a wall 3 tiles wide that lasts 10 turns (2 charges). Both push away whoever is there.");
		}
		return text;
	}

	private void updateCap() {
		chargeCap = 3 + level() / 2; //3 no nível 0, 8 no nível 10
	}

	@Override
	public com.qsr.customspd.items.Item upgrade() {
		super.upgrade();
		updateCap();
		return this;
	}

	/** a chave equipada e com carga, ou null */
	public static MasterKey ready(Hero hero) {
		if (hero == null || hero.belongings == null || hero.buff(MagicImmune.class) != null) return null;
		MasterKey key = null;
		if (hero.belongings.artifact instanceof MasterKey) key = (MasterKey) hero.belongings.artifact;
		else if (hero.belongings.misc instanceof MasterKey) key = (MasterKey) hero.belongings.misc;
		return key != null && !key.cursed && key.charge > 0 ? key : null;
	}

	private void spendCharges(int n) {
		if (!Cheats.charges()) charge -= n;
		if (++exp >= 2 + level() && level() < levelCap) {
			exp = 0;
			upgrade();
			GLog.p(Tr.t("The Bone Key grew stronger!"));
		}
		updateQuickslot();
	}

	/** gasta uma carga no lugar da chave; devolve true se abriu */
	public static boolean use(Hero hero) {
		MasterKey key = ready(hero);
		if (key == null) return false;
		key.spendCharges(1);
		GLog.i(Tr.t("The Bone Key opened the lock (") + key.charge + "/" + key.chargeCap + ").");
		updateQuickslot();
		return true;
	}

	@Override
	public void charge(Hero target, float amount) {
		gain(0.25f * amount);
	}

	private void gain(float amount) {
		if (cursed || charge >= chargeCap) return;
		partialCharge += amount;
		while (partialCharge >= 1 && charge < chargeCap) {
			partialCharge--;
			charge++;
			updateQuickslot();
		}
		if (charge >= chargeCap) partialCharge = 0;
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act() {
			//uma carga a cada 120 turnos quando quase cheia, 60 quando vazia no nível 10 (como no Shattered)
			if (target.buff(MagicImmune.class) == null) gain(1f / (120f - Math.min(60f, (chargeCap - charge) * 7.5f)));
			spend(TICK);
			return true;
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		updateCap();
	}

	// ---------------- trancar portas e o ar (Shattered 4.0) ----------------

	private final CellSelector.Listener targeter = new CellSelector.Listener() {

		@Override
		public String prompt() { return Tr.t("Choose a door or a direction"); }

		@Override
		public void onSelect(Integer target) {
			if (target == null || !(Dungeon.level.visited[target] || Dungeon.level.mapped[target])) return;
			if (target == curUser.pos) {
				GLog.w(Tr.t("There's nothing to lock there."));
				return;
			}
			if (charge < 2) {
				GLog.i(Tr.t("Locking requires 2 charges."));
				return;
			}
			if (Dungeon.level.adjacent(target, curUser.pos)) {
				int terr = Dungeon.level.map[target];
				if (terr == Terrain.HERO_LKD_DR) {
					unlock(target);
					return;
				}
				if (terr == Terrain.DOOR || terr == Terrain.OPEN_DOOR) {
					lock(target);
					return;
				}
				if (terr == Terrain.LOCKED_DOOR || terr == Terrain.CRYSTAL_DOOR || terr == Terrain.LOCKED_EXIT || Dungeon.level.heaps.get(target) != null) {
					GLog.i(Tr.t("Just walk up to it: the key opens it by itself."));
					return;
				}
			}
			wall(target);
		}
	};

	private void operate(int cell, final Callback then) {
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		curUser.sprite.operate(cell, new Callback() {
			@Override public void call() {
				then.call();
				curUser.spendAndNext(Actor.TICK);
				curUser.sprite.idle();
			}
		});
		curUser.busy();
	}

	private void paid() {
		spendCharges(2);
		Talent.onArtifactUsed(curUser);
	}

	private void unlock(final int cell) {
		operate(cell, new Callback() {
			@Override public void call() {
				Level.set(cell, Terrain.DOOR);
				GameScene.updateMap(cell);
			}
		});
	}

	private void lock(final int cell) {
		Char inside = Actor.findChar(cell);
		if (inside != null) {
			int push = -1;
			int opposite = cell + (cell - curUser.pos);
			if (free(opposite, inside)) push = opposite;
			else for (int i : PathFinder.NEIGHBOURS8) {
				if (free(cell + i, inside) && (push == -1
						|| Dungeon.level.trueDistance(curUser.pos, push) < Dungeon.level.trueDistance(curUser.pos, cell + i))) push = cell + i;
			}
			if (push == -1 || Char.hasProp(inside, Char.Property.IMMOVABLE)) {
				GLog.w(Tr.t("There's someone in the doorway and no room to push them."));
				return;
			}
			WandOfBlastWave.throwChar(inside, new Ballistica(cell, push, Ballistica.PROJECTILE), 1, false, false, this);
		}
		operate(cell, new Callback() {
			@Override public void call() {
				Level.set(cell, Terrain.HERO_LKD_DR);
				GameScene.updateMap(cell);
				paid();
				//o que estava no vão vai para um lado da porta
				Heap heap = Dungeon.level.heaps.get(cell);
				if (heap == null) return;
				java.util.ArrayList<Integer> around = new java.util.ArrayList<>();
				for (int n : PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[cell + n]) around.add(cell + n);
				if (!around.isEmpty()) while (!heap.isEmpty()) Dungeon.level.drop(heap.pickUp(), Random.element(around)).sprite.drop(cell);
			}
		});
	}

	private static boolean free(int cell, Char ch) {
		return Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell] && Actor.findChar(cell) == null
				&& (Dungeon.level.openSpace[cell] || !Char.hasProp(ch, Char.Property.LARGE));
	}

	private void wall(int target) {
		int best = -1;
		for (int i = 0; i < PathFinder.CIRCLE8.length; i++) {
			if (best == -1 || Dungeon.level.trueDistance(target, curUser.pos + PathFinder.CIRCLE8[i])
					< Dungeon.level.trueDistance(target, curUser.pos + PathFinder.CIRCLE8[best])) best = i;
		}
		final int dir = best, push = PathFinder.CIRCLE8[best];
		if (Dungeon.level.solid[curUser.pos + push]) {
			GLog.w(Tr.t("There's nothing to lock there."));
			return;
		}
		operate(target, new Callback() {
			@Override public void call() {
				int left = PathFinder.CIRCLE8[(dir + 7) % 8], right = PathFinder.CIRCLE8[(dir + 1) % 8];
				brick(curUser.pos + push, push);
				brick(curUser.pos + left, push);
				brick(curUser.pos + right, push);
				if (dir % 2 == 0) { //na diagonal a parede é em V
					brick(curUser.pos + 2 * left, push);
					brick(curUser.pos + 2 * right, push);
				}
				paid();
				Dungeon.observe();
				GameScene.updateFog();
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			}
		});
	}

	private void brick(int cell, int push) {
		if (!Dungeon.level.insideMap(cell)) return;
		Blob wall = Dungeon.level.blobs.get(KeyWall.class);
		if (Dungeon.level.solid[cell] && !(wall != null && wall.cur != null && wall.cur[cell] > 0)) return;
		GameScene.add(Blob.seed(cell, 10, KeyWall.class));
		Char ch = Actor.findChar(cell);
		if (ch != null && ch.alignment == Char.Alignment.ENEMY) {
			WandOfBlastWave.throwChar(ch, new Ballistica(cell, cell + push, Ballistica.PROJECTILE), 1, false, false, this);
		}
	}

	/** parede de ar trancado: sólida e sem visão através */
	public static class KeyWall extends com.qsr.customspd.actors.hero.spells.WallOfLight.LightWall {
		@Override
		public void onUpdateCellFlags(Level l, int cell) {
			super.onUpdateCellFlags(l, cell);
			if (volume > 0 && cur[cell] > 0) l.losBlocking[cell] = true;
		}

		@Override
		public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(com.qsr.customspd.effects.particles.ShadowParticle.CURSE, 0.05f);
		}

		@Override public String tileDesc() { return Tr.t("A temporary magical wall has been placed here by the bone key."); }
	}
}
