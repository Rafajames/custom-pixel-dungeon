package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.particles.EarthParticle;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.watabou.utils.Random;

/** Rastros da Druida Elemental que não existiam no jogo: pedras pontudas e espinheiro. Ficam na casa e não se espalham. */
public abstract class FormTrail extends Blob {

	/** o que acontece com quem está em cima, além do arranhão */
	abstract void hold(Char ch, int left);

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
				hold(ch, cur[cell]);
				//o mesmo dano do chão eletrificado
				if (cur[cell] % 2 == 1) ch.damage(Math.round(Random.Float(2 + Dungeon.scalingDepth() / 5f)), this);
			}
			off[cell] = cur[cell] - 1;
			volume += off[cell];
		}
	}

	/** pedras pontudas: quem passa fica aleijado */
	public static class Stones extends FormTrail {
		@Override void hold(Char ch, int left) { Buff.prolong(ch, Cripple.class, 2 + left); }
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.start(EarthParticle.FACTORY, 0.1f, 0);
		}
	}

	/** espinheiro: quem passa fica preso */
	public static class Thorns extends FormTrail {
		@Override void hold(Char ch, int left) { if (ch.buff(Roots.class) == null) Buff.prolong(ch, Roots.class, left); }
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.start(LeafParticle.GENERAL, 0.1f, 0);
		}
	}
}
