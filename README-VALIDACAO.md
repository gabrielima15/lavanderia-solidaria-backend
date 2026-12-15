# Validação da API - Lavanderia Solidária

## Testes automatizados

Execute `./mvnw test` (Windows: `mvnw.cmd test`) na raiz do projeto. A suíte inclui testes unitários dos serviços, teste de integração com H2, tratamento global de exceções e serialização de datas. Consulte `docs/RESULTADOS_TESTES.md` para o registro e as limitações da execução desta entrega.

## Postman

Importe `postman/Lavanderia-Solidaria.postman_collection.json` no Postman. Configure `baseUrl`, `email`, `senha`, `beneficiarioId` e `usuarioId`; execute o login primeiro para preencher a variável `token`.

A collection contém autenticação, cadastro/busca de beneficiário, agendamento, registro de pesagem/entrada, transições de lavagem e entrega. Os exemplos de data/hora seguem `yyyy-MM-dd'T'HH:mm:ss` e devem ser ajustados para datas futuras e para os limites configurados no banco.

**Limitação de canal:** o backend atual usa o mesmo `POST /agendamentos` para agendamento presencial e web e não possui atributo para identificar a origem. A collection mantém duas requisições para exercitar os dois cenários, mas elas não representam fluxos tecnicamente distintos.
