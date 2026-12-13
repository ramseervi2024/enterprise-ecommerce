# Enterprise Multi-Vendor E-Commerce & Order Management System

## Full Technical Build Specification --- Thymeleaf UI + Spring Boot + MySQL + Swagger

**Project type:** Server-rendered web application + REST API\
**Learning objective:** Master advanced MySQL, relational database
design, complex SQL, Java 21, Spring Boot business logic, and API
development through one realistic enterprise-style project.

> **Build rule:** Complete the project in exactly three major steps, in
> order. Each step has smaller milestones. Do not skip ahead or generate
> the entire application in one response. Finish, run, test, and verify
> each step before moving to the next.

------------------------------------------------------------------------

# 0. Project vision

Build a multi-vendor e-commerce platform. Customers can browse products,
manage addresses, use a cart, place orders, pay through a simulated
payment provider, track shipments, request returns, and receive refunds.
Vendors manage their catalog and view sales. Admins manage customers,
vendors, products, categories, warehouses, inventory, employees, and
reports.

The project must be a real working application, not only a collection of
CRUD screens.

## Two interfaces are mandatory

1.  **Thymeleaf web UI:** Human-friendly pages rendered by Spring MVC.
    Users interact with HTML forms, tables, search pages, dashboards,
    and order flows.
2.  **Swagger UI:** Interactive REST API documentation where the learner
    can inspect endpoints, enter request JSON, execute APIs, and view
    live responses.

Both interfaces must use the same Spring Boot services and business
rules. Do not duplicate business logic in controllers or in JavaScript.

## Core technology stack

  -----------------------------------------------------------------------
  Layer                               Technology
  ----------------------------------- -----------------------------------
  Language                            Java 21

  Backend framework                   Spring Boot 3.x

  Build                               Maven

  Database                            MySQL 8.x

  ORM                                 Spring Data JPA + Hibernate

  Database migration                  Flyway

  Server-rendered UI                  Thymeleaf + Spring MVC

  Styling                             Bootstrap 5

  API                                 Spring Web REST

  API documentation                   Springdoc OpenAPI + Swagger UI

  Validation                          Jakarta Bean Validation

  Mapping                             Explicit mapper classes initially;
                                      MapStruct optional later

  Testing                             JUnit 5, Mockito, Spring Boot Test

  Database integration tests          Testcontainers with MySQL where
                                      practical

  API testing                         Swagger UI + Postman collection

  Containerization                    Docker Compose

  Logging                             SLF4J + Logback
  -----------------------------------------------------------------------

Use mutually compatible stable versions and pin them in `pom.xml`.
Explain any version choice. Do not introduce microservices; this is a
modular monolith for learning relational data and business logic.

------------------------------------------------------------------------

# 1. Database and business scope

Target approximately 40--45 related tables. The AI may add essential
tables but must explain any changes.

## Module A --- Customer

-   `customers`
-   `customer_addresses`
-   `customer_profiles`
-   `customer_groups`
-   `customer_group_members`

## Module B --- Catalog

-   `products`
-   `categories`
-   `product_categories`
-   `brands`
-   `product_variants`
-   `product_attributes`
-   `product_attribute_values`
-   `product_reviews`

## Module C --- Vendor

-   `vendors`
-   `vendor_products`
-   `vendor_payments`
-   `vendor_ratings`

## Module D --- Cart, orders, promotions

-   `carts`
-   `cart_items`
-   `orders`
-   `order_items`
-   `order_status_history`
-   `coupons`
-   `coupon_usage`

## Module E --- Payments and finance

-   `payments`
-   `payment_transactions`
-   `refunds`
-   `invoices`

## Module F --- Warehouse and inventory

-   `warehouses`
-   `inventory`
-   `stock_movements`
-   `purchase_orders`
-   `purchase_order_items`

## Module G --- Delivery and returns

-   `shipments`
-   `shipment_items`
-   `shipment_status_history`
-   `delivery_partners`
-   `returns`
-   `return_items`

