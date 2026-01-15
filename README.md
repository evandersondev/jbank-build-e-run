<h1 align="center">
  JBank
</h1>

<p align="center">
 <img src="https://img.shields.io/static/v1?label=Social&message=@evandersondev&color=EA2027&labelColor=000000" alt="@evandersondev" />
 <img src="https://img.shields.io/static/v1?label=Tipo&message=Curso&color=EA2027&labelColor=000000" alt="Curso" />
</p>

API de transações bancárias utilizando Spring Boot e Spring Data JPA, desenvolvido no curso Formação Spring Boot da Build & Run..

## Tecnologias

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [MySQL](https://spring.io/guides/gs/accessing-data-mysql)
- [Docker](https://www.docker.com/)
- [Validation](https://spring.io/guides/gs/validating-form-input)
- [Lombok](https://projectlombok.org/)

## Práticas adotadas

- API REST
- Consultas com Spring Data JPA
- Injeção de Dependências
- Docker
- Dto
- Transactions
- Validation
- Controle de concorrência
- Filters e Interceptors
- Auditoria de requests e responses

## Como Executar

- Clonar repositório git
- Construir o projeto:

```
$ ./mvnw clean package
```

- Executar a aplicação:

```
$ java -jar target/jbank-1.0.0.jar
```

A API poderá ser acessada em [localhost:8080](http://localhost:8080).

## API Endpoints

- Criar Wallet

```http
POST http://localhost:8080/wallets
Content-Type: application/json

{
    "cpf": "898.686.083-09",
    "email": "renan.luan.moreira@queirozgalvao.com",
    "name": "Renan Luan Moreira"
}
```

<br>

- Deletar uma Wallet

```http
DELETE http://localhost:8080/wallets/{walletId}
```

<br>

- Depositar em uma Wallet

```http
POST http://localhost:8080/wallets/{walletId}/deposits
Content-Type: application/json

{
    "value": "100.00"
}
```

- Transferir de uma Wallet para outra

```http
POST http://localhost:8080/transfers
Content-Type: application/json

{
    "sender": "508e0482-d77f-4566-be79-4b0eb4336a9a",
    "receiver": "d4497460-e144-4354-a31d-8b584ca6c18d",
    "value": 50
}
```

- Listar extrato de uma Wallet

  > Paramentros: [int page, int pageSize]

```http
GET http://localhost:8080/wallets/{walletId}/statements

```
