"""Diz como terminou uma partida do jogador de testes, lendo o registro dela.

Uso: python3 tools/jogador_situacao.py log.txt CLASSE [pasta]   (grava pasta/situacao_CLASSE.txt; sai com 0 só se concluída)
     python3 tools/jogador_situacao.py --teste                  (confere os casos conhecidos)
Na dúvida o resultado é ruim: só a linha de fim do próprio robô vale como partida concluída.
"""
import os, re, sys

NOMES = {
    "concluida": "partida concluída",
    "heroi_morreu": "o herói morreu de vez antes do fim",
    "travado": "jogo travado",
    "memoria": "memória cheia",
    "queda": "o jogo fechou sozinho",
    "erro_robo": "erro do robô (não é defeito do jogo)",
    "download": "download recusado (não é defeito do jogo)",
    "falha_abrir": "o jogo não abriu",
    "sem_resultado": "a máquina não entregou resultado",
}
# o que vale a pena tentar de novo: não chegou a jogar, e não foi por erro no código
REPETIR = {"download", "falha_abrir"}

DOWNLOAD = re.compile(r"Received status code (429|5\d\d|403)|Too Many Requests|Could not (GET|HEAD|resolve|download)"
                      r"|Server returned HTTP response code|(Read|Connect|connect) timed out|UnknownHostException"
                      r"|Unable to tunnel|Connection reset|peer not authenticated")
RESULTADO = re.compile(r"JOGADOR resultado=(\w+) \((.*)\)\s*$")
MEMORIA = re.compile(r"^(?!AUTOTESTE).*(OutOfMemoryError|There is insufficient memory for the Java Runtime)")
ERRO = re.compile(r"ATOR ERRO|^\S*(Exception|Error)\b|Exception in thread|A fatal error has been detected")


def situacao(linhas):
    """(código, explicação) de um registro; aceita também os antigos, sem a linha 'resultado='"""
    abriu = erros = resultado = fim = memoria = erro = download = compilacao = textura = parou = saida = None
    for l in linhas:
        l = l.rstrip("\n")
        if l.startswith("AUTOTESTE "):
            if "JOGADOR inicio" in l:
                abriu = True
            elif "JOGADOR resultado=" in l:
                resultado = resultado or RESULTADO.search(l)
            elif "JOGADOR fim (" in l:
                fim = l
            elif "erro do jogador:" in l:
                erros = (erros or 0) + 1
            elif "JOGO PAROU" in l or "destravou o turno" in l:
                parou = parou or l[10:]
            elif "textura nao carregou" in l:
                textura = l[10:]
            continue
        if l.startswith("SAIDA "):
            saida = l[6:].strip()
        elif memoria is None and MEMORIA.search(l):
            memoria = l
        elif erro is None and abriu and not l.startswith("[GAME]") and ERRO.search(l):
            erro = l
        elif not abriu:
            if download is None and DOWNLOAD.search(l):
                download = l
            if compilacao is None and re.search(r"\.(java|kt):\d+.*error:|^e: .*\.kt|Compilation (failed|error)", l):
                compilacao = l
    if resultado and resultado.group(1) in NOMES:
        return resultado.group(1), resultado.group(2)
    if memoria:
        return "memoria", memoria
    if not abriu:
        if compilacao:
            return "falha_abrir", "não compilou: " + compilacao
        if download:
            return "download", download
        return "falha_abrir", textura or erro or "a partida não começou"
    if (erros or 0) >= 30:
        return "erro_robo", f"o robô errou {erros} vezes"
    if parou:
        return "travado", parou
    if fim:  # registros de antes da linha "resultado="
        return ("heroi_morreu" if "morreu de verdade" in fim else "concluida"), fim[fim.index("(") + 1:fim.index(")")]
    if erro:
        return "queda", erro
    if saida in ("124", "137"):
        return "travado", "a partida não terminou no tempo"
    return "queda", "o registro acaba no meio da partida"


def precisa_repetir(codigo, motivo):
    return codigo in REPETIR and not motivo.startswith("não compilou")


def ler(arquivo):
    try:
        with open(arquivo, encoding="utf-8", errors="replace") as f:
            return situacao(f)
    except OSError:
        return "sem_resultado", "sem registro da partida"


def teste():
    ini = "AUTOTESTE JOGADOR inicio FIGHTER limite 5 min"
    casos = [
        ("concluida", [ini, "AUTOTESTE JOGADOR resultado=concluida (tempo acabou)", "AUTOTESTE JOGADOR fim (tempo acabou) X", "BUILD SUCCESSFUL in 1m"]),
        ("concluida", [ini, "AUTOTESTE JOGADOR fim (tempo acabou) X"]),
        # o fim normal não esconde o travamento, e memória cheia no fim não vira partida normal
        ("travado", [ini, "AUTOTESTE JOGADOR resultado=travado (JOGO PAROU (x=1) y)", "AUTOTESTE JOGADOR fim (tempo acabou) X"]),
        ("travado", [ini, "AUTOTESTE EVENTO andar 3 (2): JOGO PAROU (pronto=false)", "AUTOTESTE JOGADOR fim (tempo acabou) X"]),
        ("travado", [ini, "SAIDA 124"]),
        ("heroi_morreu", [ini, "AUTOTESTE JOGADOR fim (morreu de verdade) X"]),
        ("memoria", [ini, "[GAME] java.lang.OutOfMemoryError: Java heap space", "BUILD SUCCESSFUL in 14m"]),
        ("memoria", [ini, "Terminating due to java.lang.OutOfMemoryError: Java heap space"]),
        ("queda", [ini, "ATOR ERRO com.qsr.customspd.actors.buffs.Burning em andar 3: x", "BUILD SUCCESSFUL in 1m"]),
        ("queda", [ini, "[GAME] nada", "BUILD SUCCESSFUL in 1m"]),
        ("erro_robo", [ini] + ["AUTOTESTE EVENTO : erro do jogador: java.lang.NullPointerException em null"] * 40 + ["AUTOTESTE JOGADOR fim (tempo acabou) X"]),
        ("download", ["> Could not GET 'https://repo.maven.apache.org/x'. Received status code 429 from server: Too Many Requests", "BUILD FAILED in 9s"]),
        ("falha_abrir", ["/x/A.java:10: error: cannot find symbol", "BUILD FAILED in 9s"]),
        ("falha_abrir", ["AUTOTESTE FALHA textura nao carregou: x"]),
        ("falha_abrir", []),
    ]
    ruins = [(c, situacao(l)) for c, l in casos if situacao(l)[0] != c]
    for r in ruins:
        print("FALHA: esperado", r[0], "veio", r[1])
    print(f"{len(casos) - len(ruins)} de {len(casos)} casos certos")
    return 1 if ruins else 0


if __name__ == "__main__":
    if sys.argv[1:] == ["--teste"]:
        sys.exit(teste())
    codigo, motivo = ler(sys.argv[1])
    if len(sys.argv) > 3:
        with open(os.path.join(sys.argv[3], f"situacao_{sys.argv[2]}.txt"), "w", encoding="utf-8") as f:
            f.write(f"{codigo}\n{motivo[:600]}\n")
    print(f"{sys.argv[2]}: {NOMES[codigo]}: {motivo[:600]}")
    sys.exit(0 if codigo == "concluida" else 75 if precisa_repetir(codigo, motivo) else 1)
