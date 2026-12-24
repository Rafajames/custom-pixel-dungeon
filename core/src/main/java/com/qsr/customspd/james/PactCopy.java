package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.DirectableAlly;
import com.qsr.customspd.items.Dewdrop;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.keys.Key;
import com.qsr.customspd.journal.Notes;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.potions.PotionOfHaste;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Haste;
import java.util.ArrayList;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.mechanics.Ballistica;
import com.watabou.utils.Callback;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.MirrorSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.qsr.customspd.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Cópia do Pacto (Invocar Aliado e Exército do Invocador): tem o desenho do herói com uma aura girando,
 * explora o andar sozinha, luta com o que encontra, pega o que está no chão (vai para a mochila do herói)
 * e acompanha o herói quando ele muda de andar.
 */
public class PactCopy extends DirectableAlly {

	/** cor da aura que mostra que é cópia */
	public static final int AURA = 0x66FFCC;
	/** folha do herói com olhos vermelhos (tools/make_copia_olhos.py) */
	public static final String COPY_SHEET = "sprites/chars/copia/james_hero_summoner_olhos.png";
	/** quantas cópias podem existir ao mesmo tempo; a mais antiga some quando passa disso */
	public static final int MAX = 3;
	/** turnos que ela fica do seu lado depois que você manda ela te seguir */
	private static final int FOLLOW_TURNS = 20;

	private int armTier = 0;
	private int follow = 0;
	/** força da cópia: a do herói quando ela nasce */
	private int str = 10;
	/** o que é só dela: arma, armadura e poções que guarda para usar */
	private MeleeWeapon weapon;
	private Armor armor;
	private ArrayList<Potion> potions = new ArrayList<>();
	/** o que ela pegou para o herói: fica com ela até o herói tocar nela */
	private ArrayList<Item> carried = new ArrayList<>();
	private int gold = 0;
	/** postura escolhida pelo herói: Ataque segue e luta, Defesa fica perto, Exploração anda sozinha */
	public enum Posture { ATTACK, DEFENSE, EXPLORE }
	private Posture posture = Posture.EXPLORE;
	/** varinha de dano que ela usa: as cargas são dela (não gasta as do herói) */
	private DamageWand wand;
	private int wandCharges = 0;
	private int wandRecharge = 0;
	/** alcance e recarga (turnos por carga) da varinha dela */
	private static final int WAND_RANGE = 6;
	private static final int WAND_RECHARGE_TURNS = 40;

	{
		spriteClass = Sprite.class;
		HP = HT = 10;
		EXP = 0;
		WANDERING = new Explore();
		state = WANDERING;
	}

	/** chama cópias em volta do herói; cada uma recebe uma parte da vida dele */
	public static int create(Hero hero, int amount) {
		int made = 0;
		int share = amount <= 1 ? 50 : 30;
		//em volta do herói: dois em cima e um embaixo, depois o que sobrar
		for (int n : new int[]{0, 2, 5, 3, 7, 1, 4, 6}) {
			if (made >= amount) break;
			int c = hero.pos + PathFinder.CIRCLE8[n];
			if (!Dungeon.level.passable[c] || Dungeon.level.avoid[c] || Actor.findChar(c) != null) continue;
			trim();
			PactCopy copy = new PactCopy();
			copy.HP = copy.HT = Math.max(10, hero.HT * share / 100);
			copy.armTier = hero.tier();
			copy.str = hero.STR();
			copy.pos = c;
			GameScene.add(copy);
			ClassTalents.onAlly(copy);
			ScrollOfTeleportation.appear(copy, c);
			Dungeon.level.occupyCell(copy);
			if (amount == 1) Fx.vortex(c, AURA, 1.2f);
			made++;
		}
		return made;
	}

