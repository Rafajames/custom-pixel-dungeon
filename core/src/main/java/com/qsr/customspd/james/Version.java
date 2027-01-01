package com.qsr.customspd.james;

/**
 * Número da versão que aparece para o jogador (James, 27/12: contagem nova a partir da 1.0). Suba a cada publicação:
 * mudança comum 1.1, 1.2...; mudança grande 2.0. O número interno (james_build) continua sendo o contador do GitHub,
 * e é só ele que decide se há atualização. Lido também por tools/publicar.py e tools/ciclo.sh.
 */
public class Version {
	public static final String NAME = "1.18";
}
