package com.qsr.customspd.windows;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.rings.*;
import com.qsr.customspd.items.spells.MagicalInfusion;
import com.qsr.customspd.items.wands.*;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.Greatshield;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.melee.RoundShield;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.Image;
import com.qsr.customspd.ui.ItemSlot;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.utils.Callback;

/** mostra como o item fica com mais um nível, antes de gastar o Pergaminho de Melhoria (ou a Infusão, ou os fragmentos) */
public class WndUpgrade extends Window {

	private static final int WIDTH = 120;
	private static final float COL_1 = WIDTH/4f;
	private static final float COL_2 = 5*WIDTH/8f;
	private static final float COL_3 = 7*WIDTH/8f;
	private static final int GAP = 2;
	private static final int SLOT = 18;

	private final Callback onBack;
	private float bottom;

	/** @param remaining quantos itens de melhoria o herói tem, contando este */
	public WndUpgrade(Item upgrader, Item item, int remaining, final Callback onUpgrade, Callback onBack) {
		this.onBack = onBack;

		IconTitle title = new IconTitle(new ItemSprite(upgrader), Messages.get(this, "title"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		String text = Messages.get(this, "desc");
		if (remaining > 1) text += "\n" + Messages.get(this, "remaining", remaining);
		RenderedTextBlock message = PixelScene.renderTextBlock(6);
		message.text(text, WIDTH);
		message.setPos(0, title.bottom() + GAP);
		add(message);

		int from = item.isIdentified() ? item.level() : 0;
		int to = from + 1;
		if (item instanceof Wand && ((Wand) item).resinBonus > 0) to--;
		boolean infused = item instanceof Weapon && ((Weapon) item).curseInfusionBonus
				|| item instanceof Armor && ((Armor) item).curseInfusionBonus
				|| item instanceof Wand && ((Wand) item).curseInfusionBonus;
		//o bônus da infusão de maldição sobe a cada 6 níveis
		if (infused && item.trueLevel()/6 < (item.trueLevel()+1)/6) to++;

		float top = message.bottom() + 2*GAP;
		slot(item, COL_2, top, item.isIdentified() ? (from > 0 ? "+" + from : "") : "?", infused);
		slot(item, COL_3, top, item.isIdentified() ? "+" + to : "+1?", infused);
		bottom = top + SLOT;

		stats(item, from, to);

		separator(WIDTH/2f, message.bottom());
		separator(3*WIDTH/4f, message.bottom());

		if (!item.isIdentified()) {
			warn(Messages.get(this, item instanceof Ring && !((Ring) item).isKnown() ? "unknown_ring" : "unided"), false);
		}
		if (!(upgrader instanceof MagicalInfusion)) curses(item, from, infused);
		if (item instanceof Wand && ((Wand) item).resinBonus > 0) warn(Messages.get(this, "resin"), false);

		RedButton ok = new RedButton(Messages.get(this, "upgrade")) {
			@Override protected void onClick() {
				hide();
				onUpgrade.call();
			}
		};
		ok.icon(new ItemSprite(upgrader));
		ok.setRect(0, bottom + 2*GAP, WIDTH/2f, 16);
		add(ok);

		RedButton back = new RedButton(Messages.get(this, "back")) {
			@Override protected void onClick() { onBackPressed(); }
		};
		back.icon(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_EXIT)));
		back.setRect(ok.right() + 1, bottom + 2*GAP, WIDTH/2f - 1, 16);
		add(back);

		resize(WIDTH, (int) back.bottom());
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
		onBack.call();
	}

	private void slot(Item item, float center, float top, String level, boolean infused) {
		ColorBlock bg = new ColorBlock(SLOT, SLOT, 0x9953564D);
		bg.x = center - SLOT/2f;
		bg.y = top;
		if (item.cursedKnown && item.cursed) bg.hardlight(2f, 0.5f, 1f);
		else if (!item.isIdentified()) bg.hardlight(item.cursedKnown ? 1f : 2f, 1f, 2f);
		add(bg);

		ItemSprite sprite = new ItemSprite(item);
		sprite.x = center - sprite.width()/2f;
		sprite.y = top + (SLOT - sprite.height())/2f;
		PixelScene.align(sprite);
		add(sprite);

		BitmapText txt = new BitmapText(level, PixelScene.pixelFont);
		if (!level.equals("?")) txt.hardlight(infused ? ItemSlot.CURSE_INFUSED : ItemSlot.UPGRADED);
		txt.measure();
		txt.x = center + SLOT/2f - txt.width();
		txt.y = top + SLOT - txt.baseLine() - 1;
		add(txt);
	}

