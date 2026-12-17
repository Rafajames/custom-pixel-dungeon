package com.watabou.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Registro de erros do jogo (arquivo erros.txt na pasta dos saves).
 * Antes, erros "engolidos" (o jogo seguia em frente sem avisar) sumiam sem deixar rastro.
 * Agora todo Game.reportException e todo aviso de ErrorLog.note ficam gravados aqui.
 */
public class ErrorLog {

	public static final String FILE = "erros.txt";
	//o arquivo nunca passa disso: quando enche, fica só a metade mais nova
	private static final int MAX = 64 * 1024;

	/** quantos erros foram registrados desde que o jogo abriu (o teste automático confere) */
	public static int count = 0;
	/** primeira linha dos primeiros erros desta sessão (para o relatório do teste) */
	public static final ArrayList<String> recent = new ArrayList<>();

	/** registra um erro com a pilha completa */
	public static void write( Throwable tr, String stack ) {
		add( String.valueOf( tr ), stack );
	}

	/** registra um aviso sem exceção (ex.: inimigo de mod desligado tirado do save) */
	public static void note( String text ) {
		add( text, text );
		if (Gdx.app != null) Gdx.app.log( "ERRO", text );
	}

	/** primeira linha dos registros mais novos do erros.txt (o mais novo por último) */
	public static synchronized ArrayList<String> lastEntries( int max ) {
		ArrayList<String> out = new ArrayList<>();
		try {
			FileHandle f = FileUtils.getFileHandle( FILE );
			if (!f.exists()) return out;
			for (String line : f.readString( "UTF-8" ).split( "\n" )) {
				if (line.startsWith( "[" )) out.add( line );
			}
		} catch (Throwable ignored) {
			return out;
		}
		while (out.size() > max) out.remove( 0 );
		return out;
	}

	/** quantos registros o erros.txt tem */
	public static int total() {
		return lastEntries( Integer.MAX_VALUE ).size();
	}

	public static synchronized void clear() {
		try {
			FileUtils.getFileHandle( FILE ).delete();
		} catch (Throwable ignored) {
		}
		recent.clear();
		count = 0;
	}

	private static synchronized void add( String title, String text ) {
		count++;
		if (recent.size() < 30) recent.add( title );
		try {
			FileHandle f = FileUtils.getFileHandle( FILE );
			if (f.exists() && f.length() > MAX) {
				String old = f.readString( "UTF-8" );
				f.writeString( old.substring( old.length() - MAX / 2 ), false, "UTF-8" );
			}
			String time = new SimpleDateFormat( "yyyy-MM-dd HH:mm:ss", Locale.US ).format( new Date() );
			f.writeString( "[" + time + "] " + text + "\n", true, "UTF-8" );
		} catch (Throwable ignored) {
			//gravar o erro não pode virar outro erro (ex.: pasta dos saves ainda não pronta)
		}
	}
}
