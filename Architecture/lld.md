## LLD of the backend (`moneyTracker/`)

The backend is a layered Spring Boot application. Every request goes
controller → service → repository, and data crosses layers only as DTOs or
entities, never as raw JSON or result sets.

### Packages (`com.miser.moneyTracker`)

| Package | Holds | Rules |
|---|---|---|
| `controller` | `@RestController` classes, one per resource | HTTP only: paths, status codes, `@Valid`, `@Operation(operationId = …)`. No business logic and no repository access. Calls one service interface. |
| `service` | Service **interfaces** | The contract a controller (or another service) depends on. Javadoc lives here. |
| `service.impl` | `XServiceImpl implements XService` | All business rules, transactions (`@Transactional`), ownership checks, metrics and logging. |
| `repository` | Spring Data JPA interfaces, and interfaces for hand-written queries | One per aggregate. Every user-owned lookup takes the user id (`findByIdAndUserId`). |
| `repository.impl` | `JdbcClient` implementations of query interfaces | Reporting and analytics SQL that JPA can't express well. Parameters are always bound, never concatenated. |
| `model.entity` | JPA entities | Lombok `@Builder`; never returned from a controller. |
| `model.enums` | Enums stored in the database | |
| `model` | Internal value objects passed between services (e.g. `CategorizationResult`) | Not part of the API. |
| `dto.request` | Request bodies | Lombok `@Data @Builder`, Bean Validation annotations. |
| `dto.response` | Response bodies | Java records with `@Builder`. The record's simple name is the OpenAPI schema name, so renaming one changes the generated web and Flutter clients. |
| `mapper` | `@Component` entity → response mappers | The single place an entity becomes a response; built with the response builder. |
| `rules` | Pure, stateless rule sets (e.g. `CategorizationRules`) | No Spring, no database; unit-tested directly. |
| `parser` | Statement extraction (CSV, XLSX, PDF layouts) | Strategy pattern, see below. |
| `exception` | Exceptions and `GlobalExceptionHandler` | One JSON error shape: `timestamp`, `status`, `message`. |
| `util` | Small static helpers (`PaymentMethods`) | |
| `config` | Spring configuration (security, OpenAPI, error reporting) | |
| `filter` | Servlet filters (request id, client version) | |
| `storage` | `StatementStorage` strategy (local, S3) and the encrypting decorator | |
| `client` | Outbound integrations (`IdentityProviderAdmin` → Keycloak) | Interface plus `client.impl`. |
| `forecast` | Forecasting models behind the `Forecaster` strategy | Pure maths, no Spring. |
| `suggestion.rules` | Savings suggestion rules and `SuggestionEngine` | Each rule has a fixed id. |
| `metrics` | `MiserMetrics`, the only place business metrics are emitted | Low-cardinality tags only. |
| `validation` | Custom constraints such as `@Required` | `@Required` is like `@NotNull`, but it doesn't add the field to the schema's `required` list. |

### Design patterns in use

- **Builder** (Lombok `@Builder`) for entities, request DTOs and response records.
  Mappers and services construct objects only through builders.
- **Strategy**: `StatementExtractor` has one implementation per file type
  (`CsvExtractor`, `XlsxExtractor`, `PdfExtractor`). PDFs then pick a
  `PdfLayout` per issuer (`SliceCreditCardLayout`, `GenericBankLayout`,
  `GenericCreditCardLayout`) via `IssuerDetector`.
- **Decorator**: `EncryptingStatementStorage` wraps the local or S3
  `StatementStorage` and adds AES-256-GCM without either knowing.
- **Rule list / chain of responsibility**: `CategorizationRules` and the
  suggestion rules are ordered lists where the first match wins.
- **Facade**: each service interface is the only entry point to its feature;
  controllers never touch repositories.

### Security rules every layer follows

- The current user comes only from `CurrentUserService` (the JWT `sub`), never
  from a request parameter.
- Every read or write of user data is scoped by user id in the repository
  query. Someone else's id returns 404, not 403, so ids can't be probed.
- Statement passwords are form fields only, used in memory, never logged or
  stored.
- Logs and metrics never contain amounts, descriptions, merchant names, card
  numbers, emails or tokens. Metric tags come from fixed lists.

### API contract

`api/openapi.json` is generated from the controllers and DTOs, and the web
(`npm run gen:api`) and Flutter (`app/tool/generate_api.sh`) clients are
generated from it. A refactor must leave it unchanged: keep controller class
names (they become tags), DTO names (schema names), field names and order, and
pin every `operationId` with `@Operation`.

### Language

The application is Java only. Kotlin is used just for some tests in
`src/test/kotlin`; new code, including new tests, is Java.
