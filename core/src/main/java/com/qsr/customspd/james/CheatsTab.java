package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.CheckBox;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.ui.Component;

public class CheatsTab extends Component {

	private RenderedTextBlock title;
	private CheckBox[] boxes;
	private RedButton travel;

	@Override
	protected void createChildren() {
		title = PixelScene.renderTextBlock(Tr.t("James Mode"), 9);
		title.hardlight(Window.TITLE_COLOR);
		add(title);

		boxes = new CheckBox[Cheats.KEYS.length];
		for (int i = 0; i < boxes.length; i++){
			final int index = i;
			boxes[i] = new CheckBox(Tr.t(Cheats.LABELS[i])){
				@Override
				protected void onClick() {
					super.onClick();
					Cheats.set(index, checked());
					//Difícil e Pesadelo: um ou outro
					int other = index == Cheats.HARD ? Cheats.NIGHTMARE : index == Cheats.NIGHTMARE ? Cheats.HARD : -1;
					if (other >= 0 && checked()) {
						Cheats.set(other, false);
						boxes[other].checked(false);
					}
				}
			};
			boxes[i].checked(Cheats.get(i));
			add(boxes[i]);
		}

		travel = new RedButton(Tr.t("Go to floor"), 8){
			@Override
			protected void onClick() {
				WndFloors.open();
			}
		};
		travel.visible = travel.active = Dungeon.hero != null && Dungeon.level != null;
		add(travel);
	}

	@Override
	protected void layout() {
		title.setPos((width - title.width())/2, y + 2);
		float top = title.bottom() + 6;
		//deitado não cabe numa coluna só
		int cols = PixelScene.landscape() ? 2 : 1;
		float bw = width / cols;
		for (int i = 0; i < boxes.length; i++){
			boxes[i].setRect((i % cols) * bw, top + (i / cols) * 12, bw - (cols - 1), 12);
		}
		top += ((boxes.length + cols - 1) / cols) * 12;
		if (travel.visible){
			travel.setRect(0, top + 2, width, 16);
			top += 18;
		}
		height = top - y;
	}
}