	/** passou do limite: a cópia mais antiga se desfaz */
	private static void trim() {
		int count = 0;
		PactCopy oldest = null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof PactCopy) {
				count++;
				if (oldest == null) oldest = (PactCopy) m;
			}
		}
		if (count >= MAX && oldest != null) oldest.die(null);
	}

	/** há alguma cópia viva neste andar? enquanto houver, não dá para invocar outra (James, 24/12) */
	static boolean anyAlive() {
		return count() > 0;
	}

	static int count() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy && m.isAlive()) n++;
		return n;
	}

	private Hero hero() {
		return Dungeon.hero;
	}

	@Override public String name() { return Tr.t("Pact Copy"); }
	@Override public String description() {
		String d = Tr.t("A copy of you made by the pact. It explores the floor on its own, fights, picks up what it finds and changes floors along with you. It uses only the weapon, armor and wand you give it, and keeps potions of healing and haste; it opens chests and doors with the keys it finds; it carries everything else and hands it over when you tap it. It leaves quest items for you.");
		d += Tr.t("\n\nStrength: ") + str;
		if (weapon != null) d += Tr.t("\nWeapon: ") + weapon.name();
		if (armor != null) d += Tr.t("\nArmor: ") + armor.name();
		if (!potions.isEmpty()) d += Tr.t("\nPotions kept: ") + potions.size();
		if (!carried.isEmpty() || gold > 0) d += Tr.t("\nCarrying for you: ") + carried.size() + Tr.t(" items and ") + gold + Tr.t(" gold");
		return d;
	}

	@Override
	public int damageRoll() {
		//bate com a arma que achou ou, sem ela, com a do herói
		Hero h = hero();
		int dmg = weapon != null ? weapon.damageRoll(this) : h.belongings.weapon() != null ? h.belongings.weapon().damageRoll(this) : h.damageRoll();
		return Math.max(1, Math.round(dmg * ClassEdge.COPY));
	}

	@Override
	public int attackSkill(Char target) {
		Hero h = hero();
		int skill = 9 + h.lvl;
		if (weapon != null) skill *= weapon.accuracyFactor(this, target);
		else if (h.belongings.attackingWeapon() != null) skill *= h.belongings.attackingWeapon().accuracyFactor(this, target);
		return skill;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return Math.round(4 + hero().lvl * 0.8f);
	}

	@Override
	public int drRoll() {
		Hero h = hero();
		int dr = super.drRoll();
		Armor a = armor != null ? armor : h.belongings.armor();
		if (a != null) dr += Random.NormalIntRange(a.DRMin(), a.DRMax()) / (armor != null ? 1 : 2);
		return dr;
	}

	@Override
	public void followHero() {
		super.followHero();
		follow = FOLLOW_TURNS;
	}

	@Override
	public void defendPos(int cell) {
		super.defendPos(cell);
		follow = 0;
	}

	@Override
	public void targetChar(Char ch) {
		super.targetChar(ch);
		follow = 0;
	}

	@Override
	protected boolean act() {
		Hero h = hero();
		if (h == null || !h.isAlive()) {
			return super.act();
		}
		int tier = armor != null ? armor.tier : h.tier();
		if (tier != armTier) {
			armTier = tier;
			if (sprite instanceof Sprite) ((Sprite) sprite).updateArmor(armTier);
		}
		drinkIfNeeded();
		boolean result = super.act();
		reveal();
		return result;
	}

	/** o herói vê o que a cópia está vendo, como o falcão da Caçadora no Shattered */
	private void reveal() {
		if (Dungeon.level == null || Dungeon.hero == null) return;
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) fieldOfView = new boolean[Dungeon.level.length()];
		Dungeon.level.updateFieldOfView(this, fieldOfView);
		Dungeon.observe();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (Dungeon.hero != null && Dungeon.level != null) {
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	/** itens de missão (e o Amuleto) ficam para o herói; o resto ela pode pegar */
	private static boolean questItem(Item item) {
		String pkg = item.getClass().getName();
		return pkg.startsWith("com.qsr.customspd.items.quest.")
				|| item instanceof com.qsr.customspd.items.Amulet
				|| item instanceof com.qsr.customspd.items.LostBackpack
				|| item instanceof com.qsr.customspd.items.keys.SkeletonKey
				|| item instanceof com.qsr.customspd.plants.Rotberry.Seed
				|| item instanceof HammerQuest.Hammer
				|| item instanceof Masters.Piece
				|| item instanceof Masters.MasterScroll
				|| item instanceof com.qsr.customspd.james.boss.ArenaStuff.Gear;
	}

	private <T extends Key> T key(Class<T> type) {
		for (Item i : carried) {
			if (type.isInstance(i) && Dungeon.levelName.equals(((Key) i).levelName)) return type.cast(i);
		}
		return null;
	}

	/** gasta uma chave dela deste andar */
	private boolean useKey(Class<? extends Key> type) {
		Key k = key(type);
		if (k == null) return false;
		if (k.quantity() > 1) k.quantity(k.quantity() - 1);
		else carried.remove(k);
		return true;
	}

	/** baú que ela consegue abrir agora (os trancados só com a chave certa) */
	private boolean canOpen(Heap heap) {
		switch (heap.type) {
			case CHEST: case SKELETON: case REMAINS: case TOMB: return true;
			case LOCKED_CHEST: return key(com.qsr.customspd.items.keys.GoldenKey.class) != null;
			case CRYSTAL_CHEST: return key(com.qsr.customspd.items.keys.CrystalKey.class) != null;
			default: return false;
		}
	}

	private boolean takeable(Heap heap) {
		if (heap == null || heap.isEmpty()) return false;
		if (heap.type != Heap.Type.HEAP) return canOpen(heap);
		Item item = heap.peek();
		if (questItem(item)) return false;
		//orvalho: só quando está ferida
		if (item instanceof Dewdrop) return HP < HT;
		return true;
	}

	/** abre o baú (como o herói faria) */
	private void open(Heap heap) {
		if (heap.type == Heap.Type.LOCKED_CHEST) useKey(com.qsr.customspd.items.keys.GoldenKey.class);
		else if (heap.type == Heap.Type.CRYSTAL_CHEST) useKey(com.qsr.customspd.items.keys.CrystalKey.class);
		if (heap.type == Heap.Type.SKELETON || heap.type == Heap.Type.REMAINS) Sample.INSTANCE.play(Assets.Sounds.BONES);
		if (heap.type == Heap.Type.TOMB) {
			//os espectros do túmulo aparecem em volta dela, não de você
			com.qsr.customspd.actors.mobs.Wraith.spawnAround(pos, true);
			heap.type = Heap.Type.REMAINS;
		}
		int real = Dungeon.hero.pos;
		Dungeon.hero.pos = pos;
		try {
			heap.open(Dungeon.hero);
		} finally {
			Dungeon.hero.pos = real;
		}
		if (sprite != null) sprite.operate(pos);
		GameScene.updateKeyDisplay();
	}

	/** pega o item em que está pisando (ou abre o baú) */
	private boolean loot() {
		Heap heap = Dungeon.level.heaps.get(pos);
		if (!takeable(heap)) return false;
		if (heap.type != Heap.Type.HEAP) {
			open(heap);
			return true;
		}
		Item item = heap.peek();
		String label = item.quantity() > 1 ? item.quantity() + "x " + item.name() : item.name();
		heap.pickUp();
		if (item instanceof Gold) {
			gold += item.quantity();
		} else if (item instanceof Dewdrop) {
			HP = Math.min(HT, HP + Math.max(1, HT / 20) * item.quantity());
			if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("+health"));
		} else if (keeps(item)) {
			use(item);
		} else {
			carried.add(item);
		}
		if (sprite != null) {
			sprite.showStatus(CharSprite.POSITIVE, label);
			sprite.operate(pos);
		}
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		GLog.i(Tr.t("Your copy picked up: %s."), label);
		return true;
	}

	/** porta trancada ao lado: abre se tiver a chave dela deste andar */
	private boolean unlockNear() {
		for (int n : PathFinder.NEIGHBOURS4) {
			int c = pos + n;
			int t = Dungeon.level.map[c];
			if (t == com.qsr.customspd.levels.Terrain.LOCKED_DOOR && useKey(com.qsr.customspd.items.keys.IronKey.class)) {
				com.qsr.customspd.levels.Level.set(c, com.qsr.customspd.levels.Terrain.DOOR);
			} else if (t == com.qsr.customspd.levels.Terrain.CRYSTAL_DOOR && useKey(com.qsr.customspd.items.keys.CrystalKey.class)) {
				com.qsr.customspd.levels.Level.set(c, com.qsr.customspd.levels.Terrain.EMPTY);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			} else continue;
			GameScene.updateMap(c);
			if (sprite != null) sprite.operate(c);
			GLog.i(Tr.t("Your copy unlocked a door."));
			return true;
		}
		return false;
	}

	/** o que a cópia fica para si: só poções de cura e velocidade. Arma e armadura quem escolhe é o herói */
	private boolean keeps(Item item) {
		return item instanceof PotionOfHealing || item instanceof PotionOfHaste;
	}

	private void use(Item item) {
		if (item instanceof Potion) {
			for (int i = 0; i < item.quantity(); i++) {
				Potion one = com.watabou.utils.Reflection.newInstance(((Potion) item).getClass());
				potions.add(one == null ? (Potion) item : one);
			}
		}
	}

	/** o herói escolheu a postura */
	public void setPosture(Posture p) {
		posture = p;
	}

	public Posture posture() {
		return posture;
	}

	public MeleeWeapon weapon() {
		return weapon;
	}

	public Armor armor() {
		return armor;
	}

	/** o herói dá uma arma: a que ela tinha volta para a mochila dele. O item já saiu da mochila dele. */
	public void equip(MeleeWeapon w) {
		if (weapon != null) backToHero(weapon);
		weapon = w;
	}

	/** o herói dá uma armadura: a que ela vestia volta para a mochila dele */
	public void equip(Armor a) {
		if (armor != null) backToHero(armor);
		armor = a;
		armTier = a.tier;
		if (sprite instanceof Sprite) ((Sprite) sprite).updateArmor(armTier);
	}

	public DamageWand wand() {
		return wand;
	}

	public int wandCharges() {
		return wandCharges;
	}

	/** o herói dá uma varinha de dano: começa com as cargas cheias, só dela */
	public void equip(DamageWand w) {
		if (wand != null) backToHero(wand);
		wand = w;
		wandCharges = w.maxCharges;
		wandRecharge = 0;
	}

	/** dispara a varinha dela num inimigo em linha reta e perto; gasta uma carga dela */
	private boolean zap() {
		if (wand == null || wandCharges < 1 || enemy == null) return false;
		if (Dungeon.level.distance(pos, enemy.pos) > WAND_RANGE) return false;
		if (new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos != enemy.pos) return false;
		wandCharges--;
		final Char target = enemy;
		int lvl = wand.buffedLvl();
		int dmg = com.watabou.utils.Random.NormalIntRange(wand.min(lvl), wand.max(lvl));
		if (sprite != null && sprite.parent != null) {
			MagicMissile.boltFromChar(sprite.parent, MagicMissile.MAGIC_MISSILE, sprite, target.pos, new Callback() {
				@Override public void call() {}
			});
		}
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
		target.damage(dmg, this);
		return true;
	}

	/** vai para a mochila do herói; se não couber, cai no chão onde ela está */
	private void backToHero(Item item) {
		if (!item.collect(hero().belongings.backpack)) {
			Heap h = Dungeon.level.drop(item, pos);
			if (h.sprite != null) h.sprite.drop();
		}
	}

	public boolean carrying() {
		return !carried.isEmpty() || gold > 0;
	}

	/** o herói tocou nela: entrega tudo que carrega */
	@Override
	public boolean interact(Char c) {
		//sem nada para entregar, tocar abre a tela de equipar e postura
		if (c == Dungeon.hero && !carrying()) {
			GameScene.show(new WndPactCopy(this));
			return true;
		}
		if (c != Dungeon.hero || (carried.isEmpty() && gold == 0)) return super.interact(c);
		Hero h = (Hero) c;
		//Hero.actInteract já liberou o herói: ocupa de novo, senão a tela mexe nos itens no meio da entrega
		h.busy();
		int count = carried.size();
		if (gold > 0) {
			Dungeon.gold += gold;
			Statistics.goldCollected += gold;
			h.sprite.showStatus(CharSprite.NEUTRAL, "+" + gold + Tr.t(" gold##ouro"));
			gold = 0;
		}
		for (Item item : carried) {
			if (item instanceof Key) {
				Notes.add((Key) item);
				GameScene.updateKeyDisplay();
			} else if (item instanceof com.qsr.customspd.items.EnergyCrystal) {
				Dungeon.energy += item.quantity();
			} else if (item instanceof com.qsr.customspd.items.journal.DocumentPage
					|| item instanceof com.qsr.customspd.items.journal.Guidebook) {
				item.doPickUp(h, h.pos);
			} else if (!item.collect(h.belongings.backpack)) {
				Dungeon.level.drop(item, h.pos).sprite.drop();
			}
		}
		carried.clear();
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		if (sprite != null) sprite.operate(c.pos);
		if (count > 0) GLog.p(Tr.t("Your copy gave you %d %s."), count, count == 1 ? "item" : Tr.t("items"));
		h.spend(1f);
		h.busy();
		return true;
	}

	/** bebe a cura ferida e a velocidade quando a luta começa */
	private void drinkIfNeeded() {
		if (HP < HT / 2) {
			Potion p = take(PotionOfHealing.class);
			if (p != null) {
				PotionOfHealing.cure(this);
				PotionOfHealing.heal(this);
				drank(p);
			}
		}
		if (enemy != null && enemy.isAlive() && state == HUNTING && buff(Haste.class) == null) {
			Potion p = take(PotionOfHaste.class);
			if (p != null) {
				Buff.prolong(this, Haste.class, Haste.DURATION);
				drank(p);
			}
		}
	}

	private Potion take(Class<? extends Potion> type) {
		for (Potion p : potions) {
			if (type.isInstance(p)) {
				potions.remove(p);
				return p;
			}
		}
		return null;
	}

	private void drank(Potion p) {
		p.identify();
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		if (sprite != null) sprite.operate(pos);
		GLog.i(Tr.t("Your copy drank: %s."), p.name());
	}

	@Override
	public void die(Object cause) {
		//o que era dela cai no chão
		ArrayList<Item> own = new ArrayList<>(potions);
		own.addAll(carried);
		carried.clear();
		if (gold > 0) own.add(new Gold(gold));
		gold = 0;
		potions.clear();
		if (weapon != null) backToHero(weapon);
		if (armor != null) backToHero(armor);
		if (wand != null) backToHero(wand);
		wand = null;
		weapon = null;
		armor = null;
		for (Item item : own) {
			Heap h = Dungeon.level.drop(item, pos);
			if (h.sprite != null) h.sprite.drop();
		}
		super.die(cause);
	}

	/** próximo lugar para onde ir: o item mais perto e, sem itens, a parte do andar ainda não explorada */
	private int goal() {
		boolean[] walk = BArray.not(Dungeon.level.avoid, null);
		BArray.and(walk, Dungeon.level.passable, walk);
		PathFinder.buildDistanceMap(pos, walk);
		int best = -1, bestD = Integer.MAX_VALUE;
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			int c = heap.pos;
			if (!takeable(heap) || !Dungeon.level.visited[c]) continue;
			if (Actor.findChar(c) != null && Actor.findChar(c) != this) continue;
			int d = PathFinder.distance[c];
			if (d < bestD) { bestD = d; best = c; }
		}
		if (best != -1) return best;
		//portas trancadas que ela consegue abrir: vai até o lado delas
		boolean iron = key(com.qsr.customspd.items.keys.IronKey.class) != null;
		boolean crystal = key(com.qsr.customspd.items.keys.CrystalKey.class) != null;
		if (iron || crystal) {
			for (int c = 0; c < walk.length; c++) {
				int t = Dungeon.level.map[c];
				if (!(iron && t == com.qsr.customspd.levels.Terrain.LOCKED_DOOR)
						&& !(crystal && t == com.qsr.customspd.levels.Terrain.CRYSTAL_DOOR)) continue;
				for (int n : PathFinder.NEIGHBOURS4) {
					int d = PathFinder.distance[c + n];
					if (walk[c + n] && d < bestD) { bestD = d; best = c + n; }
				}
			}
			if (best != -1) return best;
		}
		for (int c = 0; c < walk.length; c++) {
			if (!walk[c] || Dungeon.level.visited[c] || Dungeon.level.mapped[c]) continue;
			int d = PathFinder.distance[c];
			if (d < bestD) { bestD = d; best = c; }
		}
		return best;
	}

	/** tempo real entre os passos livres (enquanto você está parado) */
	private static final float FREE_STEP = 0.3f;

	/**
	 * Passo livre: com você parado esperando o toque e nenhum inimigo à vista dela, a cópia continua explorando
	 * sozinha, sem gastar turno do jogo. Luta só acontece no ritmo normal dos turnos.
	 */
	boolean freeStep() {
		Hero h = Dungeon.hero;
		if (h == null || !h.isAlive() || !h.ready || !isAlive() || paralysed > 0 || rooted) return false;
		if (GameScene.showingWindow() || GameScene.interfaceBlockingHero()) return false;
		if (state != WANDERING || defendingPos != -1 || follow > 0) return false;
		if (sprite == null || sprite.isMoving || buff(com.qsr.customspd.actors.buffs.Vertigo.class) != null) return false;
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) return false;
		for (Mob m : Dungeon.level.mobs) {
			if (m.alignment == Char.Alignment.ENEMY && (fieldOfView[m.pos] || Dungeon.level.heroFOV[m.pos])) return false;
		}
		if (loot() || unlockNear()) {
			reveal();
			return true;
		}
		int dest = goal();
		if (dest == -1 || dest == pos || (dest == h.pos && Dungeon.level.adjacent(pos, dest))) return false;
		int oldPos = pos;
		if (!getCloser(dest)) return false;
		target = dest;
		moveSprite(oldPos, pos);
		reveal();
		return true;
	}

	private class Explore extends Mob.Wandering {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (wand != null && wandCharges < wand.maxCharges && ++wandRecharge >= WAND_RECHARGE_TURNS) {
				wandRecharge = 0;
				wandCharges++;
			}
			if (enemyInFOV && attacksAutomatically && !movingToDefendPos && defendingPos == -1) {
				enemySeen = true;
				notice();
				alerted = true;
				if (zap()) {
					spend(TICK);
					return true;
				}
				state = HUNTING;
				target = enemy.pos;
				return true;
			}
			enemySeen = false;

			if (loot() || unlockNear()) {
				spend(TICK);
				return true;
			}

			int oldPos = pos;
			int dest;
			if (defendingPos != -1) dest = defendingPos;
			else if (follow > 0) { follow--; dest = Dungeon.hero.pos; }
			//Ataque anda com o herói e luta; Defesa fica perto dele; Exploração anda sozinha
			else if (posture != Posture.EXPLORE) dest = Dungeon.hero.pos;
			else dest = goal();
			if (posture == Posture.DEFENSE && Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2) dest = pos;
			//nada mais para explorar: volta para perto do herói
			if (dest == -1) dest = Dungeon.hero.pos;

			if (dest != pos && !(dest == Dungeon.hero.pos && Dungeon.level.adjacent(pos, dest)) && getCloser(dest)) {
				target = dest;
				spend(1 / speed());
				if (pos == defendingPos) movingToDefendPos = false;
				return moveSprite(oldPos, pos);
			}
			if (movingToDefendPos) {
				defendingPos = pos;
				movingToDefendPos = false;
			}
			spend(TICK);
			return true;
		}
	}

	private static final String ARM = "arm_tier", FOLLOW = "follow", STR = "str", WEAPON = "weapon", ARMOR = "armor", POTIONS = "potions", CARRIED = "carried", GOLD = "gold", POSTURE = "posture", WAND = "wand", WAND_CHARGES = "wand_charges", WAND_RECHARGE = "wand_recharge";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ARM, armTier);
		bundle.put(FOLLOW, follow);
		bundle.put(STR, str);
		if (weapon != null) bundle.put(WEAPON, weapon);
		if (armor != null) bundle.put(ARMOR, armor);
		bundle.put(POTIONS, potions);
		bundle.put(CARRIED, carried);
		bundle.put(GOLD, gold);
		bundle.put(POSTURE, posture.name());
		if (wand != null) bundle.put(WAND, wand);
		bundle.put(WAND_CHARGES, wandCharges);
		bundle.put(WAND_RECHARGE, wandRecharge);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		armTier = bundle.getInt(ARM);
		follow = bundle.getInt(FOLLOW);
		str = bundle.getInt(STR);
		if (bundle.contains(WEAPON)) weapon = (MeleeWeapon) bundle.get(WEAPON);
		if (bundle.contains(ARMOR)) armor = (Armor) bundle.get(ARMOR);
		potions.clear();
		for (com.watabou.utils.Bundlable b : bundle.getCollection(POTIONS)) potions.add((Potion) b);
		carried.clear();
		for (com.watabou.utils.Bundlable b : bundle.getCollection(CARRIED)) carried.add((Item) b);
		gold = bundle.getInt(GOLD);
		posture = bundle.contains(POSTURE) ? Posture.valueOf(bundle.getString(POSTURE)) : Posture.EXPLORE;
		if (bundle.contains(WAND)) wand = (DamageWand) bundle.get(WAND);
		wandCharges = bundle.getInt(WAND_CHARGES);
		wandRecharge = bundle.getInt(WAND_RECHARGE);
	}

	/** o desenho do herói com a aura girando atrás (a mesma dos inimigos campeões do Shattered) */
	public static class Sprite extends MirrorSprite {

		private float clock = 0;

		@Override
		public void update() {
			super.update();
			if (!(ch instanceof PactCopy) || !(com.watabou.noosa.Game.scene() instanceof GameScene)) return;
			clock += com.watabou.noosa.Game.elapsed;
			if (clock < FREE_STEP) return;
			//só com os turnos parados; se alguém está agindo, não espera: tenta de novo no próximo quadro
			try {
				if (Actor.holdTurns(0)) {
					clock = 0;
					((PactCopy) ch).freeStep();
				}
			} finally {
				Actor.releaseTurns();
			}
		}

		/** terminou de andar: volta a ficar parada, em vez de correr no lugar */
		@Override
		public void onComplete(com.watabou.noosa.tweeners.Tweener tweener) {
			boolean wasMotion = tweener == motion;
			super.onComplete(tweener);
			if (wasMotion && curAnim == run) idle();
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			aura(AURA);
		}

		@Override
		public void die() {
			clearAura();
			super.die();
		}

		@Override
		public void updateArmor() {
			updateArmor(ch instanceof PactCopy ? ((PactCopy) ch).armTier : 0);
		}

		/** mesmo desenho do herói, com olhos vermelhos: é o que mostra que é cópia */
		@Override
		protected String sheet() {
			return Dungeon.hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.SUMMONER ? COPY_SHEET : super.sheet();
		}
	}
}
