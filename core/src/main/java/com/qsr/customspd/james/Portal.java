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

/** Portal arcano da aldeia: abre o menu dos andares (mapa); em mods com outro mapa, leva ao andar mais fundo alcançado. */
public class Portal extends NPC {

	{
		spriteClass = PortalSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	@Override public String name() { return "Portal Arcano"; }
	@Override public String description() {
		return "Um arco de pedra com um redemoinho de magia. Abre o mapa do mundo: escolha a região e a parte dela para onde quer ir. Cada região só abre depois de vencer o chefe da anterior.";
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
		//vários andares têm a mesma profundidade (4, 4a ... 4t): compara a posição no caminho
		int n = Floors.number(Dungeon.levelName);
		if (n > s.deepestDepth || s.deepestName == null) {
			s.deepestDepth = n;
			s.deepestName = Dungeon.levelName;
		}
	}

	public static void ensure(Level level, int heroPos) {
		if (!"Town".equals(Dungeon.levelName)) return;
		for (Mob mob : level.mobs) if (mob instanceof Portal) return;
		int cell = Place.near(level, level.getTransition(null).cell(), 2, 9, c -> Place.roomy(level, c, heroPos));
		if (cell < 0) return;
		Portal p = new Portal();
		p.pos = cell;
		level.mobs.add(p);
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		final Hero hero = Dungeon.hero;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				//menu dos andares: mapa-múndi e mapa da região (o mapa do jogo; mods com outro mapa usam o portal antigo)
				if (Regions.fits()) {
					GameScene.show(new WndWorld(0));
					return;
				}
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
