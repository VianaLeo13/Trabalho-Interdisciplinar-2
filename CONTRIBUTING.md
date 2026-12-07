# Guia de Contribuição — Elite Construções

Este guia resume os procedimentos definidos no **Plano de Gerenciamento de
Configuração** (`docs/gcs/Plano-de-Gerenciamento-de-Configuracao.pdf`).

## Branches

| Branch | Uso | Regra |
|---|---|---|
| `main` | Linha de base de produção. Cada commit dispara o pipeline e gera um release. | Protegida: só recebe merge via Pull Request aprovado e com pipeline verde. |
| `feature/<descricao>` | Novas funcionalidades e mudanças aprovadas pelo CCB. | Criada a partir da `main`. |
| `fix/<descricao>` | Correção de defeitos. | Criada a partir da `main`. |
| `hotfix/<descricao>` | Correção urgente em produção. | Aprovação expressa do Gerente de Configuração. |

## Commits (Conventional Commits)

```
<tipo>(<escopo opcional>): <descrição no imperativo>
```
Tipos: `feat`, `fix`, `test`, `ci`, `build`, `docs`, `refactor`, `chore`.
Exemplo: `fix(cliente): aumentar coluna senha para comportar hash BCrypt`.

## Versionamento (SemVer)

`MAJOR.MINOR.PATCH` no `demo/pom.xml`. Cada execução do pipeline na `main` gera o
build `MAJOR.MINOR.PATCH-b<número da execução>`, usado na tag Git (`v1.0.0-b7`),
na imagem Docker e no GitHub Release.

## Fluxo de uma mudança

1. Abrir uma *Solicitação de Mudança* (issue) — o CCB avalia e aprova.
2. Criar a branch, implementar e escrever os testes.
3. Rodar `./mvnw verify` (unidade + integração).
4. Abrir o Pull Request para a `main` (o pipeline roda as etapas de commit e aceitação).
5. Revisão por outro integrante + pipeline verde → merge.
6. O merge na `main` dispara a Etapa de Lançamento (imagem no GHCR + Release).

## Comandos úteis (pasta `demo/`)

```bash
./mvnw test                                   # testes de unidade
./mvnw verify                                 # unidade + integração + jar
docker build -t elite-construcoes:local .     # imagem (após o verify)
APP_IMAGE=elite-construcoes:local docker compose up -d --wait
./mvnw -Pacceptance verify                    # testes de aceitação contra localhost:8080
```
