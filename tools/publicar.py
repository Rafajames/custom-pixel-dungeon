#!/usr/bin/env python3
"""Confere o APK e publica o jogo sem deixar o release sem arquivo.

  publicar.py conferir jogo.apk                     pacote, assinatura e número (roda em todo envio)
  publicar.py esperar-teste COMMIT BRANCH           espera o "Teste dos andares" deste commit ficar verde
  publicar.py publicar RELEASE jogo.apk jogo.zip    confere contra a versão no ar e publica
  publicar.py reparar RELEASE                       repõe o arquivo se uma troca parou no meio
  publicar.py --teste                               ensaia todas as falhas de envio numa cópia de mentira

O release `latest`, os nomes dos arquivos e as notas "build=NÚMERO versao=1.0" são lidos pelo botão de atualizar do app.
"""
import glob
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time

PACOTE = "com.qsr.customspd.indev"
# impressão digital (pública) do certificado que assina o jogo. Com outra chave o celular recusa a atualização.
ASSINATURA = "b7a5c23f48c1eff3cfc78918531f1795528e85b2a60c623cc611a521a5a32078"
APK, ZIP = "pixel-james.apk", "pixel-james-windows.zip"
NOVO, ANTERIOR = "novo-", "anterior-"


class Barrado(Exception):
    """A versão não pode sair. O que está no ar continua lá."""


# ---------- leitura do APK ----------

def ferramenta(nome):
    pasta = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or ""
    achadas = glob.glob(os.path.join(pasta, "build-tools", "*", nome))
    if not achadas:
        raise Barrado("não achei a ferramenta %s do Android para conferir o APK" % nome)
    return max(achadas, key=lambda p: [int(n) for n in re.findall(r"\d+", p.split(os.sep)[-2])])


def rodar(*cmd):
    r = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, universal_newlines=True)
    if r.returncode != 0:
        raise RuntimeError((r.stderr or r.stdout).strip()[-600:])
    return r.stdout


def ler_apk(apk):
    try:
        crachas = rodar(ferramenta("aapt2"), "dump", "badging", "--include-meta-data", apk)
        certs = rodar(ferramenta("apksigner"), "verify", "--print-certs", "--min-sdk-version", "19", apk)
    except RuntimeError as e:
        raise Barrado("o APK não abre ou não está assinado direito: %s" % e)
    pacote = re.search(r"^package: name='([^']*)' versionCode='(\d+)'", crachas, re.M)
    build = re.search(r"^meta-data: name='james_build' value='(\d+)'", crachas, re.M)
    return {
        "pacote": pacote.group(1) if pacote else "?",
        "codigo": int(pacote.group(2)) if pacote else 0,
        "build": int(build.group(1)) if build else 0,
        "assinatura": sorted(set(re.findall(r"certificate SHA-256 digest: ([0-9a-f]{64})", certs))),
    }


def conferir(novo, no_ar=None, build_no_ar=0):
    if novo["pacote"] != PACOTE:
        raise Barrado("pacote errado: %s (tem que ser %s)" % (novo["pacote"], PACOTE))
    if novo["assinatura"] != [ASSINATURA]:
        raise Barrado("assinatura errada: o celular recusaria a atualização")
    if novo["build"] <= 0:
        raise Barrado("o APK não tem o número da versão")
    if no_ar:
        if novo["assinatura"] != no_ar["assinatura"]:
            raise Barrado("assinatura diferente da versão que está no ar")
        if novo["codigo"] < no_ar["codigo"]:
            raise Barrado("código de versão %d menor que o do ar (%d)" % (novo["codigo"], no_ar["codigo"]))
        build_no_ar = max(build_no_ar, no_ar["build"])
    if novo["build"] <= build_no_ar:
        raise Barrado("versão %d não é maior que a que está no ar (%d)" % (novo["build"], build_no_ar))


# ---------- release ----------

def soma(arquivo):
    h = hashlib.sha256()
    with open(arquivo, "rb") as f:
        for parte in iter(lambda: f.read(1 << 20), b""):
            h.update(parte)
    return h.hexdigest()