	private void separator(float x, float top) {
		ColorBlock sep = new ColorBlock(1, bottom - top, 0xFF222222);
		sep.x = x;
		sep.y = top + GAP;
		add(sep);
	}

	private void curses(Item item, int from, boolean infused) {
		boolean weapon = item instanceof Weapon;
		if (weapon && ((Weapon) item).hasGoodEnchant() || item instanceof Armor && ((Armor) item).hasGoodGlyph()) {
			boolean hard = weapon ? ((Weapon) item).enchantHardened : ((Armor) item).glyphHardened;
			int loss = (int) Math.min(100, 10 * Math.pow(2, from - (hard ? 6 : 4)));
			if (!hard && !Dungeon.hero.heroClass.base().equals(com.qsr.customspd.actors.hero.HeroClass.WARRIOR)
					&& Dungeon.hero.hasTalent(Talent.RUNIC_TRANSFERENCE)
					&& from < 5 + Dungeon.hero.pointsInTalent(Talent.RUNIC_TRANSFERENCE)) loss = 0;
			if (loss >= 10) warn(Messages.get(this, hard ? "harden" : weapon ? "enchant" : "glyph", loss), false);
		}
		boolean badRune = weapon && ((Weapon) item).hasCurseEnchant() || item instanceof Armor && ((Armor) item).hasCurseGlyph();
		if (item.cursedKnown && (item.cursed || badRune)) {
			warn(Messages.get(this, badRune ? "cursed_weaken" : "cursed"), true);
			if (infused) warn(Messages.get(this, "curse_infusion"), false);
		}
	}

	private void stats(Item item, int a, int b) {
		if (item instanceof Weapon) {
			Weapon w = (Weapon) item;
			row(Messages.get(this, "damage"), range(w.augment.damageFactor(w.min(a)), w.augment.damageFactor(w.max(a))),
					range(w.augment.damageFactor(w.min(b)), w.augment.damageFactor(w.max(b))));
			if (w instanceof RoundShield) row(Messages.get(this, "blocking"), range(0, 4+a), range(0, 4+b));
			if (w instanceof Greatshield) row(Messages.get(this, "blocking"), range(0, 6+2*a), range(0, 6+2*b));
			if (w instanceof MeleeWeapon) row(Messages.get(this, "weight"), "" + w.STRReq(a), "" + w.STRReq(b));
		} else if (item instanceof Armor) {
			Armor r = (Armor) item;
			row(Messages.get(this, "blocking"), range(r.DRMin(a), r.DRMax(a)), range(r.DRMin(b), r.DRMax(b)));
			row(Messages.get(this, "weight"), "" + r.STRReq(a), "" + r.STRReq(b));
		}

		Wand wand = item instanceof Wand ? (Wand) item : item instanceof MagesStaff ? ((MagesStaff) item).heldWand() : null;
		if (wand != null) {
			String[] x = wandStats(wand, a), y = wandStats(wand, b);
			for (int i = 0; i < 3; i++) if (x[i] != null) row(Messages.get(wand, "upgrade_stat_name_" + (i+1)), x[i], y[i]);
			int base = wand.initialCharges() + (item instanceof MagesStaff ? 1 : 0);
			row(Messages.get(this, "charges"), "" + Math.min(10, base + a), "" + Math.min(10, base + b));
		}

		if (item instanceof Ring && ((Ring) item).isKnown()) {
			String[] x = ringStats(item, a), y = ringStats(item, b);
			for (int i = 0; i < 3; i++) if (x[i] != null) row(Messages.get(item, "upgrade_stat_name_" + (i+1)), x[i], y[i]);
		}
	}

	private static String range(int min, int max) { return min + "-" + max; }
	private static String dec(float v) { return Messages.decimalFormat("#.##", v); }

