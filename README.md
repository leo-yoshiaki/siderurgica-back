# API de Ordens de Producao de Bobinas

Modulo REST em Java 8 e Spring Boot 2 para acompanhamento de ordens de producao de bobinas de aco.

## Tecnologias

- Java 8
- Spring Boot 2.7

## Endpoints

- `POST /api/ordens`
- `GET /api/ordens`
- `GET /api/ordens/{id}`
- `PUT /api/ordens/{id}/status`
- `POST /api/ordens/{id}/ocorrencias`
- `PUT /api/ocorrencias/{id}/resolver`

## Testes

```bash
mvn test
```