class GitHub:
    """O release de verdade, pelo programa gh."""
    espera = 5

    def __init__(self, tag):
        self.tag = tag
        self.repo = os.environ["GH_REPO"]

    def _release(self):
        return json.loads(rodar("gh", "api", "repos/%s/releases/tags/%s" % (self.repo, self.tag)))

    def notas(self):
        return self._release().get("body") or ""

    def arquivos(self):
        r = json.loads(rodar("gh", "api", "repos/%s/releases/%s/assets?per_page=100" % (self.repo, self._release()["id"])))
        return {a["name"]: {"id": a["id"], "pronto": a["state"] == "uploaded", "tamanho": a["size"],
                            "soma": (a.get("digest") or "").replace("sha256:", "")} for a in r}

    def enviar(self, arquivo, nome):
        pasta = tempfile.mkdtemp()
        try:
            copia = os.path.join(pasta, nome)
            shutil.copyfile(arquivo, copia)
            rodar("gh", "release", "upload", self.tag, copia)
        finally:
            shutil.rmtree(pasta)

    def renomear(self, ident, nome):
        rodar("gh", "api", "-X", "PATCH", "repos/%s/releases/assets/%s" % (self.repo, ident), "-f", "name=" + nome)

    def apagar(self, ident):
        rodar("gh", "api", "-X", "DELETE", "repos/%s/releases/assets/%s" % (self.repo, ident))

    def anotar(self, notas):
        cmd = ["gh", "release", "edit", self.tag, "--notes", notas]
        rodar(*(cmd + (["--latest"] if self.tag == "latest" else [])))

    def baixar(self, nome, destino):
        # mesmo endereço que o app usa
        rodar("curl", "-fsSL", "--max-time", "600", "-o", destino,
              "https://github.com/%s/releases/download/%s/%s" % (self.repo, self.tag, nome))


def insistir(rel, acao, vezes=5):
    for vez in range(1, vezes + 1):
        try:
            return acao()
        except (RuntimeError, ValueError, KeyError) as e:
            if vez == vezes:
                raise RuntimeError(str(e))
            print("falhou (%s); tentando de novo" % str(e).splitlines()[-1][:160])
            time.sleep(rel.espera * vez)


def garantir_nome(rel, de, para):
    """Troca o nome; se a resposta se perdeu mas a troca valeu, segue."""
    def acao():
        lista = rel.arquivos()
        if de in lista and para not in lista:
            rel.renomear(lista[de]["id"], para)
            lista = rel.arquivos()
        if para not in lista or de in lista:
            raise RuntimeError("não consegui trocar %s por %s" % (de, para))
    insistir(rel, acao)


def sumir(rel, nome):
    def acao():
        lista = rel.arquivos()
        if nome in lista:
            rel.apagar(lista[nome]["id"])
    insistir(rel, acao)


def reparar(rel):
    """Troca que parou no meio: se o arquivo oficial falta, volta o anterior. Depois limpa as sobras."""
    for nome in (APK, ZIP):
        lista = insistir(rel, rel.arquivos)
        if nome not in lista and ANTERIOR + nome in lista:
            print("%s estava faltando: repondo a versão anterior" % nome)
            garantir_nome(rel, ANTERIOR + nome, nome)
        sumir(rel, ANTERIOR + nome)
        sumir(rel, NOVO + nome)


def subir(rel, arquivo, nome):
    certa, tamanho = soma(arquivo), os.path.getsize(arquivo)

    def acao():
        lista = rel.arquivos()
        if nome in lista:  # sobra de uma tentativa que parou no meio
            rel.apagar(lista[nome]["id"])
        rel.enviar(arquivo, nome)
        a = rel.arquivos().get(nome)
        if not a or not a["pronto"] or a["tamanho"] != tamanho or (a["soma"] and a["soma"] != certa):
            raise RuntimeError("%s não chegou inteiro" % nome)
    insistir(rel, acao)


