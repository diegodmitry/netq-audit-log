# NetQ Audit Log

**Autor:** Diego Dmitry Silva Santos

Implementei uma aplicação para consultar logs e acompanhar rejeições numa importação CSV.

## O que a aplicação faz

1. No arranque, o Spring Batch lê um CSV, valida as linhas e grava os Audit Logs aceites numa base H2 em memória.
2. Uma linha inválida permitida pela política do Job é registada com o motivo da rejeição.
3. A API REST permite consultar um Audit Log por ID e obter as rejeições, sem devolver o payload rejeitado.
4. A interface Angular pesquisa um ID e mostra apenas as rejeições que correspondem a essa pesquisa.

```text
CSV → Spring Batch → H2 → API Spring Boot → Angular
```

O percurso permite distinguir um registo aceite de um rejeitado e localizar a razão da rejeição. A H2 e os metadados do Job são recriados em cada arranque; este módulo não contém persistência durável.

## Organização

| Pasta | Conteúdo |
|---|---|
| [back-end](back-end/README.md) | Java 21, Spring Boot 3.5, Maven, REST, JPA/Hibernate, Spring Batch, H2 e Docker |
| [front-end](front-end/README.md) | Angular 22, TypeScript e consulta da API |

## Executar

Na pasta `back-end`, construir e arrancar a imagem da API:

```bash
cd back-end
docker build -t netq-audit-log-service:local .
docker run --rm -p 8080:8080 netq-audit-log-service:local
```

Noutro terminal, na pasta `front-end`:

```bash
cd front-end
npm install
npm start
```

Abrir `http://localhost:4200`. O Dockerfile executa os testes Maven durante a construção da imagem; `npm start` arranca o servidor de desenvolvimento Angular. Os READMEs de cada módulo explicam os comandos e os endpoints em detalhe.

## Verificações e limites

Observei HTTP 200 para `BATCH-002`, HTTP 404 para `BATCH-INVALID` e HTTP 200 com o motivo da rejeição no endpoint de rejeições. O build Angular passou após a filtragem por ID. As capturas do browser anteriores a essa filtragem confirmaram os percursos válido e inválido; a nova apresentação filtrada ainda precisa de verificação visual.

A implementação não inclui Kafka, uma base persistente, deployment cloud nem configuração Kubernetes.
