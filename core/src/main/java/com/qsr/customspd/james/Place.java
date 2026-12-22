package com.qsr.customspd.james;

import com.qsr.customspd.levels.Level;

/** Procura de casa livre em volta de um ponto, para pôr moradores e objetos da aldeia. */
public class Place {

	public interface Test {
		boolean ok(int cell);
	}

	/** primeira casa que passa no teste, em anéis de raio `from` até `to` em volta de `center`; -1 se nenhuma */
	public static int near(Level level, int center, int from, int to, Test test) {
		int w = level.width(), cx = center % w, cy = center / w;
		for (int r = from; r <= to; r++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dx = -r; dx <= r; dx++) {
					if (Math.max(Math.abs(dx), Math.abs(dy)) != r) continue;
					int x = cx + dx, y = cy + dy;
					if (x < 0 || y < 0 || x >= w || y >= level.height()) continue;
					if (test.ok(x + y * w)) return x + y * w;
				}
			}
		}
		return -1;
	}

	/** casa no meio do mapa (longe das bordas), livre e com todo o entorno livre */
	public static boolean roomy(Level level, int cell, int heroPos) {
		int w = level.width();
		return cell >= w && cell < level.length() - w && cell % w > 0 && cell % w < w - 1
				&& cell != heroPos && Priestess.open(level, cell);
	}
}
