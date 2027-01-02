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
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.items.armor.glyphs.AntiMagic;
import com.qsr.customspd.items.armor.glyphs.Brimstone;
import java.util.ArrayList;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.items.wands.DamageWand;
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
	public static final int MAX = 2;
	/** turnos que ela fica do seu lado depois que você manda ela te seguir */
	private static final int FOLLOW_TURNS = 20;

	private int armTier = 0;
	private int follow = 0;
	/** força da cópia: a do herói quando ela nasce */
	private int str = 10;
	/** qual equipamento do herói ela usa (PactGear): 0 ou 1 */
	private int number = 0;
	/** inimigo que o herói mandou atacar: vale até para quem está na Defesa */
	private Char ordered;
	/** poções que guarda para usar */
	private ArrayList<Potion> potions = new ArrayList<>();
	/** o que ela pegou para o herói: fica com ela até o herói tocar nela */
	private ArrayList<Item> carried = new ArrayList<>();
	private int gold = 0;
	/** até que distância do herói a postura Defesa luta */
	private static final int GUARD = 3;

	{
		spriteClass = Sprite.class;
		HP = HT = 10;
		EXP = 0;
		WANDERING = new Explore();
		HUNTING = new Hunt();
		state = WANDERING;
	}

	/** chama cópias em volta do herói; cada uma recebe uma parte da vida dele */
	public static int create(Hero hero, int amount) {
		int made = 0;
		int share = amount <= 1 ? 50 : 30;
		//em volta do herói: dois em cima, depois o que sobrar
		for (int n : new int[]{0, 2, 5, 3, 7, 1, 4, 6}) {
			if (made >= amount) break;
			int c = hero.pos + PathFinder.CIRCLE8[n];
			if (!Dungeon.level.passable[c] || Dungeon.level.avoid[c] || Actor.findChar(c) != null) continue;
			trim();
			int number = freeNumber();
			PactCopy copy = new PactCopy();
			copy.number = number;
			copy.HP = copy.HT = Math.max(10, hero.HT * share / 100);
			copy.armTier = copy.lookTier();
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

	/** o primeiro equipamento que nenhuma cópia viva está usando */
	private static int freeNumber() {
		for (int i = 0; i < MAX; i++) {
			boolean used = false;
			for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy && m.isAlive() && ((PactCopy) m).number == i) used = true;
			if (!used) return i;
		}
		return 0;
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

	public PactGear.Build gear() {
		//um personagem que não é o Doppelgänger só enxerga o primeiro equipamento
		return PactGear.of(hero(), Math.min(number, PactGear.slots(hero()) - 1));
	}

	private int lookTier() {
		return gear().armor != null ? gear().armor.tier : hero().tier();
	}

	@Override public String name() { return Tr.t("pact copy"); }
	@Override public String description() {
		String d = Tr.t("A copy of you made by the pact. It explores the floor on its own, fights, picks up what it finds and changes floors along with you. Choose its weapon or wand, its armor and its posture in the Bell of Pacts. It keeps potions of healing and haste; it opens chests and doors with the keys it finds; it carries everything else and hands it over when you tap it. It leaves quest items for you.");
		d += Tr.t("\n\nStrength: ") + str;
		PactGear.Build g = gear();
		d += Tr.t("\nPosture: ") + WndPactCopy.postureName(g.posture);
		if (g.weapon != null) d += Tr.t("\nWeapon: ") + g.weapon.name();
		if (g.wand != null) d += Tr.t("\nWand: ") + g.wand.name() + " (" + g.wand.curCharges + "/" + g.wand.maxCharges + ")";
		if (g.armor != null) d += Tr.t("\nArmor: ") + g.armor.name();
		if (!potions.isEmpty()) d += Tr.t("\nPotions kept: ") + potions.size();
		if (!carried.isEmpty() || gold > 0) d += Tr.t("\nCarrying for you: ") + carried.size() + Tr.t(" items and ") + gold + Tr.t(" gold");
		return d;
	}

	@Override
	public int damageRoll() {
		//bate com a arma que o herói deu; com varinha e sem carga, bate de mão vazia; sem nada, usa a arma do herói
		Hero h = hero();
		PactGear.Build g = gear();
		int dmg = g.weapon != null ? g.weapon.damageRoll(this)
				: g.wand != null ? Random.NormalIntRange(1, Math.max(1, h.STR() - 8))
				: h.belongings.weapon() != null ? h.belongings.weapon().damageRoll(this) : h.damageRoll();
		//o golpe dela segue o ajuste do golpe do herói; o soco dele (damageRoll) já vem ajustado
		if (g.weapon != null || h.belongings.weapon() != null) dmg = ClassEdge.damage(h, dmg);
		return Math.max(1, ClassTalents.allyDamage(Math.round(dmg * ClassEdge.COPY)));
	}

	@Override
	public int attackSkill(Char target) {
		Hero h = hero();
		PactGear.Build g = gear();
		int skill = 9 + h.lvl;
		if (g.weapon != null) skill *= g.weapon.accuracyFactor(this, target);
		else if (g.wand == null && h.belongings.attackingWeapon() != null) skill *= h.belongings.attackingWeapon().accuracyFactor(this, target);
		return skill;
	}

	@Override
	public float attackDelay() {
		MeleeWeapon w = gear().weapon;
		return super.attackDelay() * (w != null ? w.delayFactor(this) : 1f);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		MeleeWeapon w = gear().weapon;
		return w != null ? w.proc(this, enemy, damage) : damage;
	}

	@Override
	public int defenseSkill(Char enemy) {
		int skill = Math.round(4 + hero().lvl * 0.8f);
		Armor a = gear().armor;
		return a != null ? Math.round(a.evasionFactor(this, skill)) : skill;
	}

	@Override
	public int defenseProc(Char enemy, int damage) {
		Armor a = gear().armor;
		if (a != null) damage = a.proc(enemy, this, damage);
		return super.defenseProc(enemy, damage);
	}

	@Override
	public void damage(int dmg, Object src) {
		Armor a = gear().armor;
		if (a != null && a.hasGlyph(AntiMagic.class, this) && AntiMagic.RESISTS.contains(src.getClass())) {
			dmg -= AntiMagic.drRoll(this, a.buffedLvl());
		}
		super.damage(ClassTalents.allyGuard(dmg), src);
	}

	@Override
	public boolean isImmune(Class effect) {
		if (effect == Burning.class && hero() != null) {
			Armor a = gear().armor;
			if (a != null && a.hasGlyph(Brimstone.class, this)) return true;
		}
		return super.isImmune(effect);
	}

	@Override
	public float speed() {
		Armor a = gear().armor;
		return a != null ? a.speedFactor(this, super.speed()) : super.speed();
	}

	@Override
	public float stealth() {
		Armor a = gear().armor;
		return a != null ? a.stealthFactor(this, super.stealth()) : super.stealth();
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll();
		PactGear.Build g = gear();
		Armor a = g.armor != null ? g.armor : hero().belongings.armor();
		if (a != null) dr += Random.NormalIntRange(a.DRMin(), a.DRMax()) / (g.armor != null ? 1 : 2);
		if (g.weapon != null) dr += Random.NormalIntRange(0, g.weapon.defenseFactor(this));
		return dr;
	}

	/** o tiro da varinha dela sai de longe; a arma alcança o que alcançaria na mão do herói */
	private boolean canZap(Char enemy) {
		return gear().canZap() && PactWand.reaches(this, enemy);
	}

	@Override
	protected boolean canAttack(Char enemy) {
		MeleeWeapon w = gear().weapon;
		return super.canAttack(enemy) || (w != null && w.canReach(this, enemy.pos)) || canZap(enemy);
	}

	@Override
	protected boolean doAttack(final Char enemy) {
		if (!canZap(enemy)) return super.doAttack(enemy);
		final DamageWand wand = gear().wand;
		gear().spendCharge();
		Invisibility.dispel(this);
		spend(TICK);
		if (sprite == null || sprite.parent == null || !(sprite.visible || enemy.sprite.visible)) {
			PactWand.hit(this, wand, enemy);
			return true;
		}
		sprite.zap(enemy.pos, new Callback() {
			@Override public void call() { sprite.idle(); }
		});
		PactWand.show(this, wand, enemy, new Callback() {
			@Override public void call() {
				PactWand.hit(PactCopy.this, wand, enemy);
				next();
			}
		});
		return false;
	}

	/** golpe certeiro do Ataque Conjunto; com a varinha carregada é um tiro dela, sem aumento */
	void strike(Char enemy, float power) {
		if (gear().canZap()) {
			gear().spendCharge();
			PactWand.hit(this, gear().wand, enemy);
		} else attack(enemy, power, 0f, Char.INFINITE_ACCURACY);
	}

	/** na Defesa ela só luta com quem chega perto do herói ou dela, a não ser que ele mande atacar */
	private boolean engages(Char enemy) {
		return gear().posture != PactGear.Posture.DEFENSE || enemy == ordered
				|| Dungeon.level.distance(enemy.pos, hero().pos) <= GUARD || super.canAttack(enemy);
	}

	@Override
	public void followHero() {
		super.followHero();
		ordered = null;
		follow = FOLLOW_TURNS;
	}

	@Override
	public void defendPos(int cell) {
		super.defendPos(cell);
		ordered = null;
		follow = 0;
	}

	@Override
	public void targetChar(Char ch) {
		super.targetChar(ch);
		ordered = ch;
		follow = 0;
	}

	@Override
	protected boolean act() {
		Hero h = hero();
		if (h == null || !h.isAlive()) {
			return super.act();
		}
		dress();
		drinkIfNeeded();
		boolean result = super.act();
		reveal();
		return result;
	}

	/** mostra no desenho a armadura que ela está usando */
	void dress() {
		int tier = lookTier();
		if (tier == armTier) return;
		armTier = tier;
		if (sprite instanceof Sprite) ((Sprite) sprite).updateArmor(armTier);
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
				|| item instanceof Candles.Candle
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

	public boolean carrying() {
		return !carried.isEmpty() || gold > 0;
	}

	/** o herói tocou nela: entrega tudo que carrega */
	@Override
	public boolean interact(Char c) {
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
		if (gear().posture != PactGear.Posture.EXPLORE) return false;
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
			if (enemyInFOV && attacksAutomatically && !movingToDefendPos && defendingPos == -1 && engages(enemy)) {
				enemySeen = true;
				notice();
				alerted = true;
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
			else if (gear().posture != PactGear.Posture.EXPLORE) dest = Dungeon.hero.pos;
			else dest = goal();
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

	private class Hunt extends DirectableAlly.Hunting {
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			//na Defesa não corre atrás de quem fugiu nem de quem está longe do herói
			if (gear().posture == PactGear.Posture.DEFENSE && enemy != null && enemy != ordered && (!enemyInFOV || !engages(enemy))) {
				state = WANDERING;
				return true;
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	private static final String ARM = "arm_tier", FOLLOW = "follow", STR = "str", NUMBER = "number", POTIONS = "potions", CARRIED = "carried", GOLD = "gold";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ARM, armTier);
		bundle.put(FOLLOW, follow);
		bundle.put(STR, str);
		bundle.put(NUMBER, number);
		bundle.put(POTIONS, potions);
		bundle.put(CARRIED, carried);
		bundle.put(GOLD, gold);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		armTier = bundle.getInt(ARM);
		follow = bundle.getInt(FOLLOW);
		str = bundle.getInt(STR);
		number = bundle.getInt(NUMBER);
		potions.clear();
		for (com.watabou.utils.Bundlable b : bundle.getCollection(POTIONS)) potions.add((Potion) b);
		carried.clear();
		for (com.watabou.utils.Bundlable b : bundle.getCollection(CARRIED)) carried.add((Item) b);
		gold = bundle.getInt(GOLD);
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

		/** o tiro da varinha usa o mesmo gesto do golpe */
		@Override
		public void updateArmor(int tier) {
			super.updateArmor(tier);
			zap = attack.clone();
		}

		@Override
		public void updateArmor() {
			updateArmor(ch instanceof PactCopy ? ((PactCopy) ch).armTier : 0);
		}

		/** mesmo desenho do herói, com olhos vermelhos: é o que mostra que é cópia */
		@Override
		protected String sheet() {
			return Dungeon.hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.SUMMONER ? HeroArt.fine() ? "sprites/chars/detalhe/summoner_olhos.png" : COPY_SHEET : super.sheet();
		}
	}
}