## Module H --- Administration and security

-   `employees`
-   `departments`
-   `roles`
-   `permissions`
-   `user_roles`

## Database design requirements

For every table document:

-   Business purpose.
-   Columns and MySQL data types.
-   Primary key and foreign keys.
-   Nullability, unique constraints, defaults, and check constraints.
-   Indexes and why each index is needed.
-   Relationships and cardinality.
-   Example rows and realistic seed data.

Use `DECIMAL` for money, never `FLOAT` or `DOUBLE`. Use suitable
timestamp types and document timezone handling. Index foreign keys and
frequently filtered columns appropriately. Avoid adding indexes blindly.

Provide: - Mermaid ER diagram. - Relationship matrix. - Data
dictionary. - Flyway migration scripts in dependency-safe order. - Seed
data with at least 100 customers, 20 vendors, 200 products, multiple
warehouses, and enough orders/order items for reports. - Valid
foreign-key references; no orphan records. - Explanation of
normalization and deliberate denormalization, if any.

------------------------------------------------------------------------

# 2. Required application architecture

Use a modular monolith with clear feature boundaries. A suitable package
structure:

``` text
src/main/java/com/example/ecommerce/
├── EcommerceApplication.java
├── config/
├── common/
│   ├── exception/
│   ├── response/
│   └── util/
├── customer/
│   ├── controller/
│   ├── api/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   └── mapper/
├── catalog/
├── vendor/
├── cart/
├── order/
├── payment/
├── inventory/
├── shipping/
├── returns/
├── reporting/
└── security/
```

Each feature module should contain only the layers it needs. Do not
create empty classes for every module at the beginning.

## Separate web and REST controllers

Use separate controller classes for Thymeleaf and REST endpoints.

Example:

``` text
customer/
├── controller/
│   ├── CustomerPageController.java   # returns Thymeleaf view names
│   └── CustomerApiController.java    # returns JSON / ResponseEntity
├── service/
├── repository/
├── entity/
└── dto/
```

The page controller and API controller must call the same service layer.
They must not contain duplicate business logic.

## Request flow

**Thymeleaf flow**

``` text
Browser
  -> Spring MVC Page Controller
  -> Service
  -> Repository
  -> MySQL
  -> Service
  -> Model
  -> Thymeleaf HTML
  -> Browser
```

**REST API flow**

``` text
Swagger UI / Postman / API Client
  -> REST API Controller
  -> Request DTO validation
  -> Service
  -> Repository
  -> MySQL
  -> Response DTO
  -> JSON response
```

## Coding rules

-   Controllers remain thin.
-   Business rules belong in services.
-   Repositories handle persistence and query execution.
-   Use request and response DTOs; never expose JPA entities directly.
-   Use `@Valid` and Jakarta validation annotations.
-   Use `@RestControllerAdvice` for consistent REST errors.
-   Use a separate MVC exception-handling strategy for Thymeleaf pages.
-   Use `@Transactional` at appropriate service boundaries.
-   Use pagination and sorting for large lists.
-   Avoid unnecessary eager relationships and bidirectional mappings.
-   Explain lazy loading, N+1 queries, fetch joins, projections, and
    entity graphs.
-   Use JPQL for suitable entity-oriented queries and native SQL /
    JdbcTemplate for complex reporting where appropriate.
-   Do not place SQL business reporting logic in controllers.
-   Do not create one giant service class.
-   Never trust prices, totals, discounts, stock quantities, or customer
    IDs sent by the browser without server-side validation and
    authorization.

------------------------------------------------------------------------

# 3. Thymeleaf UI requirements

Create a clean, responsive Bootstrap 5 admin/customer interface. It does
not need to imitate a specific commercial website, but it must be usable
and consistent.

## Shared UI

-   Base layout with header, sidebar, footer, and content area.
-   Navigation links by module.
-   Flash messages for success and failure.
-   Form validation messages.
-   Confirmation pages for destructive actions.
-   Empty states and pagination.
-   Responsive tables and forms.
-   Reusable Thymeleaf fragments for navigation, alerts, pagination, and
    form fields.

