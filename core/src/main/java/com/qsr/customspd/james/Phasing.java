package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Image;
import kotlin.Pair;

import java.util.ArrayList;

/** Forma de espectro (Máscara Espectral): não ataca, nada o afeta, atravessa paredes e cai sem dano. */
public class Phasing extends FlavourBuff {

	{
		type = buffType.POSITIVE;
	}

	public static boolean on(Char ch) {
		return ch != null && ch.buff(Phasing.class) != null;
	}

	/** avisa e devolve true quando o herói tenta atacar como espectro */
	public static boolean blocks(Char ch) {
		if (!on(ch)) return false;
		GLog.w(Tr.t("You can't attack as a specter."));
		return true;
	}

	@Override public Pair<Asset, Asset> icon() { return BuffIndicator.INVISIBLE; }
	@Override public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.4f, 1f); }
	@Override public String name() { return Tr.t("Specter form"); }
	@Override public String desc() {
		return Tr.t("You walk through walls, fall into pits unharmed and nothing affects you, but you can't attack. Shadow Step (without the strike) and Spectral Double still work.\n\nTurns remaining: ") + dispTurns() + ".";
	}

	@Override
	public boolean attachTo(Char target) {
		if (!super.attachTo(target)) return false;
		for (Buff buff : new ArrayList<>(target.buffs())) {
			if (buff.type == buffType.NEGATIVE) buff.detach();
		}
		return true;
	}

	@Override
	public void detach() {
		Char ch = target;
		super.detach();
		if (ch.isAlive() && Dungeon.level != null) leaveWall(ch);
	}

	/** se a forma acabar dentro de uma parede, sai no chão livre mais próximo */
	private static void leaveWall(Char ch) {
		if (Dungeon.level.passable[ch.pos]) return;
		int best = -1;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Dungeon.level.passable[cell] && !Dungeon.level.pit[cell] && Actor.findChar(cell) == null
					&& (best == -1 || Dungeon.level.trueDistance(ch.pos, cell) < Dungeon.level.trueDistance(ch.pos, best))) {
				best = cell;
			}
		}
		if (best == -1) return;
		ch.pos = best;
		if (ch.sprite != null) ch.sprite.place(best);
		Dungeon.level.occupyCell(ch);
		Dungeon.observe();
		com.qsr.customspd.scenes.GameScene.updateFog();
	}
}
