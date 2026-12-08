# Interface Angular para Audit Logs NetQ

**Autor:** Diego Dmitry Silva Santos

## Objetivo

Implementei uma interface para consultar Audit Logs por ID e ver as linhas rejeitadas na importação. Ela usa os dois endpoints do [back-end Spring Boot](../back-end/README.md) e apresenta o motivo de uma rejeição sem mostrar o payload dessa linha.

## Como funciona

O utilizador escreve um ID no campo de [app.component.html](src/app/app.component.html) e clica em **Consultar**. A função `search()` em [app.component.ts](src/app/app.component.ts) valida o texto e chama `AuditApiService.getAuditLog()` em [audit-api.service.ts](src/app/audit-api.service.ts). Esse serviço faz o pedido HTTP. Durante `npm start`, [proxy.conf.json](proxy.conf.json) encaminha `/api` para o back-end na porta 8080. O resultado ou o erro 404 volta ao componente, que atualiza a página.

Ao consultar um ID, `search()` também chama `refreshRejections()`. Essa função usa `AuditApiService.getRejections()` para obter as rejeições. A API devolve a lista completa, e `matchingRejections()` mostra apenas as linhas com o ID consultado. O botão **Atualizar lista** repete a leitura para esse ID. Antes da primeira consulta, o painel mostra uma instrução e o contador fica em zero.

Uso `signal()` para manter o estado da página. O HTML está num template separado. O payload XML é apresentado como texto, sem interpretação como HTML.

## Tecnologias

Angular 22, TypeScript, HTML, CSS, `HttpClient` e npm. O [package.json](package.json) define as dependências e os comandos; o [proxy.conf.json](proxy.conf.json) serve apenas o desenvolvimento local. O CLI e o núcleo Angular estão alinhados na versão 22.

## Executar

Primeiro, na pasta `back-end`, construir e arrancar a imagem:

```bash
docker build -t netq-audit-log-service:local .
docker run --rm -p 8080:8080 netq-audit-log-service:local
```

Depois, noutro terminal, na pasta `front-end`:

```bash
npm install
npm start
```

Abrir `http://localhost:4200`. O comando `npm install` instala as dependências declaradas no projeto; `npm start` arranca o servidor Angular. Para verificar a compilação, executar `npm run build`.

Consultar `BATCH-002` mostra um Audit Log válido e nenhuma rejeição para esse ID. Consultar `BATCH-INVALID` mostra a mensagem de registo não encontrado e a rejeição correspondente com o motivo. A H2 do back-end é recriada em cada arranque.

## Verificações

Após atualizar e alinhar as dependências Angular, `npm audit` reportou **0 vulnerabilidades**. Observei no browser `BATCH-002` encontrado e `BATCH-INVALID` ausente da consulta, mas presente na lista global de rejeições da versão anterior da interface. A filtragem por ID foi adicionada depois dessas capturas; o build da versão atual passou, mas o novo comportamento visual ainda precisa de verificação no browser.