## Required pages

### Public/customer pages

-   Home page with product categories and featured products.
-   Product listing with search, category filter, price filter, sorting,
    and pagination.
-   Product detail page with variants and reviews.
-   Customer registration and login.
-   Customer profile.
-   Address list and address form.
-   Shopping cart.
-   Checkout and order confirmation.
-   Customer order history.
-   Order detail and shipment tracking.
-   Return request page.

### Admin pages

-   Admin dashboard.
-   Customer list and detail.
-   Vendor list and detail.
-   Product list, create, edit, and detail.
-   Category and brand management.
-   Warehouse management.
-   Inventory list and stock movement history.
-   Order list and order detail.
-   Payment and refund list.
-   Shipment tracking.
-   Return approval workflow.
-   Employee, role, and permission management.
-   Analytics and reports.

### Vendor pages

-   Vendor dashboard.
-   Vendor product management.
-   Vendor orders/order items.
-   Vendor sales summary and payout view.

Implement pages progressively. Do not build all screens before the
underlying service and database functionality exists.

## Thymeleaf implementation rules

-   Store templates under `src/main/resources/templates/`.
-   Store CSS and JavaScript under `src/main/resources/static/`.
-   Use `th:action`, `th:object`, `th:field`, `th:each`, `th:if`, and
    `th:errors` appropriately.
-   Use POST/Redirect/GET after successful form submissions.
-   Use CSRF protection for form submissions when Spring Security is
    enabled.
-   Never place database credentials or secrets in templates or
    JavaScript.
-   Use server-side validation even when browser validation exists.

------------------------------------------------------------------------

# 4. Swagger and REST API requirements

Swagger is mandatory and must be available independently of the
Thymeleaf UI.

Use Springdoc OpenAPI compatible with the selected Spring Boot version.
Configure Swagger UI and OpenAPI metadata.

Expected local URL (verify the actual configured path): -
`http://localhost:8080/swagger-ui/index.html` - OpenAPI JSON:
`http://localhost:8080/v3/api-docs`

Add clear tags and descriptions by module. Document request DTOs,
response DTOs, validation constraints, status codes, and error
responses.

## Required REST API groups

  ---------------------------------------------------------------------------
  Module                              Example endpoints
  ----------------------------------- ---------------------------------------
  Customers                           `POST /api/customers`,
                                      `GET /api/customers`,
                                      `GET /api/customers/{id}`,
                                      `PUT /api/customers/{id}`

  Addresses                           `POST /api/customers/{id}/addresses`,
                                      `GET /api/customers/{id}/addresses`

  Vendors                             `POST /api/vendors`,
                                      `GET /api/vendors`,
                                      `GET /api/vendors/{id}`

  Products                            `POST /api/products`,
                                      `GET /api/products`,
                                      `GET /api/products/{id}`,
                                      `PUT /api/products/{id}`

  Categories                          `POST /api/categories`,
                                      `GET /api/categories`

  Cart                                `GET /api/cart`,
                                      `POST /api/cart/items`,
                                      `PUT /api/cart/items/{id}`,
                                      `DELETE /api/cart/items/{id}`

  Orders                              `POST /api/orders`, `GET /api/orders`,
                                      `GET /api/orders/{id}`,
                                      `GET /api/customers/{id}/orders`

  Payments                            `POST /api/orders/{id}/payments`,
                                      `GET /api/payments/{id}`

  Inventory                           `GET /api/inventory`,
                                      `POST /api/inventory/adjustments`

  Shipments                           `GET /api/orders/{id}/shipments`,
                                      `GET /api/shipments/{id}`

  Returns                             `POST /api/orders/{id}/returns`,
                                      `GET /api/returns/{id}`

  Reports                             `GET /api/reports/sales`,
                                      `GET /api/reports/top-products`,
                                      `GET /api/reports/vendor-revenue`
  ---------------------------------------------------------------------------

