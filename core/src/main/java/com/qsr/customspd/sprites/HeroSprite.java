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

package com.qsr.customspd.sprites;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.modding.SpriteSizeConfig;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import java.util.List;

public class HeroSprite extends CharSprite {

	private Animation castUp, castOut;

	/** pose do especial do cajado: braço erguido ou apontando */
	public void castPose(boolean out) {
		play( out ? castOut : castUp );
	}

	/** golpe inteiro no tempo pedido, em segundos (combo do Lutador, corte da investida) */
	public synchronized void jab(float seconds) {
		animCallback = null;
		Animation quick = attack.clone();
		quick.delay = seconds / quick.frames.length;
		play( quick, true );
	}

	/** um quadro parado qualquer da folha (movimento do Mago com o cajado) */
	public void pose(int frame) {
		posed = new Animation( 1, true );
		posed.frames( film( Dungeon.hero.heroClass, Dungeon.hero.tier() ), frame );
		animCallback = null;
		play( posed, true );
	}

	private Animation posed;

	// ---- ataque próprio de cada arma (james/Strike): desenhado no lugar do corpo, enquanto por baixo ele fica parado

	private com.qsr.customspd.james.Strike strike;
	private Callback launch;

	@Override
	public synchronized void attack( int cell, Callback callback ) {
		com.qsr.customspd.james.Strike s = com.qsr.customspd.james.Strike.melee( (Hero) ch, cell );
		if (s == null) super.attack( cell, callback );
		else begin( s, cell, callback, null );
	}

	/** arremesso ou tiro: `launch` solta o projétil na hora certa do gesto (sem desenho para a arma, solta já) */
	public synchronized void shoot( int cell, com.qsr.customspd.items.Item item, Callback launch ) {
		com.qsr.customspd.james.Strike s = com.qsr.customspd.james.Strike.shot( (Hero) ch, item, cell );
		if (s == null) {
			zap( cell );
			launch.call();
		} else begin( s, cell, null, launch );
	}

	/** só o desenho de um golpe do combo, sem contar o ataque; sem desenho para a arma, o golpe antigo */
	public synchronized void show( int cell, int part, float seconds ) {
		com.qsr.customspd.james.Strike s = com.qsr.customspd.james.Strike.show( (Hero) ch, cell, part, seconds );
		if (s == null) jab( seconds );
		else begin( s, cell, null, null );
	}

	private void begin( com.qsr.customspd.james.Strike s, int cell, Callback callback, Callback launch ) {
		endStrike( false );
		turnTo( ch.pos, cell );
		play( idle, true );
		animCallback = callback;
		this.launch = launch;
		strike = s;
	}

	/** larga o golpe; se ele ainda não tinha acertado, o ataque conta mesmo assim, para o turno não ficar preso */
	private void endStrike( boolean dead ) {
		com.qsr.customspd.james.Strike s = strike;
		if (s == null) return;
		strike = null;
		boolean landed = s.landed();
		s.over = true;
		if (!landed && !dead) land( s );
		old = s;
	}

	/** golpe que acabou: a textura só pode ser apagada na linha da tela */
	private com.qsr.customspd.james.Strike old;

	private void land( com.qsr.customspd.james.Strike s ) {
		if (s.ranged) {
			Callback go = launch;
			launch = null;
			if (go != null) go.call();
		} else if (animCallback != null) {
			Callback go = animCallback;
			animCallback = null;
			go.call();
		} else ch.onAttackComplete();
	}

	@Override
	public synchronized void play( Animation anim, boolean force ) {
		//ficar parado não corta o fim do golpe; andar, morrer, ler e o resto cortam
		if (strike != null && anim != idle && anim != fly) endStrike( anim == die );
		super.play( anim, force );
	}

	private synchronized void updateStrike() {
		if (old != null) {
			old.destroy();
			old = null;
		}
		com.qsr.customspd.james.Strike s = strike;
		if (s == null) return;
		if (s.advance( paused ? 9 : Game.elapsed )) land( s );
		if (s.over && strike == s) {
			strike = null;
			s.destroy();
		}
	}

	public boolean striking() {
		return strike != null;
	}

