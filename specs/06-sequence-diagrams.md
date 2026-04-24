# system-customer-service — Diagramas de Secuencia

| Versión | Fecha      | Autor                      | Notas         |
|---------|------------|----------------------------|---------------|
| 2.0.0   | 2026-04-19 | Arquitecto / Líder Técnico | Spec aprobado |

← [Volver al índice](00-index.md)

---

## UC-01: Crear cliente — Happy Path

```mermaid
sequenceDiagram
    actor Client
    participant C  as CustomerController
    participant UC as CreateCustomerUseCase
    participant CH as CustomerValidationChain
    participant R  as CustomerRepositoryPort
    participant DB as customer_db

    Client->>C:  POST /api/v1/customers (CreateCustomerRequest + Bearer JWT)
    C->>UC:      createCustomer(command)
    UC->>CH:     buildCreateChain()
    Note over CH: AgeValidationRule → EmailFormatValidationRule → NameLengthValidationRule
    CH-->>UC:    OK
    UC->>UC:     status = A (default)
    UC->>R:      save(customer)
    R->>DB:      INSERT INTO customers (...)
    DB-->>R:     customer persistido
    R-->>UC:     Customer
    UC-->>C:     CustomerResponse
    C-->>Client: 201 Created
```

---

## UC-01: Crear cliente — Error (menor de edad)

```mermaid
sequenceDiagram
    actor Client
    participant C  as CustomerController
    participant UC as CreateCustomerUseCase
    participant CH as CustomerValidationChain
    participant EH as GlobalExceptionHandler

    Client->>C:  POST /api/v1/customers (birthDate: menor de 18 años)
    C->>UC:      createCustomer(command)
    UC->>CH:     buildCreateChain()
    CH->>CH:     AgeValidationRule.doValidate() — edad < 18 ❌
    CH-->>EH:    throws BusinessRuleViolationException("birthDate","Customer must be 18 or older")
    EH-->>Client: 422 Unprocessable Entity + ErrorResponse
```

---

## UC-02: Consultar por documento — Happy Path

```mermaid
sequenceDiagram
    actor Client
    participant C  as CustomerController
    participant UC as GetCustomerByDocumentUseCase
    participant R  as CustomerRepositoryPort
    participant DB as customer_db

    Client->>C:  GET /api/v1/customers?identificationType=CC&identificationNumber=12345
    C->>UC:      findByDocument(CC, "12345")
    UC->>R:      findByIdentificationTypeAndNumber(CC, "12345")
    R->>DB:      SELECT * FROM customers WHERE identification_type='CC' AND identification_number='12345'
    DB-->>R:     fila encontrada
    R-->>UC:     Customer
    UC-->>C:     CustomerResponse
    C-->>Client: 200 OK
```

---

## UC-02: Consultar por documento — No encontrado

```mermaid
sequenceDiagram
    actor Client
    participant C  as CustomerController
    participant UC as GetCustomerByDocumentUseCase
    participant R  as CustomerRepositoryPort
    participant EH as GlobalExceptionHandler

    Client->>C:  GET /api/v1/customers?identificationType=CC&identificationNumber=99999
    C->>UC:      findByDocument(CC, "99999")
    UC->>R:      findByIdentificationTypeAndNumber(CC, "99999")
    R-->>UC:     Optional.empty()
    UC-->>EH:    throws EntityNotFoundException("Customer not found")
    EH-->>Client: 404 Not Found + ErrorResponse
```

---

## UC-04: Actualizar cliente — Happy Path (PATCH)

```mermaid
sequenceDiagram
    actor Client
    participant C  as CustomerController
    participant UC as UpdateCustomerUseCase
    participant CH as CustomerValidationChain
    participant R  as CustomerRepositoryPort
    participant DB as customer_db

    Client->>C:  PATCH /api/v1/customers/{customerId} (CustomerPatchRequest — sin status)
    C->>UC:      updateCustomer(customerId, command)
    UC->>R:      findById(customerId)
    R->>DB:      SELECT * FROM customers WHERE id=?
    DB-->>R:     fila encontrada
    R-->>UC:     Customer
    UC->>UC:     aplica campos no nulos del command (status ignorado)
    UC->>CH:     buildUpdateChain()
    Note over CH: AgeValidationRule → EmailFormatValidationRule → NameLengthValidationRule
    CH-->>UC:    OK
    UC->>R:      save(customer)
    R->>DB:      UPDATE customers SET ... WHERE id=?
    DB-->>R:     updated
    R-->>UC:     Customer
    UC-->>C:     CustomerResponse
    C-->>Client: 200 OK
```

---

## UC-04: Actualizar cliente — Error (birthDate genera minoría de edad)

```mermaid
sequenceDiagram
    actor Client
    participant C  as CustomerController
    participant UC as UpdateCustomerUseCase
    participant CH as CustomerValidationChain
    participant EH as GlobalExceptionHandler

    Client->>C:  PATCH /api/v1/customers/{customerId} (birthDate: menor de 18 años)
    C->>UC:      updateCustomer(customerId, command)
    UC->>CH:     buildUpdateChain()
    CH->>CH:     AgeValidationRule.doValidate() — edad < 18 ❌
    CH-->>EH:    throws BusinessRuleViolationException("birthDate","Customer must be 18 or older")
    EH-->>Client: 422 Unprocessable Entity + ErrorResponse
```

