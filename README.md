# Bank Account Service

Reactive Spring Boot microservice for managing savings, checking, and fixed-term accounts. It uses RxJava 3, MongoDB, an OpenAPI-generated REST contract, and a hexagonal structure with domain, application ports, and REST/Mongo/customer-service adapters.

## Requirements

- Java 17
- MongoDB
- Config Server and the shared `bank-config-repo`
- Customer Service running at its configured URL for account creation
- Maven Wrapper included in this repository

## Configuration

The application name and Config Server import are the only bootstrap settings kept in this repository. The listening port, MongoDB URI/index setting, and Customer Service URL are provided by `bank-config-repo/account-service.yml`.

For local development, the shared configuration defaults to port `8082`, MongoDB at `mongodb://127.0.0.1:27018/db_accounts`, and Customer Service at `http://localhost:8081/api/v1/customers`. Override values with environment variables such as `CONFIG_SERVER_URL`, `ACCOUNT_SERVER_PORT`, `MONGODB_ACCOUNT_URI`, and `CUSTOMER_SERVICE_URL`; do not commit credentials or environment-specific secrets.

MongoDB runs without authentication in the local development setup only. Do not expose that configuration to a network or use it in production.

## Phase 1 behavior

- Implements the OpenAPI account operations: open, list, find by ID, partial update, delete, and list by customer.
- Validates the customer through Customer Service without accessing its database.
- Personal customers may have at most one savings account and one checking account; fixed-term accounts may be multiple.
- Business customers may only open checking accounts and must provide at least one holder. Authorized signers are optional.
- Savings accounts require a positive monthly movement limit and have no maintenance fee. Checking accounts require a positive maintenance fee and have no movement/day limit. Fixed-term accounts have no maintenance fee and require an operation day from 1 to 31.
- Deposit and withdrawal endpoints belong to the separate Transaction Service contract and are not duplicated here.
- Handwritten production classes and methods document their responsibilities and contracts with Javadoc. Lambdas, method references, RxJava streams, and Java Stream are used for reactive flows and collection mapping.
- Source code is maintained in the GitHub repository: https://github.com/BryanPool99/bank-account-service

## OpenAPI code generation

The contract is `src/main/resources/openapi/account-service-openapi.yml`. OpenAPI Generator creates the REST interfaces and request/response models during `generate-sources`; generated files live under `target/` and must not be edited manually.

```powershell
.\mvnw.cmd clean generate-sources
```

## Run and test

Start MongoDB, Config Server, and Customer Service, then run:

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```
