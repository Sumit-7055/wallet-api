# Wallet API

A small Spring Boot REST API for creating accounts, depositing paise, transferring paise between accounts, and reading balances.

## Run locally

Requires Java 21 and Maven. Run `mvn spring-boot:run` from this directory. The API listens on `http://localhost:8080`. Run `mvn test` to check a successful transfer and a transfer refused for insufficient funds.

## HTTP API

All routes start with `/api/v1`. Send JSON with `Content-Type: application/json` for deposits and transfers.

| Method and path | Request body | Successful response |
| --- | --- | --- |
| `POST /accounts` | None | `201 Created` with the new account ID and zero balance |
| `GET /accounts/{accountId}/balance` | None | `200 OK` with the account ID and balance |
| `POST /accounts/{accountId}/deposits` | `{"amountPaise":500}` | `200 OK` with the updated account ID and balance |
| `POST /transfers` | `{"fromAccountId":"<source UUID>","toAccountId":"<destination UUID>","amountPaise":150}` | `200 OK` with both updated account balances and the transferred amount |

An account balance is returned as `{"accountId":"<UUID>","balancePaise":500}`. A transfer response contains `from` and `to` account balance objects plus `amountPaise`.

Amounts must be positive JSON integers within the signed 64-bit range. Invalid input and transfers to the source account return `400`. Unknown accounts return `404`. Insufficient funds or an overflowing balance return `409`. Wallet errors use problem details and include a machine-readable `code`, such as `INSUFFICIENT_FUNDS`.

## Implementation

The controller handles HTTP and validates requests. The service stores balances in memory and synchronizes wallet operations within one process. It checks both accounts and computes both resulting balances before writing either one. An unsuccessful transfer leaves both balances intact.

Restarting the application clears all accounts. Repeating a successful deposit or transfer applies it again.
