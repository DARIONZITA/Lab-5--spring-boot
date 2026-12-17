# Payroll: API REST com Spring Boot

Versão final (módulo `links`) do tutorial [Building REST services with Spring](https://spring.io/guides/tutorials/rest),
a partir do repositório oficial [spring-guides/tut-rest](https://github.com/spring-guides/tut-rest) (Apache 2.0, ver `LICENSE.txt`).
O `pom.xml` autônomo, os testes e este README foram acrescentados.

**Estado:** ainda não foi compilado nem testado.

## Requisitos
JDK 17 ou superior e acesso à internet na primeira compilação.

## Correr
    ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
    ./mvnw test                   # testes

A API fica em http://localhost:8080. A base de dados H2 é em memória: os dados perdem-se ao parar.

## Swagger / OpenAPI
Com a aplicação a correr:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

## Endpoints
| Método | Caminho | Função |
|---|---|---|
| GET | `/` | links de entrada |
| GET, POST | `/employees` | listar, criar |
| GET, PUT, DELETE | `/employees/{id}` | ver, substituir, apagar |
| GET, POST | `/orders` | listar, criar (fica `IN_PROGRESS`) |
| GET | `/orders/{id}` | ver |
| DELETE | `/orders/{id}/cancel` | cancelar |
| PUT | `/orders/{id}/complete` | concluir |

## Exemplos
    curl -v localhost:8080/employees
    curl -v localhost:8080/employees/99
    curl -v -X POST localhost:8080/employees -H "Content-Type: application/json" -d '{"name": "Samwise Gamgee", "role": "gardener"}'
    curl -v localhost:8080/orders

Para cancelar ou concluir um pedido, use os links `cancel` e `complete` devolvidos por `/orders`.
Os IDs podem ser diferentes dos que aparecem no tutorial.

## Limitações herdadas do código do tutorial
- `name` sem espaço (ex.: `"Frodo"`) provoca erro 500; com três ou mais palavras, só ficam as duas primeiras.
- `PUT` num ID inexistente cria um registo com um ID gerado, não com o do URL.