---

## UC-05: Inactivar cliente — Happy Path

```mermaid
sequenceDiagram
    actor Client
    participant C   as CustomerController
    participant UC  as InactivateCustomerUseCase
    participant CH  as CustomerValidationChain
    participant PP  as ProductServicePort
    participant PS  as ms-product-service
    participant R   as CustomerRepositoryPort
    participant DB  as customer_db

    Client->>C:  DELETE /api/v1/customers/{customerId}
    C->>UC:      inactivateCustomer(customerId)
    UC->>R:      findById(customerId)
    R->>DB:      SELECT * FROM customers WHERE id=?
    DB-->>R:     fila encontrada
    R-->>UC:     Customer (status=A)
    UC->>CH:     buildInactivateChain()
    CH->>CH:     ActiveStatusValidationRule.doValidate() — status == A ✅
    CH->>PP:     hasActiveProducts(customerId)
    PP->>PS:     GET /api/v1/products/customers/{customerId}/has-active [Resilience4j CB]
    PS-->>PP:    { hasActiveProducts: false }
    PP-->>CH:    false ✅
    CH-->>UC:    OK
    UC->>UC:     customer.status = I
    UC->>R:      save(customer)
    R->>DB:      UPDATE customers SET status='I', updated_at=now() WHERE id=?
    DB-->>R:     updated
    UC-->>C:     void
    C-->>Client: 204 No Content
```

---

## UC-05: Inactivar cliente — Error (ya inactivo)

```mermaid
sequenceDiagram
    actor Client
    participant C   as CustomerController
    participant UC  as InactivateCustomerUseCase
    participant CH  as CustomerValidationChain
    participant EH  as GlobalExceptionHandler

    Client->>C:  DELETE /api/v1/customers/{customerId}
    C->>UC:      inactivateCustomer(customerId)
    UC->>R:      findById(customerId)
    R-->>UC:     Customer (status=I)
    UC->>CH:     buildInactivateChain()
    CH->>CH:     ActiveStatusValidationRule.doValidate() — status == I ❌
    CH-->>EH:    throws BusinessRuleViolationException("status","Customer is already inactive")
    EH-->>Client: 422 Unprocessable Entity + ErrorResponse
```

---

## UC-05: Inactivar cliente — Error (tiene productos activos)

```mermaid
sequenceDiagram
    actor Client
    participant C   as CustomerController
    participant UC  as InactivateCustomerUseCase
    participant CH  as CustomerValidationChain
    participant PP  as ProductServicePort
    participant PS  as ms-product-service
    participant EH  as GlobalExceptionHandler

    Client->>C:  DELETE /api/v1/customers/{customerId}
    C->>UC:      inactivateCustomer(customerId)
    UC->>CH:     buildInactivateChain()
    CH->>CH:     ActiveStatusValidationRule.doValidate() — status == A ✅
    CH->>PP:     hasActiveProducts(customerId)
    PP->>PS:     GET /api/v1/products/customers/{customerId}/has-active [Resilience4j CB]
    PS-->>PP:    { hasActiveProducts: true }
    PP-->>CH:    true ❌
    CH-->>EH:    throws BusinessRuleViolationException("customerId","Customer has active products")
    EH-->>Client: 422 Unprocessable Entity + ErrorResponse
```

---

## UC-06 / C-REST-001: Validar cliente — Happy Path

```mermaid
sequenceDiagram
    participant PS  as ms-product-service
    participant C   as CustomerValidationController
    participant UC  as ValidateCustomerUseCase
    participant R   as CustomerRepositoryPort
    participant DB  as customer_db

    PS->>C:   GET /api/v1/customers/{customerId}/validation (Bearer JWT)
    C->>UC:   validateCustomer(customerId)
    UC->>R:   findById(customerId)
    R->>DB:   SELECT * FROM customers WHERE id=?
    DB-->>R:  fila encontrada
    R-->>UC:  Customer
    UC->>UC:  isAdult = Period.between(birthDate, today).getYears() >= 18
    UC->>UC:  status = customer.status (A | I)
    UC-->>C:  CustomerValidationResponse { customerId, isAdult, status }
    C-->>PS:  200 OK
```

---

## UC-06 / C-REST-001: Validar cliente — No encontrado

```mermaid
sequenceDiagram
    participant PS  as ms-product-service
    participant C   as CustomerValidationController
    participant UC  as ValidateCustomerUseCase
    participant R   as CustomerRepositoryPort
    participant EH  as GlobalExceptionHandler

    PS->>C:   GET /api/v1/customers/{customerId}/validation
    C->>UC:   validateCustomer(customerId)
    UC->>R:   findById(customerId)
    R-->>UC:  Optional.empty()
    UC-->>EH: throws EntityNotFoundException("Customer not found")
    EH-->>PS: 404 Not Found + ErrorResponse
```
