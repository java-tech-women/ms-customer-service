# 01-base-configuration.md

| Feature | Description |
|---------|-------------|
| **Project Initializer** | Create Maven `pom.xml` based on Spring Boot 3.3.4. |
| **Dependencies** | Add Web, JPA, Postgres, MapStruct, Lombok, Validation, Liquibase, Resilience4j, Spring Security OAuth2. |
| **OpenAPI Plugin** | Configure `openapi-generator-maven-plugin` to point to `draft/openapi-draft.yaml`. |
| **Project Setup** | Initialize `.gitignore` and `application.yml`. |

## Tasks
- [ ] Create `pom.xml`.
- [ ] Add OpenAPI Generator configuration with alignment to approved specs (A/I status, NIT/CC types).
- [ ] Create base package `com.system.customerservice`.
- [ ] Configure `db.changelog-master.yaml` for Liquibase.