def trocar(rel, nome):
    """O antigo só muda de nome; é apagado depois que o novo já está no lugar."""
    if nome in insistir(rel, rel.arquivos):
        garantir_nome(rel, nome, ANTERIOR + nome)
    try:
        garantir_nome(rel, NOVO + nome, nome)
    except RuntimeError:
        print("não deu para pôr o novo %s: voltando o anterior" % nome)
        if ANTERIOR + nome in insistir(rel, rel.arquivos):
            garantir_nome(rel, ANTERIOR + nome, nome)
        raise
    sumir(rel, ANTERIOR + nome)


def versao():
    """o número que o jogador vê, escrito em james/Version.java"""
    arquivo = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "core/src/main/java/com/qsr/customspd/james/Version.java")
    with open(arquivo, encoding="utf-8") as f:
        m = re.search(r'NAME = "(\d+\.\d+)"', f.read())
    if not m:
        raise Barrado("Version.java está sem o número da versão (ex.: 1.1)")
    return m.group(1)


def notas_de(build):
    return "build=%d versao=%s" % (build, versao())


def numero(notas):
    m = re.search(r"build=(\d+)", notas)
    return int(m.group(1)) if m else 0


def publicar(rel, apk, zip_, ler=ler_apk):
    novo = ler(apk)
    conferir(novo)
    reparar(rel)
    lista = insistir(rel, rel.arquivos)
    build_no_ar, no_ar = numero(insistir(rel, rel.notas)), None
    with tempfile.TemporaryDirectory() as pasta:
        if APK in lista:
            atual = os.path.join(pasta, "no-ar.apk")
            insistir(rel, lambda: rel.baixar(APK, atual))
            if build_no_ar == novo["build"] and soma(atual) == soma(apk) \
                    and lista.get(ZIP, {}).get("soma") == soma(zip_):
                print("a versão %d já está no ar, inteira: nada a fazer" % novo["build"])
                return
            no_ar = ler(atual)
            # mesma versão com troca pela metade (APK novo, número antigo): pode terminar
            if soma(atual) == soma(apk):
                no_ar = dict(no_ar, build=0)
        conferir(novo, no_ar, build_no_ar)
        # os dois sobem com nome provisório; até aqui o que está no ar não foi tocado
        subir(rel, zip_, NOVO + ZIP)
        subir(rel, apk, NOVO + APK)
        trocar(rel, ZIP)
        trocar(rel, APK)
        # o número por último: o app só oferece a versão quando o arquivo já está lá
        insistir(rel, lambda: rel.anotar(notas_de(novo["build"])))
        for nome, arquivo in ((APK, apk), (ZIP, zip_)):
            baixado = os.path.join(pasta, "confere-" + nome)

            def confere():
                rel.baixar(nome, baixado)
                if soma(baixado) != soma(arquivo):
                    raise RuntimeError("%s baixado do release não é o que foi enviado" % nome)
            insistir(rel, confere)
    print("PUBLICADO: versão %d no release %s" % (novo["build"], rel.tag))


# ---------- espera do teste dos andares ----------

def decidir_teste(execucoes, tentativa_limite=False):
    """None = esperar. Só o teste do envio (push) conta: o do botão pode ser prévia."""
    if not execucoes:
        if tentativa_limite:
            raise Barrado("não achei o teste dos andares deste commit")
        return None
    ultima = max(execucoes, key=lambda e: e["id"])
    if ultima["status"] != "completed":
        if tentativa_limite:
            raise Barrado("o teste dos andares não terminou a tempo")
        return None
    if ultima["conclusion"] != "success":
        raise Barrado("o teste dos andares terminou como '%s': %s" % (ultima["conclusion"], ultima["html_url"]))
    return ultima["html_url"]


def esperar_teste(commit, branch, minutos=45):
    fim = time.time() + minutos * 60
    while True:
        try:
            r = json.loads(rodar("gh", "api", "-X", "GET", "repos/%s/actions/workflows/teste.yml/runs" % os.environ["GH_REPO"],
                                 "-f", "head_sha=" + commit, "-f", "branch=" + branch, "-f", "event=push"))["workflow_runs"]
        except (RuntimeError, ValueError, KeyError) as e:
            print("não consegui ler a lista de testes agora: %s" % str(e)[:160])
            r = []
        url = decidir_teste(r, time.time() > fim)
        if url:
            print("teste dos andares verde neste commit: " + url)
            return
        time.sleep(15)


