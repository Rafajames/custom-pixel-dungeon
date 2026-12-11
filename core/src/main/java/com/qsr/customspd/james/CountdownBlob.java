package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.blobs.Blob;

/**
 * Nuvem ou marca que não se espalha: cada casa guarda quantos turnos ainda dura.
 * Base do vapor, das poças, da chama azul e dos relógios do gelo e da fuligem.
 */
public abstract class CountdownBlob extends Blob {

	@Override
	protected void evolve() {
		int w = Dungeon.level.width(), h = Dungeon.level.height();
		for (int i = area.left - 1; i <= area.right; i++) {
			for (int j = area.top - 1; j <= area.bottom; j++) {
				if (i < 0 || j < 0 || i >= w || j >= h) continue;
				int cell = i + j * w;
				off[cell] = cur[cell] > 0 ? Math.max(0, step(cell, cur[cell])) : 0;
				volume += off[cell];
			}
		}
	}

	/** um turno na casa ativa; devolve quanto sobra (0 apaga). Padrão: conta um turno a menos. */
	protected int step(int cell, int value) {
		return value - 1;
	}
}