	@Override
	protected void drawBody() {
		com.qsr.customspd.james.Strike s = strike;
		if (s != null && !s.over) s.draw( this );
		else if (com.qsr.customspd.james.BigArt.is( (Hero) ch )) com.qsr.customspd.james.BigArt.body( this, curAnim == run ? com.qsr.customspd.james.BigArt.Move.RUN : curAnim == die ? com.qsr.customspd.james.BigArt.Move.DIE : curAnim == operate ? com.qsr.customspd.james.BigArt.Move.OPERATE
				: curAnim == read ? com.qsr.customspd.james.BigArt.Move.READ : curAnim == fly ? com.qsr.customspd.james.BigArt.Move.FLY : com.qsr.customspd.james.BigArt.Move.IDLE );
		else super.drawBody();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (strike != null) strike.destroy();
		if (old != null) old.destroy();
		strike = old = null;
	}

	public boolean casting() {
		return curAnim != null && (curAnim == posed || curAnim == castUp || curAnim == castOut);
	}
	
	private final int frameWidth;
	private final int frameHeight;
	
	private static final int RUN_FRAMERATE	= 20;
	
	private static TextureFilm tiers;
	
	private Animation fly;
	private Animation read;

	public HeroSprite() {
		super();

		List<Integer> frameSizes = SpriteSizeConfig.getSizes(Dungeon.hero.heroClass.asset());
		frameWidth = frameSizes.get(0);
		frameHeight = frameSizes.get(1);
		
		texture( Dungeon.hero.heroClass.spritesheet() );
		updateArmor();
		
		link( Dungeon.hero );

		if (ch.isAlive())
			idle();
		else
			die();
		resetColor();
	}
	
	@Override
	public void frame( RectF frame ) {
		super.frame( frame );
		//desenhos em alta resolução ocupam o mesmo espaço no mundo
		if (com.qsr.customspd.james.HD.is( Dungeon.hero.heroClass ) && !com.qsr.customspd.james.MetaForm.active( Dungeon.hero )) {
			width = com.qsr.customspd.james.HD.WIDTH;
			height = com.qsr.customspd.james.HD.HEIGHT;
			updateVertices();
		}
	}

	public void updateArmor() {
		//a Druida Metamorfa vira lobo, urso ou pássaro (desenho e quadros próprios)
		if (metaForm()) return;

		runRate = RUN_FRAMERATE;
		perspectiveRaise = 6 / 16f;

		//a Druida Elemental troca de desenho conforme a forma
		texture( Dungeon.hero.heroClass.spritesheet() );

		TextureFilm film = film( Dungeon.hero.heroClass, Dungeon.hero.tier() );
		
		idle = new Animation( 1, true );
		idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );
		
		run = new Animation( RUN_FRAMERATE, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );
		
		die = new Animation( 20, false );
		die.frames( film, 8, 9, 10, 11, 12, 11 );
		
		attack = new Animation( 15, false );
		attack.frames( film, 13, 14, 15, 0 );
		
		zap = attack.clone();

		castUp = new Animation( 1, true );
		castUp.frames( film, 14 );
		castOut = new Animation( 1, true );
		castOut.frames( film, 13 );
		
		operate = new Animation( 8, false );
		operate.frames( film, 16, 17, 16, 17 );
		
		fly = new Animation( 1, true );
		fly.frames( film, 18 );

		read = new Animation( 20, false );
		read.frames( film, 19, 20, 20, 20, 20, 20, 20, 20, 20, 19 );

		if (com.qsr.customspd.james.HeroArt.is( Dungeon.hero.heroClass )) heroArt( film );
		
