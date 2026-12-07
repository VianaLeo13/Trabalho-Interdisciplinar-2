# Elite Construções

[![Pipeline de Implantação](https://github.com/VianaLeo13/Trabalho-Interdisciplinar-2/actions/workflows/pipeline.yml/badge.svg?branch=main)](https://github.com/VianaLeo13/Trabalho-Interdisciplinar-2/actions/workflows/pipeline.yml)

Nós da Elite Construções temos como objetivo facilitar os processos envolvidos na gestão de uma obra, com o foco de otimizar serviços e facilitar a comunicação entre construtora e cliente.

## Origem do sistema: Trabalho Interdisciplinar 2 (2025)

O sistema foi desenvolvido no Trabalho Interdisciplinar 2 (linha de base LB-0, commit `b28edee`).

Integrantes: Bernardo Melgaço Soares, Diogo Caribé Brunouro, Lucas Ferreira Ribeiro,
Paulo Henrique Fonseca de Assis, Pedro Henrique Maia e Pedro Rodrigues Duarte.
Professoras: Aline Norberta de Brito, Eveline Alonso Veloso e Juliana Amaral Baroni de Carvalho.

## Gerência de Configuração e Evolução de Software (2026)

Trabalho prático da disciplina de Gerência de Configuração e Evolução de Software
(PUC Minas, Prof. Diego Augusto). A partir deste trabalho o sistema é mantido conforme o
Plano de Gerenciamento de Configuração.

Equipe: Igor Reis, João Gabriel, Leonardo Viana, Matheus Gaston, Mirelly Alvarenga, Paulo Henrique
e Rafael Franco.

Até a linha de base LB-1 (`v1.0.0-b2`), o projeto ficava em
[Paulooassis/Trabalho-Interdisciplinar-2](https://github.com/Paulooassis/Trabalho-Interdisciplinar-2),
onde estão o release e a imagem Docker da LB-1. Pela CR-008 ele foi migrado para este
repositório, com o histórico completo.

| Artefato | Onde está |
|---|---|
| Plano de Gerenciamento de Configuração (PGC-ELITE-001) | [`docs/gcs/`](docs/gcs/) |
| Slides da apresentação | [`docs/gcs/`](docs/gcs/) |
| Pipeline de implantação (CI/CD) | [`.github/workflows/pipeline.yml`](.github/workflows/pipeline.yml) |
| Imagem Docker e Compose | [`demo/Dockerfile`](demo/Dockerfile), [`demo/docker-compose.yml`](demo/docker-compose.yml) |
| Script de implantação | [`demo/scripts/deploy.sh`](demo/scripts/deploy.sh) |
| Processo de mudança, branches e versionamento | [`CONTRIBUTING.md`](CONTRIBUTING.md) |
| Histórico de mudanças | [`CHANGELOG.md`](CHANGELOG.md) |

### Pipeline

Cada commit na `main` executa, no GitHub Actions:

1. **Etapa de Commit**: compilação com Maven, testes de unidade (JUnit 5 + Mockito)
   e testes de integração (Spring Boot Test + H2); gera o jar.
2. **Etapa de Teste de Aceitação**: constrói a imagem Docker com o jar, sobe app + MySQL
   com Docker Compose e executa os testes de aceitação funcionais e não funcionais.
3. **Etapa de Lançamento**: publica a imagem aprovada no GitHub Container Registry
   (`ghcr.io/vianaleo13/trabalho-interdisciplinar-2`), cria o GitHub Release e faz o
   smoke test da imagem publicada.

### Como executar

Com Docker (sem instalar Java nem MySQL):

```bash
cd demo
docker compose up -d        # baixa a última versão publicada
# abra http://localhost:8080
```

Para uma versão específica (ou para voltar a uma versão anterior):
`./scripts/deploy.sh 1.0.0-b7`.

Em desenvolvimento (Java 21):

```bash
cd demo
./mvnw verify                          # build + testes de unidade e integração
./mvnw spring-boot:run                 # requer MySQL em localhost:3306 (ver variáveis em application.properties)
```

Em produção, crie um arquivo `.env` ao lado do `docker-compose.yml` com `DB_PASSWORD` e
`JWT_SECRET` (o `.env` está no `.gitignore` e nunca vai para o repositório).

### Backup e restauração do banco

```bash
cd demo
docker compose exec -T db sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" banco_elite_construcoes' > backup.sql
docker compose exec -T db sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" banco_elite_construcoes' < backup.sql
```

## Script de Banco de Dados (referência)

> Com o Docker Compose as tabelas são criadas automaticamente pelo Hibernate.
> O script abaixo continua válido para instalações manuais.

## Criando o Banco de Dados
```sql
CREATE DATABASE banco_elite_construcoes;

USE banco_elite_construcoes;

CREATE TABLE cliente (
    id INTEGER AUTO_INCREMENT PRIMARY KEY,
    nome_completo VARCHAR(200) NOT NULL,
    nome_de_usuario VARCHAR(50) NOT NULL,
    data_de_nascimento DATE,
    email VARCHAR(100) NOT NULL,
    senha VARCHAR(255) NOT NULL
);


CREATE TABLE fornecedor (
    id_fornecedor INTEGER PRIMARY KEY AUTO_INCREMENT,
    cnpj VARCHAR(14) UNIQUE NOT NULL,
    nome_fornecedor VARCHAR(100) NOT NULL,
    endereco VARCHAR(100) NOT NULL,
    email_corporativo VARCHAR(100) UNIQUE NOT NULL,
    senha_fornecedor VARCHAR(255) NOT NULL
);


CREATE TABLE servico (
    id_servico INTEGER PRIMARY KEY AUTO_INCREMENT,
    nome_do_servico VARCHAR(100) NOT NULL,
    preco DOUBLE NOT NULL,
    unidade_de_medida VARCHAR(10) NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    id_fornecedor INTEGER,
    FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id_fornecedor)
);


CREATE TABLE obra (
    id_obra INTEGER PRIMARY KEY AUTO_INCREMENT,
    nome_da_obra VARCHAR(50),
    data_inicio DATE,
    data_fim DATE,
    preco DOUBLE NOT NULL,
    area_construida DOUBLE NOT NULL,
    endereco VARCHAR(500) NOT NULL,
    observacoes_cliente VARCHAR(500) NOT NULL,
    id_servico INTEGER,
    id_cliente INTEGER,
    estado VARCHAR(20),
    no_prazo BOOLEAN,
    FOREIGN KEY (id_servico) REFERENCES servico(id_servico),
    FOREIGN KEY (id_cliente) REFERENCES cliente(id)
);

CREATE TABLE pagamento (
    id_pagamento INTEGER PRIMARY KEY AUTO_INCREMENT,
    numero_cartao VARCHAR(17),
    nome_cartao VARCHAR(50),
    validade_cartao VARCHAR(10),
    cvv VARCHAR(3)
);

CREATE TABLE gestao_de_obra (
    id_gestao_obra INTEGER AUTO_INCREMENT PRIMARY KEY,
    id_obra INTEGER,
    data_atualizacao DATE,
    barra_progresso DOUBLE,
    comentario VARCHAR(500),
    FOREIGN KEY (id_obra) REFERENCES obra(id_obra)
);
```



## Histórico de versões

* 1.0.0 (dez/2026)
    * Projeto colocado sob Gerência de Configuração: pipeline CI/CD, testes automatizados,
      container Docker e correção do tamanho da coluna de senha. Detalhes em [CHANGELOG.md](CHANGELOG.md).
* 0.x (2025)
    * Desenvolvimento no Trabalho Interdisciplinar 2: modelagem dos processos de negócio
      e implementação do sistema (linha de base LB-0).
