#!/usr/bin/env python3
"""Molde de item novo: cria o item já ligado ao jogo, só faltando ajustar números e efeito.

Uso (nome e descrição nos dois idiomas: primeiro inglês, depois português):
  python3 tools/novo-item.py arma   LaminaDeFogo  "Flame Blade" "Burns the target on every hit."  "Lâmina de Fogo" "Queima o alvo a cada golpe."
  python3 tools/novo-item.py cajado CajadoDeGelo  "Frost Staff" "Freezes the target."  "Cajado de Gelo" "Congela o alvo atingido."
  python3 tools/novo-item.py uso    PocaoDeSorte  "Lucky Potion" "Raises your luck for a while."  "Poção de Sorte" "Aumenta a sorte por um tempo."

Opções:
  --sem-mercador   não coloca o item à venda no Mercador Errante

O que ele faz:
  1. cria core/src/main/java/com/qsr/customspd/james/<Classe>.java a partir do molde do tipo;
  2. cria o desenho provisório sprites/items/james_<nome>.png (cópia de um parecido; troque depois);
  3. registra o desenho em GeneralAsset.kt;
  4. coloca o item à venda no Mercador Errante (para dar para pegar no jogo e testar);
  5. anota no docs/CHANGELOG.md;
  6. guarda a tradução em messages/custom/custom_pt.properties (veja docs/notas/idiomas.md);
  7. põe uma linha no índice docs/notas/indice-james.md.
A conferência automática de itens (ItemCheck) já testa o item novo, e a prévia aparece no PR.
"""
import os
import re
import shutil
import sys
from datetime import date

import idiomas

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAMES = os.path.join(ROOT, "core/src/main/java/com/qsr/customspd/james")
ASSETS = os.path.join(ROOT, "core/src/main/assets")
GENERAL_ASSET = os.path.join(ROOT, "core/src/main/java/com/qsr/customspd/assets/GeneralAsset.kt")
MERCHANT = os.path.join(JAMES, "Merchant.java")
CHANGELOG = os.path.join(ROOT, "docs/CHANGELOG.md")
INDICE = os.path.join(ROOT, "docs/notas/indice-james.md")
MARK = "//novo-item: mercador (não apague esta linha)"

MOLDES = {
    "arma": ("james_thunder_blade.png", """package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.messages.Tr;

/** {desc_pt} */
public class {cls} extends Weapons.Base {{
	{{ image = GeneralAsset.{asset}; hitSound = Assets.Sounds.HIT_SLASH; }}
	String label() {{ return Tr.t("{nome}"); }}
	String text()  {{ return Tr.t("{desc}"); }}
	int color()    {{ return 0xFFFFFF; }} //cor do brilho da arma

	//dano: mínimo e máximo por nível (lvl = +1, +2...)
	@Override public int min(int lvl) {{ return 4 + lvl; }}
	@Override public int max(int lvl) {{ return 16 + 4 * lvl; }}

	@Override
	public int proc(Char attacker, Char defender, int damage) {{
		//TODO efeito especial ao acertar (veja exemplos em Weapons.java)
		return super.proc(attacker, defender, damage);
	}}
}}
"""),
    "cajado": ("james_staff_meteor.png", """package com.qsr.customspd.james;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.messages.Tr;

/** {desc_pt} */
public class {cls} extends Staves.Base {{
	{{ image = GeneralAsset.{asset}; }}
	String label() {{ return Tr.t("{nome}"); }}
	String text()  {{ return Tr.t("{desc}"); }}

	//dano: mínimo e máximo por nível
	@Override public int min(int lvl) {{ return 3 + lvl; }}
	@Override public int max(int lvl) {{ return 9 + 3 * lvl; }}

	/** o que acontece com o inimigo atingido (veja exemplos em Staves.java) */
	void hit(Char ch) {{
		ch.damage(damageRoll(), this);
		//TODO efeito do cajado
	}}
}}
"""),
    "uso": ("james_sharpen_rune.png", """package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/** {desc_pt} */
public class {cls} extends Item {{

	private static final String AC_USE = "USE";

	{{
		image = GeneralAsset.{asset};
		stackable = true;
		defaultAction = AC_USE;
		levelKnown = true;
		cursedKnown = true;
	}}

	@Override public String name() {{ return Tr.t("{nome}"); }}
	@Override public String desc() {{ return Tr.t("{desc}"); }}
	@Override public boolean isUpgradable() {{ return false; }}
	@Override public boolean isIdentified() {{ return true; }}
	@Override public int value() {{ return 30 * quantity; }}
	@Override public String actionName(String action, Hero hero) {{
		return AC_USE.equals(action) ? Tr.t("USE") : super.actionName(action, hero);
	}}

	@Override
	public ArrayList<String> actions(Hero hero) {{
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}}

	@Override
	public void execute(Hero hero, String action) {{
		super.execute(hero, action);
		if (!AC_USE.equals(action)) return;
		detach(hero.belongings.backpack);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		hero.sprite.operate(hero.pos);
		//TODO efeito do item
		GLog.p(name() + "!");
		hero.spendAndNext(1f);
	}}
}}
"""),
}


