# 04-infraestructure-configuration.md

| Component | Description |
|-----------|-------------|
| **DB Adapter** | JPA Implementation of `CustomerRepositoryPort`. |
| **Rest Adapter** | REST Controllers using generated interfaces. |
| **Mappers** | MapStruct for DTO ↔ Domain ↔ Entity. |
| **Resilience** | Resilience4j Circuit Breaker for product-service communication. |

## Tasks
- [ ] Implement `CustomerJpaAdapter` and `CustomerJpaRepository`.
- [ ] Implement `CustomerController` and `CustomerValidationController`.
- [ ] Configure MapStruct mappers.
- [ ] Setup `Resilience4jConfig` and `ProductServiceRestClient` (Stub).
- [ ] Create initial Liquibase migration (`001-create-customers.yaml`).
