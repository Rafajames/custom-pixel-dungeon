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

package com.qsr.customspd.windows;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Badges;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.abilities.ArmorAbility;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.james.ClassEdge;
import com.qsr.customspd.james.ClassSpecial;
import com.qsr.customspd.james.Snare;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.IconButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.ScrollPane;
import com.qsr.customspd.ui.TalentButton;
import com.qsr.customspd.ui.TalentsPane;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class WndHeroInfo extends WndTabbed {

	private HeroInfoTab heroInfo;
	private ScrollPane heroPane;
	private TalentInfoTab talentInfo;
	private SubclassInfoTab subclassInfo;
	private ArmorAbilityInfoTab abilityInfo;

	private static int WIDTH = 120;
	private static int MIN_HEIGHT = 125;
	private static int MARGIN = 2;

	public WndHeroInfo( HeroClass cl ){

		int finalHeight = MIN_HEIGHT;

		heroInfo = new HeroInfoTab(cl);
		heroInfo.setSize(WIDTH, 0);
		//a ficha rola quando não cabe na tela (celular pequeno ou deitado); 34 = moldura e abas
		heroPane = new ScrollPane(heroInfo);
		add(heroPane);
		finalHeight = (int)GameMath.gate(finalHeight, (float)Math.ceil(heroInfo.height()), PixelScene.uiCamera.height - 34);

		add( new IconTab( icons(cl)[0] ){
			@Override
			protected void select(boolean value) {
				super.select(value);
				heroPane.visible = heroPane.active = value;
			}
		});

		talentInfo = new TalentInfoTab(cl);
		add(talentInfo);
		talentInfo.setSize(WIDTH, MIN_HEIGHT);
		finalHeight = (int)Math.max(finalHeight, talentInfo.height());

		add( new IconTab( new Image(Asset.getAssetFilePath(GeneralAsset.ICON_TALENT)) ){
			@Override
			protected void select(boolean value) {
				super.select(value);
				talentInfo.visible = talentInfo.active = value;
			}
		});

		if (Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_2) || DeviceCompat.isDebug()) {
			subclassInfo = new SubclassInfoTab(cl);
			add(subclassInfo);
			subclassInfo.setSize(WIDTH, MIN_HEIGHT);
			finalHeight = (int)Math.max(finalHeight, subclassInfo.height());

			add(new IconTab(new ItemSprite(GeneralAsset.MASK, null)) {
				@Override
				protected void select(boolean value) {
					super.select(value);
					subclassInfo.visible = subclassInfo.active = value;
				}
			});
		}

		if ((Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_4) || DeviceCompat.isDebug()) && cl.armorAbilities().length > 0) {
			abilityInfo = new ArmorAbilityInfoTab(cl);
			add(abilityInfo);
			abilityInfo.setSize(WIDTH, MIN_HEIGHT);
			finalHeight = (int)Math.max(finalHeight, abilityInfo.height());

			add(new IconTab(new ItemSprite(GeneralAsset.CROWN, null)) {
				@Override
				protected void select(boolean value) {
					super.select(value);
					abilityInfo.visible = abilityInfo.active = value;
				}
			});
		}

		resize(WIDTH, finalHeight);

		layoutTabs();
		heroPane.setRect(0, 0, WIDTH, finalHeight);
		talentInfo.layout();

		select(0);

	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		heroPane.setPos(heroPane.left(), heroPane.top());
		talentInfo.layout();
	}

	/** nenhum personagem pode ficar com texto sem ícone; o teste automático confere os 11 */
	public boolean everyLineHasIcon() {
		return !heroInfo.icons.contains(null);
	}

	/** um ícone para cada parágrafo da apresentação do personagem, na ordem do texto. O primeiro é também o da aba */
	private static Image[] icons( HeroClass cls ){
		switch (cls){
			case WARRIOR: default:
				return new Image[]{ new ItemSprite(GeneralAsset.SEAL),
						new ItemSprite(GeneralAsset.WORN_SHORTSWORD),
						new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case MAGE:
				return new Image[]{ new ItemSprite(GeneralAsset.MAGES_STAFF),
						new ItemSprite(GeneralAsset.WAND_MAGIC_MISSILE),
						new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case ROGUE:
				return new Image[]{ new ItemSprite(GeneralAsset.ARTIFACT_CLOAK),
						image(GeneralAsset.ICON_STAIRS),
						new ItemSprite(GeneralAsset.DAGGER),
						new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case HUNTRESS:
				return new Image[]{ new ItemSprite(GeneralAsset.SPIRIT_BOW),
						new Image(Assets.Environment.TILES_SEWERS, 112, 96, 16, 16),
						new ItemSprite(GeneralAsset.GLOVES),
						new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case DUELIST:
				return new Image[]{ new ItemSprite(GeneralAsset.RAPIER),
						new ItemSprite(GeneralAsset.WAR_HAMMER),
						new ItemSprite(GeneralAsset.THROWING_SPIKE),
						new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			//personagens novos: a arma, o objeto que abre os poderes, com o que começa e o que conhece
			case FIGHTER:
				return new Image[]{ new ItemSprite(GeneralAsset.JAMES_GLOVES), new ItemSprite(GeneralAsset.JAMES_BELT),
						new ItemSprite(GeneralAsset.THROWING_STONE), new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case ARCHER:
				return new Image[]{ new ItemSprite(GeneralAsset.JAMES_CROSSBOW), new ItemSprite(GeneralAsset.JAMES_QUIVER),
						new ItemSprite(GeneralAsset.JAMES_HUNTER_DAGGER), new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case SPECTRAL:
				return new Image[]{ new ItemSprite(GeneralAsset.JAMES_ICE_KATANA), new ItemSprite(GeneralAsset.JAMES_MASK),
						new ItemSprite(GeneralAsset.THROWING_SPIKE), new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case SUMMONER:
				return new Image[]{ new ItemSprite(GeneralAsset.JAMES_BELL), new ItemSprite(GeneralAsset.JAMES_BELL_SKULL),
						new ItemSprite(GeneralAsset.MAGES_STAFF), new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case DRUID:
				return new Image[]{ new ItemSprite(GeneralAsset.JAMES_SLINGSHOT), new ItemSprite(GeneralAsset.POUCH),
						new ItemSprite(GeneralAsset.SICKLE), new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case ALCHEMIST:
				return new Image[]{ new ItemSprite(GeneralAsset.POTION_CRIMSON), new ItemSprite(GeneralAsset.ARTIFACT_TOOLKIT),
						new ItemSprite(GeneralAsset.DAGGER), new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
			case CLERIC:
				return new Image[]{ new ItemSprite(GeneralAsset.HOLY_TOME), image(GeneralAsset.HERO_ICON_SPD_GUIDING_LIGHT),
						new ItemSprite(GeneralAsset.JAMES_CUDGEL), new ItemSprite(GeneralAsset.SCROLL_ISAZ)};
		}
	}

	/** o golpe que prende o inimigo, de quem luta de longe (Snare) */
	private static Image snare( HeroClass cls ){
		switch (cls){
			case MAGE: return image(GeneralAsset.TALENT_ICON_BACKUP_BARRIER);
			case ARCHER: return image(GeneralAsset.HERO_ICON_JAMES_BEAR_TRAP);
			case DRUID: return image(GeneralAsset.TALENT_ICON_JAMES_DR_ROOTS);
			default:
				Image poison = image(GeneralAsset.LARGE_BUFF_POISON);
				poison.hardlight(0.6f, 0.2f, 0.6f); //a cor do veneno na barra de efeitos
				return poison;
		}
	}

	private static Image image( Asset asset ){
		return new Image(Asset.getAssetFilePath(asset));
	}

	private static class HeroInfoTab extends Component {

		private RenderedTextBlock title;
		private final ArrayList<RenderedTextBlock> info = new ArrayList<>();
		private final ArrayList<Image> icons = new ArrayList<>();

		public HeroInfoTab(HeroClass cls){
			super();
			title = PixelScene.renderTextBlock(Messages.titleCase(cls.title()), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			//as mesmas partes, na mesma ordem, de HeroClass.desc()
			lines(cls.ownDesc(), WndHeroInfo.icons(cls));
			lines(ClassEdge.about(cls), image(GeneralAsset.TALENT_ICON_STRONGMAN));
			lines(ClassSpecial.sheet(cls), image(ClassSpecial.largeIcon(cls)));
			lines(ClassEdge.aboutTaken(cls), image(ClassEdge.takenPercent(cls) > 100 ? GeneralAsset.LARGE_BUFF_VULNERABLE : GeneralAsset.LARGE_BUFF_ARMOR));
			lines(Snare.about(cls), snare(cls));
		}

		//um bloco por parágrafo; parágrafo a mais (tradução ou mod) entra sem ícone em vez de fechar o jogo
		private void lines( String text, Image... pictures ){
			int i = 0;
			for (String line : text.split("\n\n")){
				if (line.isEmpty()) continue;
				RenderedTextBlock block = PixelScene.renderTextBlock(line, 6);
				add(block);
				info.add(block);
				Image icon = i < pictures.length ? pictures[i] : null;
				if (icon != null) add(icon);
				icons.add(icon);
				i++;
			}
		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos(x + (width-title.width())/2, y + MARGIN);

			float pos = title.bottom()+4*MARGIN;

			for (int i = 0; i < info.size(); i++){
				RenderedTextBlock block = info.get(i);
				block.maxWidth((int)width - 22);
				block.setPos(x + 20, pos);

				Image icon = icons.get(i);
				float bottom = block.bottom();
				if (icon != null){
					icon.x = x + (20-icon.width())/2;
					icon.y = block.top() + (block.height() - icon.height())/2;
					PixelScene.align(icon);
					bottom = Math.max(bottom, icon.y + icon.height());
				}

				pos = bottom + 4*MARGIN;
			}

			height = pos - y - 2*MARGIN;

		}
	}

	private static class TalentInfoTab extends Component {

		private RenderedTextBlock title;
		private RenderedTextBlock message;
		private TalentsPane talentPane;

		public TalentInfoTab( HeroClass cls ){
			super();
			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(WndHeroInfo.class, "talents")), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "talents_msg"), 6);
			add(message);

			ArrayList<LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
			Talent.initClassTalents(cls, talents);
			talents.get(2).clear(); //we show T3 talents with subclasses

			talentPane = new TalentsPane(TalentButton.Mode.INFO, talents);
			add(talentPane);
		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos((width-title.width())/2, MARGIN);
			message.maxWidth((int)width);
			message.setPos(0, title.bottom()+4*MARGIN);

			talentPane.setRect(0, message.bottom() + 3*MARGIN, width, 85);

			height = Math.max(height, talentPane.bottom());
		}
	}

	private static class SubclassInfoTab extends Component {

		private RenderedTextBlock title;
		private RenderedTextBlock message;
		private RenderedTextBlock[] subClsDescs;
		private IconButton[] subClsInfos;

		public SubclassInfoTab( HeroClass cls ){
			super();
			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(WndHeroInfo.class, "subclasses")), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "subclasses_msg"), 6);
			add(message);

			HeroSubClass[] subClasses = cls.subClasses();

			subClsDescs = new RenderedTextBlock[subClasses.length];
			subClsInfos = new IconButton[subClasses.length];

			for (int i = 0; i < subClasses.length; i++){
				subClsDescs[i] = PixelScene.renderTextBlock(subClasses[i].shortDesc(), 6);
				int finalI = i;
				subClsInfos[i] = new IconButton( new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO)) ){
					@Override
					protected void onClick() {
						Game.scene().addToFront(new WndInfoSubclass(cls, subClasses[finalI]));
					}
				};
				add(subClsDescs[i]);
				add(subClsInfos[i]);
			}

		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos((width-title.width())/2, MARGIN);
			message.maxWidth((int)width);
			message.setPos(0, title.bottom()+4*MARGIN);

			float pos = message.bottom()+4*MARGIN;

			for (int i = 0; i < subClsDescs.length; i++){
				subClsDescs[i].maxWidth((int)width - 20);
				subClsDescs[i].setPos(0, pos);

				subClsInfos[i].setRect(width-20, subClsDescs[i].top() + (subClsDescs[i].height()-20)/2, 20, 20);

				pos = subClsDescs[i].bottom() + 4*MARGIN;
			}

			height = Math.max(height, pos - 4*MARGIN);

		}
	}

	private static class ArmorAbilityInfoTab extends Component {

		private RenderedTextBlock title;
		private RenderedTextBlock message;
		private RenderedTextBlock[] abilityDescs;
		private IconButton[] abilityInfos;

		public ArmorAbilityInfoTab(HeroClass cls){
			super();
			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(WndHeroInfo.class, "abilities")), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "abilities_msg"), 6);
			add(message);

			ArmorAbility[] abilities = cls.armorAbilities();

			abilityDescs = new RenderedTextBlock[abilities.length];
			abilityInfos = new IconButton[abilities.length];

			for (int i = 0; i < abilities.length; i++){
				abilityDescs[i] = PixelScene.renderTextBlock(abilities[i].shortDesc(), 6);
				int finalI = i;
				abilityInfos[i] = new IconButton( new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO)) ){
					@Override
					protected void onClick() {
						Game.scene().addToFront(new WndInfoArmorAbility(cls, abilities[finalI]));
					}
				};
				add(abilityDescs[i]);
				add(abilityInfos[i]);
			}

		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos((width-title.width())/2, MARGIN);
			message.maxWidth((int)width);
			message.setPos(0, title.bottom()+4*MARGIN);

			float pos = message.bottom()+4*MARGIN;

			for (int i = 0; i < abilityDescs.length; i++){
				abilityDescs[i].maxWidth((int)width - 20);
				abilityDescs[i].setPos(0, pos);

				abilityInfos[i].setRect(width-20, abilityDescs[i].top() + (abilityDescs[i].height()-20)/2, 20, 20);

				pos = abilityDescs[i].bottom() + 4*MARGIN;
			}

			height = Math.max(height, pos - 4*MARGIN);

		}
	}

}
