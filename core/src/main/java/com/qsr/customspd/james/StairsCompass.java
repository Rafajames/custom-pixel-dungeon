package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** Seta dourada na borda da tela apontando para a escada de descida, quando ela ja foi vista/mapeada e esta fora da tela. */
public class StairsCompass extends Image {

	private static final float RAD_2_G = 180f / 3.1415926f;

	private int cell = -1;
	private PointF cellCenter;

	public StairsCompass() {
		super();
		copy( new Image( Asset.getAssetFilePath( GeneralAsset.ICON_COMPASS ) ) );
		originToCenter();
		tint( 0xFFC83C, 0.9f );
		visible = false;
	}

	@Override
	public void update() {
		super.update();
		visible = false;
		if (Dungeon.level == null || camera == null) return;

		if (cell < 0) {
			cell = Dungeon.level.exit();
			if (cell <= 0) { cell = -1; return; }
			cellCenter = DungeonTilemap.tileCenterToWorld( cell );
		}
		if (cell >= Dungeon.level.length()) return;
		if (!(Dungeon.level.visited[cell] || Dungeon.level.mapped[cell])) return;

		PointF center = Camera.main.center().offset( Camera.main.scroll );
		float dx = cellCenter.x - center.x, dy = cellCenter.y - center.y;
		float zoom = Camera.main.zoom;
		float halfW = camera.width / 2f, halfH = camera.height / 2f;

		//ja esta na tela: nao precisa de seta
		if (Math.abs( dx ) * zoom < halfW - 8 && Math.abs( dy ) * zoom < halfH - 8) return;

		float len = (float)Math.sqrt( dx * dx + dy * dy );
		float ux = dx / len, uy = dy / len;
		float rx = halfW - 22, ry = halfH - 30;
		float k = Math.min( Math.abs( ux ) > 0.001f ? rx / Math.abs( ux ) : 1e9f,
		                    Math.abs( uy ) > 0.001f ? ry / Math.abs( uy ) : 1e9f );
		x = halfW + ux * k - width / 2f;
		y = halfH + uy * k - height / 2f;
		angle = (float)Math.atan2( ux, -uy ) * RAD_2_G;
		visible = true;
	}
}