	/** os três números que mudam com o nível da varinha; null = não tem */
	private static String[] wandStats(Wand w, int l) {
		String[] s = new String[3];
		if (w instanceof DamageWand) s[0] = range(((DamageWand) w).min(l), ((DamageWand) w).max(l));
		if (w instanceof WandOfFireblast) {
			s[0] = (1+l) + "-" + (2+2*l);
			s[1] = (2+2*l) + "-" + 2*(4+2*l);
			s[2] = (3+3*l) + "-" + 3*(6+2*l);
		}
		else if (w instanceof WandOfBlastWave) s[1] = "" + (3+l);
		else if (w instanceof WandOfFrost) s[1] = "" + (2+l);
		else if (w instanceof WandOfDisintegration) s[1] = "" + (6+2*l);
		else if (w instanceof WandOfLivingEarth) { s[1] = "" + (16+8*l); s[2] = l + "-" + (3+3*l); }
		else if (w instanceof WandOfPrismaticLight) { s[1] = Math.round(100*(1 - 3f/(5+l))) + "%"; s[2] = "" + (10+5*l); }
		else if (w instanceof WandOfCorrosion) { s[0] = "" + (2+l); s[1] = dec(1 + .2f*l) + "x"; }
		else if (w instanceof WandOfCorruption) { s[0] = dec(3 + l/3f); s[1] = "" + (6+3*l); }
		else if (w instanceof WandOfRegrowth) { s[0] = dec(3 + (2+l)/3f); s[1] = l >= 10 ? "∞" : "" + ((WandOfRegrowth) w).chargeLimit(Dungeon.hero.lvl, l); }
		else if (w instanceof WandOfTransfusion) {
			s[0] = "" + (Math.round(Dungeon.hero.HT*0.05f) + 3*l);
			s[1] = "" + (5+l);
		}
		else if (w instanceof WandOfWarding) { s[0] = range(2+l, 8+4*l); s[1] = "" + (l+2); }
		return s;
	}

	/** os números do anel; o nível 0 já vale 1, e o maldito vale 2 a menos */
	private static String[] ringStats(Item r, int level) {
		String[] s = new String[3];
		int l = r.cursed && r.cursedKnown ? Math.min(0, level - 2) : level + 1;
		if (r instanceof RingOfAccuracy) s[0] = more(1.3f, l);
		else if (r instanceof RingOfArcana || r instanceof RingOfEnergy) s[0] = more(1.175f, l);
		else if (r instanceof RingOfEvasion) s[0] = more(1.125f, l);
		else if (r instanceof RingOfFuror) s[0] = more(1.0905f, l);
		else if (r instanceof RingOfHaste || r instanceof RingOfWealth) s[0] = more(1.2f, l);
		else if (r instanceof RingOfElements) s[0] = less(0.825f, l);
		else if (r instanceof RingOfTenacity) s[0] = less(0.85f, l);
		else if (r instanceof RingOfMight) { s[0] = "" + l; s[1] = more(1.05f, l); }
		else if (r instanceof RingOfSharpshooting) { s[0] = "" + l; s[1] = more(1.2f, l); }
		else if (r instanceof RingOfForce) {
			float tier = RingOfForce.tier(Dungeon.hero.STR());
			s[0] = range(RingOfForce.min(l, tier), RingOfForce.max(l, tier));
			s[1] = l + "-" + Math.max(l, 3*l);
		}
		else if (r instanceof RingOfLuck) { s[0] = dec(100f*RingOfLuck.chance(l)) + "%"; s[1] = dec(RingOfLuck.enchantMulti(l)) + "x"; }
		else if (r instanceof RingOfSorcery) { s[0] = dec(100f*RingOfSorcery.freeChance(l)) + "%"; s[1] = "" + Math.max(0, l/2); }
		return s;
	}

	private static String more(float base, int l) { return dec(100f*(float)(Math.pow(base, l) - 1f)) + "%"; }
	private static String less(float base, int l) { return dec(100f*(float)(1f - Math.pow(base, l))) + "%"; }

	private void row(String name, String a, String b) {
		RenderedTextBlock t = PixelScene.renderTextBlock(6);
		t.align(RenderedTextBlock.CENTER_ALIGN);
		t.text(name, WIDTH/2);
		float top = bottom + GAP;
		t.setPos(COL_1 - t.width()/2f, top);
		PixelScene.align(t);
		add(t);
		cell(a, COL_2, top, a.equals(b));
		cell(b, COL_3, top, a.equals(b));
		bottom = t.bottom() + GAP;
	}

	private void cell(String text, float center, float top, boolean same) {
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 6);
		if (!same && center == COL_3) t.hardlight(CharSprite.POSITIVE);
		t.setPos(center - t.width()/2f, top);
		PixelScene.align(t);
		add(t);
	}

	private void warn(String text, boolean good) {
		RenderedTextBlock t = PixelScene.renderTextBlock(6);
		t.text(text, WIDTH);
		t.hardlight(good ? CharSprite.POSITIVE : CharSprite.WARNING);
		t.setPos(0, bottom + GAP);
		add(t);
		bottom = t.bottom();
	}
}