# ---------- ensaio sem rede ----------

class DeMentira:
    """Release na memória. Falha na chamada número `quebra` (e nas seguintes, conforme `por`)."""
    espera, tag = 0, "mentira"

    def __init__(self, quebra=0, por=1, perde_resposta=False):
        self.itens, self.texto, self.n, self.prox = {}, "build=5", 0, 100
        self.quebra, self.por, self.perde = quebra, por, perde_resposta
        self.faltou = []
        self.por_dentro(APK, b"apk5"), self.por_dentro(ZIP, b"zip5")

    def por_dentro(self, nome, dado):
        self.prox += 1
        self.itens[self.prox] = [nome, dado]

    def tem(self, nome):
        return next((d for n, d in self.itens.values() if n == nome), None)

    def _passo(self, feito=lambda: None):
        self.n += 1
        ruim = self.quebra <= self.n < self.quebra + self.por
        if ruim and not self.perde:
            raise RuntimeError("falha de mentira")
        r = feito()
        if ruim:
            raise RuntimeError("resposta perdida")
        return r

    def notas(self):
        return self._passo(lambda: self.texto)

    def arquivos(self):
        return self._passo(lambda: {n: {"id": i, "pronto": True, "tamanho": len(d), "soma": hashlib.sha256(d).hexdigest()}
                                    for i, (n, d) in self.itens.items()})

    def enviar(self, arquivo, nome):
        with open(arquivo, "rb") as f:
            dado = f.read()
        assert self.tem(nome) is None or self.quebra, "nome repetido no release"
        if self.quebra <= self.n + 1 < self.quebra + self.por and not self.perde:
            self.por_dentro(nome, dado[:2])  # chegou pela metade
        self._passo(lambda: self.por_dentro(nome, dado))

    def renomear(self, ident, nome):
        def feito():
            assert self.tem(nome) is None, "nome repetido no release"
            self.itens[ident][0] = nome
        self._passo(feito)

    def apagar(self, ident):
        def feito():
            nome = self.itens[ident][0]
            assert nome.startswith((NOVO, ANTERIOR)), "apagou o arquivo que está no ar"
            del self.itens[ident]
        self._passo(feito)

    def anotar(self, notas):
        self._passo(lambda: setattr(self, "texto", notas))

    def baixar(self, nome, destino):
        def feito():
            with open(destino, "wb") as f:
                f.write(self.tem(nome) or b"")
        self._passo(feito)


