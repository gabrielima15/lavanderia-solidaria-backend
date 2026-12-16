# Lavanderia Solidária — Backend

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Swagger](https://img.shields.io/badge/Springdoc%20OpenAPI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

API REST da **Lavanderia Solidária**: autenticação JWT de colaboradores, cadastro de beneficiários, agendamento com regras (intervalo mínimo e vagas por horário), esteira de lavagem com avanço de status/formalização de entrega, regras de atendimento e inscrições de voluntários.

## Tecnologias utilizadas

| Tecnologia | Versão | Uso |
|---|---|---|
| ![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white) | 25 | Linguagem/runtime |
| ![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white) | 4.1.2 | Framework web/REST (WebMVC) |
| ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) | (Boot) | Autenticação stateless, CORS e autorização por perfil |
| ![JWT](https://img.shields.io/badge/JJWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white) | 0.12.6 | Tokens de acesso (JJWT) |
| Spring Data JPA / Hibernate | (Boot) | Persistência — tabelas `administrador`, `beneficiarios`, `agendamentos`, `atendimentos`, `regras_atendimento`, `inscricoes_voluntarios` |
| ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=flat-square&logo=postgresql&logoColor=white) | 17/18 | Banco de dados relacional |
| Bean Validation | (Boot) | Validação de DTOs de entrada |
| Springdoc OpenAPI | 3.0.1 | Swagger UI (`/swagger-ui.html`) e `/v3/api-docs` |
| Spring Boot Actuator | (Boot) | `/actuator/health` |
| Lombok | — | Boilerplate das entidades |
| ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white) | 3.9.x (wrapper) | Build (`./mvnw`) |
| JUnit 5 / Mockito / H2 | (testes) | Testes unitários e de repositório com H2 em memória |
| ![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white) | — | Imagem da API (build Maven → JRE 25) |

O contrato JSON usa `snake_case` (`spring.jackson.property-naming-strategy=SNAKE_CASE`), combinado ao front-end.

## Pré-requisitos

- Java 25 (para rodar local sem Docker; o Maven usado é o wrapper `./mvnw`)
- PostgreSQL acessível — por padrão, um container Docker já existente (`postgres20262`, porta **5435**, banco `lavanderiasolidaria`)

## Como executar

### Desenvolvimento (local)

```bash
# 1) Suba o PostgreSQL separado
docker start postgres20262
#    Alternativa: banco isolado deste projeto na porta 5436:
# docker compose up -d            # usa o compose.yaml desta pasta
# (nesse caso, defina DB_URL=jdbc:postgresql://localhost:5436/lavanderia)

# 2) API Spring (porta 8080)
./mvnw spring-boot:run
# ou: ./mvnw package -DskipTests && java -jar target/lavanderiasolidaria-0.0.1-SNAPSHOT.jar
```

Acesse a documentação em `http://localhost:8080/swagger-ui.html` e o health check em `http://localhost:8080/actuator/health`.

### Com Docker (front + back juntos; Postgres iniciado separado)

```bash
docker start postgres20262
cd ..                             # raiz do monorepo (docker-compose.yml)
docker compose up -d --build      # backend :8080 (+ frontend :3000)
```

Somente a imagem do backend:

```bash
docker build -t lavanderia-backend .
```

## Variáveis de ambiente

| Variável | Descrição | Padrão |
|---|---|---|
| `SERVER_PORT` | Porta HTTP da API | `8080` |
| `DB_URL` | JDBC do PostgreSQL | `jdbc:postgresql://localhost:5435/lavanderiasolidaria` |
| `DB_USER` / `DB_PASSWORD` | Credenciais do banco | padrão de desenvolvimento em `application.properties` (sobrescreva em produção) |
| `JPA_DDL_AUTO` | Estratégia de schema do Hibernate | `update` |
| `JWT_SECRET` / `JWT_EXPIRATION_MS` | Segredo e expiração do token | dev local / `86400000` (24h) |
| `APP_CORS_ALLOWED_ORIGINS` | Origens liberadas (separadas por vírgula) | `http://localhost:3000,http://localhost:5173` |
| `MAQUINAS_DISPONIVEIS` | Máquinas de lavar simultâneas (regra da esteira) | `2` |

## Usuários iniciais (seed idempotente)

Na primeira subida, se as tabelas estiverem vazias, o backend cria a regra de atendimento padrão e estes colaboradores:

| E-mail | Senha | Perfil |
|---|---|---|
| `responsavel@lavanderia.local` | `responsavel123` | `RESPONSAVEL` |
| `voluntario@lavanderia.local` | `voluntario123` | `VOLUNTARIO` |

O login (`POST /auth/login`) responde `{ token, tipo, expires_in, user }`. Apenas `RESPONSAVEL`/`VOLUNTARIO` acessam as rotas da equipe.

## Principais endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/auth/login` | Público | Login, retorna JWT + `user` |
| GET | `/auth/me` | Autenticado | Perfil do usuário logado |
| POST / GET | `/beneficiarios` | Público | Cadastro e busca por documento/CPF/e-mail |
| PUT | `/beneficiarios/{id}` | Autenticado | Atualizar beneficiário |
| GET / POST | `/agendamentos` | Público | Listar (horários) e criar agendamento (lotado → `FILA_DE_ESPERA`) |
| GET | `/agendamentos/painel` | Equipe | Agendamentos com nome do beneficiário |
| POST | `/agendamentos/{id}/entrada` | Equipe | Registrar entrada de roupas (valida peso/peças) |
| GET | `/atendimentos` | Equipe | Lista de atendimentos |
| PATCH | `/atendimentos/{id}/status` | Equipe | Avançar etapa; `ENTREGUE` formaliza a entrega |
| GET / PUT | `/regras-atendimento` | `RESPONSAVEL` | Regras operacionais |
| POST | `/inscricoes-voluntarios` | Público | Inscrição de voluntário (`PENDENTE`) |

Regras da esteira: transição apenas para a próxima etapa, máximo de máquinas em `EM_LAVAGEM` simultâneas e entrega somente a partir de `PRONTO_PARA_RETIRADA` (com responsável e data/hora registrados). Erros são padronizados em `{ status, message }` pelo `GlobalExceptionHandler`.

## Testes

```bash
./mvnw test   # JUnit 5 + Mockito; usa H2 em memória (src/test/resources/application.properties)
```

## Estrutura do projeto

```
lavanderia-solidaria-backend/
├── compose.yaml            # PostgreSQL alternativo isolado (porta 5436)
├── Dockerfile              # build Maven -> JRE 25
├── pom.xml
└── src/
    ├── main/java/br/gov/lavanderiasolidaria/
    │   ├── config/         # OpenApi, seed (DadosIniciais), erros
    │   ├── controller/     # REST (auth, beneficiarios, agendamentos, atendimentos...)
    │   ├── dto/entrada|saida
    │   ├── model/          # entidades e enums
    │   ├── repository/     # Spring Data JPA
    │   ├── security/       # JWT, filtro, CORS, SecurityConfig
    │   └── service/        # regras de agendamento/atendimento
    └── test/               # testes unitários e de repositório
```
