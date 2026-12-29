package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.CheckBox;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;

public class CheatsTab extends Component {

	//na ordem da tela: o que muda a partida normal vem antes das trapaças
	private static final String[] GROUPS = {Tr.n("Difficulty"), Tr.n("Game options"), Tr.n("Cheats")};
	private static final int[][] ORDER = {
			{Cheats.HARD, Cheats.NIGHTMARE},
			{Cheats.ROW2, Cheats.LOOT, Cheats.IMPACT},
			{0, 1, 2, 5, 6, 8, 4, 3, 10}};

	private RenderedTextBlock title;
	private RenderedTextBlock[] heads;
	private CheckBox[] boxes;
	private RedButton travel, room;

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

		heads = new RenderedTextBlock[GROUPS.length];
		for (int i = 0; i < heads.length; i++){
			heads[i] = PixelScene.renderTextBlock(Tr.t(GROUPS[i]), 6);
			heads[i].hardlight(Window.TITLE_COLOR);
			add(heads[i]);
		}

		travel = new RedButton(Tr.t("Go to floor"), 8){
			@Override
			protected void onClick() {
				WndFloors.open();
			}
		};
		travel.visible = travel.active = Dungeon.hero != null && Dungeon.level != null && !Sim.on();
		add(travel);

		//a sala é outra partida: só se entra nela pela tela de título
		room = new RedButton(Tr.t("Simulation room"), 8){
			@Override
			protected void onClick() {
				Sim.enter();
			}
		};
		room.visible = room.active = com.watabou.noosa.Game.scene() instanceof com.qsr.customspd.scenes.TitleScene;
		add(room);
	}

	@Override
	protected void layout() {
		title.setPos((width - title.width())/2, y + 2);
		float top = title.bottom() + 3;
		//deitado não cabe numa coluna só, e a altura sobra pouco: sem os nomes dos grupos
		boolean wide = PixelScene.landscape();
		int cols = wide ? 2 : 1;
		float bw = width / cols;
		//em pé, cada opção cresce até 16 pontos quando a tela deixa: mais fácil de acertar com o dedo
		int line = wide ? 12 : (int) GameMath.gate(12, (PixelScene.uiCamera.height - 34 - (top - y) - heads.length * 11 - 18) / boxes.length, 16);
		int n = 0;
		if (wide) top += 3;
		for (int g = 0; g < ORDER.length; g++){
			heads[g].visible = !wide;
			if (!wide){
				heads[g].setPos(1, top + 3);
				PixelScene.align(heads[g]);
				top += 11;
			}
			for (int option : ORDER[g]){
				boxes[option].setRect((n % cols) * bw, top + (n / cols) * line, bw - (cols - 1), line);
				n++;
			}
			if (!wide){
				top += ORDER[g].length * line;
				n = 0;
			}
		}
		if (wide) top += ((n + cols - 1) / cols) * line;
		if (room.visible){
			room.setRect(0, top + 2, width, 16);
			top += 18;
		} else if (travel.visible){
			travel.setRect(0, top + 2, width, 16);
			top += 18;
		}
		height = top - y;
	}
}
