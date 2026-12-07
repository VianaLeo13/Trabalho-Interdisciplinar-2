# Guia de Contribuição: Elite Construções

Este guia resume os procedimentos definidos no **Plano de Gerenciamento de
Configuração** (`docs/gcs/Plano-de-Gerenciamento-de-Configuracao.pdf`, PGC-ELITE-001).
Em caso de divergência, vale o plano.

## Branches

| Branch | Uso | Regra |
|---|---|---|
| `main` | Linha principal, sempre pronta para produção. Cada commit dispara o pipeline e gera um release. | Protegida: só recebe merge por pull request com 1 aprovação e as etapas de commit e de aceitação aprovadas. |
| `feature/<descricao>` | Novas funcionalidades e melhorias aprovadas pelo CCB. | Criada a partir da `main`. |
| `fix/<descricao>` | Correção de defeitos. | Criada a partir da `main`. |
| `hotfix/<descricao>` | Correção urgente de defeito grave em produção. | Aprovação imediata do Gerente de Projeto e do Gerente de Configuração; o CCB ratifica na reunião seguinte. O pipeline completo continua obrigatório. |

## Solicitações de mudança e defeitos

- Toda mudança começa por uma issue aberta com o formulário *Solicitação de Mudança (CR)*.
  Defeitos usam o formulário *Relato de Defeito*.
- Na triagem, o Analista de Configuração dá o número sequencial e ajusta o título:
  `CR-<número>: <resumo>` ou `D-<número>: <resumo>` (ex.: `CR-006: revisar documentação de GC`).
- Rótulos de estado: `aguardando-ccb`, `aprovada`, `rejeitada`.

## Commits (Conventional Commits)

```
<tipo>(<escopo opcional>): <descrição no imperativo> (CR-<número>)
```
Tipos: `feat`, `fix`, `test`, `ci`, `build`, `docs`, `refactor`, `perf`, `chore`.
Exemplo: `fix(model): aumentar colunas de senha para comportar hash BCrypt (CR-001)`.

## Versionamento

A versão `MAJOR.MINOR.PATCH` (SemVer) fica no `demo/pom.xml`. Cada execução do pipeline
gera um número de build `MAJOR.MINOR.PATCH-b<número da execução>`, usado na tag Git
(`v1.0.0-b7`), na imagem Docker e no GitHub Release. O sufixo `-bN` identifica o build;
ele não indica uma pré-versão.

Tags da imagem Docker no GHCR:

| Tag | Exemplo | Muda? |
|---|---|---|
| build | `1.0.0-b7` | Não. Aponta sempre para a mesma imagem. |
| commit | `sha-3f2a1c9` | Não. |
| versão | `1.0.0` | Sim. Aponta para o build mais recente dessa versão. |
| `latest` | `latest` | Sim. Aponta para o último build publicado. |

Tags Git e releases nunca são movidos nem apagados: uma correção sempre gera um build novo.

## Fluxo de uma mudança

1. Abrir a issue da CR; o CCB avalia e, se aprovar, aplica o rótulo `aprovada` e indica o responsável.
2. Criar a branch a partir da `main`, implementar e escrever ou atualizar os testes.
3. Registrar a mudança na seção *Não lançado* do `CHANGELOG.md`.
4. Rodar `./mvnw verify` (unidade + integração).
5. Abrir o pull request para a `main`, citando a issue (`Closes #<n>`). O pipeline roda as etapas de commit e de aceitação.
6. Revisão por outro integrante + pipeline aprovado: o Gerente de Configuração faz o merge.
7. O merge dispara a etapa de lançamento (imagem no GHCR + release). O Analista de
   Configuração confere a CR nas notas do release e fecha a issue.

## Comandos úteis (pasta `demo/`)

```bash
./mvnw test                                   # testes de unidade
./mvnw verify                                 # unidade + integração + jar
docker build -t elite-construcoes:local .     # imagem (após o verify)
APP_IMAGE=elite-construcoes:local docker compose up -d --wait
./mvnw -Pacceptance verify                    # testes de aceitação contra localhost:8080
```
