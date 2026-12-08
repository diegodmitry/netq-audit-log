# Back-end de Audit Logs NetQ

**Autor:** Diego Dmitry Silva Santos


## Objetivo

Implementei uma API para consultar Audit Logs por ID e acompanhar linhas rejeitadas na importação de um CSV. Verifiquei este módulo Java e a interface Angular localmente, com dados de exemplo.

Este fluxo torna visível o percurso de cada registo: ficheiro CSV, validação, base de dados, API e interface. Uma linha inválida fica registada com o motivo da rejeição e não aparece como Audit Log válido.

## O que implementei

- `GET /api/v1/audit-logs/{id}` devolve um Audit Log ou HTTP 404 com `AUDIT_LOG_NOT_FOUND`.
- `GET /api/v1/audit-log-import/rejections` devolve as linhas rejeitadas e os motivos, sem expor o payload na resposta.
- No arranque, um Job Spring Batch importa `BATCH-001` e `BATCH-002` do CSV para H2. `BATCH-INVALID` tem origem vazia: o Job regista a rejeição e continua.
- A política de importação permite uma linha inválida por execução. Uma segunda linha inválida ou um erro de leitura, escrita ou base de dados faz o Job falhar.

A consulta segue `Controller → Service → Repository → H2`. Para os Audit Logs uso Spring Data JPA e Hibernate; para guardar e consultar rejeições uso `JdbcTemplate` e SQL explícito. A entidade JPA representa a tabela; o `record AuditLog` representa a resposta da API. Esta separação é semelhante a usar Model/Sequelize para persistência e um objeto de resposta numa API Express.

## Tecnologias

Java 21, Spring Boot 3.5.16, Maven, Spring Web, Spring Data JPA, Hibernate, H2, Spring Batch, JUnit, MockMvc e Docker. O [pom.xml](pom.xml) declara as dependências; Hibernate chega através de `spring-boot-starter-data-jpa`. [application.properties](src/main/resources/application.properties) configura a H2 e a validação do esquema. [schema.sql](src/main/resources/schema.sql) cria as tabelas e [data.sql](src/main/resources/data.sql) insere `DEMO-001`.

Em JavaScript/TypeScript, o `pom.xml` desempenha um papel semelhante ao `package.json` para dependências e construção; Maven corresponde, em parte, ao uso de npm para executar tarefas. Spring Boot reúne configuração e execução da aplicação Java, enquanto Express é uma biblioteca HTTP para Node.js.

## Executar

Na pasta `back-end`, com Docker em execução, construir a imagem:

```bash
docker build -t netq-audit-log-service:local .
```

O [Dockerfile](Dockerfile) usa uma etapa Maven para testar e criar o JAR, seguida de uma etapa Java 21 para o executar. O nome após `-t` é a etiqueta local da imagem.

Arrancar a API:

```bash
docker run --rm -p 8080:8080 netq-audit-log-service:local
```

`-p` liga a porta 8080 do computador à porta 8080 do contentor. `--rm` remove o contentor quando ele parar; a imagem permanece disponível. Noutro terminal, consultar:

```bash
curl -i http://localhost:8080/api/v1/audit-logs/BATCH-002
curl -i http://localhost:8080/api/v1/audit-logs/BATCH-INVALID
curl -i http://localhost:8080/api/v1/audit-log-import/rejections
```

Para executar os testes sem instalar Maven e Java na máquina, usar, ainda na pasta `back-end`:

```bash
docker run --rm -v "$PWD:/workspace" -w /workspace maven:3.9.13-eclipse-temurin-21-noble mvn test
```

`-v` partilha a pasta atual com `/workspace` no contentor; `-w` define essa pasta como diretório de trabalho. Esta execução de teste usa uma imagem Maven, enquanto o primeiro comando constrói a imagem da própria aplicação.

## Resultados observados e limites

Verifiquei HTTP 200 para `BATCH-002`, HTTP 404 para `BATCH-INVALID` e HTTP 200 com o motivo da rejeição na rota de rejeições. Também observei os dois percursos na interface Angular.

H2 está em memória: os Audit Logs importados, as rejeições e os metadados Batch são recriados a cada arranque.
