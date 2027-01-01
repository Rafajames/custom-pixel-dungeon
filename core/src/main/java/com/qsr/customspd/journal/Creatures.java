package com.qsr.customspd.journal;

import com.qsr.customspd.Badges;
import com.qsr.customspd.actors.mobs.*;
import com.qsr.customspd.james.NewMobs;
import com.qsr.customspd.james.Sim;
import com.qsr.customspd.james.boss.RareMobs;
import com.qsr.customspd.levels.traps.*;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.*;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * O diário de inimigos, plantas e armadilhas: o que já foi encontrado em qualquer partida e quantas vezes.
 * As listas abaixo são o que aparece como "???" antes de encontrar; criatura fora delas entra sozinha em "Outros".
 */
public class Creatures {

	public static final int MOBS = 0, PLANTS = 1, TRAPS = 2;

	public static class Group {
		public final int kind;
		public final String title;
		public final Class<?>[] classes;

		private Group(int kind, String title, Class<?>... classes) {
			this.kind = kind;
			this.title = title;
			this.classes = classes;
		}
	}

	public static final Group RARE = new Group(MOBS, Tr.n("Rare enemies"), Albino.class, GnollExile.class, HermitCrab.class, CausticSlime.class, Bandit.class, SpectralNecromancer.class, ArmoredBrute.class,
					DM201.class, Elemental.ChaosElemental.class, Senior.class, Acidic.class, TormentedSpirit.class, PhantomPiranha.class,
					CrystalMimic.class, ArmoredStatue.class, RareMobs.RatQueen.class, RareMobs.ArmoredCrab.class, RareMobs.ChainWarden.class,
					RareMobs.BoneLord.class, RareMobs.WebMatriarch.class, RareMobs.StormShaman.class, RareMobs.BronzeColossus.class,
					RareMobs.DarkArchwarlock.class, RareMobs.AbyssEye.class, RareMobs.HellScorpion.class);

	public static final Group[] GROUPS = {
			new Group(MOBS, Tr.n("Sewers"), Rat.class, Snake.class, Gnoll.class, Swarm.class, Crab.class, Slime.class, NewMobs.ToxicFrog.class),
			new Group(MOBS, Tr.n("Prison"), Skeleton.class, Thief.class, DM100.class, Guard.class, Necromancer.class, NewMobs.Jailer.class),
			new Group(MOBS, Tr.n("Caves"), Bat.class, Brute.class, Shaman.RedShaman.class, Shaman.BlueShaman.class, Shaman.PurpleShaman.class,
					Spinner.class, DM200.class, NewMobs.RockWorm.class),
			new Group(MOBS, Tr.n("City"), Ghoul.class, Elemental.FireElemental.class, Elemental.FrostElemental.class, Elemental.ShockElemental.class,
					Warlock.class, Monk.class, Golem.class, NewMobs.FrostMonk.class),
			new Group(MOBS, Tr.n("Halls"), RipperDemon.class, DemonSpawner.class, Succubus.class, Eye.class, Scorpio.class, NewMobs.Devourer.class),
			new Group(MOBS, Tr.n("Bosses"), Goo.class, Tengu.class, DM300.class, DwarfKing.class, YogDzewa.class,
					YogFist.BurningFist.class, YogFist.SoiledFist.class, YogFist.RottingFist.class, YogFist.RustedFist.class,
					YogFist.BrightFist.class, YogFist.DarkFist.class),
			new Group(MOBS, Tr.n("Anywhere"), Wraith.class, Piranha.class, Mimic.class, GoldenMimic.class, Statue.class),
			RARE,
			new Group(MOBS, Tr.n("Quest enemies"), FetidRat.class, GnollTrickster.class, GreatCrab.class, Elemental.NewbornFireElemental.class,
					RotLasher.class, RotHeart.class, CrystalWisp.class, CrystalGuardian.class, CrystalSpire.class, GnollGuard.class,
					GnollSapper.class, GnollGeomancer.class, FungalSpinner.class, FungalSentry.class, FungalCore.class),
			new Group(MOBS, Tr.n("Others##Outros")),
			new Group(PLANTS, Tr.n("Plants"), Sungrass.class, Fadeleaf.class, Icecap.class, Firebloom.class, Sorrowmoss.class, Swiftthistle.class,
					Blindweed.class, Stormvine.class, Earthroot.class, Mageroyal.class, Starflower.class, Rotberry.class, BlandfruitBush.class),
			new Group(TRAPS, Tr.n("Traps"), WornDartTrap.class, PoisonDartTrap.class, DisintegrationTrap.class, GatewayTrap.class,
					ChillingTrap.class, BurningTrap.class, ShockingTrap.class, AlarmTrap.class, GrippingTrap.class, TeleportationTrap.class,
					OozeTrap.class, FrostTrap.class, BlazingTrap.class, StormTrap.class, GuardianTrap.class, FlashingTrap.class, WarpingTrap.class,
					ConfusionTrap.class, ToxicTrap.class, CorrosionTrap.class, FlockTrap.class, SummoningTrap.class, WeakeningTrap.class,
					CursingTrap.class, GeyserTrap.class, ExplosiveTrap.class, RockfallTrap.class, PitfallTrap.class, DistortionTrap.class,
					DisarmingTrap.class, GrimTrap.class)
	};