def die(msg):
    print("ERRO: " + msg)
    sys.exit(1)


def main(argv):
    merchant = "--sem-mercador" not in argv
    args = [a for a in argv if not a.startswith("--")]
    if len(args) != 6 or args[0] not in MOLDES:
        print(__doc__)
        sys.exit(1)
    tipo, cls = args[:2]
    nome_en, desc_en, nome, desc = (a.strip().replace('"', "'").replace("\\", "/").replace("*/", "") for a in args[2:])
    if not all((nome_en, desc_en, nome, desc)):
        die("faltou nome ou descrição em inglês ou em português")
    for texto in (nome_en, desc_en):
        if idiomas.PT.search(texto):
            die("este texto deveria estar em inglês (a ordem é inglês, depois português): " + texto)
    traduzidos = idiomas.props(idiomas.CUSTOM)
    for en, pt in ((nome_en, nome), (desc_en, desc)):
        if traduzidos.get(en, pt) != pt:
            die('"%s" já existe traduzido como "%s"; mude um dos dois textos' % (en, traduzidos[en]))
    if not re.fullmatch(r"[A-Z][A-Za-z0-9]*", cls):
        die("o nome da classe deve ser em CamelCase, sem acentos (ex.: LaminaDeFogo)")
    java = os.path.join(JAMES, cls + ".java")
    if os.path.exists(java):
        die(cls + ".java já existe")
    snake = re.sub(r"(?<!^)(?=[A-Z])", "_", cls).lower()
    asset = "JAMES_" + snake.upper()
    png_rel = "sprites/items/james_" + snake + ".png"
    kt = open(GENERAL_ASSET, encoding="utf-8").read()
    if asset + "(" in kt:
        die(asset + " já existe em GeneralAsset.kt")

    modelo_png, molde = MOLDES[tipo]
    # 1. classe
    open(java, "w", encoding="utf-8").write(molde.format(cls=cls, nome=nome_en, desc=desc_en, desc_pt=desc, asset=asset))
    # 2. desenho provisório
    shutil.copyfile(os.path.join(ASSETS, "sprites/items", modelo_png), os.path.join(ASSETS, png_rel))
    # 3. registro do desenho (antes do fecha-chaves do enum)
    end = kt.rstrip().rfind("}")
    kt = kt[:end] + '    %s("%s"),\n' % (asset, png_rel) + kt[end:]
    open(GENERAL_ASSET, "w", encoding="utf-8").write(kt)
    # 4. à venda no Mercador Errante
    if merchant:
        m = open(MERCHANT, encoding="utf-8").read()
        if MARK not in m:
            die("marca do mercador não encontrada em Merchant.java")
        indent = re.search(r"\n([ \t]*)" + re.escape(MARK), m).group(1)
        m = m.replace(indent + MARK, indent + "pool.add(new %s());\n%s%s" % (cls, indent, MARK), 1)
        open(MERCHANT, "w", encoding="utf-8").write(m)
    # 5. changelog
    if os.path.exists(CHANGELOG):
        c = open(CHANGELOG, encoding="utf-8").read()
        hoje = date.today().strftime("%d/%m/%Y")
        entrada = "## %s — %s\n\n- Novo (%s): **%s**. %s\n\n" % (hoje, nome, tipo, nome, desc)
        c = c.replace("# Changelog\n\n", "# Changelog\n\n" + entrada, 1) if c.startswith("# Changelog\n\n") else entrada + c
        open(CHANGELOG, "w", encoding="utf-8").write(c)

    # 6. tradução em português
    novos = [(en, pt) for en, pt in ((nome_en, nome), (desc_en, desc)) if en not in traduzidos]
    atual = open(idiomas.CUSTOM, encoding="utf-8").read()
    with open(idiomas.CUSTOM, "a", encoding="utf-8") as f:
        f.write("" if atual.endswith("\n") else "\n")
        for en, pt in novos:
            f.write(idiomas.escape_key(en) + "=" + pt + "\n")
    # 7. índice (na tabela de itens)
    i = open(INDICE, encoding="utf-8").read()
    ancora = "| `ItemFx` |"
    if ancora not in i:
        die("linha do ItemFx não encontrada em docs/notas/indice-james.md: ponha a linha do item à mão")
    i = i.replace(ancora, "| `%s` | %s (%s) |\n%s" % (cls, nome.replace("|", "/"), tipo, ancora), 1)
    open(INDICE, "w", encoding="utf-8").write(i)

    print("Criado: " + os.path.relpath(java, ROOT))
    print("Desenho provisório: core/src/main/assets/" + png_rel + " (troque pela arte de verdade, mesmo tamanho)")
    print("À venda no Mercador Errante: " + ("sim" if merchant else "não"))
    print("Próximo passo: ajuste os números e o TODO do efeito, depois envie o branch; o teste e a prévia saem no PR.")


if __name__ == "__main__":
    main(sys.argv[1:])
