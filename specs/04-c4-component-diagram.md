# system-customer-service — Diagrama C4 Level 3 (Component)

| Versión | Fecha      | Autor                      | Notas         |
|---------|------------|----------------------------|---------------|
| 2.0.0   | 2026-04-19 | Arquitecto / Líder Técnico | Spec aprobado |

← [Volver al índice](00-index.md)

---

Diagrama de componentes internos en notación C4 Level 3.
Renderizar en [Structurizr Lite](https://structurizr.com/help/lite) o [structurizr.com](https://structurizr.com).

```structurizr
workspace "system-customer-service" "C4 Level 3 - Component View" {

    model {
        clientApp      = person "Client Application" "Frontend / API consumer"
        productService = softwareSystem "ms-product-service" "Valida productos activos (C-REST-003)" "External System"
        keycloak       = softwareSystem "Keycloak" "Identity Provider — emite y firma JWTs" "External System"

        customerService = softwareSystem "system-customer-service" "CRUD completo de clientes con validaciones de dominio" {

            api = container "Customer Service API" "Spring Boot 3 / Java 17 — Puerto 8082" "REST API" {

                // ── Adapters IN (infrastructure/adapter/in/rest) ──────────────
                customersApiDelegate = component "CustomersApiDelegateImpl" "UC-01, UC-02, UC-04, UC-05 — implementa CustomersApiDelegate generado por OpenAPI" "Spring @Component"
                validationApiDelegate = component "ValidationApiDelegateImpl" "UC-06: expone C-REST-001 GET /customers/{id}/validation" "Spring @Component"
                globalExceptionHandler = component "GlobalExceptionHandler" "Captura BusinessRuleViolationException y EntityNotFoundException; formatea ErrorResponse" "@RestControllerAdvice"

                // ── Use Cases (domain/port/in + application/usecase) ──────────
                createCustomerUseCase = component "CreateCustomerUseCaseImpl" "UC-01: valida reglas y persiste nuevo cliente (status=A)" "Use Case"
                getCustomerByDocumentUseCase = component "GetCustomerByDocumentUseCaseImpl" "UC-02: busca cliente por tipo y número de documento" "Use Case"
                updateCustomerUseCase = component "UpdateCustomerUseCaseImpl" "UC-04: aplica PATCH en campos mutables; valida edad, email y longitud" "Use Case"
                inactivateCustomerUseCase = component "InactivateCustomerUseCaseImpl" "UC-05: inactivación lógica A→I; valida status activo y ausencia de productos" "Use Case"
                validateCustomerUseCase = component "ValidateCustomerUseCaseImpl" "UC-06: retorna customerId, isAdult, status para C-REST-001" "Use Case"

                // ── Domain Validation (domain/validation) ─────────────────────
                customerValidationChain = component "CustomerValidationChain" "Ensambla y ejecuta la cadena de reglas según el caso de uso" "Chain of Responsibility Orchestrator"
                ageValidationRule = component "AgeValidationRule" "Verifica edad >= 18 años (UC-01, UC-04)" "BusinessRule"
                emailFormatValidationRule = component "EmailFormatValidationRule" "Verifica formato RFC-5322 (UC-01, UC-04)" "BusinessRule"
                nameLengthValidationRule = component "NameLengthValidationRule" "Verifica firstName y lastName >= 2 chars (UC-01, UC-04)" "BusinessRule"
                activeStatusValidationRule = component "ActiveStatusValidationRule" "Verifica que status == A antes de inactivar (UC-05)" "BusinessRule"
                linkedProductsValidationRule = component "LinkedProductsValidationRule" "Verifica ausencia de productos activos via C-REST-003 (UC-05)" "BusinessRule"

                // ── Ports OUT (domain/port/out) ───────────────────────────────
                customerRepositoryPort = component "CustomerRepositoryPort" "Puerto de salida: persistencia de clientes" "Interface"
                productServicePort = component "ProductServicePort" "Puerto de salida: consulta de productos activos C-REST-003" "Interface"

                // ── Adapters OUT (infrastructure/adapter/out) ─────────────────
                customerJpaAdapter = component "CustomerJpaAdapter" "Implementa CustomerRepositoryPort con Spring Data JPA" "JPA Adapter"
                productServiceRestClient = component "ProductServiceRestClient" "STUB — implementa ProductServicePort con RestClient + Resilience4j CB" "REST Client Adapter"

                // ── Mappers (infrastructure/mapper) ──────────────────────────
                customerMapper = component "CustomerMapper" "Customer <-> CustomerEntity (MapStruct)" "MapStruct @Mapper"
                customerRestMapper = component "CustomerRestMapper" "Customer <-> REST DTOs generados por OpenAPI (MapStruct)" "MapStruct @Mapper"

                // ── Infrastructure Config ─────────────────────────────────────
                securityConfig = component "SecurityConfig" "oauth2ResourceServer().jwt() — KEYCLOAK_JWKS_URI por variable de entorno" "Spring Security Config"
                resilience4jConfig = component "Resilience4jConfig" "Circuit Breaker para llamadas a product-service" "Resilience4j Config"
            }

            db = container "customer_db" "Almacena clientes" "PostgreSQL 15"
        }

        // ── Relaciones externas ───────────────────────────────────────────────
        clientApp      -> customersApiDelegate  "REST — Bearer JWT"
        productService -> validationApiDelegate "C-REST-001 GET /customers/{id}/validation"
        securityConfig -> keycloak              "Valida firma JWT via JWKS endpoint"

        // ── Adapters IN → Use Cases ───────────────────────────────────────────
        customersApiDelegate  -> createCustomerUseCase
        customersApiDelegate  -> getCustomerByDocumentUseCase
        customersApiDelegate  -> updateCustomerUseCase
        customersApiDelegate  -> inactivateCustomerUseCase
        validationApiDelegate -> validateCustomerUseCase

        // ── Adapters IN → Mapper REST ─────────────────────────────────────────
        customersApiDelegate  -> customerRestMapper
        validationApiDelegate -> customerRestMapper

        // ── Use Cases → Validation Chain ──────────────────────────────────────
        createCustomerUseCase     -> customerValidationChain "buildCreateChain()"
        updateCustomerUseCase     -> customerValidationChain "buildUpdateChain()"
        inactivateCustomerUseCase -> customerValidationChain "buildInactivateChain()"

        customerValidationChain -> ageValidationRule
        customerValidationChain -> emailFormatValidationRule
        customerValidationChain -> nameLengthValidationRule
        customerValidationChain -> activeStatusValidationRule
        customerValidationChain -> linkedProductsValidationRule
        linkedProductsValidationRule -> productServicePort "hasActiveProducts(customerId)"

        // ── Use Cases → Repository Port ───────────────────────────────────────
        createCustomerUseCase        -> customerRepositoryPort
        getCustomerByDocumentUseCase -> customerRepositoryPort
        updateCustomerUseCase        -> customerRepositoryPort
        inactivateCustomerUseCase    -> customerRepositoryPort
        validateCustomerUseCase      -> customerRepositoryPort

        // ── Adaptadores implementan puertos ───────────────────────────────────
        customerJpaAdapter       -> customerRepositoryPort "implements"
        productServiceRestClient -> productServicePort     "implements"

        // ── Adapters OUT → Infraestructura ────────────────────────────────────
        customerJpaAdapter       -> customerMapper
        customerJpaAdapter       -> db             "JPA / Liquibase"
        productServiceRestClient -> resilience4jConfig
        productServiceRestClient -> productService "C-REST-003 GET /api/v1/products/customers/{id}/has-active"
    }

    views {
        component api "CustomerServiceComponents" "C4 Level 3 — Hexagonal internals" {
            include *
            autoLayout lr
        }
        theme default
    }
}
```
