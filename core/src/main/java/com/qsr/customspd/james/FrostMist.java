package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.BArray;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/** Névoa Gélida, poder do Espectral: fica no lugar, deixa lento quem está dentro e congela quem demora a sair. */
public class FrostMist extends CountdownBlob {

	static final int TURNS = 8, RADIUS = 2, FREEZE = 3;
	/** no terceiro turno seguido dentro dela o inimigo congela */
	private static final int LINGER = 3;

	/** a nevasca do Shattered, azulada e mais rala, para dar para ver quem está dentro */
	private static final Emitter.Factory PUFF = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			Speck p = (Speck) emitter.recycle(Speck.class);
			p.reset(index, x, y, Speck.BLIZZARD);
			p.hardlight(0x9FDCFF);
		}
	};

	static void create(Hero hero) {
		PathFinder.buildDistanceMap(hero.pos, BArray.not(Dungeon.level.solid, null), RADIUS);
		boolean[] inside = new boolean[Dungeon.level.length()];
		for (int c = 0; c < inside.length; c++) inside[c] = PathFinder.distance[c] <= RADIUS;
		for (int c = 0; c < inside.length; c++) if (inside[c]) GameScene.add(Blob.seed(c, TURNS, FrostMist.class));
	}

	@Override
	protected int step(int cell, int value) {
		Char ch = Actor.findChar(cell);
		if (ch != null && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY) {
			int turns = ++Buff.affect(ch, Touch.class).turns;
			if (turns < LINGER) Buff.prolong(ch, Chill.class, 3f);
			else if (turns == LINGER) ExclusiveTalents.freeze(Dungeon.hero, ch, FREEZE);
		}
		return value - 1;
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		emitter.pour(PUFF, 1.1f);
	}

	@Override
	public String tileDesc() {
		return Tr.t("A freezing mist swirls here.");
	}

	/** quantos turnos o inimigo já passou na névoa: congela uma vez só, até sair dela */
	public static class Touch extends Buff {

		private static final String TURNS = "turns";
		int turns = 0;

		@Override
		public boolean act() {
			if (Blob.volumeAt(target.pos, FrostMist.class) <= 0) detach();
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(TURNS, turns);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			turns = bundle.getInt(TURNS);
		}
	}
}