def teste():
    def ler(arq):
        with open(arq, "rb") as f:
            n = int(re.search(rb"\d+", f.read()).group())
        return {"pacote": PACOTE, "codigo": 10, "build": n, "assinatura": [ASSINATURA]}

    erros, casos = [], 0
    bom = {"pacote": PACOTE, "codigo": 10, "build": 6, "assinatura": [ASSINATURA]}
    ar = dict(bom, build=5)
    for nome, muda, no_ar, passa in (
            ("versão boa", {}, ar, True), ("primeira versão", {}, None, True),
            ("pacote errado", {"pacote": "com.qsr.customspd"}, ar, False),
            ("assinatura errada", {"assinatura": ["0" * 64]}, ar, False),
            ("sem assinatura", {"assinatura": []}, ar, False),
            ("duas assinaturas", {"assinatura": ["0" * 64, ASSINATURA]}, ar, False),
            ("mesma versão", {"build": 5}, ar, False), ("versão menor", {"build": 4}, ar, False),
            ("sem número", {"build": 0}, None, False), ("código menor", {"codigo": 9}, ar, False),
            ("no ar com outra chave", {}, dict(ar, assinatura=["1" * 64]), False)):
        casos += 1
        try:
            conferir(dict(bom, **muda), no_ar)
            ok = True
        except Barrado:
            ok = False
        if ok != passa:
            erros.append(nome)

    def run(i, s, c=None):
        return {"id": i, "status": s, "conclusion": c, "html_url": "u"}
    for nome, lista, limite, quer in (
            ("teste verde", [run(1, "completed", "success")], False, "u"),
            ("teste vermelho", [run(1, "completed", "failure")], False, "barrado"),
            ("teste cancelado", [run(1, "completed", "cancelled")], False, "barrado"),
            ("teste rodando", [run(1, "in_progress")], False, None),
            ("teste novo ainda rodando", [run(1, "completed", "success"), run(2, "queued")], False, None),
            ("teste sem fim", [run(1, "in_progress")], True, "barrado"),
            ("sem teste ainda", [], False, None), ("sem teste nenhum", [], True, "barrado")):
        casos += 1
        try:
            saiu = decidir_teste(lista, limite)
        except Barrado:
            saiu = "barrado"
        if saiu != quer:
            erros.append(nome)

    pasta = tempfile.mkdtemp()
    apk, zip_ = os.path.join(pasta, "a"), os.path.join(pasta, "z")
    with open(apk, "wb") as f:
        f.write(b"apk6")
    with open(zip_, "wb") as f:
        f.write(b"zip6")
    limpo = DeMentira()
    publicar(limpo, apk, zip_, ler)
    if sorted(map(tuple, limpo.itens.values())) != [(ZIP, b"zip6"), (APK, b"apk6")] or limpo.texto != notas_de(6):
        erros.append("publicação normal")
    # quebra cada chamada do caminho: 1 vez, 5 vezes seguidas, 6 vezes, e de vez até o fim da execução
    for por in (1, 5, 6, 10 ** 6):
        for perde in (False, True):
            for k in range(1, limpo.n + 1):
                casos += 1
                rel = DeMentira(k, por, perde)
                try:
                    publicar(rel, apk, zip_, ler)
                    saiu = True
                except (RuntimeError, Barrado):
                    saiu = False
                rel.por = 0  # o GitHub voltou: roda o passo de reparo
                reparar(rel)
                onde = "queda na chamada %d, %d vez(es), resposta perdida=%s" % (k, por, perde)
                if rel.tem(APK) not in (b"apk5", b"apk6") or rel.tem(ZIP) not in (b"zip5", b"zip6"):
                    erros.append(onde + ": release sem arquivo")
                if len(rel.itens) != 2:
                    erros.append(onde + ": sobrou arquivo")
                if rel.texto == notas_de(6) and rel.tem(APK) != b"apk6":
                    erros.append(onde + ": número novo com APK antigo")
                if por == 1 and not saiu:
                    erros.append(onde + ": uma falha só não devia barrar")
                if saiu and (rel.tem(APK), rel.tem(ZIP), rel.texto) != (b"apk6", b"zip6", notas_de(6)):
                    erros.append(onde + ": disse que publicou sem publicar")
                publicar(rel, apk, zip_, ler)  # rodar de novo termina o serviço
                if (rel.tem(APK), rel.tem(ZIP), rel.texto) != (b"apk6", b"zip6", notas_de(6)):
                    erros.append(onde + ": rodar de novo não terminou")
    shutil.rmtree(pasta)
    return casos, erros


def main(a):
    if a[:1] == ["--teste"]:
        fala, sys.stdout = sys.stdout, open(os.devnull, "w")
        try:
            casos, erros = teste()
        finally:
            sys.stdout = fala
        print("\n".join(erros[:20]) or "%d casos de publicação conferidos" % casos)
        return 1 if erros else 0
    try:
        if a[0] == "conferir":
            dados = ler_apk(a[1])
            conferir(dados)
            print("APK certo: %(pacote)s, versão %(build)d, assinatura de sempre" % dados)
        elif a[0] == "esperar-teste":
            esperar_teste(a[1], a[2])
        elif a[0] == "publicar":
            publicar(GitHub(a[1]), a[2], a[3])
        elif a[0] == "reparar":
            reparar(GitHub(a[1]))
        else:
            raise SystemExit(__doc__)
    except Barrado as e:
        print("::error::NÃO PUBLICADO. %s. A versão que está no ar continua lá." % e)
        return 1
    except RuntimeError as e:
        print("::error::O GitHub não respondeu direito: %s" % e)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
