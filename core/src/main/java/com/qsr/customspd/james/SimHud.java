package com.qsr.customspd.james;

import com.qsr.customspd.Chrome;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.StyledButton;
import com.watabou.noosa.ui.Component;

/** Na sala de simulação: o botão que abre o menu dela e o contador da luta, à esquerda, abaixo da vida. */
public class SimHud extends Component {

	private static final int TOP = 50;

	private StyledButton menu;
	private RenderedTextBlock text;
	private String shown = "";

	public SimHud() {
		super();
		camera = PixelScene.uiCamera;
		setRect(2, TOP, 46, 18);
	}

	@Override
	protected void createChildren() {
		menu = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Tr.t("Room"), 8) {
			@Override
			protected void onClick() {
				if (Dungeon.hero != null && Dungeon.hero.ready) GameScene.show(new WndSim());
			}
		};
		add(menu);
		text = PixelScene.renderTextBlock(6);
		add(text);
	}

	@Override
	protected void layout() {
		menu.setRect(x, y, width, height);
		text.setPos(x + 1, y + height + 3);
		PixelScene.align(text);
	}

	@Override
	public void update() {
		super.update();
		Sim.tick();
		String now = Sim.meter();
		if (!now.equals(shown)) {
			shown = now;
			text.text(now);
			layout();
		}
	}
}
