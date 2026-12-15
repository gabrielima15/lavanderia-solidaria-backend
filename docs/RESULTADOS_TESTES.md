# Registro de execução dos testes

## Suíte automatizada incluída

| Grupo | Cobertura | Situação nesta entrega |
|---|---|---|
| `AgendamentoServiceTest` | Período futuro/válido, beneficiário ativo e existente, intervalo mínimo, regras configuradas, disponibilidade e fila de espera | Implementado; execução pendente |
| `AtendimentoServiceTest` | Pesagem, quantidade de roupas, validações de entrada, transições do fluxo, busca e entrega | Implementado; execução pendente |
| `FluxoAtendimentoIntegracaoTest` | Persistência H2 integrando agendamento, entrada/pesagem, etapas de lavagem e entrega | Implementado; execução pendente |
| `TratamentoGlobalExcecoesTest` | Respostas padronizadas HTTP 400, 404 e 409 | Implementado; execução pendente |
| `FormatoDataHoraTest` | Serialização e desserialização no formato ISO-8601 solicitado | Implementado; execução pendente |

## Execução

Na raiz do projeto, com JDK compatível com a versão configurada no `pom.xml` e acesso ao repositório Maven:

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

## Limitação da validação nesta entrega

A suíte não foi executada neste ambiente: o Maven Wrapper não conseguiu baixar a distribuição Maven 3.10.0 de `repo.maven.apache.org`. Portanto, os testes estão registrados como implementados, mas não há resultado de aprovação a declarar. Execute os comandos acima para obter o relatório real do Surefire.

## Regras RN-01 a RN-06

O material de requisito recebido menciona RN-01 a RN-06, mas não contém suas descrições. Os testes foram escritos com base nas regras que já estão explícitas nos serviços e nos testes existentes; a associação formal de cada teste a uma RN depende do documento que descreve essas seis regras.
