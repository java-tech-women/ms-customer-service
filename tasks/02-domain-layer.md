# 02-domain-layer.md

| Component | Description |
|-----------|-------------|
| **Domain Models** | `Customer`, `CustomerStatus` (A/I), `IdentificationType` (CC, CE, PA, NIT). |
| **Ports (In)** | `CreateCustomerUseCase`, `GetCustomerByDocumentUseCase`, `UpdateCustomerUseCase`, `InactivateCustomerUseCase`, `ValidateCustomerUseCase`. |
| **Ports (Out)** | `CustomerRepositoryPort`, `ProductServicePort`. |
| **Validation** | Chain of Responsibility for business rules (Age, Email, Name, etc.). |

## Tasks
- [ ] Create domain entities and enums.
- [ ] Implement `BusinessRule` interface and abstract class.
- [ ] Implement concrete rules (Age, EmailFormat, NameLength, etc.).
- [ ] Implement `CustomerValidationChain`.
- [ ] Define Incoming and Outgoing ports.
