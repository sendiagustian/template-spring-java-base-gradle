## Project

Spring Boot 4 (Java 25, Gradle Kotlin DSL) template project for JWT-secured REST APIs. Root package: `com.sendistudio.base`. Intended to be copied as the base for new services.

## Commands

```powershell
.\gradlew build                    # Build
.\gradlew test                     # Run all tests (JUnit 5; stdout/stderr shown in test logs)
.\gradlew test --tests "com.sendistudio.base.AppPropertiesTest"   # Single test class
.\gradlew bootRun --args='--spring.profiles.active=local'         # Run (also: runLocal.bat / runDev.bat / runProd.bat)
.\gradlew classes --continuous     # Continuous compile for devtools hot restart (runClases.bat)
```

Profiles: `local` (default fallback, SQLite, port 5050), `dev` (PostgreSQL, port 8080), `prod` (PostgreSQL, port 8000). Docker builds have per-profile files (`Dockerfile-local/-dev/-prod`).

## Architecture

Layout under `src/main/java/com/sendistudio/base`:

- `app/` — framework plumbing: `configs/`, `filters/`, `handlers/` (+ custom exceptions), `properties/`, `annotations/`, `resolvers/`, `utils/`, `helpers/`, `security/`
- `domain/<feature>/` — business features (see `domain/system` as the sample):
  - `_datas/` — domain-local data types:
    - `requests/` — request body / query-param POJOs (validated with `jakarta.validation`)
    - `responses/` — response payload POJOs returned by the service (wrapped in `DataResponse`/`DataPaginationResponse` by the controller)
    - `enums/` — domain-specific enums
    - `models/` — one-to-one table models; keep the table `RowMapper` inside the related model
    - `views/` — query projections and immutable intermediate data that do not represent one table
    - `parsers/` — format translators such as XLSX/JSON parsers and their parser contracts
  - `controllers/` — HTTP layer; delegates entirely to the service, no business logic here
  - `services/` — orchestration and business logic; calls sources for data access
  - `sources/` — query-only data-access layer; PostgreSQL access through the shared `PgsqlQueryUtil`
- `domain/_shared/services/` — services genuinely reused by two or more business domains
- `constants/` — e.g. `ScalarTagConst` (OpenAPI tag names), `ExcludeEndpointConst`
- `data/` — shared/global data types: `models/` (e.g. `UserModel`), `responses/` (`WebResponse`, `DataResponse`, `DataPaginationResponse` envelopes)

### Domain coding flow

Always follow this strict layer order when adding a new feature to `domain/<feature>/`:

```
Controller  →  Service  →  Source
```

1. **Source** (`sources/`) — write SQL / data-access first through `PgsqlQueryUtil`; expose typed methods returning domain `models/`.
2. **Service** (`services/`) — inject the source via `@RequiredArgsConstructor`; implement business rules, validation beyond request shape, decision-making, state transitions, and orchestration; accept `_datas/requests/` as input, return `_datas/responses/` as output.
3. **Controller** (`controllers/`) — inject the service; map HTTP verbs to service calls; wrap results in `WebResponse`/`DataResponse`; annotate with `@Tag(name = ScalarTagConst.X)`.

Data types live in `_datas/` alongside the feature code:

| Type | Package | Purpose |
|------|---------|---------|
| Request POJO | `_datas/requests/` | `@RequestBody` or `@ModelAttribute`; validated with `@Valid` |
| Response POJO | `_datas/responses/` | Returned by service; controller wraps in envelope |
| Enum | `_datas/enums/` | Domain-specific enumerations |
| Model | `_datas/models/` | One database table and its `RowMapper`; internal only |
| View | `_datas/views/` | Joined query projection, parser output, or immutable intermediate value |
| Parser | `_datas/parsers/` | Translates an external format to/from Java domain data |

### Data placement and file suffixes

- Every Java filename must advertise its role: `*Controller.java`, `*Service.java`, `*Source.java`,
  `*Request.java`, `*Response.java`, `*Model.java`, `*View.java`, `*Parser.java`, `*Util.java`, and
  `*Enum.java` for every enum declared under `_datas/enums/`.
- A class in `_datas/models/` must represent a real table. Put its reusable `RowMapper` as a nested
  `Mapper` in that model; do not expose table models directly as API responses.