These are illustrative endpoint contracts. Finalize request/response
shapes from the actual business model.

## Swagger acceptance checklist

-   Swagger UI loads locally.
-   Every implemented REST endpoint appears with a useful summary and
    tag.
-   Request bodies show example JSON.
-   DTO validation is visible and enforced.
-   Execute works against the running application.
-   Successful and failed responses are documented.
-   Complex report endpoints can be tested from Swagger.
-   If authentication is added, configure an appropriate OpenAPI
    security scheme and explain how to authorize in Swagger UI.
-   Swagger must not be confused with the Thymeleaf UI: it is an API
    testing/documentation interface, not the customer/admin website.

Create a Postman collection as an additional option, but Swagger UI
remains required.

------------------------------------------------------------------------

# 5. Database connection configuration

Use environment-variable-based configuration. Do not commit real
credentials to Git.

The learner supplied this local connection pattern:

``` properties
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/ecommerce-lerningproject?createDatabaseIfNotExist=true}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:}
```

The database name above preserves the learner's supplied spelling
`ecommerce-lerningproject`. Explain that it can be renamed consistently
if the intended spelling is `ecommerce-learningproject`.

**Important:** Set the local password in an environment variable or an
untracked local configuration file. Do not put the actual password in
source control, documentation examples, screenshots, or generated code.
The empty default means the app will require the environment variable if
the MySQL account has a password.

Also configure and explain:

``` properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.flyway.enabled=true
```

Use Flyway to manage schema changes. Do not use `ddl-auto=update` as the
project's schema-management strategy. Explain that
`createDatabaseIfNotExist=true` can create the schema database but does
not replace migrations or create all tables by itself.

Provide platform-specific setup instructions.

### macOS example

``` bash
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/ecommerce-lerningproject?createDatabaseIfNotExist=true'
export SPRING_DATASOURCE_USERNAME='root'
export SPRING_DATASOURCE_PASSWORD='YOUR_LOCAL_MYSQL_PASSWORD'
```

### Windows PowerShell example

``` powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/ecommerce-lerningproject?createDatabaseIfNotExist=true"
$env:SPRING_DATASOURCE_USERNAME = "root"
$env:SPRING_DATASOURCE_PASSWORD = "YOUR_LOCAL_MYSQL_PASSWORD"
```

Do not print or request the real password in generated logs. Add
`.env.example` with placeholders only and ensure `.env` is ignored by
Git.

------------------------------------------------------------------------

# 6. Core business workflows

Implement these as service-layer use cases with clear transaction
boundaries.

## Workflow A --- Customer registration

1.  Validate input.
2.  Check unique email/phone.
3.  Create customer and profile.
4.  Add addresses if provided.
5.  Return response DTO.
6.  Test duplicate and invalid inputs.

## Workflow B --- Product catalog

1.  Create product and vendor association.
2.  Assign brand and categories.
3.  Create variants and attributes.
4.  Search, filter, sort, and paginate.
5.  Return product DTOs without exposing entity internals.

## Workflow C --- Cart

1.  Add product variant and quantity.
2.  Validate product and variant availability.
3.  Update or remove items.
4.  Recalculate totals on the server.
5.  Handle stale price or unavailable product cases.

## Workflow D --- Place order

1.  Validate customer and delivery address.
2.  Load current product/variant prices from the database.
3.  Validate coupon rules.
4.  Validate stock availability.
5.  Reserve stock safely.
6.  Create order and order items.
7.  Create a payment record or mock payment intent.
8.  Write order status history.
9.  Commit only when the required operations succeed.

Use `@Transactional`, suitable locking, and idempotency. Explain exactly
what rolls back on failure. Never store card numbers or sensitive
payment credentials. Use a simulated payment provider for this learning
project.

## Workflow E --- Payment

-   Simulate success and failure.
-   Store payment attempts and transaction references.
-   Prevent duplicate processing with an idempotency key.
-   Keep payment and order statuses consistent.

## Workflow F --- Inventory

