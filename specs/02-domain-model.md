# system-customer-service — Modelo de Dominio y Casos de Uso

| Versión | Fecha      | Autor                      | Notas         |
|---------|------------|----------------------------|---------------|
| 2.0.0   | 2026-04-19 | Arquitecto / Líder Técnico | Spec aprobado |

← [Volver al índice](00-index.md)

---

## Entidad de Dominio — `Customer`

```
com.system.customerservice.domain.model.Customer
```

| Campo                  | Tipo Java            | Constraint                                       |
|------------------------|----------------------|--------------------------------------------------|
| `id`                   | `UUID`               | PK, autogenerado                                 |
| `identificationType`   | `IdentificationType` | NOT NULL, **inmutable** (D-CS-002)               |
| `identificationNumber` | `String`             | NOT NULL, UNIQUE, **inmutable** (D-CS-002)       |
| `firstName`            | `String`             | NOT NULL, minLength=2                            |
| `lastName`             | `String`             | NOT NULL, minLength=2                            |
| `email`                | `String`             | NOT NULL, UNIQUE, formato email RFC-5322         |
| `birthDate`            | `LocalDate`          | NOT NULL, cliente mayor de 18 años               |
| `status`               | `CustomerStatus`     | NOT NULL, default=`A`                            |
| `createdAt`            | `LocalDateTime`      | Automático `@CreatedDate` — nunca recibido del cliente |
| `updatedAt`            | `LocalDateTime`      | Automático `@LastModifiedDate` — nunca recibido del cliente |

---

## Enumeraciones de Dominio

### `CustomerStatus`

| Valor | Significado                                           |
|-------|-------------------------------------------------------|
| `A`   | Active — cliente operativo y habilitado               |
| `I`   | Inactive — cliente inactivado lógicamente (D-CS-005)  |

### `IdentificationType`

| Valor | Significado                         |
|-------|-------------------------------------|
| `CC`  | Cédula de Ciudadanía                |
| `CE`  | Cédula de Extranjería               |
| `PA`  | Pasaporte                           |
| `NIT` | Número de Identificación Tributaria |

---

## Casos de Uso

| ID    | Caso de Uso                     | Método | Ruta                                                                   | Notas                         |
|-------|---------------------------------|--------|------------------------------------------------------------------------|-------------------------------|
| UC-01 | Crear cliente                   | POST   | `/api/v1/customers`                                                    | `status` inicial = `A`        |
| UC-02 | Consultar cliente por documento | GET    | `/api/v1/customers?identificationType=&identificationNumber=`          | Ambos params requeridos (D-CS-001) |
| UC-04 | Actualizar cliente (PATCH)      | PATCH  | `/api/v1/customers/{customerId}`                                       | Sin `status`; valida edad (D-CS-004) |
| UC-05 | Inactivar cliente               | DELETE | `/api/v1/customers/{customerId}`                                       | Inactivación lógica `A → I` (D-CS-005) |
| UC-06 | Validar cliente — C-REST-001    | GET    | `/api/v1/customers/{customerId}/validation`                            | Consumido por product-service |

> UC-03 (consulta por ID) fue eliminado — ver [D-CS-003](01-decisions.md#d-cs-003--uc-03-consulta-por-id-no-se-implementa).

---

## Reglas de Negocio — Chain of Responsibility

### Cadenas por caso de uso

| Caso de Uso       | Cadena de validación                                                                      |
|-------------------|-------------------------------------------------------------------------------------------|
| UC-01 (Crear)     | `AgeValidationRule` → `EmailFormatValidationRule` → `NameLengthValidationRule`            |
| UC-04 (PATCH)     | `AgeValidationRule` → `EmailFormatValidationRule` → `NameLengthValidationRule`            |
| UC-05 (Inactivar) | `ActiveStatusValidationRule` → `LinkedProductsValidationRule`                             |

### Detalle de reglas

| Regla                          | Aplica en    | HTTP al fallar | Mensaje de error                                      |
|--------------------------------|--------------|----------------|-------------------------------------------------------|
| `AgeValidationRule`            | UC-01, UC-04 | 422            | `Customer must be at least 18 years old`              |
| `EmailFormatValidationRule`    | UC-01, UC-04 | 422            | `Invalid email format`                                |
| `NameLengthValidationRule`     | UC-01, UC-04 | 422            | `firstName/lastName must have at least 2 characters`  |
| `ActiveStatusValidationRule`   | UC-05        | 422            | `Customer is already inactive`                        |
| `LinkedProductsValidationRule` | UC-05        | 422 / 503      | `Customer has active products` / CB abierto           |
