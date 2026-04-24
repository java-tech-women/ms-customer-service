# 03-application-layer.md

| Component | Description |
|-----------|-------------|
| **Use Cases** | Implementation of all incoming ports. |
| **Logic** | Orchestration of domain rules and repository persistence. |

## Tasks
- [ ] Implement `CreateCustomerUseCaseImpl`.
- [ ] Implement `GetCustomerByDocumentUseCaseImpl`.
- [ ] Implement `UpdateCustomerUseCaseImpl` (PATCH logic).
- [ ] Implement `InactivateCustomerUseCaseImpl` (A -> I with product check).
- [ ] Implement `ValidateCustomerUseCaseImpl` (for inter-service calls).
