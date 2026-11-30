# BankX - Transactions Service

## Descripción

Microservicio reactivo desarrollado con Spring Boot WebFlux para la gestión de transacciones bancarias.

Características implementadas:

- Registro de transacciones de crédito y débito.
- Validación de reglas de riesgo.
- Validación de fondos disponibles.
- Persistencia reactiva con MongoDB.
- Gestión de reglas mediante JPA + H2.
- Consulta de historial de transacciones.
- Publicación de eventos en tiempo real mediante Server-Sent Events (SSE).

---

## Tecnologías

- Java 17
- Spring Boot 3
- Spring WebFlux
- Spring Data Reactive MongoDB
- Spring Data JPA
- H2 Database
- Project Reactor
- Lombok
- Maven

---

## Configuración

### Levantar MongoDB

```bash
docker run -d --name mongo-bankx -p 27017:27017 mongo:6
```

### Ejecutar la aplicación

```bash
mvn spring-boot:run
```

La aplicación quedará disponible en:

```text
http://localhost:8084
```

---

## Endpoints

### Crear transacción

```http
POST /api/transactions
```

### Consultar transacciones por cuenta

```http
GET /api/transactions/account/{accountNumber}
```

### Stream de transacciones

```http
GET /api/transactions/stream
```

---

# Casos de Prueba

## 1. Crédito aprobado

### Request

```http
POST /api/transactions
```

```json
{
  "accountNumber": "001-0001",
  "type": "CREDIT",
  "amount": 500
}
```

### Response

```json
{
  "id": "xxxxxxxxxxxxxxxx",
  "accountId": "xxxxxxxxxxxxxxxx",
  "type": "CREDIT",
  "amount": 500,
  "timestamp": "2026-11-30T22:06:17.525432Z",
  "status": "OK",
  "reason": null
}
```

---

## 2. Débito aprobado

### Request

```json
{
  "accountNumber": "001-0001",
  "type": "DEBIT",
  "amount": 100
}
```

### Response

```json
{
  "id": "xxxxxxxxxxxxxxxx",
  "accountId": "xxxxxxxxxxxxxxxx",
  "type": "DEBIT",
  "amount": 100,
  "timestamp": "2026-11-30T22:06:17.525432Z",
  "status": "OK",
  "reason": null
}
```

---

## 3. Fondos insuficientes

### Request

```json
{
  "accountNumber": "001-0002",
  "type": "DEBIT",
  "amount": 1000
}
```

### Response

```json
{
  "error": "insufficient_funds"
}
```

---

## 4. Riesgo rechazado

### Request

```json
{
  "accountNumber": "001-0001",
  "type": "DEBIT",
  "amount": 2000
}
```

### Response

```json
{
  "error": "risk_rejected"
}
```

---

## 5. Consulta de transacciones por cuenta

### Request

```http
GET /api/transactions/account/001-0001
```

### Response

```json
[
  {
    "id": "xxxxxxxxxxxxxxxx",
    "accountId": "xxxxxxxxxxxxxxxx",
    "type": "DEBIT",
    "amount": 100,
    "status": "OK"
  }
]
```

---

## 6. Stream de Transacciones (SSE)

Abrir una terminal:

```bash
curl -N http://localhost:8084/api/transactions/stream
```

Registrar una nueva transacción desde otra terminal:

```bash
curl -X POST http://localhost:8084/api/transactions \
-H "Content-Type: application/json" \
-d '{
  "accountNumber":"001-0001",
  "type":"CREDIT",
  "amount":100
}'
```

Evento recibido:

```text
data:{
  "id":"xxxxxxxxxxxxxxxx",
  "accountId":"xxxxxxxxxxxxxxxx",
  "type":"CREDIT",
  "amount":100,
  "status":"OK"
}
```

---

## Consola H2

Acceder a:

```text
http://localhost:8084/h2-console
```

Configuración:

```text
JDBC URL: jdbc:h2:mem:testdb
User: sa
Password:
```

---

## Resultados Obtenidos

✅ Implementación de programación reactiva utilizando Spring WebFlux.

✅ Persistencia de cuentas y transacciones en MongoDB.

✅ Gestión de reglas de riesgo mediante Spring Data JPA y H2.

✅ Manejo centralizado de errores con Global Exception Handler.

✅ Consulta reactiva de transacciones por cuenta.

✅ Publicación de eventos en tiempo real utilizando Server-Sent Events (SSE).

✅ Validación de fondos insuficientes y reglas de riesgo.

---

## Autor

Bryan Pool Arredondo Ovalle