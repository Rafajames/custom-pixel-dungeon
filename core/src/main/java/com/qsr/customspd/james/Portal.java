package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

/** Portal arcano da aldeia: leva ao andar mais fundo que o herói já alcançou. */
public class Portal extends NPC {

	{
		spriteClass = PortalSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	@Override public String name() { return "Portal Arcano"; }
	@Override public String description() {
		return "Um arco de pedra com um redemoinho de magia. Leva ao andar mais fundo que você já alcançou.";
	}
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	/** guarda o andar mais fundo alcançado (chamado a cada troca de andar) */
	public static void remember() {
		if (Dungeon.hero == null || "Town".equals(Dungeon.levelName)) return;
		if (!Floors.common(Dungeon.levelName)) return;
		Ending.State s = Ending.state(Dungeon.hero);
		if (Dungeon.depth > s.deepestDepth || s.deepestName == null) {
			s.deepestDepth = Dungeon.depth;
			s.deepestName = Dungeon.levelName;
		}
	}

	public static void ensure(Level level, int heroPos) {
		if (!"Town".equals(Dungeon.levelName)) return;
		for (Mob mob : level.mobs) if (mob instanceof Portal) return;
		int w = level.width();
		int start = level.getTransition(null).cell();
		for (int r = 2; r < 10; r++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dx = -r; dx <= r; dx++) {
					if (Math.max(Math.abs(dx), Math.abs(dy)) != r) continue;
					int cell = start + dx + dy * w;
					if (cell < w || cell >= level.length() - w || cell == heroPos) continue;
					if (!Priestess.open(level, cell)) continue;
					Portal p = new Portal();
					p.pos = cell;
					level.mobs.add(p);
					return;
				}
			}
		}
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		final Hero hero = Dungeon.hero;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				final Ending.State s = Ending.state(hero);
				if (s.deepestName == null || !Dungeon.layout.getDungeon().containsKey(s.deepestName)) {
					GameScene.show(new WndMessage("O portal ainda não conhece nenhum andar. Desça pela masmorra primeiro."));
					return;
				}
				GameScene.show(new WndOptions("Portal Arcano",
						"Ir para o andar mais fundo que você alcançou: " + Dungeon.floorLabel(s.deepestName) + "?",
						"Entrar", "Agora não") {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						Fx.vortex(Portal.this.pos, 0x7B3FE4, 1.5f);
						InterlevelScene.mode = InterlevelScene.Mode.RETURN;
						InterlevelScene.returnLevel = s.deepestName;
						InterlevelScene.returnPos = -1;
						Game.switchScene(InterlevelScene.class);
					}
				});
			}
		});
		return true;
	}

	public static class PortalSprite extends MobSprite {
		public PortalSprite() {
			super();
			texture(Asset.getAssetFilePath(GeneralAsset.JAMES_PORTAL));
			TextureFilm frames = new TextureFilm(texture, 16, 22);
			idle = new Animation(8, true);
			idle.frames(frames, 0, 1, 2, 3, 4, 5, 6, 7);
			run = idle.clone();
			attack = idle.clone();
			die = new Animation(1, false);
			die.frames(frames, 0);
			play(idle);
		}
	}
}
