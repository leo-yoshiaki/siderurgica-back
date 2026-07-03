# Siderurgica Back

API REST para acompanhamento de ordens de producao de bobinas de aco. O projeto
permite cadastrar ordens, consultar com filtros, alterar status com historico e
registrar/resolver ocorrencias de producao.

## Tecnologias

- Java 8
- Spring Boot 2.7.18
- Spring Web
- Spring Data JPA
- Bean Validation
- Oracle Database
- Springdoc OpenAPI/Swagger UI
- Maven
- Docker Compose

## Requisitos

- JDK 8 ou superior compativel com Java 8
- Maven 3.8+
- Docker e Docker Compose, para subir o Oracle local

## Como executar

1. Suba o banco Oracle local:

```bash
docker compose up -d
```

O Compose usa a imagem `gvenzl/oracle-free:23-slim`, cria o usuario
`app_producao` e executa o script inicial em
`docker/oracle/initdb-app/01-schema.sql`.

2. Inicie a API:

```bash
mvn spring-boot:run
```

3. Acesse:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Prints

Listagem de ordens:
![Swagger UI](docs/prints/request1.png)


Criação de ordensß:
![Swagger UI](docs/prints/request2.png)


## Configuracao

As configuracoes principais ficam em `src/main/resources/application.yml`.

Variaveis de ambiente suportadas:

| Variavel | Padrao |
| --- | --- |
| `DB_URL` | `jdbc:oracle:thin:@127.0.0.1:1521/FREEPDB1` |
| `DB_USERNAME` | `app_producao` |
| `DB_PASSWORD` | `app_producao` |

O Hibernate esta configurado com `ddl-auto: validate`, entao o schema deve
existir antes da aplicacao iniciar. No ambiente local, isso e feito pelo Docker
Compose.

## Endpoints

### Ordens de producao

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/api/ordens` | Cria uma ordem de producao |
| `GET` | `/api/ordens` | Lista ordens com paginacao e filtros |
| `GET` | `/api/ordens/{id}` | Consulta uma ordem por ID |
| `GET` | `/api/ordens/{id}/ocorrencias` | Lista ocorrencias da ordem |
| `GET` | `/api/ordens/{id}/historico` | Lista historico de alteracoes de status |
| `PUT` | `/api/ordens/{id}/status` | Altera o status da ordem |
| `POST` | `/api/ordens/{id}/ocorrencias` | Cadastra ocorrencia vinculada a ordem |

Filtros aceitos em `GET /api/ordens`:

- `numeroOrdem`
- `status`
- `linhaProducao`
- `periodoInicio`, no formato `yyyy-MM-dd`
- `periodoFim`, no formato `yyyy-MM-dd`
- parametros de paginacao do Spring, como `page`, `size` e `sort`

### Ocorrencias

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `PUT` | `/api/ocorrencias/{id}/resolver` | Marca uma ocorrencia como resolvida |

## Valores aceitos

Status da ordem:

- `EM_PRODUCAO`
- `CONCLUIDA`
- `CANCELADA`

Prioridade:

- `BAIXA`
- `MEDIA`
- `ALTA`

Severidade da ocorrencia:

- `BAIXA`
- `MEDIA`
- `ALTA`

## Exemplos de uso

Criar ordem:

```bash
curl --request POST 'http://localhost:8080/api/ordens' \
  --header 'Content-Type: application/json' \
  --data '{
    "numeroOrdem": "OP-2026-0001",
    "produto": "Bobina laminada a quente",
    "linhaProducao": "Laminacao 1",
    "quantidadeToneladas": 120.5,
    "prioridade": "ALTA",
    "dataPrevistaConclusao": "2026-07-10"
  }'
```

Listar ordens com filtros:

```bash
curl 'http://localhost:8080/api/ordens?status=EM_PRODUCAO&page=0&size=20'
```

Alterar status:

```bash
curl --request PUT 'http://localhost:8080/api/ordens/1/status' \
  --header 'Content-Type: application/json' \
  --data '{
    "novoStatus": "CONCLUIDA",
    "usuario": "maria.silva",
    "justificativa": "Producao finalizada e aprovada pela qualidade"
  }'
```

Cadastrar ocorrencia:

```bash
curl --request POST 'http://localhost:8080/api/ordens/1/ocorrencias' \
  --header 'Content-Type: application/json' \
  --data '{
    "tipo": "QUALIDADE",
    "descricao": "Trinca identificada na borda da bobina",
    "severidade": "ALTA",
    "responsavel": "joao.souza"
  }'
```

Outros exemplos estao em `postman/curls.txt`.

## Regras de negocio

- `numeroOrdem` deve ser unico.
- Ordens novas podem informar `status`; quando omitido, o status inicial e
  definido pela aplicacao.
- Toda alteracao de status registra historico com usuario, status anterior,
  novo status, data e justificativa opcional.
- Retornar uma ordem `CONCLUIDA` ou `CANCELADA` para `EM_PRODUCAO` exige
  justificativa.
- Uma ordem nao pode ser marcada como `CONCLUIDA` se possuir ocorrencias
  `ALTA` ainda nao resolvidas.

## Banco de dados

O schema inicial cria:

- `ORDENS_PRODUCAO`
- `OCORRENCIAS`
- `HISTORICOS_STATUS`
- sequencias para geracao de IDs
- indices para filtros e validacao de conclusao

## Testes

Execute:

```bash
mvn test
```

## CORS

A API permite chamadas para `/api/**` a partir de `http://localhost:5173`, porta
padrao usada pelo front-end em desenvolvimento.
