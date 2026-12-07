# Changelog

Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e
versionamento [SemVer](https://semver.org/lang/pt-BR/). As entradas de cada build
publicado ficam também nas notas do GitHub Release correspondente.

Quem abre o pull request registra a mudança na seção *Não lançado*. Ao fechar uma
linha de base de marco, o Analista de Configuração move essas entradas para a nova
versão (Plano de GC, seção 3.2.1).

## [Não lançado]

### Alterado
- CR-010 (#14): papel de Administrador do Repositório e Auditor de Processo (Leonardo Viana)
  no Plano de GC (versão 1.3, seções 2.1 e 3.3.2) e nos slides.
- CR-009 (#12): Leonardo Viana incluído na equipe no Plano de GC (versão 1.2), nos slides
  e no README.
- CR-008 (#10): repositório migrado de `Paulooassis/Trabalho-Interdisciplinar-2` para
  `VianaLeo13/Trabalho-Interdisciplinar-2`, com o histórico completo; `pom.xml`, `Dockerfile`,
  `docker-compose.yml`, `deploy.sh` e `README.md` apontam para o novo endereço e para a
  imagem `ghcr.io/vianaleo13/trabalho-interdisciplinar-2`.
- CR-007 (#9): as páginas `dadosCliente`, `dadosFornecedor`, `viewService` e `visualizar`
  passaram do Bootstrap 5.3.0-alpha1 para o 5.3.3, com verificação de integridade (SRI),
  como as demais páginas.
- CR-006 (#8): documentação de GC alinhada com o que foi implantado: Plano de GC versão 1.1
  e slides da apresentação versionados em `docs/gcs/`; `CONTRIBUTING.md`, modelos de
  issue e `README.md` revisados; `.env` incluído no `.gitignore`.

## [1.0.0] - 2026-12-06

Primeira linha de base sob Gerência de Configuração (LB-1, release `v1.0.0-b2`).

### Adicionado
- CR-004: pipeline de implantação no GitHub Actions (`.github/workflows/pipeline.yml`) com
  as etapas de Commit, Teste de Aceitação e Lançamento.
- Testes de unidade (JUnit 5 + Mockito), de integração (Spring Boot Test + H2) e de
  aceitação funcionais e não funcionais (caixa-preta contra o container).
- `Dockerfile`, `docker-compose.yml` (app + MySQL) e `scripts/deploy.sh`.
- Endpoints `/actuator/health` e `/actuator/info` (versão implantada).
- Templates de Solicitação de Mudança, Relato de Defeito e Pull Request.

### Alterado
- `pom.xml`: identificação do artefato (`br.pucminas.elite:elite-construcoes:1.0.0`),
  separação das suítes de teste (Surefire/Failsafe) e cobertura com JaCoCo.
- CR-003: configuração externalizada por variáveis de ambiente (`DB_URL`, `DB_USERNAME`,
  `DB_PASSWORD`, `JWT_SECRET`), sem senhas fixas obrigatórias.
- CR-002: o front-end passa a ser empacotado no jar e servido pelo Spring Boot
  (`http://localhost:8080` abre a página inicial).
- CR-005: imagens do front redimensionadas para 1920 px (108 MB para 6 MB); as fotos
  em PNG viraram JPG e os CSS foram atualizados. Reduz o tamanho do jar e da imagem Docker.
- `mvnw` versionado com permissão de execução.

### Corrigido
- CR-001: colunas `senha` e `senha_fornecedor` com 50 caracteres não comportavam o
  hash BCrypt (60); o cadastro falhava em banco novo. Aumentadas para 255.
- D-001: login com senha errada entrava em recursão infinita (`StackOverflowError`),
  porque o `AuthenticationManager` tinha ele mesmo como gerenciador pai. Corrigido no
  `SecurityConfig`. Encontrado pelos testes de integração.
- Página `/error` liberada na segurança para que erros retornem o status HTTP correto.

### Removido
- Dependência não utilizada do driver SQL Server.

[Não lançado]: https://github.com/VianaLeo13/Trabalho-Interdisciplinar-2/compare/cc2c676...main
[1.0.0]: https://github.com/Paulooassis/Trabalho-Interdisciplinar-2/releases/tag/v1.0.0-b2