		if (Dungeon.hero.isAlive())
			idle();
		else
			die();
	}
	
	/** heróis redesenhados: mais quadros no mesmo tempo de cada movimento */
	private void heroArt( TextureFilm film ) {
		runRate = 26;
		idle = new Animation( 4, true );
		idle.frames( film, box( com.qsr.customspd.james.HeroArt.IDLE ) );
		run = new Animation( (int) runRate, true );
		run.frames( film, box( com.qsr.customspd.james.HeroArt.RUN ) );
		die.frames( film, box( com.qsr.customspd.james.HeroArt.DIE ) );
		attack = new Animation( 24, false );
		attack.frames( film, box( com.qsr.customspd.james.HeroArt.ATTACK ) );
		zap = attack.clone();
		castUp.frames( film, com.qsr.customspd.james.HeroArt.CAST_UP );
		castOut.frames( film, com.qsr.customspd.james.HeroArt.CAST_OUT );
		operate.frames( film, box( com.qsr.customspd.james.HeroArt.OPERATE ) );
		fly = new Animation( 4, true );
		fly.frames( film, box( com.qsr.customspd.james.HeroArt.FLY ) );
		read.frames( film, box( com.qsr.customspd.james.HeroArt.READ ) );
	}

	public static Object[] box( int[] frames ) {
		Object[] o = new Object[frames.length];
		for (int i = 0; i < o.length; i++) o[i] = frames[i];
		return o;
	}

	/** desenho do animal da Metamorfa, com todos os quadros da folha (James 22/12): urso e lobo têm 14
	 *  (parado 0-2, anda 3-6 com passos redesenhados, ataca 7-10 como na folha do James, morre 11-13);
	 *  o pássaro tem 9 (bate as asas 0-3, ataca 4-6, morre 7-8). */
	private boolean metaForm() {
		int f = com.qsr.customspd.james.MetaForm.current( Dungeon.hero );
		if (f < 0) return false;
		int[] size = com.qsr.customspd.james.MetaForm.FRAMES[f];
		texture( com.qsr.customspd.james.MetaForm.sheet( f ) );
		TextureFilm film = new TextureFilm( texture, size[0], size[1] );
		boolean bird = f == com.qsr.customspd.james.MetaForm.PASSARO;

		//pássaro bate as asas mais rápido, parado e mais ainda andando (James 22/12; morcego do Shattered: 8 e 12)
		runRate = bird ? 14 : RUN_FRAMERATE;
		perspectiveRaise = bird ? com.qsr.customspd.james.MetaForm.BIRD_RAISE : 6 / 16f;
		idle = new Animation( bird ? 10 : 3, true );
		run = new Animation( (int) runRate, true );
		attack = new Animation( 15, false );
		die = new Animation( bird ? 6 : 8, false );
		if (bird) {
			idle.frames( film, 0, 1, 2, 3 );
			run.frames( film, 0, 1, 2, 3 );
			attack.frames( film, 4, 5, 6, 6, 0 );
			die.frames( film, 7, 7, 8 );
		} else {
			idle.frames( film, 0, 1, 2, 1 );
			run.frames( film, 3, 4, 5, 6 );
			attack.frames( film, 7, 8, 9, 10, 0 );
			die.frames( film, 11, 12, 13 );
		}
		zap = attack.clone();
		operate = attack.clone();
		castUp = idle.clone();
		//o lobo empinado, de focinho para cima, é a pose do uivo
		if (f == com.qsr.customspd.james.MetaForm.LOBO) {
			castUp = new Animation( 1, true );
			castUp.frames( film, 12 );
		}
		castOut = idle.clone();
		//urso: os dois braços para o alto e depois os dois no chão, para a pancada
		if (f == com.qsr.customspd.james.MetaForm.URSO) {
			castUp = new Animation( 1, true );
			castUp.frames( film, 14 );
			castOut = new Animation( 1, true );
			castOut.frames( film, 15 );
		}
		//pássaro: asas abertas para tomar impulso e fechadas no mergulho
		if (bird) {
			castUp = new Animation( 1, true );
			castUp.frames( film, 4 );
			castOut = new Animation( 1, true );
			castOut.frames( film, 5 );
		}
		fly = idle.clone();
		read = idle.clone();

		if (Dungeon.hero.isAlive())
			idle();
		else
			die();
		return true;
	}

	/** o pássaro morto cai no chão em vez de ficar voando */
	@Override
	public void die() {
		super.die();
		if (perspectiveRaise > 6 / 16f && ch != null && parent != null) {
			perspectiveRaise = 6 / 16f;
			parent.add( new com.watabou.noosa.tweeners.PosTweener( this, worldToCamera( ch.pos ), 0.3f ) );
		}
	}

	/** vitrine: câmera parada (James 22/12, para ver a animação de andar) */
	public static boolean followCamera = true;

	@Override
	public void place( int p ) {
		super.place( p );
		if (followCamera && Game.scene() instanceof GameScene) Camera.main.panFollow(this, 5f);
	}

	@Override
	public void move( int from, int to ) {
		super.move( from, to );
		//o pássaro da Metamorfa voa batendo as asas mais rápido (quadros de andar); os outros voadores flutuam
		if (ch != null && ch.flying && !(ch instanceof Hero
				&& com.qsr.customspd.james.MetaForm.current( (Hero) ch ) == com.qsr.customspd.james.MetaForm.PASSARO)) {
			play( fly );
		}
		if (followCamera) Camera.main.panFollow(this, 20f);
	}

	@Override
	public void idle() {
		super.idle();
		if (ch != null && ch.flying) {
			play( fly );
		}
	}

	@Override
	public void jump( int from, int to, float height, float duration,  Callback callback ) {
		super.jump( from, to, height, duration, callback );
		play( fly );
	}

	public synchronized void read() {
		animCallback = new Callback() {
			@Override
			public void call() {
				idle();
				ch.onOperateComplete();
			}
		};
		play( read );
	}

	@Override
	public void bloodBurstA(PointF from, int damage) {
		//Does nothing.

		/*
		 * This is both for visual clarity, and also for content ratings regarding violence
		 * towards human characters. The heroes are the only human or human-like characters which
		 * participate in combat, so removing all blood associated with them is a simple way to
		 * reduce the violence rating of the game.
		 */
	}

	@Override
	public void update() {
		sleeping = ch.isAlive() && ((Hero)ch).resting;
		
		super.update();
		updateStrike();
	}
	
	public void sprint( float speed ) {
		run.delay = 1f / speed / runRate;
	}

	/** quadros por segundo do andar (o pássaro da Metamorfa bate as asas mais devagar) */
	private float runRate = RUN_FRAMERATE;
	
	/** Mods de aparência antigos não desenham todas as armaduras: usa a linha anterior que exista. */
	private static int drawnTier( HeroClass cl, int tier ) {
		SmartTexture sheet = TextureCache.get( cl.spritesheet() );
		List<Integer> size = SpriteSizeConfig.getSizes(cl.asset());
		while (tier > 0 && isBlank( sheet, tier * size.get(1), size.get(0), size.get(1) )) tier--;
		return tier;
	}

	private static boolean isBlank( SmartTexture sheet, int top, int width, int height ) {
		for (int y = top; y < top + height && y < sheet.height; y++) {
			for (int x = 0; x < width; x++) {
				if ((sheet.bitmap.getPixel( x, y ) & 0xFF) != 0) return false;
			}
		}
		return true;
	}

	/** quadros do herói de uma classe e armadura (também usado no menu do mapa) */
	public static TextureFilm film( HeroClass cl, int tier ) {
		if (com.qsr.customspd.james.HD.is( cl )) return com.qsr.customspd.james.HD.film( cl, tier );
		List<Integer> sizes = SpriteSizeConfig.getSizes( cl.asset() );
		return new TextureFilm( tiers(), drawnTier( cl, tier ), sizes.get(0), sizes.get(1) );
	}

	public static TextureFilm tiers() {
		if (tiers == null) {
			SmartTexture texture = TextureCache.get( Asset.getAssetFilePath(GeneralAsset.ROGUE) );
			List<Integer> frameSizes = SpriteSizeConfig.getSizes(HeroClass.ROGUE.asset());
			int frameHeight = frameSizes.get(1);
			tiers = new TextureFilm( texture, texture.width, frameHeight );
		}
		
		return tiers;
	}
	
	public static Image avatar( HeroClass cl, int armorTier ) {
		if (com.qsr.customspd.james.HD.is( cl )) return com.qsr.customspd.james.HD.avatar( cl, armorTier );
		
		RectF patch = tiers().get( drawnTier( cl, armorTier ) );
		Image avatar = new Image( cl.spritesheet() );
		List<Integer> frameSizes = SpriteSizeConfig.getSizes(cl.asset());
		RectF frame = avatar.texture.uvRect( 1, 0, frameSizes.get(0), frameSizes.get(1) );
		frame.shift( patch.left, patch.top );
		avatar.frame( frame );
		
		return avatar;
	}
}
