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

package com.qsr.customspd.actors.buffs;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import kotlin.Pair;

public class ScrollEmpower extends Buff {

	{
		type = buffType.POSITIVE;
	}

	private int left;	//talento da faixa 3: +3 níveis
	private int inscribed;	//talento da faixa 2: +2 níveis

	public int levels(){
		return left > 0 ? 3 : 2;
	}

	public void inscribe( int zaps ){
		inscribed = Math.max(inscribed, zaps);
		Item.updateQuickslot();
	}

	public void reset(){
		left = Dungeon.hero.pointsInTalent(Talent.EMPOWERING_SCROLLS);
		Item.updateQuickslot();
	}

	public void use(){
		if (left > 0) left--;
		else inscribed--;
		if (left <= 0 && inscribed <= 0){
			detach();
		}
	}

	@Override
	public void detach() {
		super.detach();
		Item.updateQuickslot();
	}

	@Override
	public Pair<Asset, Asset> icon() {
		return BuffIndicator.UPGRADE;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.84f, 0.79f, 0.65f); //scroll colors
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (3f - left - inscribed) / 3f);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(left + inscribed);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", levels(), left > 0 ? left : inscribed);
	}

	private static final String LEFT = "left";
	private static final String INSCRIBED = "inscribed";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
		bundle.put(INSCRIBED, inscribed);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getInt(LEFT);
		inscribed = bundle.getInt(INSCRIBED);
	}
}
