package com.qsr.customspd.james;

import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.ScrollPane;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/** Lista rolável da sala de simulação: desenho, nome e uma linha menor embaixo. Em cima, um botão que troca a opção (quantos, +N). */
public abstract class WndSimList extends Window {

	private static final int ROW = 20, TOP = 32;

	protected static class Row {
		final Image icon;
		final String name, note;
		final Object value;

		Row(Image icon, String name, String note, Object value) {
			this.icon = icon;
			this.name = name;
			this.note = note;
			this.value = value;
		}
	}

	private final RedButton option;
	private final RenderedTextBlock title;

	protected WndSimList(String name, ArrayList<Row> rows) {
		super();
		int width = PixelScene.landscape() ? 180 : 126;
		title = PixelScene.renderTextBlock(name, 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(width);
		title.setPos((width - title.width()) / 2, 2);
		PixelScene.align(title);
		add(title);

		boolean has = option() != null;
		option = new RedButton(has ? option() : "", 7) {
			@Override
			protected void onClick() {
				nextOption();
				text(option());
			}
		};
		option.visible = option.active = has;
		option.setRect(0, 14, width, 16);
		add(option);

		final int cols = PixelScene.landscape() ? 2 : 1, cell = width / cols;
		final ArrayList<Row> list = rows;
		Component content = new Component();
		for (int i = 0; i < rows.size(); i++) {
			Row r = rows.get(i);
			float x = (i % cols) * cell, y = (i / cols) * ROW;
			if (i % cols == 0) {
				ColorBlock line = new ColorBlock(width, 1, 0xFF222222);
				line.y = y;
				content.add(line);
			}
			if (r.icon != null) {
				float k = Math.min(1f, 16f / Math.max(r.icon.width(), r.icon.height()));
				r.icon.scale.set(k);
				r.icon.x = x + 1 + (16 - r.icon.width()) / 2;
				r.icon.y = y + 2 + (16 - r.icon.height()) / 2;
				PixelScene.align(r.icon);
				content.add(r.icon);
			}
			RenderedTextBlock text = PixelScene.renderTextBlock(r.name, 7);
			text.maxWidth(cell - 22);
			text.setPos(x + 20, y + (r.note == null ? (ROW - text.height()) / 2 : 3));
			PixelScene.align(text);
			content.add(text);
			if (r.note != null) {
				RenderedTextBlock note = PixelScene.renderTextBlock(r.note, 5);
				note.hardlight(0xAAAAAA);
				note.setPos(x + 20, text.bottom() + 1);
				PixelScene.align(note);
				content.add(note);
			}
		}
		int full = (rows.size() + cols - 1) / cols * ROW, top = has ? TOP : 14;
		content.setSize(width, full);
		int height = (int) Math.min(full, PixelScene.uiCamera.height * 0.8f - top);
		ScrollPane pane = new ScrollPane(content) {
			@Override
			public void onClick(float x, float y) {
				int i = (int) (y / ROW) * cols + Math.min(cols - 1, (int) (x / cell));
				if (y < 0 || i < 0 || i >= list.size()) return;
				Sample.INSTANCE.play(com.qsr.customspd.Assets.Sounds.CLICK);
				pick(list.get(i).value);
			}
		};
		add(pane);
		resize(width, top + height);
		pane.setRect(0, top, width, height);
		pane.scrollTo(0, 0);
	}

	protected void retitle(String name) {
		title.text(name);
		title.setPos((width - title.width()) / 2, 2);
		PixelScene.align(title);
	}

	/** o texto do botão de cima; null: sem botão */
	protected String option() { return null; }
	protected void nextOption() {}
	protected abstract void pick(Object value);
}
