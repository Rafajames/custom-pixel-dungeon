package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.messages.Tr;
import com.watabou.utils.Random;

/** Espinheiro: o rastro da Druida em forma de grama (James 26/12). Prende e arranha quem pisa; não se espalha. */
public class Thorns extends Blob {

	@Override
	protected void evolve() {
		int w = Dungeon.level.width();
		for (int i = area.left; i < area.right; i++) for (int j = area.top; j < area.bottom; j++) {
			int cell = i + j * w;
			if (cur[cell] <= 0) {
				off[cell] = 0;
				continue;
			}
			Char ch = Actor.findChar(cell);
			if (ch != null && !ch.isImmune(getClass())) {
				if (ch.buff(Roots.class) == null) {
					Buff.prolong(ch, Roots.class, cur[cell]);
					if (ch.buff(Roots.class) != null) GrassFx.wrap(ch);
				}
				if (cur[cell] % 2 == 1) ch.damage(Math.round(Random.Float(2 + Dungeon.scalingDepth() / 5f)), this);
			}
			off[cell] = cur[cell] - 1;
			volume += off[cell];
		}
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		emitter.start(LeafParticle.GENERAL, 0.3f, 0);
	}

	@Override
	public String tileDesc() {
		return Tr.t("Thorny branches cover the ground here. They hold and scratch whoever steps on them.");
	}
}
