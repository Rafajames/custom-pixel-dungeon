package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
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
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

/** Portal arcano da aldeia: abre o menu dos andares (mapa); em mods com outro mapa, leva ao andar mais fundo alcançado. */
public class Portal extends NPC {

	{
		spriteClass = PortalSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	/** região do povoado onde o portal está (0 = vila inicial) */
	public int region = 0;
	/** portal aberto no andar do chefe: leva ao povoado desta região (0 = não é portal de chefe) */
	public int gate = 0;

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("region", region);
		b.put("gate", gate);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		region = b.getInt("region");
		gate = b.getInt("gate");
	}

	@Override public String name() { return gate > 0 ? Tr.t("Portal to ") + Tr.t(Towns.NAMES[gate]) : Tr.t("Arcane Portal"); }
	@Override public String description() {
		if (gate > 0) return Tr.t("It opened when the boss fell. Leads to the town of ") + Tr.t(Towns.NAMES[gate]) + Tr.t(", where the next region begins.");
		return Tr.t("A stone arch with a whirl of magic. Opens the world map: choose the region and the part of it you want to go to. Each region only opens after you defeat the previous one's boss.");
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
		//andar do chefe já vencido: o portal para o povoado continua lá
		int boss = Towns.bossRegion(Dungeon.levelName);
		if (boss >= 0 && Regions.fits() && Regions.beaten(boss) && Towns.open(boss + 1)) {
			Portal p = Towns.gate(level, boss, heroPos);
			if (p != null) level.mobs.add(p);
			return;
		}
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
				if (gate > 0) {
					GameScene.show(new WndOptions(name(), Tr.t("The boss has fallen. This portal leads to ") + Tr.t(Towns.NAMES[gate])
							+ Tr.t(", the town of Region ") + (gate + 1) + ".", Tr.t("Go to ") + Tr.t(Towns.NAMES[gate]), Tr.t("Open the map"), Tr.t("Not now")) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								Fx.vortex(Portal.this.pos, 0x7B3FE4, 1.5f);
								WndRegion.go(Towns.KEYS[gate]);
							} else if (index == 1) {
								GameScene.show(new WndWorld(gate - 1));
							}
						}
					});
					return;
				}
				if (Regions.fits()) {
					GameScene.show(new WndWorld(region));
					return;
				}
				final Ending.State s = Ending.state(hero);
				if (s.deepestName == null || !Dungeon.layout.getDungeon().containsKey(s.deepestName)) {
					GameScene.show(new WndMessage(Tr.t("The portal doesn't know any floors yet. Go down into the dungeon first.")));
					return;
				}
				GameScene.show(new WndOptions(Tr.t("Arcane Portal"),
						Tr.t("Go to the deepest floor you have reached: ") + Dungeon.floorLabel(s.deepestName) + "?",
						Tr.t("Enter"), Tr.t("Not now")) {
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
