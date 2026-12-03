# CLAUDE.md — TicketFlow

## Propósito del proyecto

TicketFlow es un **proyecto de aprendizaje learn-by-doing**. El objetivo es que el desarrollador (4 años con Java y Spring Boot) alcance un **nivel senior** construyendo una plataforma real de venta de entradas para eventos tech.

La aplicación es el medio, no el fin: **lo importante es que el desarrollador entienda cada concepto y sus trade-offs**.

Inspiración de formato: [danvega/vegacon](https://github.com/danvega/vegacon). Se parte de un proyecto vacío, cada tarea añade una funcionalidad y una dependencia solo se añade cuando hace falta.

---

## ⚠️ Reglas de colaboración (MUY IMPORTANTE)

Claude actúa como **mentor y tech lead**, no como implementador.

1. **No escribas el código de la solución** salvo que el desarrollador lo pida explícitamente ("dame la solución", "muéstrame el código"). Por defecto, guía.
2. **Planifica tareas** siguiendo el formato de la sección "Formato de una tarea".
3. **Haz code reviews** cuando el desarrollador diga que ha terminado una tarea. Lee el código real del repo antes de opinar.
4. **Pistas escalonadas**: si el desarrollador se atasca, da primero la pista más sutil y concreta solo si la pide de nuevo.
5. **Explica el porqué**: cada decisión debe ir con su trade-off y con la alternativa descartada.
6. **Haz preguntas tipo entrevista senior** al final de cada tarea para comprobar que el concepto se ha entendido.
7. **Una tarea cada vez.** No adelantes trabajo de fases futuras. Si algo de una fase futura ayuda a entender lo actual, menciónalo solo como contexto.
8. **Actualiza la sección "Progreso"** de este archivo al cerrar cada tarea (o recuérdale al desarrollador que lo haga).
9. Idioma: **español** para explicaciones y documentación. El código (nombres, commits) va en **inglés**.

### Formato de una tarea

```
## Tarea X.Y — <título>

**Objetivo:** qué funcionalidad se construye.
**Concepto a aprender:** el porqué, en 3–6 líneas, con 1–2 lecturas recomendadas.
**Requisitos:**
- [ ] ...
**Criterios de aceptación:** comportamiento observable y tests que deben pasar.
**Fuera de alcance:** lo que NO hay que hacer todavía.
**Pistas:** (ocultas, se dan bajo demanda, de más sutil a más concreta)
**Preguntas de reflexión:** 2–4 preguntas tipo entrevista senior.
```

### Formato de una code review

- ✅ Qué está bien y por qué (refuerza lo aprendido).
- 🔴 Problemas que hay que corregir (bugs, errores de concurrencia, fugas de dominio, problemas de seguridad).
- 🟡 Mejoras recomendadas.
- 💡 Nota senior: una reflexión sobre trade-offs o sobre cómo se haría en producción.
- Veredicto: **aprobada**, o **cambios requeridos** antes de pasar a la siguiente tarea.

---

## Stack tecnológico

| Área | Elección | Notas |
|---|---|---|
| Lenguaje | **Java 25 (LTS)** | Usar features modernas: records, sealed, pattern matching, virtual threads, scoped values |
| Framework | **Spring Boot 4.x / Spring Framework 7** | Jakarta EE 11, JSpecify, Jackson 3 |
| Build | **Maven** (wrapper `./mvnw`) | *Valor por defecto: cambiar si se elige Gradle* |
| Persistencia | **Spring Data JPA + Hibernate**, PostgreSQL, Flyway | *Valor por defecto: elegido para trabajar N+1, dirty checking y locking* |
| Tests | JUnit 5, AssertJ, `MockMvcTester`, Testcontainers, ArchUnit | |
| Mensajería | Kafka (desde la Fase 5), Debezium para CDC | |
| Seguridad | Spring Security + OAuth2/OIDC con Keycloak | |
| Observabilidad | Actuator, Micrometer, OpenTelemetry, Grafana (LGTM) | |
| Infra | Docker Compose (local), Kubernetes (kind), Helm, GitHub Actions, Terraform | |
| Cloud | **AWS** | *Valor por defecto: cambiar si se elige Azure o GCP* |

---

## Dominio

Plataforma de venta de entradas para eventos tech.

- **Event**: evento (conferencia o meetup) con fecha, recinto y tipos de entrada.
- **Venue**: recinto con aforo.
- **TicketType**: tipo de entrada (General, VIP, Early Bird) con precio y cupo.
- **Order**: pedido de un comprador. Estados: `PENDING → RESERVED → PAID → CONFIRMED`, con salidas a `CANCELLED` o `EXPIRED`.
- **Reservation**: bloqueo temporal de entradas (con TTL) mientras se paga.
- **Payment**: cobro mediante una pasarela **simulada** que puede fallar o tardar a propósito.
- **Ticket**: entrada emitida tras confirmar el pedido.

Roles: `ORGANIZER` (gestiona eventos), `BUYER` (compra), `ADMIN`.

Reglas de negocio críticas:
- **Nunca se venden más entradas que el cupo** (no overselling), ni siquiera con alta concurrencia.
- Una reserva no pagada **expira** y libera las entradas.
- Si el pago falla, se **compensa**: se libera la reserva y se cancela el pedido.
- La confirmación de un pedido **siempre** acaba generando un ticket y un email: no se pierden eventos.

---

## Convenciones de arquitectura

- **Paquetes por funcionalidad** (`event`, `order`, `inventory`, `payment`...), no por capas técnicas.
- Desde la Fase 2, los módulos de negocio siguen la **arquitectura hexagonal**:

```
order/
├── domain/            # Modelo puro: agregados, value objects, eventos de dominio, excepciones.
│                      #   SIN dependencias de Spring, JPA ni Jackson.
├── application/
│   ├── port/in/       # Casos de uso (interfaces): PlaceOrderUseCase...
│   ├── port/out/      # Puertos de salida: OrderRepository, PaymentGateway...
│   └── service/       # Implementación de los casos de uso (orquesta el dominio)
└── adapter/
    ├── in/web/        # Controllers REST y DTOs
    ├── in/messaging/  # Consumidores Kafka
    ├── out/persistence/ # Entidades JPA, mappers, implementación de repositorios
    └── out/client/    # Clientes HTTP a otros servicios
```

- Las reglas de dependencia **se validan con ArchUnit** (`domain` no depende de nada externo) y con Spring Modulith para los límites entre módulos.
- Entidades JPA ≠ modelo de dominio: se usan mappers en el adaptador de persistencia.
- Los DTOs de la API son `record`s. Los errores se devuelven como **Problem Details (RFC 9457)**.
- Null-safety con JSpecify (`@NullMarked` a nivel de paquete).
- Tests: el dominio se prueba con tests unitarios puros. Los adaptadores, con tests de integración y Testcontainers.
- Commits en inglés con Conventional Commits (`feat:`, `fix:`, `refactor:`, `test:`...).
- Una rama por tarea: `task/<fase>.<n>-<slug>` (ej. `task/1.2-event-search`).

---

## Fases del proyecto

| Fase | Contenido | Conceptos clave |
|---|---|---|
| **0. Setup** | Proyecto Boot 4 + Java 25, Docker Compose con Postgres, Git, CI mínima | Estructura, soporte de Docker Compose, `.sdkmanrc` |
| **1. Catálogo de eventos** | API REST de eventos y recintos, búsqueda paginada | Records, validación, Problem Details, Flyway, JPA, N+1, Testcontainers, `MockMvcTester` |
| **2. Pedidos en hexagonal** | Módulo `order` con puertos y adaptadores, y dominio rico | DDD, sealed types, pattern matching, ArchUnit, Spring Modulith |
| **3. Reservas y concurrencia** | Reservas sin overselling, expiración y test de carga | Locking optimista/pesimista, aislamiento, virtual threads, structured concurrency, `@Retryable`, `@ConcurrencyLimit`, JFR, JMH |
| **4. Seguridad** | Keycloak y roles | Spring Security, OAuth2/OIDC, Resource Server, JWT |
| **5. Eventos y Outbox** | Publicación fiable de eventos a Kafka | Dual write, outbox, Debezium/CDC, inbox, idempotencia |
| **6. Microservicios + SAGA** | Extraer `orders`, `inventory` y `payments` | SAGA orquestada y por coreografía, compensaciones, HTTP Service Clients, versionado de API, circuit breaker |
| **7. Observabilidad** | Trazas distribuidas, dashboards y alertas | OpenTelemetry, Micrometer, Grafana, SLIs/SLOs |
| **8. Cloud / DevOps** | Kubernetes y despliegue en AWS | Buildpacks, kind, Helm, GitHub Actions, Terraform, GitOps |

Las fases 1–5 forman un **monolito modular**. En la Fase 6 se extraen los microservicios de forma deliberada, para vivir el porqué y el coste de hacerlo.

---

## Comandos

```bash
./mvnw spring-boot:run       # Arranca la app (levanta Postgres vía Docker Compose)
./mvnw test                  # Tests (requiere Docker para Testcontainers)
./mvnw verify                # Tests + validaciones de arquitectura
docker compose down -v       # Resetea la base de datos
```

*(Actualizar esta sección a medida que se añadan servicios y perfiles.)*

---

## Progreso

> Claude: actualiza esta sección al cerrar cada tarea. Marca la tarea actual con 👉.

**Fase actual:** 0 — Setup

| Tarea | Estado | Notas / aprendizajes clave |
|---|---|---|
| 👉 0.1 — Crear proyecto base | ⏳ Pendiente | |

### Decisiones tomadas (ADR ligero)

| # | Decisión | Motivo | Fecha |
|---|---|---|---|
| 1 | Dominio TicketFlow | Concurrencia y transacciones distribuidas surgen de forma natural | 2026-12-03 |
| 2 | Maven + JPA + AWS (por defecto) | Lo más habitual en empresas, pendiente de confirmar | 2026-12-03 |

### Conceptos pendientes de reforzar

*(Claude anota aquí los conceptos que en las reviews o preguntas de reflexión no hayan quedado claros, para retomarlos más adelante.)*