- Joined results, calculated projections, stored-file metadata, and parser output belong in
  `_datas/views/`, not `_datas/models/`.
- Request bodies and grouped query filters belong in `_datas/requests/`; do not expand controller or
  service signatures into many scalar filter parameters.
- Endpoint-specific output belongs in `_datas/responses/`. Mapping from model/view to API shape is
  performed there or in the service, never in the source.
- Source files contain SQL and direct database operations only. They may build conditional query clauses, choose an allow-listed SQL query variant, and map database rows to domain models/views; they must not contain business rules, validation decisions, state-transition decisions, workflow orchestration, or cross-domain service calls. Keep those decisions in the service, even when they depend on database results. Never declare local `record`, DTO,
  `RowMapper`, response mapping, parser, or business service inside a source.
- Reusable stateless functions used across domains belong in `app/utils/` and must use the `*Util.java`
  suffix. Keep domain-specific helpers near their domain until reuse is real.
- Move a service to `domain/_shared/services/` only after it is required by multiple domains. Shared
  services still use the `*Service.java` suffix; do not create speculative shared abstractions.

### Profile-driven configuration

`application.yaml` imports `src/main/resources/properties/{server,logging,database,scalar}.yaml`. Those files hold `local`/`dev`/`prod` blocks; typed `@ConfigurationProperties` classes in `app/properties/` bind them (registered via `@EnableConfigurationProperties` on `MainApplication`, prefixes `application`, `sendistudio.server`, `database`). `ServerConfig` and `DatabaseConfig` read `env.getActiveProfiles()[0]` and pick the matching block at runtime — port and DataSource are NOT set via standard `server.port`/`spring.datasource.*`. To add config, extend the yaml + its properties class, not `application.yaml` keys.

`DatabaseConfig` builds a Hikari `DataSource` manually. Persistence is plain JDBC (`spring-boot-starter-jdbc`), no JPA.

### PostgreSQL query utility

- Source classes must inject and use `app/utils/PgsqlQueryUtil` for database access.
- Do not inject `NamedParameterJdbcTemplate` (or `JdbcTemplate`) directly into domain sources. That template is an implementation detail owned by `PgsqlQueryUtil`.
- **Named parameters are the only standard.** Every query goes through `:paramName` placeholders bound
  via a `Map<String, ?>` — positional `?` placeholders are not supported by `PgsqlQueryUtil` and must not
  be reintroduced. Queries with no filters use the zero-arg overloads (`queryForList(sql, rowMapper)`,
  `queryForObject(sql, rowMapper)`, `queryForMapList(sql)`) rather than an empty positional call.
- Use `queryForList`/`queryForObject` for reads, `exec` for inserts/updates/deletes, `batchExec`
  (`SqlParameterSource[]` or `Map<String, ?>[]`) for bulk writes, and `queryForPage` for paginated reads —
  its `params` map is merged internally with the `:pgLimit`/`:pgOffset` placeholders it appends.
- Add a reusable operation to `PgsqlQueryUtil` when a source needs a JDBC capability that is not available
  yet; do not duplicate JDBC plumbing inside the source.
- Direct JDBC access is allowed only inside `PgsqlQueryUtil` or when a documented technical limitation
  makes the utility unsuitable.

### Live database access and migrations

- Use the configured `db_pcc` MCP database tools for inspecting or changing the live `db_pcc` database; prefer `execute_sql` for validated SQL execution.
- Read-only database operations such as `SELECT`, schema description, and table listing may be executed directly through MCP without confirmation.
- Before executing any mutating SQL through MCP, including `INSERT`, `UPDATE`, `DELETE`, `ALTER`, `CREATE`, `DROP`, `TRUNCATE`, or data-changing function calls, show the exact SQL, explain its purpose and expected impact, and wait for explicit confirmation. Do not execute additional unstated mutating SQL in the same approval.
- Every live schema change must also be represented in a repository migration. Never leave a database-only DDL change that causes the live schema and migration history to drift.
- Preserve migrations that have already been applied. Represent subsequent schema changes in an additive migration patch unless the user explicitly requests migration consolidation.
- After an approved schema change, verify it with a separate read-only query; this verification may run directly without additional confirmation.

### Procurement database naming

