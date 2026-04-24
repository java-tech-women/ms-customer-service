# system-customer-service — Estructura de Paquetes

| Versión | Fecha      | Autor                      | Notas         |
|---------|------------|----------------------------|---------------|
| 2.0.0   | 2026-04-19 | Arquitecto / Líder Técnico | Spec aprobado |

← [Volver al índice](00-index.md)

---

Sigue la arquitectura hexagonal definida en ADR-002 y la estructura de paquetes de `07-global-decisions.md` sección 1.

```
com.system.customerservice/
│
├── domain/
│   ├── model/
│   │   ├── Customer.java                        ← Entidad de dominio
│   │   ├── CustomerStatus.java                  ← Enum: A, I
│   │   └── IdentificationType.java              ← Enum: CC, CE, PA, NIT
│   │
│   ├── port/
│   │   ├── in/
│   │   │   ├── CreateCustomerUseCase.java        ← UC-01
│   │   │   ├── GetCustomerByDocumentUseCase.java ← UC-02
│   │   │   ├── UpdateCustomerUseCase.java        ← UC-04
│   │   │   ├── InactivateCustomerUseCase.java    ← UC-05
│   │   │   └── ValidateCustomerUseCase.java      ← UC-06 / C-REST-001
│   │   └── out/
│   │       ├── CustomerRepositoryPort.java       ← Puerto de persistencia
│   │       └── ProductServicePort.java           ← Puerto C-REST-003
│   │
│   └── validation/                              ← Chain of Responsibility
│       ├── BusinessRule.java                    ← Interfaz base del chain
│       ├── AbstractBusinessRule.java            ← Implementación base (setNext / validate)
│       ├── CustomerValidationChain.java         ← Orquestador: buildCreateChain / buildUpdateChain / buildInactivateChain
│       └── rules/
│           ├── AgeValidationRule.java
│           ├── EmailFormatValidationRule.java
│           ├── NameLengthValidationRule.java
│           ├── ActiveStatusValidationRule.java
│           └── LinkedProductsValidationRule.java
│
├── application/
│   └── usecase/
│       ├── CreateCustomerUseCaseImpl.java
│       ├── GetCustomerByDocumentUseCaseImpl.java
│       ├── UpdateCustomerUseCaseImpl.java
│       ├── InactivateCustomerUseCaseImpl.java
│       └── ValidateCustomerUseCaseImpl.java
│
└── infrastructure/
    ├── adapter/
    │   ├── in/
    │   │   └── rest/
    │   │       ├── CustomerController.java           ← UC-01, UC-02, UC-04, UC-05
    │   │       ├── CustomerValidationController.java ← UC-06 / C-REST-001
    │   │       └── dto/
    │   │           ├── CreateCustomerRequest.java
    │   │           ├── CustomerPatchRequest.java
    │   │           ├── CustomerResponse.java
    │   │           └── CustomerValidationResponse.java
    │   └── out/
    │       ├── persistence/
    │       │   ├── CustomerJpaAdapter.java            ← Implementa CustomerRepositoryPort
    │       │   ├── entity/
    │       │   │   └── CustomerEntity.java            ← Entidad JPA (@Entity)
    │       │   └── repository/
    │       │       └── CustomerJpaRepository.java     ← Spring Data JPA interface
    │       └── client/
    │           └── ProductServiceRestClient.java      ← Implementa ProductServicePort (STUB → real)
    │
    ├── config/
    │   ├── SecurityConfig.java                       ← oauth2ResourceServer().jwt()
    │   └── Resilience4jConfig.java                   ← Circuit Breaker para C-REST-003
    │
    ├── mapper/
    │   └── CustomerMapper.java                       ← MapStruct @Mapper
    │
    └── migration/
        └── (Liquibase changelogs — ver convención en 07-global-decisions.md sección 10)
```

---

## Convención de Liquibase

```
src/main/resources/db/changelog/
  db.changelog-master.yaml
  changes/
    001-create-customers.yaml
    002-add-index-customers-identification.yaml
    003-add-index-customers-email.yaml
```

Cada changelog incluye `rollback` explícito.
