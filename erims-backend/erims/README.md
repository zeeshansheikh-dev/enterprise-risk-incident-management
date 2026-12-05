# ERIMS – Enterprise Risk and Incident Management System (backend)

Spring Boot 3.3 · Java 17 · MySQL 8 · Spring Security + JWT · JPA/Hibernate · Swagger/OpenAPI

## Run
1. Install JDK 17+ and MySQL 8. Start MySQL (the `erims` database is created automatically).
2. Set credentials if yours differ from `root` / `root`:
   `DB_USERNAME`, `DB_PASSWORD` (optional: `DB_URL`, `JWT_SECRET`, `ADMIN_PASSWORD`).
3. `mvn spring-boot:run` (or `./mvnw spring-boot:run` if you add the wrapper).
4. Swagger UI: http://localhost:8080/swagger-ui.html
5. First admin (seeded once): `admin@erims.local` / `Admin@12345` – change it.

Tables are created by Hibernate (`ddl-auto=update`) on first start.

## Try it
```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@erims.local","password":"Admin@12345"}' | jq -r .token)

curl -X POST localhost:8080/api/users -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"username":"meera","email":"meera@erims.local","password":"Manager@123","role":"MANAGER"}'
```
In Swagger, click **Authorize** and paste the token (no `Bearer ` prefix needed there).

## API summary
| Area | Endpoint | Roles |
|---|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/me` | public / any |
| Users | `POST/GET /api/users`, `PATCH /api/users/{id}/active`, `PATCH /api/users/{id}/role` | Admin |
| Directory | `GET /api/directory` (id + username list for pickers) | Manager, Admin |
| Risks | `POST /api/risks`, `PUT /api/risks/{id}/assessment`, `PATCH /api/risks/{id}/status` | Manager, Admin |
| | `GET /api/risks?keyword&level&status&category`, `GET /api/risks/{id}` | any |
| Tasks | `POST /api/tasks` | Manager, Admin |
| | `GET /api/tasks` (employees: own only), `PATCH /api/tasks/{id}/status` (employees: own only) | any |
| Incidents | `POST /api/incidents`, `GET /api/incidents`, `GET /api/incidents/{id}` | any (employees: own) |
| | `PATCH /api/incidents/{id}/investigator` | Manager, Admin |
| | `PATCH /api/incidents/{id}/status` (employees: only if assigned investigator, cannot close) | any |
| Compliance | `GET /api/compliance` / `POST`, `PUT /api/compliance/{id}` | any / Manager, Admin |
| Dashboard | `GET /api/dashboard/summary`, `GET /api/dashboard/heatmap` | any |
| Audit | `GET /api/audit-logs?userId&module&from&to&limit` | Admin |

Admin inherits Manager rights (use-case diagram), so "Manager, Admin" endpoints accept both.

## Decisions where the design documents disagreed
- Risk status: `IDENTIFIED → ASSESSED → MITIGATING → CLOSED` (database design). New risk = IDENTIFIED; first reassessment = ASSESSED; creating a task = MITIGATING.
- Compliance status: `COMPLIANT / NON_COMPLIANT / PENDING_REVIEW`.
- Task priority includes `CRITICAL`; tasks have a required `title`.
- Incidents: added `category`, `linked_risk_id`, `corrective_action` columns (used by the pseudocode). Resolution details = `resolution_notes`.
- Assigning an investigator moves OPEN → INVESTIGATING.
- Audit uses explicit `AuditService.log(...)` calls (not AOP); the affected entity id is written into `details`.
- Users have `username`, `is_active` and a `roles` table, as in the design.
