# system-customer-service — Decisiones de Diseño

| Versión | Fecha      | Autor                      | Notas         |
|---------|------------|----------------------------|---------------|
| 2.0.0   | 2026-04-19 | Arquitecto / Líder Técnico | Spec aprobado |

← [Volver al índice](00-index.md)

---

## D-CS-001 — Consulta de clientes solo por tipo y número de documento (sin paginación)

**Decisión:**
`GET /api/v1/customers` acepta únicamente `identificationType` + `identificationNumber` como parámetros de búsqueda requeridos. Retorna un único `CustomerResponse`. No se implementa paginación ni filtros adicionales.

**Justificación:**
El caso de uso real es recuperar un cliente específico para operar sobre él. La identidad de negocio es el documento, no el UUID interno. Una búsqueda general paginada agrega complejidad sin valor para los consumidores actuales identificados.

**Alternativas consideradas:**
- Paginación con `page/size/sort`: descartada por sobre-ingeniería para el alcance del proyecto.
- Filtros por email o nombre: descartados; la identidad de negocio es el documento.
- Endpoint `/search` separado: descartado por duplicidad funcional.

**Consecuencias:**
El sistema no soporta búsquedas masivas desde este endpoint. Si se requiere en el futuro, se diseñará un endpoint dedicado con paginación bajo `/api/v2/customers`.

---

## D-CS-002 — Solo PATCH para actualización — `identificationType` e `identificationNumber` son inmutables

**Decisión:**
La actualización de clientes se realiza exclusivamente con `PATCH`. Los campos `identificationType` e `identificationNumber` son inmutables una vez creado el cliente. `PUT` no se implementa.

**Justificación:**
El documento de identidad es el identificador de negocio del cliente en el sistema financiero. Permitir su modificación rompería la trazabilidad de productos y transacciones asociadas.

**Alternativas consideradas:**
- `PUT` (reemplazo completo): descartado porque forzaría al cliente a reenviar campos inmutables, generando riesgo de modificación accidental.
- Permitir cambio de documento con validación de unicidad: descartado por riesgo de integridad referencial con servicios downstream.

**Consecuencias:**
Si un cliente requiere corrección de documento, se deberá crear un nuevo registro. Se deberá definir un proceso de negocio para migrar productos asociados (fuera del alcance de este servicio).

---

## D-CS-003 — UC-03 (consulta por ID) no se implementa

**Decisión:**
No se expone `GET /api/v1/customers/{customerId}`. La consulta se realiza únicamente mediante documento (D-CS-001).

**Justificación:**
El UUID es un identificador técnico interno. Los consumidores externos conocen el documento del cliente, no su UUID. El único consumidor que usa el UUID es `ms-product-service` via C-REST-001, que tiene su propio endpoint dedicado de validación.

**Alternativas consideradas:**
- Exponer ambos endpoints (por ID y por documento): descartado por YAGNI — no hay caso de uso identificado.

**Consecuencias:**
Si un servicio externo requiere consulta por UUID en el futuro, se deberá agregar el endpoint en `/api/v2/customers/{customerId}` con aprobación del arquitecto.

---

## D-CS-004 — UC-04 (PATCH) valida también la edad del cliente

**Decisión:**
`UpdateCustomerUseCase` ejecuta la cadena completa: `AgeValidationRule` → `EmailFormatValidationRule` → `NameLengthValidationRule`, incluso cuando no se actualiza `birthDate`.

**Justificación:**
`birthDate` es un campo mutable (puede corregirse por error de captura). Si el PATCH permitiera guardar una fecha que indique minoría de edad, se violaría la regla de negocio central en un cliente ya existente.

**Alternativas consideradas:**
- Validar edad solo en creación: descartado porque deja abierta una vía de corrupción de datos.
- Hacer `birthDate` inmutable: descartado porque es un dato susceptible a corrección legítima.

**Consecuencias:**
Cualquier PATCH que incluya `birthDate` con valor que indique minoría de edad retornará `422 Unprocessable Entity`. La cadena de validación de UC-04 es idéntica a UC-01.

---

## D-CS-005 — UC-05 gestiona el estado del cliente (inactivación lógica, no eliminación física)

**Decisión:**
UC-05 realiza una inactivación lógica (`status: A → I`). No existe eliminación física de registros. La operación valida que el cliente esté activo (`status = A`) antes de inactivar y que no tenga productos activos (C-REST-003). La reactivación no está soportada en esta versión.

**Justificación:**
En un sistema financiero la eliminación física de clientes es inviable por trazabilidad regulatoria. Inactivar un cliente ya inactivo es una operación sin sentido que debe rechazarse explícitamente.

**Alternativas consideradas:**
- `DELETE` físico: descartado por normativa financiera y pérdida de trazabilidad.
- Estado `DELETED` adicional: descartado — con dos estados (A/I) es suficiente para el ciclo de vida actual.
- Reactivación en el mismo endpoint: fuera del alcance de esta versión.

**Consecuencias:**
Los registros inactivos permanecen en `customer_db`. Consultas deben filtrar por `status = A` donde aplique. La reactivación se diseñará en una iteración futura si el negocio lo requiere.

---

## D-CS-006 — UC-04 no modifica el campo `status`

**Decisión:**
El campo `status` está excluido explícitamente del `CustomerPatchRequest`. La gestión de estado es responsabilidad exclusiva de UC-05.

**Justificación:**
Separar las responsabilidades de actualización de datos y cambio de estado evita efectos secundarios inadvertidos (p.ej., reactivar un cliente accidentalmente via PATCH de nombre).

**Alternativas consideradas:**
- Incluir `status` en PATCH con validaciones adicionales: descartado por acoplamiento de responsabilidades.

**Consecuencias:**
Cualquier intento de enviar `status` en el body del PATCH será ignorado (campo no mapeado en el DTO). Documentado en el contrato OpenAPI.

---

## D-CS-007 — C-REST-003: Customer Service consulta productos activos a Product Service

**Decisión:**
`InactivateCustomerUseCase` (UC-05) consulta `ms-product-service` via C-REST-003 antes de inactivar un cliente. La implementación real (`ProductServiceRestClient`) usa un **stub** hasta que `ms-product-service` esté construido. Si el Circuit Breaker está abierto, UC-05 falla con `503 Service Unavailable` (política conservadora: no inactivar si no se puede verificar).

**Justificación:**
La regla de negocio exige garantizar integridad: no se puede inactivar un cliente con productos vigentes. La verificación debe ser síncrona para dar feedback inmediato.

**Alternativas consideradas:**
- Flag local `hasProducts` en `customer_db`: descartado — dato duplicado que se desincroniza.
- Evento asíncrono de verificación: descartado — no permite respuesta inmediata al cliente de la API.

**Consecuencias:**
Introduce dependencia de disponibilidad hacia `ms-product-service`. Mitigado con Resilience4j Circuit Breaker. El contrato C-REST-003 fue agregado a `08-contracts-index.md` (**aprobado**).

**Contrato C-REST-003:**

| Campo     | Valor                                                              |
|-----------|--------------------------------------------------------------------|
| Consumer  | `system-customer-service`                                         |
| Producer  | `ms-product-service`                                          |
| Endpoint  | `GET /api/v1/products/customers/{customerId}/has-active`           |
| Respuesta | `{ "customerId": "uuid", "hasActiveProducts": boolean }`           |
