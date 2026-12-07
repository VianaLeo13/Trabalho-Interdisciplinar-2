#!/usr/bin/env python3
"""Gera um resumo em Markdown dos relatórios JUnit (Surefire/Failsafe).

Uso: python3 scripts/resumo_testes.py "Unidade=target/surefire-reports" "Integração=target/failsafe-reports"
A saída é anexada ao resumo da execução no GitHub Actions ($GITHUB_STEP_SUMMARY).
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET


def ler_suite(pasta):
    total = falhas = erros = ignorados = 0
    tempo = 0.0
    casos = []
    for arquivo in sorted(glob.glob(os.path.join(pasta, "TEST-*.xml"))):
        raiz = ET.parse(arquivo).getroot()
        nome_suite = raiz.get("name", "").split(".")[-1]
        total += int(raiz.get("tests", 0))
        falhas += int(raiz.get("failures", 0))
        erros += int(raiz.get("errors", 0))
        ignorados += int(raiz.get("skipped", 0))
        tempo += float(raiz.get("time", 0) or 0)
        for caso in raiz.iter("testcase"):
            if caso.find("failure") is not None or caso.find("error") is not None:
                situacao = "❌"
            elif caso.find("skipped") is not None:
                situacao = "⏭️"
            else:
                situacao = "✅"
            casos.append((situacao, nome_suite, caso.get("name", "")))
    return total, falhas, erros, ignorados, tempo, casos


def main(argumentos):
    print("\n### Resultado dos testes\n")
    print("| Suíte | Testes | Falhas | Erros | Ignorados | Tempo (s) |")
    print("|---|---:|---:|---:|---:|---:|")
    detalhes = []
    for argumento in argumentos:
        rotulo, pasta = argumento.split("=", 1)
        total, falhas, erros, ignorados, tempo, casos = ler_suite(pasta)
        status = "✅" if total and not (falhas or erros) else ("⚠️" if not total else "❌")
        print(f"| {status} {rotulo} | {total} | {falhas} | {erros} | {ignorados} | {tempo:.1f} |")
        detalhes.append((rotulo, casos))
    for rotulo, casos in detalhes:
        if not casos:
            continue
        print(f"\n<details><summary>{rotulo}: {len(casos)} casos de teste</summary>\n")
        for situacao, suite, nome in casos:
            print(f"- {situacao} `{suite}` — {nome}")
        print("\n</details>")


if __name__ == "__main__":
    main(sys.argv[1:])
