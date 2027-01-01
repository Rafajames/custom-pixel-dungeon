package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.quest.Pickaxe;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndBlacksmith;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Image;

/** O que o Ferreiro faz em troca do crédito da mina (Mines), no molde da janela do Ferreiro do Shattered */
public class WndMineRewards extends Window {

	private static final int WIDTH = 124;
	private static final int GAP = 2;
	private static final int SLOT = 27;

	private final Hero hero;
	private final Mines.Kind mine;
	private float pos;

	public WndMineRewards(final Hero hero, final Mines.Kind mine) {
		super();
		this.hero = hero;
		this.mine = mine;
		final Mines.State s = Mines.state(hero, mine);

		IconTitle title = new IconTitle(new VillagerSprite.Smith(), Tr.t(mine.giver));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		pos = title.bottom() + 2 * GAP;

		//as peças forjadas esperam a escolha antes de qualquer outra coisa
		if (!s.choices.isEmpty()) {
			text(Tr.t("All four are ready, and all of Rare grade. Tap one to see it. You can only take one."));
			float left = (WIDTH - s.choices.size() * SLOT - (s.choices.size() - 1) * GAP) / 2f;
			for (int i = 0; i < s.choices.size(); i++) {
				final Item item = s.choices.get(i);
				WndBlacksmith.ItemButton slot = new WndBlacksmith.ItemButton() {
					@Override protected void onClick() { offer(item); }
				};
				slot.setRect(left + i * (SLOT + GAP), pos, SLOT, SLOT);
				slot.item(item);
				add(slot);
			}
			pos += SLOT + GAP;
			resize(WIDTH, (int) pos);
			return;
		}

		if (s.favor <= 0) {
			text(Tr.t("We're even. The forge is always open if you need it."));
			resize(WIDTH, (int) pos);
			return;
		}

		text(Tr.t("A deal is a deal. Here is what I can do for you.") + "\n\n" + Tr.t("_Your credit: %d_", s.favor));

		int price = Mines.pickaxeCost(s);
		if (Pickaxe.of(hero, Pickaxe.OWN) == null) {
			button(Tr.t("_Pickaxe_ (%s): keep the pickaxe. It is a weapon and improves like any other.", price == 0 ? Tr.t("free") : cost(price)),
					s.favor >= price, new Runnable() {
						@Override public void run() {
							Mines.buyPickaxe(hero, mine);
							reopen();
						}
					});
		}
		button(Tr.t("_Fragments_ (%s): %d fragments of the kind you choose, enough for +1.", cost(Mines.fragmentsCost(s)), Fragments.PER_UPGRADE),
				s.favor >= Mines.fragmentsCost(s), new Runnable() {
					@Override public void run() { kinds(); }
				});
		button(Tr.t("_Harden_ (%s): I harden a weapon or armor, and its enchantment endures more upgrades.", cost(Mines.hardenCost(s))),
				s.favor >= Mines.hardenCost(s), new Runnable() {
					@Override public void run() {
						GameScene.selectItem(new com.qsr.customspd.windows.WndBag.ItemSelector() {
							@Override public String textPrompt() { return Tr.t("Harden an item"); }
							@Override public boolean itemSelectable(Item item) { return Mines.canHarden(item); }
							@Override public void onSelect(Item item) {
								if (item != null) Mines.buyHarden(hero, mine, item);
								reopen();
							}
						});
					}
				});
		if (!s.rare) {
			button(Tr.t("_Rare piece_ (%s): I forge two weapons, a wand and an armor of Rare grade, and you take one.", cost(Mines.RARE_COST)),
					s.favor >= Mines.RARE_COST, new Runnable() {
						@Override public void run() {
							Mines.buyRare(hero, mine);
							reopen();
						}
					});
		}
		button(Tr.t("_Gold_ (all your credit): %d gold coins, and we're even.", s.favor), true, new Runnable() {
			@Override public void run() {
				GameScene.show(new WndOptions(new VillagerSprite.Smith(), Tr.t(mine.giver),
						Tr.t("Trade all your credit for %d gold coins?", s.favor), Tr.t("Yes"), Tr.t("No")) {
					@Override protected void onSelect(int index) {
						if (index == 0) Mines.cashOut(hero, mine);
						else reopen();
					}
				});
			}
		});
		resize(WIDTH, (int) pos - GAP);
	}

	private static String cost(int n) {
		return Tr.t("%d credit", n);
	}

	private void text(String s) {
		RenderedTextBlock t = PixelScene.renderTextBlock(s, 6);
		t.maxWidth(WIDTH);
		t.setPos(0, pos);
		add(t);
		pos = t.bottom() + 2 * GAP;
	}

	private void button(String label, boolean enabled, final Runnable action) {
		RedButton b = new RedButton(label, 6) {
			@Override protected void onClick() {
				WndMineRewards.this.hide();
				action.run();
			}
		};
		b.leftJustify = true;
		b.multiline = true;
		b.setSize(WIDTH, 0);
		b.setRect(0, pos, WIDTH, Math.max(18, b.reqHeight()));
		b.enable(enabled);
		add(b);
		pos = b.bottom() + GAP;
	}

	private void reopen() {
		GameScene.show(new WndMineRewards(hero, mine));
	}

	private void kinds() {
		String[] names = new String[Fragments.KINDS];
		for (int i = 0; i < names.length; i++) names[i] = Messages.titleCase(Fragments.nameOf(i));
		GameScene.show(new WndOptions(new VillagerSprite.Smith(), Tr.t(mine.giver),
				Tr.t("Which kind of fragments do you want?"), names) {
			@Override protected boolean hasIcon(int index) { return true; }
			@Override protected Image getIcon(int index) { return new ItemSprite(Fragments.imageOf(index)); }
			@Override protected void onSelect(int index) {
				if (index >= 0) Mines.buyFragments(hero, mine, index);
				reopen();
			}
			@Override public void onBackPressed() {
				super.onBackPressed();
				reopen();
			}
		});
	}

	private void offer(final Item item) {
		GameScene.show(new WndOptions(new ItemSprite(item), Messages.titleCase(item.title()), item.info(),
				Tr.t("Take this one"), Tr.t("Back")) {
			@Override protected void onSelect(int index) {
				if (index != 0) return;
				WndMineRewards.this.hide();
				Mines.pick(hero, mine, item);
				if (Mines.open(hero, mine)) reopen();
			}
		});
	}
}
