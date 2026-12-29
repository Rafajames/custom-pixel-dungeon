package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Random;

/** Chão em brasa: fica onde os espinhos de lava do Guardião do Bosque saíram. Machuca quem pisa; não pega fogo na grama. */
public class HotStone extends Elements.Puddle implements Hero.Doom {

	/** turnos que o chão continua quente */
	static final int TURNS = 3;

	@Override
	void touch(Char ch) {
		if (ch instanceof GroveGuardian) return;
		ch.damage(Random.NormalIntRange(4, 8), this);
	}

	@Override
	public void onDeath() {
		Dungeon.fail(GroveGuardian.class);
		GLog.n(Tr.t("The burning ground killed you..."));
	}

	@Override
	public void use(BlobEmitter e) {
		super.use(e);
		e.pour(FlameParticle.FACTORY, 0.12f);
	}

	@Override
	public String tileDesc() {
		return Tr.t("The ground still burns here. It hurts whoever stands on it.");
	}
}
