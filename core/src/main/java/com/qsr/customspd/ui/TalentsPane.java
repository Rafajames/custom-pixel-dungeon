/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.qsr.customspd.ui;

import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.windows.WndOptions;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.utils.Random;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.james.Masters;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.abilities.Ratmogrify;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.PixelScene;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class TalentsPane extends ScrollPane {

	ArrayList<TalentTierPane> panes = new ArrayList<>();
	ArrayList<ColorBlock> separators = new ArrayList<>();

	ColorBlock sep;
	ColorBlock blocker;
	RenderedTextBlock blockText;
	/** pontos livres e quantos o herói já ganhou */
	RenderedTextBlock pointsText;

	public TalentsPane( TalentButton.Mode mode ) {
		this( mode, Dungeon.hero.talents );
	}

	public TalentsPane( TalentButton.Mode mode, ArrayList<LinkedHashMap<Talent, Integer>> talents ) {
		super(new Component());

		Ratmogrify.useRatroicEnergy = Dungeon.hero != null && Dungeon.hero.armorAbility instanceof Ratmogrify;

		int tiersAvailable = 1;

		if (mode == TalentButton.Mode.INFO){
			if (!Badges.isUnlocked(Badges.Badge.LEVEL_REACHED_1)){
				tiersAvailable = 1;
			} else if (!Badges.isUnlocked(Badges.Badge.LEVEL_REACHED_2) || !Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_2)){
				tiersAvailable = 2;
			} else if (!Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_4)){
				tiersAvailable = 3;
			} else {
				tiersAvailable = Talent.MAX_TALENT_TIERS;
			}
		} else {
			while (tiersAvailable < Talent.MAX_TALENT_TIERS
					&& Dungeon.hero.lvl+1 >= Talent.tierLevelThresholds[tiersAvailable+1]){
				tiersAvailable++;
			}
			if (tiersAvailable > 2 && Dungeon.hero.subClass == HeroSubClass.NONE){
				tiersAvailable = 2;
			} else if (tiersAvailable > 3 && !Dungeon.hero.tier4Open()){
				tiersAvailable = 3;
			}
		}

		tiersAvailable = Math.min(tiersAvailable, talents.size());

		if (mode == TalentButton.Mode.UPGRADE) {
			pointsText = PixelScene.renderTextBlock(6);
			content.add(pointsText);
			countPoints();
		}

		for (int i = 0; i < Math.min(tiersAvailable, talents.size()); i++){
			if (talents.get(i).isEmpty()) continue;

			TalentTierPane pane = new TalentTierPane(talents.get(i), i+1, mode);
			//saldo único: gastar numa faixa muda as estrelas de todas
			pane.onSpend = new Runnable() {
				@Override
				public void run() {
					for (TalentTierPane p : panes) p.refresh();
					countPoints();
				}
			};
			panes.add(pane);
			content.add(pane);

			ColorBlock sep = new ColorBlock(0, 1, 0xFF000000);
			separators.add(sep);
			content.add(sep);
		}

		sep = new ColorBlock(0, 1, 0xFF000000);
		content.add(sep);

		blocker = new ColorBlock(0, 0, 0xFF222222);
		content.add(blocker);

		if (tiersAvailable == 1) {
			blockText = PixelScene.renderTextBlock(Messages.get(this, "unlock_tier2"), 6);
			content.add(blockText);
		} else if (tiersAvailable == 2) {
			blockText = PixelScene.renderTextBlock(Messages.get(this, "unlock_tier3"), 6);
			content.add(blockText);
		} else if (tiersAvailable == 3) {
			//Druida e fases próprias: a faixa 4 não vem da coroa
			String text = Messages.get(this, "unlock_tier4");
			if (mode != TalentButton.Mode.INFO && Dungeon.hero != null) {
				com.qsr.customspd.james.Trials.Trial trial = com.qsr.customspd.james.Trials.of(Dungeon.hero.heroClass);
				if (Dungeon.hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.DRUID) {
					text = com.qsr.customspd.messages.Tr.t("Reach level 20 and finish the Hidden Grove quest (the Elder of the Grove, in Camulodun) to unlock more talents.");
				} else if (trial != null) {
					text = com.qsr.customspd.messages.Tr.t("Reach level 20 and finish your own quest, given in Camulodun, to unlock more talents.");
				}
			}
			blockText = PixelScene.renderTextBlock(text, 6);
			content.add(blockText);
		} else if (tiersAvailable == 4 && mode != TalentButton.Mode.INFO) {
			blockText = PixelScene.renderTextBlock(Tr.t("Reach level 30 to unlock the Legendary tier."), 6);
			content.add(blockText);
		} else if (tiersAvailable == 5 && mode != TalentButton.Mode.INFO) {
			blockText = PixelScene.renderTextBlock(Tr.t("Reach level 40 to unlock the Mythic tier."), 6);
			content.add(blockText);
		} else {
			blockText = null;
		}

		for (int i = panes.size()-1; i >= 0; i--){
			content.bringToFront(panes.get(i));
		}
	}

	private void countPoints() {
		int free = Dungeon.hero.talentPool();
		pointsText.text(Tr.t("Free points: ") + free + Tr.t("   Earned: ") + Dungeon.hero.talentPointsTotal()
				+ Tr.t(" of ") + (Hero.MAX_TALENT_POINTS + Masters.points(Dungeon.hero)));
		pointsText.hardlight(free > 0 ? 0x9FDCFF : 0xAAAAAA);
		pointsText.setPos(x + (width - pointsText.width()) / 2f, 2);
		PixelScene.align(pointsText);
	}

	@Override
	protected void layout() {
		super.layout();

		float top = 0;
		if (pointsText != null) {
			countPoints();
			top = pointsText.bottom() + 3;
		}
		for (int i = 0; i < panes.size(); i++){
			top += 2;
			panes.get(i).setRect(x, top, width, 0);
			top = panes.get(i).bottom();

			separators.get(i).x = 0;
			separators.get(i).y = top + 2;
			separators.get(i).size(width, 1);

			top += 3;

		}

		float bottom;
		if (blockText != null) {
			bottom = Math.max(height, top + 20);

			blocker.x = 0;
			blocker.y = top;
			blocker.size(width, bottom - top);

			blockText.maxWidth((int) width);
			blockText.align(RenderedTextBlock.CENTER_ALIGN);
			blockText.setPos((width - blockText.width()) / 2f, blocker.y + (bottom - blocker.y - blockText.height()) / 2);
		} else {
			bottom = Math.max(height, top);

			blocker.visible = false;
		}

		content.setSize(width, bottom);
	}

	public static class TalentTierPane extends Component {

		private int tier;

		public RenderedTextBlock title;
		ArrayList<TalentButton> buttons;

		ArrayList<Image> stars = new ArrayList<>();
		private Runnable onSpend;
		private IconButton random;

		public TalentTierPane(LinkedHashMap<Talent, Integer> talents, int tier, TalentButton.Mode mode){
			super();

			this.tier = tier;

			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(TalentsPane.class, "tier", tier)), 9);
			title.hardlight(Window.TITLE_COLOR);
			add(title);

			if (mode == TalentButton.Mode.UPGRADE) {
				random = new IconButton(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_SHUFFLE))){
					@Override
					protected void onClick() {
						super.onClick();
						GameScene.show(new WndOptions(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_SHUFFLE)),
								Messages.get(TalentsPane.class, "random_title"),
								Messages.get(TalentsPane.class, "random_sure"),
								Messages.get(TalentsPane.class, "random_yes"),
								Messages.get(TalentsPane.class, "random_one"),
								Messages.get(TalentsPane.class, "random_no")) {
							@Override
							protected void onSelect(int index) {
								super.onSelect(index);
								if (index == 0 || index == 1) spendRandomly(index == 1);
							}
						});
					}
				};
				add(random);
				setupStars();
			}

			buttons = new ArrayList<>();
			for (Talent talent : talents.keySet()){
				TalentButton btn = new TalentButton(tier, talent, talents.get(talent), mode){
					@Override
					public void upgradeTalent() {
						super.upgradeTalent();
						if (parent != null) {
							if (onSpend != null) onSpend.run();
							else refresh();
						}
					}
				};
				buttons.add(btn);
				add(btn);
			}

		}

		private void spendRandomly(boolean justOne){
			while (parent != null && Dungeon.hero.talentPointsAvailable(tier) > 0){
				ArrayList<TalentButton> open = new ArrayList<>();
				for (TalentButton b : buttons){
					if (Dungeon.hero.pointsInTalent(b.talent) < b.talent.maxPoints()) open.add(b);
				}
				if (open.isEmpty()) return;
				Random.element(open).spendRandomPoint();
				if (justOne) return;
			}
		}

		private void refresh(){
			setupStars();
			layout();
		}

		private void setupStars(){
			if (!stars.isEmpty()){
				for (Image im : stars){
					im.killAndErase();
				}
				stars.clear();
			}

			//saldo único: cada faixa mostra o quanto cabe nela; acesas = dá para gastar agora
			int capacity = 0;
			for (Talent t : Dungeon.hero.talents.get(tier-1).keySet()) capacity += t.maxPoints();
			int usedStars = Dungeon.hero.talentPointsSpent(tier);
			int openStars = Math.max(0, Math.min(capacity - usedStars, Dungeon.hero.talentPointsAvailable(tier)));
			int totStars = capacity;
			if (random != null) random.visible = random.active = openStars > 0;
			for (int i = 0; i < totStars; i++){
				Image im = new Speck().image(Speck.STAR);
				stars.add(im);
				add(im);
				if (i >= openStars && i < (openStars + usedStars)){
					im.tint(0.75f, 0.75f, 0.75f, 0.9f);
				} else if (i >= (openStars + usedStars)){
					im.tint(0f, 0f, 0f, 0.9f);
				}
			}
		}

		@Override
		protected void layout() {
			super.layout();

			int regStars = Math.max(1, (stars.size()+1)/2);
			final int perRow = regStars;

			float titleWidth = title.width();
			titleWidth += 2 + Math.min(stars.size(), regStars)*6;
			title.setPos(x + (width - titleWidth)/2f, y);

			float left = title.right() + 2;

			float starTop = title.top();
			if (regStars < stars.size()) starTop -= 2;

			for (Image star : stars){
				star.x = left;
				star.y = starTop;
				PixelScene.align(star);
				left += 6;
				regStars--;
				if (regStars == 0){
					starTop += 6;
					left = title.right() + 2;
					regStars = perRow;
				}
			}

			if (random != null) random.setRect(x + width - 16, y-2, 16, 14);

			//faixas com muitos talentos (poderes dos personagens novos) quebram em duas linhas
			int perLine = buttons.size();
			int fit = Math.max(1, (int)((width - 2) / (TalentButton.WIDTH + 2)));
			if (perLine > fit) perLine = (buttons.size() + 1) / 2;
			float rowTop = title.bottom() + 4;
			float bottom = rowTop;
			for (int start = 0; start < buttons.size(); start += perLine){
				int count = Math.min(perLine, buttons.size() - start);
				float gap = (width - count*TalentButton.WIDTH)/(count+1);
				left = x + gap;
				for (int i = start; i < start + count; i++){
					TalentButton btn = buttons.get(i);
					btn.setPos(left, rowTop);
					PixelScene.align(btn);
					left += btn.width() + gap;
					bottom = btn.bottom();
				}
				rowTop = bottom + 2;
			}

			height = bottom - y;

		}

	}
}