-   Receive stock from purchase orders.
-   Record stock movements.
-   Reserve, release, and deduct stock.
-   Prevent overselling when two customers attempt to buy the last unit.
-   Demonstrate optimistic and pessimistic locking and explain the
    trade-offs.

## Workflow G --- Shipping

-   Create shipments and shipment items.
-   Assign delivery partner.
-   Track status history.
-   Support split shipments across vendors or warehouses.

## Workflow H --- Returns and refunds

-   Validate return window and eligibility.
-   Create return and return items.
-   Record inspection outcome.
-   Update stock only according to the return policy.
-   Create refund records.
-   Reconcile payment and refund totals.

## Workflow I --- Analytics

Implement complex SQL-backed reports for: - Daily/monthly/annual
revenue. - Net revenue after refunds. - Top products and categories. -
Vendor revenue ranking. - Customer lifetime value. - Repeat customers. -
Low stock and pending demand. - Payment/refund reconciliation. - Return
rate. - Warehouse inventory valuation.

Use DTO projections and native SQL/CTEs/window functions where suitable.

------------------------------------------------------------------------

# 7. Advanced MySQL mastery requirements

Create `database/sql-practice/` with at least 100 exercises and verified
solutions.

Organize as:

``` text
database/sql-practice/
├── 01-joins/
├── 02-aggregations/
├── 03-subqueries/
├── 04-cte-recursive-cte/
├── 05-window-functions/
├── 06-business-reports/
└── 07-performance-transactions/
```

Each exercise must include: - Business question. - Tables used. - SQL
concept. - Complete MySQL 8 query. - Expected output columns and
representative output. - Step-by-step explanation. - Common mistakes and
duplicate-row/NULL considerations.

Required topics: - INNER, LEFT, RIGHT, CROSS, and self joins. -
Multi-table joins across 3--10 tables. - Many-to-many junction-table
joins. - GROUP BY, HAVING, conditional aggregation. - Scalar, multi-row,
and correlated subqueries. - EXISTS and NOT EXISTS. - UNION and UNION
ALL. - CTEs and recursive CTEs. - ROW_NUMBER, RANK, DENSE_RANK, LAG,
LEAD. - Running totals and moving averages. - Top N per group. -
Month-over-month growth. - EXPLAIN and EXPLAIN ANALYZE. - Composite and
covering indexes. - Sargable queries. - Pagination and N+1 query
prevention. - Transactions, isolation levels, locking, deadlocks, and
retry strategies.

Do not claim a query is verified unless it has been run against the
project's MySQL schema and seed data. Avoid inflated counts caused by
joining multiple one-to-many relationships. Explain how to aggregate
child tables before joining when needed.

------------------------------------------------------------------------

# 8. The exact three-step development plan

## STEP 1 --- Database foundation + SQL mastery + Spring Boot skeleton

**Goal:** Build and verify the relational database before implementing
business workflows or the full UI.

### Milestones

1.  Confirm business requirements and assumptions.
2.  Create module list and full ER diagram.
3.  Design all tables, columns, keys, constraints, and indexes.
4.  Review relationship cardinalities and normalization.
5.  Create Spring Boot Maven project with Java 21.
6.  Add MySQL driver, Spring Data JPA, Flyway, Thymeleaf, Spring Web,
    Validation, and Springdoc dependencies.
7.  Configure datasource using environment variables.
8.  Create Flyway migrations in correct order.
9.  Add realistic seed data.
10. Verify schema, foreign keys, indexes, and seed data in MySQL.
11. Create a basic Thymeleaf home/admin shell.
12. Create a health endpoint and one sample REST endpoint.
13. Configure Swagger UI and verify it can execute the sample API.
14. Create and verify the first SQL practice exercises.

### Required deliverables

-   Runnable Maven project.
-   MySQL schema with migrations.
-   Seed data.
-   ER diagram and data dictionary.
-   SQL exercises folder started.
-   Thymeleaf layout shell.
-   Swagger UI working.
-   README with exact setup/run commands.

### Step 1 acceptance test

