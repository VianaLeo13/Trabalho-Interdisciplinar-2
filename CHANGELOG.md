# Changelog

Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e
versionamento [SemVer](https://semver.org/lang/pt-BR/). As entradas de cada build
publicado ficam também nas notas do GitHub Release correspondente.

## [1.0.0] — 2026-12

Primeira linha de base sob Gerência de Configuração.

### Adicionado
- CR-004: pipeline de implantação no GitHub Actions (`.github/workflows/pipeline.yml`) com
  as etapas de Commit, Teste de Aceitação e Lançamento.
- Testes de unidade (JUnit 5 + Mockito), de integração (Spring Boot Test + H2) e de
  aceitação funcionais e não funcionais (caixa-preta contra o container).
- `Dockerfile`, `docker-compose.yml` (app + MySQL) e `scripts/deploy.sh`.
- Endpoints `/actuator/health` e `/actuator/info` (versão implantada).
- Templates de Solicitação de Mudança, Relato de Defeito e Pull Request.
- Plano de Gerenciamento de Configuração em `docs/gcs/`.

### Alterado
- `pom.xml`: identificação do artefato (`br.pucminas.elite:elite-construcoes:1.0.0`),
  separação das suítes de teste (Surefire/Failsafe) e cobertura com JaCoCo.
- CR-003: configuração externalizada por variáveis de ambiente (`DB_URL`, `DB_USERNAME`,
  `DB_PASSWORD`, `JWT_SECRET`), sem senhas fixas obrigatórias.
- CR-002: o front-end passa a ser empacotado no jar e servido pelo Spring Boot
  (`http://localhost:8080` abre a página inicial).
- CR-005: imagens do front redimensionadas para 1920 px (108 MB → 6 MB); as fotos
  em PNG viraram JPG e os CSS foram atualizados. Reduz o tamanho do jar e da imagem Docker.
- `mvnw` versionado com permissão de execução.

### Corrigido
- CR-001: colunas `senha` e `senha_fornecedor` com 50 caracteres não comportavam o
  hash BCrypt (60); o cadastro falhava em banco novo. Aumentadas para 255.
- Página `/error` liberada na segurança para que erros retornem o status HTTP correto.

### Removido
- Dependência não utilizada do driver SQL Server.