	/** nome da classe -> vezes; 0 = só viu */
	private static final LinkedHashMap<String, Integer> found = new LinkedHashMap<>();

	public static void seen(Class<?> type) {
		if (Sim.on() || found.containsKey(type.getName())) return;
		found.put(type.getName(), 0);
		Journal.saveNeeded = true;
		Badges.validateCatalogBadges();
	}

	/** derrotou o inimigo, pisou na planta ou disparou a armadilha */
	public static void count(Class<?> type) {
		if (Sim.on()) return;
		Integer n = found.get(type.getName());
		found.put(type.getName(), n == null ? 1 : n + 1);
		Journal.saveNeeded = true;
		if (n == null) Badges.validateCatalogBadges();
	}

	public static boolean isSeen(Class<?> type) { return found.containsKey(type.getName()); }

	public static int times(Class<?> type) {
		Integer n = found.get(type.getName());
		return n == null ? 0 : n;
	}

	/** as classes do grupo; em "Outros", as encontradas que não estão em lista nenhuma */
	public static List<Class<?>> list(Group group) {
		List<Class<?>> out = new ArrayList<>();
		for (Class<?> c : group.classes) out.add(c);
		if (group.kind != MOBS || group.classes.length > 0) return out;
		for (String name : found.keySet()) {
			try {
				Class<?> c = Class.forName(name);
				if (Mob.class.isAssignableFrom(c) && !listed(c)) out.add(c);
			} catch (Throwable e) {
				//criatura que não existe mais nesta versão
			}
		}
		return out;
	}

	private static boolean listed(Class<?> type) {
		for (Group g : GROUPS) for (Class<?> c : g.classes) if (c == type) return true;
		return false;
	}

	private static final String NAMES = "creature_names";
	private static final String TIMES = "creature_times";

	static void store(Bundle bundle) {
		String[] names = new String[found.size()];
		int[] times = new int[found.size()];
		int i = 0;
		for (Map.Entry<String, Integer> e : found.entrySet()) {
			names[i] = e.getKey();
			times[i++] = e.getValue();
		}
		bundle.put(NAMES, names);
		bundle.put(TIMES, times);
	}

	static void restore(Bundle bundle) {
		found.clear();
		if (!bundle.contains(NAMES)) return;
		String[] names = bundle.getStringArray(NAMES);
		int[] times = bundle.getIntArray(TIMES);
		for (int i = 0; i < names.length && i < times.length; i++) found.put(names[i], times[i]);
	}
}