Do not proceed until: - Application starts successfully. - Flyway
creates all Step 1 tables. - Seed data loads without foreign-key
errors. - MySQL queries run successfully. - Thymeleaf home page
renders. - Swagger UI opens and a sample REST endpoint executes. - Tests
pass.

**Do not build the complete order/payment workflow in Step 1.**

## STEP 2 --- Core modules + full Thymeleaf UI + REST APIs

**Goal:** Implement the main business features end-to-end using the same
service layer for pages and APIs.

### Recommended implementation order

1.  Customer and address management.
2.  Vendor management.
3.  Product, category, brand, and variant management.
4.  Product search/filter/pagination.
5.  Cart and cart items.
6.  Coupon validation.
7.  Order creation and order history.
8.  Payment simulation.
9.  Inventory and stock movement.
10. Admin and vendor dashboards.
11. Thymeleaf forms, tables, validation, and navigation for each
    completed module.
12. REST APIs and Swagger documentation for each completed module.

For every module, follow this exact mini-cycle:

``` text
Business requirement
  -> Database tables and relationships
  -> Entity mapping
  -> Request/response DTOs
  -> Repository
  -> Service and business rules
  -> REST controller
  -> Thymeleaf page controller
  -> Thymeleaf templates
  -> Swagger testing
  -> Unit and integration tests
```

### Step 2 acceptance test

-   Customer can register and manage addresses.
-   Admin can manage vendors and products.
-   Customer can search products and manage cart.
-   Customer can place a basic order.
-   Order history is visible in Thymeleaf.
-   Equivalent REST endpoints work in Swagger UI.
-   DTO validation and error responses work.
-   No business logic is duplicated between page and API controllers.
-   Automated tests pass.

## STEP 3 --- Advanced enterprise workflows + advanced SQL + optimization + production readiness

**Goal:** Turn the working application into an advanced backend
engineering project.

### Milestones

1.  Transaction-safe order placement.
2.  Payment idempotency and reconciliation.
3.  Inventory reservation and concurrent purchase handling.
4.  Optimistic and pessimistic locking demonstrations.
5.  Split shipments and delivery status history.
6.  Return and refund workflows.
7.  Vendor payouts and financial reports.
8.  Advanced SQL reports using multi-table joins, subqueries, CTEs, and
    window functions.
9.  Complete 100+ verified SQL practice exercises.
10. EXPLAIN/EXPLAIN ANALYZE and index tuning.
11. Fix N+1 queries and test pagination performance.
12. Add role-based authorization for customer, vendor, and admin.
13. Add robust logging and error handling.
14. Add Docker Compose for app and MySQL.
15. Add integration, rollback, and concurrency tests.
16. Complete API documentation and Postman collection.
17. Write setup, architecture, troubleshooting, and learning
    documentation.

### Step 3 acceptance test

-   Order workflow is consistent under failure.
-   Concurrent inventory requests do not oversell.
-   Payment/refund reconciliation works.
-   Complex analytics return correct values.
-   SQL exercises run against MySQL 8.
-   Query plans and optimization decisions are documented.
-   Role-based access is enforced.
-   Swagger works with the configured security scheme.
-   Thymeleaf pages work for each authorized role.
-   Docker-based setup works from a clean checkout.
-   README allows another developer to run the project.

------------------------------------------------------------------------

# 9. Testing strategy

Use multiple testing levels:

1.  **Unit tests:** Service business rules using JUnit and Mockito.
2.  **Repository tests:** JPQL and native SQL queries.
3.  **Integration tests:** Spring Boot + MySQL Testcontainers where
    practical.
4.  **MVC tests:** Thymeleaf controller and rendered view behavior.
5.  **REST tests:** MockMvc or integration tests; also verify manually
    through Swagger UI.
6.  **Transaction tests:** Verify rollback when an operation fails.
7.  **Concurrency tests:** Two requests competing for the last inventory
    unit.
8.  **Validation tests:** Duplicate email, invalid quantity, missing
    address, invalid coupon.
