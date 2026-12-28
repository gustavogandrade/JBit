# JBit

API REST para monitorar cotações de criptomoedas. O serviço consulta a CoinGecko a cada cinco minutos e armazena preços de BTC, ETH e SOL em USD no PostgreSQL.

## Tecnologias

Java 21, Spring Boot, Spring Web, Spring Data JPA, Maven, PostgreSQL, Flyway e OpenAPI.

## Executar localmente

Requisitos

- JDK 21 e Maven 3.9 ou superior.
- PostgreSQL em execução. Crie um banco chamado `jbit`.

Configure as variáveis de ambiente no terminal PowerShell, ajustando os valores para sua instalação.

```powershell
$env:JBIT_DB_URL = 'jdbc:postgresql://localhost:5432/jbit'
$env:JBIT_DB_USER = 'postgres'
$env:JBIT_DB_PASSWORD = 'postgres'
mvn spring-boot:run
```

As migrações são aplicadas automaticamente na inicialização. A primeira coleta ocorre ao iniciar o serviço. Acesse a interface Swagger em [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

## Consultas

```http
GET /api/v1/quotes/BTC
GET /api/v1/quotes/ETH/history?from=2025-01-01T00:00:00Z&to=2025-01-02T00:00:00Z
```

O histórico usa os últimos 24 h quando nenhum período é informado. Se apenas `to` for informado, usa as 24 h anteriores a ele. Os limites são inclusivos e os resultados são ordenados por horário. Símbolos aceitos são `BTC`, `ETH` e `SOL`, sem distinção entre maiúsculas e minúsculas.

```json
{
  "symbol": "BTC",
  "currency": "USD",
  "price": 95000.25,
  "collectedAt": "2025-01-01T12:00:00Z"
}
```

Uma moeda desconhecida ou sem cotação atual retorna 404. Datas inválidas ou um intervalo invertido retornam 400. Um histórico vazio retorna uma lista vazia. Se a CoinGecko estiver indisponível, a coleta registra a falha e tenta novamente no próximo ciclo.

## Testes

```powershell
mvn test
```

Para executar também a integração, configure as variáveis de banco acima para um banco PostgreSQL de testes dedicado e execute

```powershell
$env:JBIT_INTEGRATION_TESTS = 'true'
mvn test
Remove-Item Env:JBIT_INTEGRATION_TESTS
```

Os testes de integração aplicam as migrações e revertem as inserções ao final do teste. Os testes unitários não exigem banco nem acesso à CoinGecko.
