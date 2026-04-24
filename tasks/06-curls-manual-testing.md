# Pruebas manuales — system-customer-service

**Base URL:** `http://localhost:8082`  
**Autenticación:** JWT Bearer token emitido por Keycloak (`system-realm`)

---

## Obtener token

Vía el MS passthrough que se conecta con Keycloak:

```bash
curl --location 'http://localhost:8081/api/v1/auth/tokens' \
  --header 'Content-Type: application/json' \
  --data '{
    "clientId": "system-security-service",
    "clientSecret": "e2U4h50cIRzBRNbHVW7QwwehJbV9jUjP"
  }' | jq -r '.accessToken'
```

Copia el token resultante y úsalo como `<TOKEN>` en los siguientes curls.

---

## 1. Crear cliente

**`POST /api/v1/customers`** — Requiere autenticación.

Estado inicial siempre `ACTIVE`. Validaciones: mayor de 18 años, email único, nombre y apellido mínimo 2 caracteres.

```bash
curl -s -X POST http://localhost:8082/api/v1/customers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "documentType": "CC",
    "documentNumber": "1023456789",
    "firstName": "María",
    "lastName": "González",
    "email": "maria.gonzalez@example.com",
    "birthDate": "1995-06-15"
  }' | jq .
```

**Respuesta exitosa:** `201 Created` — retorna el objeto cliente con `id` (UUID) generado.

---

## 2. Obtener cliente por documento

**`GET /api/v1/customers?identificationType=&identificationNumber=`** — Requiere autenticación.

Parámetros de query obligatorios: `identificationType` (`CC` | `CE` | `PA` | `NIT`) y `identificationNumber`.

```bash
curl -s -X GET \
  "http://localhost:8082/api/v1/customers?identificationType=CC&identificationNumber=1023456789" \
  -H "Authorization: Bearer <TOKEN>" | jq .
```

**Respuesta exitosa:** `200 OK`

---

## 3. Actualizar cliente

**`PATCH /api/v1/customers/{customerId}`** — Requiere autenticación.

Reemplaza `<CUSTOMER_ID>` con el UUID retornado al crear el cliente.  
Campos inmutables: `documentType`, `documentNumber`.

```bash
curl -s -X PATCH http://localhost:8082/api/v1/customers/<CUSTOMER_ID> \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "documentType": "CC",
    "documentNumber": "1023456789",
    "firstName": "María Camila",
    "lastName": "González Ríos",
    "email": "maria.camila@example.com",
    "birthDate": "1995-06-15"
  }' | jq .
```

**Respuesta exitosa:** `200 OK`

---

## 4. Inactivar cliente (soft delete)

**`DELETE /api/v1/customers/{customerId}`** — Requiere autenticación.

Cambia estado de `ACTIVE` → `INACTIVE`. Falla con `422` si el cliente tiene productos financieros vinculados.

```bash
curl -s -X DELETE http://localhost:8082/api/v1/customers/<CUSTOMER_ID> \
  -H "Authorization: Bearer <TOKEN>" \
  -w "\nHTTP Status: %{http_code}\n"
```

**Respuesta exitosa:** `204 No Content`

---

## 5. Validar cliente (inter-servicios)

**`GET /api/v1/customers/{customerId}/validation`** — **Sin autenticación** (contrato C-REST-001).

Endpoint público consumido por `product-service` para verificar elegibilidad antes de asociar un producto financiero.

```bash
curl -s -X GET \
  http://localhost:8082/api/v1/customers/<CUSTOMER_ID>/validation | jq .
```

**Respuesta exitosa:** `200 OK`
```json
{
  "customerId": "<CUSTOMER_ID>",
  "isAdult": true,
  "status": "ACTIVE"
}
```

---

## Casos de error esperados

### 400 — Nombre muy corto
```bash
curl -s -X POST http://localhost:8082/api/v1/customers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "documentType": "CC",
    "documentNumber": "111",
    "firstName": "A",
    "lastName": "González",
    "email": "a@example.com",
    "birthDate": "1995-01-01"
  }' | jq .
```

### 409 — Email duplicado
```bash
curl -s -X POST http://localhost:8082/api/v1/customers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "documentType": "CC",
    "documentNumber": "999",
    "firstName": "Otro",
    "lastName": "Cliente",
    "email": "maria.gonzalez@example.com",
    "birthDate": "1995-01-01"
  }' | jq .
```

### 422 — Cliente menor de 18 años
```bash
curl -s -X POST http://localhost:8082/api/v1/customers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "documentType": "CC",
    "documentNumber": "555",
    "firstName": "Joven",
    "lastName": "Cliente",
    "email": "joven@example.com",
    "birthDate": "2015-01-01"
  }' | jq .
```

### 404 — Cliente no encontrado
```bash
curl -s -X GET \
  http://localhost:8082/api/v1/customers/00000000-0000-0000-0000-000000000000/validation | jq .
```