9.  **Security tests:** Role and ownership checks.

Do not rely only on H2 for MySQL-specific SQL, CTEs, window functions,
locking, or query-plan behavior. Run those against MySQL 8.

------------------------------------------------------------------------

# 10. Required repository layout

``` text
enterprise-ecommerce/
├── README.md
├── PROJECT-PLAN.md
├── DATABASE-DESIGN.md
├── ER-DIAGRAM.md
├── DATA-DICTIONARY.md
├── API-DOCUMENTATION.md
├── SQL-MASTERY-ROADMAP.md
├── docker-compose.yml
├── .env.example
├── .gitignore
├── pom.xml
├── database/
│   ├── migrations/
│   ├── seed/
│   └── sql-practice/
│       ├── 01-joins/
│       ├── 02-aggregations/
│       ├── 03-subqueries/
│       ├── 04-cte-recursive-cte/
│       ├── 05-window-functions/
│       ├── 06-business-reports/
│       └── 07-performance-transactions/
├── postman/
├── docs/
└── src/
    ├── main/
    │   ├── java/com/example/ecommerce/
    │   └── resources/
    │       ├── application.properties
    │       ├── db/migration/
    │       ├── templates/
    │       └── static/
    └── test/
```

Flyway scripts should live in Spring Boot's configured migration
location, normally `src/main/resources/db/migration/`. The
`database/migrations/` folder may hold exported/reference SQL only if it
does not create a second conflicting source of truth. Explain the chosen
arrangement.

------------------------------------------------------------------------

# 11. AI teaching instructions

The learner wants to become capable of designing and debugging real
backend systems, not merely copy generated code.

Follow these rules:

1.  Explain in natural Hinglish. Keep Java, SQL, Spring, and database
    terms in English.
2.  Work on one milestone at a time.
3.  At the start of each milestone, state its goal and prerequisites.
4.  List exact files to create or modify.
5.  Provide complete code for each file being implemented; do not use
    unexplained placeholders.
6.  Explain why each dependency is needed.
7.  Explain every table relationship and entity mapping.
8.  Explain SQL JOINs row by row using small sample data.
9.  Explain how Spring MVC, Thymeleaf, REST controllers, services,
    repositories, Hibernate, and MySQL connect.
10. Show exact terminal commands for macOS and Windows when they differ.
11. Tell the learner where to run each command: terminal, MySQL client,
    IntelliJ, browser, or Swagger.
12. Include expected output and verification steps.
13. Explain likely errors and how to debug them.
14. Never claim a feature works until its verification steps have
    passed.
15. Maintain a progress checklist and clearly mark completed, pending,
    and blocked items.
16. Keep package names, table names, DTO fields, endpoints, and examples
    consistent.
17. Do not skip tests.
18. Do not move to the next major step until the current step's
    acceptance checklist is complete and the learner approves.
19. Do not expose credentials in source code or logs.
20. If a design decision has trade-offs, explain the options and
    recommend one for this learning project.

------------------------------------------------------------------------

# 12. First instruction --- begin Step 1 only

Start by explaining the project in Hinglish and then deliver only the
first Step 1 milestone:

1.  Confirm the business rules and assumptions.
2.  Present the module-wise table list.
3.  Design the complete ER diagram in Mermaid.
4.  Explain every important one-to-one, one-to-many, and many-to-many
    relationship.
5.  Propose the full table schema with columns, MySQL data types,
    primary keys, foreign keys, constraints, and indexes.
6.  Explain the planned Maven dependencies and application architecture,
    but do not generate all application code yet.
7.  Explain the datasource configuration and safe environment-variable
    setup.
8.  Give a review checklist.

**Stop and ask for approval after the database design.** Once approved,
continue Step 1 with project creation, Flyway migrations, seed data,
Thymeleaf shell, sample REST endpoint, and Swagger UI.

Remember: this project has two user interfaces---Thymeleaf for the
actual website and Swagger UI for interactive REST API testing. Both
must call the same Spring Boot service layer.
