# system-customer-service — Spec Index

| Versión | Fecha      | Autor                      | Notas         |
|---------|------------|----------------------------|---------------|
| 2.0.0   | 2026-04-19 | Arquitecto / Líder Técnico | Spec aprobado |

---

## Contexto del Servicio

| Atributo        | Valor                                                           |
|-----------------|-----------------------------------------------------------------|
| Repositorio     | system-customer-service                                        |
| Puerto          | 8082                                                            |
| Base de datos   | customer_db (PostgreSQL independiente)                          |
| Responsabilidad | CRUD completo de clientes con validaciones de dominio estrictas |

## Stack Obligatorio

| Tecnología          | Uso                                                    |
|---------------------|--------------------------------------------------------|
| Java 17 + Spring Boot 3.x | Base del microservicio                         |
| Spring Data JPA + Hibernate | Persistencia                                 |
| PostgreSQL + Liquibase | Schema versionado (prohibido `ddl-auto=create`)    |
| MapStruct           | Mapeo entidad ↔ DTO                                    |
| Spring Security JWT | `oauth2ResourceServer().jwt()` → `KEYCLOAK_JWKS_URI`  |
| Resilience4j        | Circuit Breaker en comunicación con product-service    |
| Lombok `@RequiredArgsConstructor` | Inyección por constructor (prohibido `@Autowired`) |
| JaCoCo              | Cobertura mínima 80%                                   |

---

## Documentos del Spec

| # | Documento | Contenido |
|---|-----------|-----------|
| 01 | [01-decisions.md](01-decisions.md) | Decisiones de diseño D-CS-001 a D-CS-007 |
| 02 | [02-domain-model.md](02-domain-model.md) | Entidad `Customer`, enumeraciones y casos de uso |
| 03 | [03-package-structure.md](03-package-structure.md) | Estructura de paquetes hexagonal |
| 04 | [04-c4-component-diagram.md](04-c4-component-diagram.md) | Diagrama C4 Level 3 — Structurizr DSL |
| 05 | [05-chain-of-responsibility.md](05-chain-of-responsibility.md) | Diagrama de clases Level 4 — Chain of Responsibility |
| 06 | [06-sequence-diagrams.md](06-sequence-diagrams.md) | Diagramas de secuencia Mermaid (happy path + errores) |
| — | [openapi-draft.yaml](openapi-draft.yaml) | Contrato OpenAPI 3.0 — FASE 2 |

---

## Contratos Inter-Servicios

| Contrato   | Rol          | Endpoint                                                  | Contraparte                |
|------------|--------------|-----------------------------------------------------------|----------------------------|
| C-REST-001 | Productor    | `GET /api/v1/customers/{customerId}/validation`           | ms-product-service    |
| C-REST-003 | Consumidor   | `GET /api/v1/products/customers/{customerId}/has-active`  | ms-product-service    |
