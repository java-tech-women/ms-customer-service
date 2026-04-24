# system-customer-service — Chain of Responsibility (Level 4)

| Versión | Fecha      | Autor                      | Notas         |
|---------|------------|----------------------------|---------------|
| 2.0.0   | 2026-04-19 | Arquitecto / Líder Técnico | Spec aprobado |

← [Volver al índice](00-index.md)

---

Diagrama de clases Level 4 del patrón Chain of Responsibility implementado en `domain/validation/`.

```mermaid
classDiagram
    direction TB

    class BusinessRule~T~ {
        <<interface>>
        +validate(entity: T) void
        +setNext(rule: BusinessRule~T~) BusinessRule~T~
    }

    class AbstractBusinessRule~T~ {
        <<abstract>>
        -next: BusinessRule~T~
        +setNext(rule: BusinessRule~T~) BusinessRule~T~
        +validate(entity: T) void
        #doValidate(entity: T) void
    }

    class CustomerValidationChain {
        -ageRule: AgeValidationRule
        -emailRule: EmailFormatValidationRule
        -nameLengthRule: NameLengthValidationRule
        -activeStatusRule: ActiveStatusValidationRule
        -linkedProductsRule: LinkedProductsValidationRule
        +buildCreateChain() BusinessRule~Customer~
        +buildUpdateChain() BusinessRule~Customer~
        +buildInactivateChain() BusinessRule~Customer~
    }

    class AgeValidationRule {
        -MIN_AGE: int = 18
        #doValidate(customer: Customer) void
    }

    class EmailFormatValidationRule {
        -EMAIL_REGEX: Pattern
        #doValidate(customer: Customer) void
    }

    class NameLengthValidationRule {
        -MIN_LENGTH: int = 2
        #doValidate(customer: Customer) void
    }

    class ActiveStatusValidationRule {
        #doValidate(customer: Customer) void
    }

    class LinkedProductsValidationRule {
        -productServicePort: ProductServicePort
        #doValidate(customer: Customer) void
    }

    class ProductServicePort {
        <<interface>>
        +hasActiveProducts(customerId: UUID) boolean
    }

    class BusinessRuleViolationException {
        -field: String
        -message: String
        +BusinessRuleViolationException(field, message)
    }

    class Customer {
        +id: UUID
        +identificationType: IdentificationType
        +identificationNumber: String
        +firstName: String
        +lastName: String
        +email: String
        +birthDate: LocalDate
        +status: CustomerStatus
        +createdAt: LocalDateTime
        +updatedAt: LocalDateTime
    }

    class CustomerStatus {
        <<enumeration>>
        A
        I
    }

    class IdentificationType {
        <<enumeration>>
        CC
        CE
        PA
        NIT
    }

    BusinessRule~T~         <|..  AbstractBusinessRule~T~
    AbstractBusinessRule~T~ <|--  AgeValidationRule
    AbstractBusinessRule~T~ <|--  EmailFormatValidationRule
    AbstractBusinessRule~T~ <|--  NameLengthValidationRule
    AbstractBusinessRule~T~ <|--  ActiveStatusValidationRule
    AbstractBusinessRule~T~ <|--  LinkedProductsValidationRule

    CustomerValidationChain --> AgeValidationRule
    CustomerValidationChain --> EmailFormatValidationRule
    CustomerValidationChain --> NameLengthValidationRule
    CustomerValidationChain --> ActiveStatusValidationRule
    CustomerValidationChain --> LinkedProductsValidationRule
    LinkedProductsValidationRule --> ProductServicePort

    AgeValidationRule            ..> BusinessRuleViolationException : throws
    EmailFormatValidationRule    ..> BusinessRuleViolationException : throws
    NameLengthValidationRule     ..> BusinessRuleViolationException : throws
    ActiveStatusValidationRule   ..> BusinessRuleViolationException : throws
    LinkedProductsValidationRule ..> BusinessRuleViolationException : throws

    Customer --> CustomerStatus
    Customer --> IdentificationType
```

---

## Lógica de ensamblaje de cadenas

```
buildCreateChain():
  ageRule → emailRule → nameLengthRule

buildUpdateChain():
  ageRule → emailRule → nameLengthRule

buildInactivateChain():
  activeStatusRule → linkedProductsRule
```

El método `validate()` en `AbstractBusinessRule` sigue el patrón:
1. Llama `doValidate(entity)` — si falla, lanza `BusinessRuleViolationException` (chain se detiene).
2. Si hay `next`, delega `next.validate(entity)`.