- Use `po_import_*` for every table owned by the PO import lifecycle, including batch/file, raw rows, staging, processing runs, issues, corrections, and source mappings.
- Use `mst_*` only for canonical or provisional master data, `trx_*` for published transactions, `contract_*` for contract data, and `efficiency_*` for derived efficiency analysis.
- Treat `mst_hotel` as the source-system-independent canonical hotel master. Never add a source-system code or name to it.
- Store every external hotel identity in `po_import_source_hotel_mapping`, keyed by the shared `SourceSystemEnum` plus its source code and/or normalized source name. Preserve inactive aliases for audit history.
- Keep schema migrations in `migrations/V*` and manually executed seed data in `migrations/seeders/S*`; seeders must be idempotent and must not be added to the automatic migration sequence.
- Use the shared `SourceSystemEnum` and `MappingOriginEnum` from `data/enums` across PO import, master mapping, and master verification; do not accept free-text source-system or mapping-origin values.
- Persisted or API-facing status/type/action/scope values must be represented by a domain enum in `_datas/enums`; document every enum constant with a short JavaDoc and keep its values aligned with the database `CHECK` constraint.
- Never add a new generic `import_*`, `stg_*`, `raw_*`, `mapping_issue`, or `map_source_*` table outside the `po_import_*` prefix.

### Database engine selection

One engine for the whole project, set once via the top-level `database.engine` in `properties/database.yaml` (`sqlite`/`postgresql`/`mysql`/`oracle`) and shared by all profiles; each profile block only sets `url`/`username`/`password`. It binds to the `DatabaseEngine` enum in `app/properties/` which carries the driver class and pool sizing (SQLite gets pool size 1 — single writer). At build time, `build.gradle.kts` parses `database.yaml` and bundles the matching driver — changing the engine in the yaml is the only step needed (keep the profile URLs' `jdbc:` prefix consistent with it). `-PdbEngines=...` (comma-separated) overrides this for slim builds; Dockerfiles pass `ARG DB_ENGINES` so images carry only their profile's driver. `DatabaseConfig` fails fast at startup if the configured engine's driver is missing from the classpath, and exposes the active `DatabaseEngine` as a bean for engine-specific SQL. To add a new engine: one enum constant + one entry in `supportedDrivers` in `build.gradle.kts`.

### Security

`SecurityConfig` is stateless JWT: `JwtAuthFilter` extracts the `Authorization` header, validates via `JwtTokenUtil.AccessToken`, and populates the SecurityContext; unauthenticated requests hit `JwtAuthenticationEntryPoint`. Public endpoints are whitelisted centrally in `ExcludeEndpointConst` — add new public routes there, not in `SecurityConfig`. Token secrets live under `application.app-vars` in `application.yaml` (jasypt is on the classpath for encrypting them).

### API docs (Scalar)

springdoc + Scalar UI at `/api/docs` (spec at `/v3/api-docs`), configured in `properties/scalar.yaml` and `ScalarConfig`. Controllers tag endpoints with `@Tag(name = ScalarTagConst.X)` — add new tag names to `ScalarTagConst`. Disable in prod via `SCALAR_ENABLED=false`.

### Request-handling conventions

- Constructor injection via Lombok `@RequiredArgsConstructor` (project convention — no `@Autowired` fields).
- Group GET filters in a validated `@ModelAttribute ...Request`; use `@RequestBody ...Request` for JSON
  commands.
- Pagination/sorting controller parameters must use `@PageParams`/`@SortParams`, which are resolved by
  `PageParamsResolver`/`SortParamsResolver` registered in `WebConfig`. Add `@ApiPageParams` and
  `@ApiSortParams` on the endpoint for matching OpenAPI query parameters.
- Pass the resulting `PagingModel` and `SortingModel` unchanged through controller → service → source.
  The source maps only allow-listed API sort names to trusted SQL columns and calls
  `PgsqlQueryUtil.queryForPage`; never concatenate a client-provided column into SQL.
- Apply `@ApiTokenHeader` at controller level when every endpoint requires JWT, or at method level for
  mixed public/secured controllers.
- Errors: throw the custom exceptions in `app/handlers/exceptions/` (`BadRequestException`, `ResourceNotFoundException`, etc.); `GlobalExceptionHandler` maps them to the `WebResponse`-style envelope.
