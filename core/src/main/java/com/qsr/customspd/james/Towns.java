package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.potions.PotionOfStrength;
import com.qsr.customspd.items.scrolls.Scroll;
import com.qsr.customspd.items.scrolls.ScrollOfRemoveCurse;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * Povoados das regiões 2 a 5 (plano docs/regioes/): quem mora em cada um, as missões e o portal que abre
 * no andar do chefe quando ele morre. O mapa de cada povoado está em levels/PovoadoLevel.java.
 */
public class Towns {

	/** nome do andar no dungeon.json; o índice é a região do mapa (0 = vila inicial) */
	public static final String[] KEYS = {"Town", "CarnDubh", "CaerRhew", "Camulodun", "EmainArd"};
	public static final String[] NAMES = {"Vila inicial", "Carn Dubh", "Caer Rhew", "Camulodun", "Emain Ard"};
	/** faixa do mercador de cada povoado */
	private static final int[] MERCHANT = {0, 1, 2, 2, 3};

	/** região do povoado em que o herói está (0 = vila inicial), ou -1 */
	public static int index(String level) {
		if (level == null) return -1;
		for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(level)) return i;
		return -1;
	}

	public static boolean isTown(String level) {
		return index(level) >= 0;
	}

	/** povoado aberto: a região dele está liberada (chefe da anterior vencido) */
	public static boolean open(int region) {
		return Regions.open(region) && Dungeon.layout != null && Dungeon.layout.getDungeon().containsKey(KEYS[region]);
	}

	// ---------------- moradores ----------------

	static final int KILL = 0, ITEM = 1, GOLD = 2, DEEP = 3;
	static final int R_UPGRADE = 0, R_RING = 1, R_WAND = 2, R_ARTIFACT = 3, R_STRENGTH = 4, R_HEALING = 5, R_UPGRADE2 = 6;

	static class Quest {
		final int id, kind, amount, reward;
		final Class<?> item;
		final String ask, thanks;

		Quest(int id, int kind, int amount, Class<?> item, int reward, String ask, String thanks) {
			this.id = id;
			this.kind = kind;
			this.amount = amount;
			this.item = item;
			this.reward = reward;
			this.ask = ask;
			this.thanks = thanks;
		}
	}

	static class Folk {
		final int town;
		final char slot;
		final String name, desc;
		final Class<? extends CharSprite> sprite;
		final int range;
		final String[] lines;
		final Quest quest;

		Folk(int town, char slot, String name, Class<? extends CharSprite> sprite, int range, String desc, Quest quest, String... lines) {
			this.town = town;
			this.slot = slot;
			this.name = name;
			this.sprite = sprite;
			this.range = range;
			this.desc = desc;
			this.quest = quest;
			this.lines = lines;
		}
	}

	static final Folk[] FOLK = {
			// ---- Carn Dubh: vilarejo entre ruínas e o cemitério (Prisão e terror)
			new Folk(1, '1', "Morag, a Coveira", VillagerSprite.Woman.class, 1,
					"Cuida do cemitério de Carn Dubh. Tem terra até nos cotovelos e olheiras de quem não dorme.",
					new Quest(0, KILL, 25, null, R_UPGRADE,
							"Desde que a prisão caiu, os mortos lá de baixo não descansam e eu ouço tudo daqui. "
									+ "Derrote 25 inimigos na masmorra e talvez eu durma esta noite. Pago com um Pergaminho de Melhoria.",
							"Silêncio, enfim. Tome, você mereceu."),
					"Cada túmulo aqui tem um nome. Os de lá de baixo, não.",
					"Não pise na grama alta do cemitério. Por respeito.",
					"Carn Dubh quer dizer pedra negra. O cairn fica atrás da capela."),
			new Folk(1, '2', "Irmão Fergus", VillagerSprite.Elder.class, 0,
					"Monge da capela de Carn Dubh. Reza baixinho por quem desce e não volta.",
					new Quest(1, ITEM, 1, ScrollOfRemoveCurse.class, R_RING,
							"Uma maldição pesa sobre o Templo maldito, lá embaixo, e chega até a nossa capela. "
									+ "Me traga um Pergaminho de Remover Maldição e eu te dou um anel que guardo há anos.",
							"A capela já respira melhor. Leve o anel, que ele te proteja."),
					"Que a luz te acompanhe nos corredores escuros.",
					"Rezei por você ontem. Não custa nada."),
			new Folk(1, '3', "Ailbe, o Carcereiro", VillagerSprite.Man.class, 0,
					"Foi carcereiro da prisão antes de ela virar masmorra. Ainda carrega um molho de chaves que não abre nada.",
					null,
					"Cadoc era um bom rapaz. Dizem que ficou trancado numa cela, lá pelo andar 30.",
					"O Tengu conhece cada corredor daquela prisão. Eu também conhecia.",
					"Essas chaves? Abriam as celas. Hoje só fazem barulho."),
			new Folk(1, '4', "Viúva Gráinne", VillagerSprite.Baker.class, 2,
					"Mora sozinha na casa ao lado do mercador. Jura que o marido aparece na janela à meia-noite.",
					null,
					"Na Assombração lá embaixo as casas são iguais à minha. Só que vazias.",
					"Se vir um fantasma de chapéu, diga que o jantar esfriou."),
			new Folk(1, '5', "Niall", VillagerSprite.Boy.class, 4, "Menino que brinca de caçar fantasmas na praça.", null,
					"Eu vi um esqueleto andando! Era o Ailbe com frio.",
					"Quando eu crescer vou ser carcereiro. Ou coveiro. Ou herói."),
			new Folk(1, '6', "Cachorro preto", VillagerSprite.Dog.class, 5, "Late para o cemitério toda noite.", null,
					"Au!", "*rosna para os túmulos*"),

			// ---- Caer Rhew: forte do gelo, forja e lago congelado (Cavernas e gelo)
			new Folk(2, '1', "Eithne, a Ferreira", VillagerSprite.Smith.class, 0,
					"Ferreira de Caer Rhew. Diz que o melhor aço é temperado na neve.",
					new Quest(2, ITEM, 15, Fragments.class, R_UPGRADE,
							"O frio racha o metal que vem de fora. Me traga 15 fragmentos e eu te pago com um Pergaminho de Melhoria.",
							"Ótimos fragmentos. Tome o pergaminho e não deixe a lâmina congelar."),
					"A forja é o único lugar quente desta cidade.",
					"O DM-300 era feito de um aço que eu daria um braço para estudar."),
			new Folk(2, '2', "Lorcan, o Caçador", VillagerSprite.Man.class, 1,
					"Caçador de peles de Caer Rhew. Conhece as cavernas pelo cheiro.",
					new Quest(3, KILL, 40, null, R_WAND,
							"Os gnolls e kobolds estão descendo das tocas e roubando nossa caça. "
									+ "Derrote 40 inimigos na masmorra e eu te dou uma varinha que tirei de um xamã gnoll.",
							"As tocas ficaram quietas. A varinha é sua."),
					"Pegada de gnoll no gelo dura três dias.",
					"Lá na Lava e dragão nem a neve aguenta."),
			new Folk(2, '3', "Saoirse, a Curandeira", VillagerSprite.Woman.class, 0,
					"Cuida da horta e dos doentes. As plantas dela crescem até debaixo da neve.",
					new Quest(4, ITEM, 3, Plant.Seed.class, R_HEALING,
							"Minha horta precisa de sementes novas. Me traga 3 sementes de qualquer planta "
									+ "e eu te dou duas Poções de Cura.",
							"Vão brotar antes do degelo. Tome as poções."),
					"Uma semente certa no chão certo salva uma vida.",
					"Não beba água do lago. Nem quando ele derrete."),
			new Folk(2, '4', "Donal, o Mineiro", VillagerSprite.Farmer.class, 2,
					"Mineiro velho de mãos grossas. Fala mais das gemas do que da família.",
					null,
					"Ronan desceu atrás de ouro e não voltou. Dizem que ainda luta lá pelo andar 61.",
					"Nas Gemas, lá embaixo, o chão brilha. E morde.",
					"Caer Rhew quer dizer forte do gelo. O forte já caiu; o gelo ficou."),
			new Folk(2, '5', "Pescador do lago", VillagerSprite.Fisher.class, 0, "Pesca num buraco no gelo.", null,
					"O lago congelou de novo. Os peixes também.",
					"Paciência pega mais peixe que força."),
			new Folk(2, '6', "Menina", VillagerSprite.Girl.class, 4, "Faz bonecos de neve na praça.", null,
					"Meu boneco de neve tem um nariz de cenoura e uma espada!",
					"Você já viu um dragão de verdade?"),
			new Folk(2, '7', "Cachorro", VillagerSprite.Dog.class, 5, "Um cão de trenó gordinho.", null,
					"Au! Au!", "*rola na neve*"),

			// ---- Camulodun: cidade murada (Cidade e torre)
			new Folk(3, '1', "Capitão Cathal", VillagerSprite.Smith.class, 0,
					"Capitão da guarda de Camulodun. Ainda usa a armadura polida de quando a cidade tinha rei.",
					new Quest(5, KILL, 50, null, R_ARTIFACT,
							"Os anões do Rei lá embaixo mandam batedores até as nossas muralhas. "
									+ "Derrote 50 inimigos na masmorra e eu te entrego um artefato do tesouro da guarda.",
							"As muralhas agradecem. Este artefato é seu."),
					"Camulodun nunca caiu. Ainda.",
					"Portão fechado ao anoitecer. Sem exceção, nem para heróis."),
			new Folk(3, '2', "Orla, a Bibliotecária", VillagerSprite.Woman.class, 0,
					"Cuida da biblioteca da cidade. Sabe onde está cada livro, até os que ninguém lê.",
					new Quest(6, ITEM, 3, Scroll.class, R_UPGRADE,
							"Os pergaminhos da masmorra são cópias de livros que perdemos. "
									+ "Me traga 3 pergaminhos de qualquer tipo e eu te dou um Pergaminho de Melhoria.",
							"Que achado! Tome, este aqui eu não vou ler."),
					"Silêncio na biblioteca, por favor.",
					"As Torres lá embaixo eram bibliotecas também. Hoje são só torres."),
			new Folk(3, '3', "Dama Fionnuala", VillagerSprite.Baker.class, 0,
					"Nobre de Camulodun. Rica, entediada e muito interessada em heróis.",
					new Quest(7, GOLD, 600, null, R_STRENGTH,
							"Estou juntando ouro para reconstruir a torre do relógio. Doe 600 de ouro "
									+ "e eu te dou uma Poção de Força que meu avô trouxe dos Castelos.",
							"Que generosidade! Tome a poção, e volte para o chá."),
					"Um herói! Sente-se, conte tudo.",
					"Meu avô dizia que os Castelos lá embaixo eram mais bonitos que os nossos."),
			new Folk(3, '4', "Dáire, o Taberneiro", VillagerSprite.Farmer.class, 1,
					"Dono da taverna. Serve um caldo que cura tudo, menos a ressaca.",
					null,
					"Ysolde, a escriba das runas, bebia aqui toda semana. Desceu para os Templos e sumiu.",
					"O Rei dos Anões? Nunca pagou uma conta.",
					"Uma caneca por conta da casa para quem voltar do andar 100."),
			new Folk(3, '5', "Guarda", VillagerSprite.Man.class, 2, "Guarda de plantão na praça.", null,
					"Circulando, circulando.",
					"Vi um mago de manto escuro rondando a muralha ontem."),
			new Folk(3, '6', "Menino", VillagerSprite.Boy.class, 5, "Corre pela praça com uma espada de pau.", null,
					"Um dia eu vou ser da guarda!",
					"A fonte tem moedas. Não conta para ninguém."),
			new Folk(3, '7', "Menina", VillagerSprite.Girl.class, 5, "Joga pedrinhas na fonte.", null,
					"Fiz um pedido na fonte. Não posso contar.",
					"O capitão é bravo, mas dá doce."),

			// ---- Emain Ard: a capital alta (Salões, abismo e espaço)
			new Folk(4, '1', "Rei Conaire", VillagerSprite.Elder.class, 0,
					"Rei de Emain Ard, a capital alta. Governa um reino que acaba na beira do abismo.",
					new Quest(8, DEEP, 130, null, R_UPGRADE2,
							"O Abismo e o Vazio engolem meus batedores. Chegue ao andar 130 e volte para me contar o que viu. "
									+ "Pago com dois Pergaminhos de Melhoria.",
							"Então é verdade... Tome, e que o reino se lembre de você."),
					"Emain Ard foi erguida no ponto mais alto do mundo. E mesmo assim o abismo chega perto.",
					"Um cavaleiro meu, Aldric, desceu há muito tempo. Se o encontrar, não confie no que ele virou."),
			new Folk(4, '2', "Cathbad, o Druida", VillagerSprite.Runist.class, 0,
					"Druida do bosque sagrado da capital. Lê o futuro nas folhas e nas poções.",
					new Quest(9, ITEM, 3, Potion.class, R_ARTIFACT,
							"As folhas dizem que você vai voltar com poções. Me traga 3 poções de qualquer tipo "
									+ "e eu te dou um artefato que o bosque me confiou.",
							"As folhas acertaram de novo. Leve o artefato."),
					"O bosque sabe quem você é. Eu só traduzo.",
					"Do Laboratório lá embaixo vem uma luz que não é do sol nem da lua."),
			new Folk(4, '3', "Scáthach, a Mestra de Armas", VillagerSprite.Woman.class, 1,
					"Treina os guardas do rei no pátio. Dizem que nunca perdeu um duelo.",
					new Quest(10, KILL, 60, null, R_RING,
							"Quer treinar comigo? Primeiro prove. Derrote 60 inimigos na masmorra "
									+ "e eu te dou o anel que ganhei no meu primeiro torneio.",
							"Nada mal. O anel é seu, e o pátio está aberto."),
					"Pé firme, guarda alta.",
					"Os demônios dos Salões batem forte, mas defendem mal."),
			new Folk(4, '4', "Amergin, o Bardo", VillagerSprite.Man.class, 2,
					"Bardo da corte. Sabe cantar a história de todos os heróis que desceram.",
					null,
					"Canto a história de Tam, o mais jovem dos cinco, que desceu ao Vazio sem medo.",
					"A balada da Sacerdotisa Brígida tem quarenta versos. Quer ouvir? Não? Tudo bem.",
					"Toda canção boa termina com alguém voltando para casa."),
			new Folk(4, '5', "Aldeão", VillagerSprite.Farmer.class, 3, "Mora na capital desde sempre.", null,
					"Daqui de cima dá para ver o mapa inteiro em dia claro.",
					"O rei é bom. O vento é que é ruim."),
			new Folk(4, '6', "Menina", VillagerSprite.Girl.class, 4, "Corre atrás dos pombos do castelo.", null,
					"Os pombos daqui voam mais alto que os da vila!",
					"Meu pai é guarda do rei."),
	};

	/** povoa o povoado da região (moradores, mercador e portal) */
	public static void populate(PovoadoLevel level, int region) {
		for (int i = 0; i < FOLK.length; i++) {
			if (FOLK[i].town != region) continue;
			int cell = level.cellOf(FOLK[i].slot);
			if (cell < 0) continue;
			TownFolk f = new TownFolk();
			f.who(i);
			f.pos = cell;
			level.mobs.add(f);
		}
		int m = level.cellOf('M');
		if (m >= 0) {
			Merchant merchant = Merchant.resident(MERCHANT[region]);
			merchant.pos = m;
			level.mobs.add(merchant);
		}
		int p = level.cellOf('P');
		if (p >= 0) {
			Portal portal = new Portal();
			portal.pos = p;
			portal.region = region;
			level.mobs.add(portal);
		}
	}

	/** morador dos povoados novos: mesma vida dos da vila, com missão própria */
	public static class TownFolk extends Villager {

		private int who = 0;

		void who(int i) {
			who = i;
			spriteClass = FOLK[i].sprite;
			if (FOLK[i].range == 0) properties.add(Property.IMMOVABLE);
		}

		Folk folk() {
			return FOLK[Math.max(0, Math.min(FOLK.length - 1, who))];
		}

		@Override String label() { return folk().name; }
		@Override String[] lines() { return folk().lines; }
		@Override int range() { return folk().range; }
		@Override public String description() { return folk().desc; }

		@Override
		public boolean interact(Char c) {
			if (sprite != null) sprite.turnTo(pos, c.pos);
			if (c != Dungeon.hero) return true;
			final Hero hero = Dungeon.hero;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() { talk(hero); }
			});
			return true;
		}

		private void say(String text) {
			GameScene.show(new WndMessage(label() + ": " + text));
		}

		void talk(final Hero hero) {
			final Quest q = folk().quest;
			final Log log = Towns.log(hero);
			if (q == null || (log.done & (1 << q.id)) != 0) {
				say(Random.element(lines()));
				return;
			}
			if ((log.taken & (1 << q.id)) == 0) {
				GameScene.show(new WndOptions(label(), q.ask, "Aceitar missão", "Agora não") {
					@Override protected void onSelect(int index) {
						if (index != 0) return;
						log.taken |= 1 << q.id;
						log.start[q.id] = Statistics.enemiesSlain;
						GLog.p("Missão aceita.");
					}
				});
			} else if (Towns.ready(hero, log, q)) {
				Towns.complete(hero, log, q);
				say(q.thanks);
			} else {
				say("Ainda não deu. " + Towns.progress(hero, log, q) + "\n\n" + q.ask);
			}
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("who", who);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			who(b.getInt("who"));
		}
	}

	// ---------------- missões ----------------

	/** missões dos povoados: aceitas, concluídas e o placar de inimigos quando cada uma foi aceita */
	public static class Log extends Buff {
		{ revivePersists = true; }
		public int taken = 0, done = 0;
		public int[] start = new int[32];

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("taken", taken);
			b.put("done", done);
			b.put("start", start);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			taken = b.getInt("taken");
			done = b.getInt("done");
			if (b.contains("start")) start = b.getIntArray("start");
			if (start == null || start.length < 32) start = new int[32];
		}
	}

	public static Log log(Hero hero) {
		Log l = hero.buff(Log.class);
		return l != null ? l : Buff.affect(hero, Log.class);
	}

	static int count(Hero hero, Class<?> type) {
		int n = 0;
		for (Item i : hero.belongings.backpack) if (type.isInstance(i)) n += i.quantity();
		return n;
	}

	static void take(Hero hero, Class<?> type, int n) {
		while (n > 0) {
			Item found = null;
			for (Item i : hero.belongings.backpack) if (type.isInstance(i)) { found = i; break; }
			if (found == null) return;
			found.detach(hero.belongings.backpack);
			n--;
		}
	}

	static int have(Hero hero, Log log, Quest q) {
		switch (q.kind) {
			case KILL: return Statistics.enemiesSlain - log.start[q.id];
			case ITEM: return count(hero, q.item);
			case GOLD: return Dungeon.gold;
			default: return Regions.deepest();
		}
	}

	static boolean ready(Hero hero, Log log, Quest q) {
		return have(hero, log, q) >= q.amount;
	}

	static String progress(Hero hero, Log log, Quest q) {
		int n = Math.max(0, Math.min(q.amount, have(hero, log, q)));
		switch (q.kind) {
			case KILL: return "Inimigos derrotados: " + n + " de " + q.amount + ".";
			case GOLD: return "Você tem " + Dungeon.gold + " de ouro.";
			case DEEP: return "Andar mais fundo alcançado: " + Regions.deepest() + ".";
			default: return "Você tem " + n + " de " + q.amount + ".";
		}
	}

	static void complete(Hero hero, Log log, Quest q) {
		log.done |= 1 << q.id;
		if (q.kind == ITEM) take(hero, q.item, q.amount);
		if (q.kind == GOLD) Dungeon.gold -= q.amount;
		switch (q.reward) {
			case R_UPGRADE2:
				give(new ScrollOfUpgrade().identify(false));
				give(new ScrollOfUpgrade().identify(false));
				break;
			case R_UPGRADE: give(new ScrollOfUpgrade().identify(false)); break;
			case R_STRENGTH: give(new PotionOfStrength().identify(false)); break;
			case R_HEALING:
				give(new PotionOfHealing().identify(false));
				give(new PotionOfHealing().identify(false));
				break;
			default: {
				Generator.Category c = q.reward == R_RING ? Generator.Category.RING
						: q.reward == R_WAND ? Generator.Category.WAND : Generator.Category.ARTIFACT;
				Item item = Generator.randomUsingDefaults(c);
				if (item == null) item = Generator.randomUsingDefaults(Generator.Category.RING);
				item.cursed = false;
				item.identify(false);
				give(item);
			}
		}
	}

	private static void give(Item item) {
		GLog.p("Você recebeu: " + item.title());
		if (!item.collect()) Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
	}

	// ---------------- portal do chefe ----------------

	/** um chefe morreu: se for o chefe de uma região (1 a 4) e não sobrou outro chefe vivo, abre o portal para o povoado */
	public static void onDeath(Mob mob) {
		if (Dungeon.hero == null || Dungeon.level == null || !mob.properties().contains(Char.Property.BOSS)) return;
		if (!Regions.fits()) return;
		int r = bossRegion(Dungeon.levelName);
		if (r < 0) return;
		for (Mob m : Dungeon.level.mobs) {
			if (m != mob && m.isAlive() && m.properties().contains(Char.Property.BOSS)) return;
		}
		Ending.State s = Ending.state(Dungeon.hero);
		if ((s.bossDown & (1 << r)) != 0) return;
		//chefe da região 1: deixa o amuleto falso; a região 2 só abre depois (FakeAmulet)
		if (r == 0 && FakeAmulet.bossFell(mob)) return;
		s.bossDown |= 1 << r;
		Portal gate = gate(Dungeon.level, r, Dungeon.hero.pos);
		if (gate != null) GameScene.add(gate);
		GLog.p("O chefe caiu! Um portal para " + NAMES[r + 1] + " se abriu, e a Região " + (r + 2) + " está liberada no mapa.");
	}

	/** região (0 a 3) cujo chefe fica neste andar, ou -1 (o chefe da última região não abre povoado) */
	public static int bossRegion(String level) {
		for (int r = 0; r < Regions.COUNT - 1; r++) {
			if (level != null && level.equals(Regions.floor(Regions.BOSS[r]))) return r;
		}
		return -1;
	}

	/** portal para o povoado da região seguinte, perto do herói */
	static Portal gate(Level level, int r, int heroPos) {
		for (Mob m : level.mobs) if (m instanceof Portal) return null;
		int cell = Place.near(level, heroPos, 1, 6, c -> level.passable[c] && !level.solid[c]
				&& level.findMob(c) == null && level.heaps.get(c) == null && level.getTransition(c) == null);
		if (cell < 0) return null;
		Portal p = new Portal();
		p.pos = cell;
		p.gate = r + 1;
		return p;
	}
}
