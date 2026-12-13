# Enterprise Multi-Vendor E-Commerce & Order Management System

## AI Project Generation Brief --- MySQL + Java Spring Boot

> **Primary objective:** Build a realistic, enterprise-style backend
> project that teaches and demonstrates advanced MySQL, relational
> database design, complex SQL queries, and Java Spring Boot business
> logic. This is a learning project, not a toy CRUD application.

------------------------------------------------------------------------

## 1. Project goal

Build a **Multi-Vendor E-Commerce & Order Management System** similar in
business complexity to a marketplace.

The project must help the learner master:

-   MySQL 8 relational database design.
-   Primary keys, foreign keys, unique constraints, check constraints,
    and indexes.
-   One-to-one, one-to-many, and many-to-many relationships.
-   INNER, LEFT, RIGHT, CROSS, and self joins.
-   Multi-table joins involving 5--10 tables.
-   GROUP BY, HAVING, aggregate functions, CASE, UNION, EXISTS, and NOT
    EXISTS.
-   Nested, scalar, and correlated subqueries.
-   CTEs and recursive CTEs.
-   Window functions: ROW_NUMBER, RANK, DENSE_RANK, LAG, LEAD, and
    running totals.
-   Query optimization using EXPLAIN and indexes.
-   Transactions, rollback, isolation, locking, and concurrent inventory
    updates.
-   Java 21, Spring Boot, Spring Data JPA, Hibernate, native SQL, JPQL,
    and JdbcTemplate.
-   Real business workflows implemented with maintainable service-layer
    logic.

**Do not simplify the database into only 5--10 tables.** Build the full
relational model in phases, targeting approximately 35--40 tables.

## 2. Technology stack

Use the following stack unless there is a strong technical reason to
explain a proposed alternative:

  Area                  Technology
  --------------------- --------------------------------------
  Language              Java 21
  Backend               Spring Boot 3.x
  Database              MySQL 8.x
  ORM                   Spring Data JPA + Hibernate
  Build                 Maven
  API                   REST
  API documentation     Springdoc OpenAPI / Swagger UI
  Validation            Jakarta Bean Validation
  Mapping               MapStruct or explicit mapper classes
  Testing               JUnit 5, Mockito, Spring Boot Test
  Database migrations   Flyway
  API testing           Postman collection
  Containerization      Docker and Docker Compose
  Version control       Git

Use compatible stable versions. State the exact versions in the README
and explain any important compatibility decisions.

## 3. Business scenario

The platform supports multiple vendors. Customers can browse products,
add items to a cart, place orders, pay, receive shipments, request
returns, and receive refunds.

Administrators manage vendors, products, categories, warehouses,
employees, and reports.

A single customer can have multiple addresses and orders. An order
contains multiple order items. Products can belong to multiple
categories. Vendors sell products. Products can be stocked in multiple
warehouses. Orders can have payments, shipments, returns, and refunds.

Design the data model to reflect these real business rules. Explain any
assumptions clearly.

## 4. Required database modules and tables

Create approximately 35--40 tables. The following is the baseline scope.
You may add essential tables, but do not remove a table without
explaining why.

### A. Customer management

1.  `customers`
2.  `customer_addresses`
3.  `customer_profiles`
4.  `customer_groups`
5.  `customer_group_members`

### B. Product and catalog management

6.  `products`
7.  `categories`
8.  `product_categories`
9.  `brands`
10. `product_variants`
11. `product_attributes`
12. `product_attribute_values`
13. `product_reviews`

### C. Vendor management

14. `vendors`
15. `vendor_products`
16. `vendor_payments`
17. `vendor_ratings`

### D. Cart, order, and promotions

18. `carts`
19. `cart_items`
20. `orders`
21. `order_items`
22. `order_status_history`
23. `coupons`
24. `coupon_usage`

### E. Payments and finance

25. `payments`
26. `payment_transactions`
27. `refunds`
28. `invoices`

### F. Warehouse and inventory

29. `warehouses`
30. `inventory`
31. `stock_movements`
32. `purchase_orders`
33. `purchase_order_items`

### G. Shipping and returns

34. `shipments`
35. `shipment_items`
36. `delivery_partners`
37. `returns`
38. `return_items`

### H. Employee and access administration

39. `employees`
40. `departments`
41. `roles`
42. `permissions`

The baseline may exceed 40 tables. Keep the relational model coherent
rather than forcing an arbitrary table count.

## 5. Database design deliverables

Before writing Spring Boot code, produce the database design and explain
it.

For every table, provide:

-   Table purpose and business meaning.
-   Every column name and MySQL data type.
-   Primary key.
-   Foreign keys and referenced tables.
-   NOT NULL, UNIQUE, DEFAULT, and CHECK constraints where appropriate.
-   Indexes and the reason for each index.
-   Created/updated timestamps where useful.
-   Example rows.

Also provide:

1.  An ER diagram in Mermaid `erDiagram` syntax.
2.  A relationship matrix showing one-to-one, one-to-many, and
    many-to-many relationships.
3.  A data dictionary.
4.  SQL DDL scripts in dependency-safe creation order.
5.  Seed scripts with realistic sample data.
6.  At least 100 customers, 20 vendors, 200 products, multiple
    warehouses, and enough orders/items to make analytical queries
    meaningful.
7.  Referentially valid sample data. Do not create orphan foreign keys.
8.  A clear explanation of normalization choices and any deliberate
    denormalization.

Use `DECIMAL` for money, not floating-point types. Store timestamps
consistently and explain the timezone approach. Use appropriate indexes
on foreign keys and common query filters.

## 6. SQL learning and query requirements

Create a dedicated folder named `database/sql-practice/`.

Write a minimum of **100 SQL exercises with solutions**, grouped by
difficulty. Every exercise must include:

-   Business question.
-   Tables involved.
-   SQL concept being practised.
-   Complete MySQL 8 query.
-   Expected output columns.
-   Short explanation of how the query works.
-   Why the business needs this query.

### Level 1 --- Fundamentals and joins

Include: - INNER JOIN. - LEFT JOIN. - RIGHT JOIN. - CROSS JOIN. - Self
join. - Many-to-many join through a junction table. - Joins across 3, 4,
5, and 6+ tables. - Customers with and without orders. - Products with
and without reviews. - Vendors with no active products. - Employees with
their managers. - Products mapped to multiple categories.

### Level 2 --- Aggregation and reporting

Include: - COUNT, SUM, AVG, MIN, MAX. - GROUP BY with multiple
columns. - HAVING. - Conditional aggregation. - Monthly, quarterly, and
yearly sales. - Revenue by vendor, category, product, and customer. -
Average order value. - Repeat customer analysis. - Inventory
valuation. - Return and refund summaries.

### Level 3 --- Subqueries and set operations

Include: - Scalar subqueries. - Multi-row subqueries. - Correlated
subqueries. - EXISTS and NOT EXISTS. - IN and NOT IN, including
NULL-related pitfalls. - UNION and UNION ALL. - Products above their
category average price. - Customers spending more than average. -
Vendors with no sales. - Orders with incomplete payment or refund
situations.

### Level 4 --- CTE and window functions

Include: - Simple CTEs. - Multiple CTEs. - Recursive CTE for employee
reporting hierarchy or category hierarchy. - ROW_NUMBER, RANK,
DENSE_RANK. - LAG and LEAD. - Running totals. - Moving averages. - Top N
products per category. - Month-over-month revenue growth. - Customer
purchase sequence. - Vendor ranking by monthly revenue.

### Level 5 --- Advanced business analytics

Include complex reports involving 5--10 tables, such as:

1.  Customer lifetime value with order count and average order value.
2.  Top 10 vendors by monthly net revenue.
3.  Products with low stock but high pending demand.
4.  Payment-versus-refund reconciliation.
5.  Customers who purchased in consecutive months.
6.  Products never ordered but currently in stock.
7.  Vendors whose sales grew month over month.
8.  Customers who ordered from multiple vendors.
9.  Warehouse stock distribution by product and variant.
10. Order fulfilment time by vendor and delivery partner.
11. Return rate by product category.
12. Coupon usage and discount impact on net revenue.
13. Customers who have not purchased in the last 90 days.
14. Products frequently purchased together.
15. Revenue contribution by the top 20% of customers.

### Level 6 --- Performance and database engineering

Include: - EXPLAIN and EXPLAIN ANALYZE. - Composite indexes. - Covering
indexes. - Index selectivity and cardinality. - Sargable versus
non-sargable filters. - Pagination strategies. - Avoiding N+1 queries. -
Query plan comparison before and after indexing. - Transactions and
rollback examples. - Isolation levels and lost updates. - Optimistic and
pessimistic locking. - Deadlock causes and safe retry strategies.

For every optimization exercise, show the original query, the issue, the
improved query or index, and how to verify the improvement.

## 7. Required business workflows in Spring Boot

Implement the following workflows with proper validation, service-layer
logic, exception handling, and database consistency.

### Workflow 1 --- Customer registration

-   Create customer and profile.
-   Add multiple addresses.
-   Validate unique email and phone where applicable.
-   Return a DTO, not a JPA entity.

### Workflow 2 --- Product catalog

-   Create and update products.
-   Assign categories and brands.
-   Manage variants and attributes.
-   Search/filter/sort products.
-   Use pagination.
-   Include products even when optional related data is missing where
    the business requires it.

### Workflow 3 --- Cart

-   Add, update, and remove cart items.
-   Validate product status and price.
-   Prevent invalid quantities.
-   Calculate cart totals on the server.

### Workflow 4 --- Place order

-   Validate customer and delivery address.
-   Validate product/vendor availability.
-   Recalculate prices on the server; never trust client totals.
-   Validate coupon rules and usage limits.
-   Check and reserve inventory safely.
-   Create order and order items.
-   Create payment intent/record using a mock payment provider.
-   Write order status history.
-   Ensure the workflow is transactional and consistent.

### Workflow 5 --- Payment

-   Simulate payment success and failure.
-   Store payment attempts and transaction references.
-   Prevent duplicate payment processing using idempotency.
-   Update order/payment state safely.

### Workflow 6 --- Inventory

-   Receive stock through purchase orders.
-   Track stock movements.
-   Reserve, release, and deduct stock.
-   Handle two customers trying to buy the last unit concurrently.
-   Demonstrate optimistic and pessimistic locking.

### Workflow 7 --- Shipping and delivery

-   Create shipment records.
-   Assign delivery partners.
-   Track shipment status history.
-   Support split shipments when an order contains items from different
    vendors or warehouses.

### Workflow 8 --- Returns and refunds

-   Validate return eligibility.
-   Create return and return items.
-   Update inventory only after the appropriate inspection/business
    decision.
-   Create refund records.
-   Reconcile payment and refund amounts.

### Workflow 9 --- Admin analytics

-   Dashboard metrics for orders, sales, refunds, inventory, and
    customers.
-   Use native SQL/CTEs/window functions for complex reports.
-   Return DTO projections rather than loading unnecessary entity
    graphs.

## 8. Spring Boot architecture and coding standards

Use a maintainable layered architecture:

``` text
src/main/java/com/example/ecommerce/
├── config/
├── controller/
├── dto/
│   ├── request/
│   └── response/
├── entity/
├── enums/
├── exception/
├── mapper/
├── repository/
├── service/
│   └── impl/
├── specification/
└── EcommerceApplication.java
```

Organize by feature/module if that improves maintainability, but explain
the chosen structure.

Rules:

-   Keep controllers thin.
-   Put business rules in services.
-   Use repositories for persistence.
-   Use DTOs for API input/output.
-   Avoid exposing entities directly.
-   Use `@Transactional` at appropriate service boundaries.
-   Use `@Version` for optimistic locking where appropriate.
-   Use pessimistic locking only where justified.
-   Use pagination for list APIs.
-   Validate request DTOs.
-   Use global exception handling with `@RestControllerAdvice`.
-   Avoid unnecessary eager relationships and bidirectional mappings.
-   Explain lazy loading and N+1 problems.
-   Use native SQL for complex reports when it is clearer or more
    efficient.
-   Do not put all business logic in controllers or repository
    interfaces.
-   Do not generate one giant service class.

## 9. Required REST APIs

At minimum, implement API groups for:

-   Customers and addresses.
-   Vendors.
-   Products, categories, brands, and variants.
-   Cart and cart items.
-   Orders and order history.
-   Payments and refunds.
-   Warehouses and inventory.
-   Shipments and tracking.
-   Returns.
-   Admin reports and analytics.

For each API document:

-   HTTP method and endpoint.
-   Purpose.
-   Request JSON.
-   Response JSON.
-   Validation rules.
-   Possible error responses.
-   Tables affected.
-   Business logic sequence.

Provide a Postman collection or equivalent API test documentation.

## 10. Testing requirements

Create:

-   Unit tests for service business rules.
-   Repository tests for important JPQL/native SQL queries.
-   Integration tests using a real MySQL-compatible test environment
    (prefer Testcontainers where practical).
-   Tests for transaction rollback.
-   Tests for insufficient inventory.
-   Tests for duplicate payment/idempotency.
-   Concurrency tests for stock reservation.
-   Tests for invalid foreign-key and validation scenarios.
-   Tests for return/refund calculations.

Do not rely only on H2 for MySQL-specific SQL features. Validate MySQL 8
queries against MySQL 8.

## 11. Required project folder structure

Generate a repository with a clear structure similar to:

``` text
enterprise-ecommerce/
├── README.md
├── PROJECT-ROADMAP.md
├── DATABASE-DESIGN.md
├── ER-DIAGRAM.md
├── API-DOCUMENTATION.md
├── SQL-MASTERY-ROADMAP.md
├── docker-compose.yml
├── pom.xml
├── database/
│   ├── migrations/
│   ├── seed/
│   └── sql-practice/
│       ├── 01-joins/
│       ├── 02-aggregations/
│       ├── 03-subqueries/
│       ├── 04-cte/
│       ├── 05-window-functions/
│       ├── 06-business-reports/
│       └── 07-performance/
├── postman/
├── docs/
└── src/
    ├── main/
    │   ├── java/
    │   └── resources/
    └── test/
```

Use Flyway migrations to create the schema in a repeatable order. Keep
seed data separate from schema migrations where appropriate.

## 12. Teaching and explanation rules for the AI

The learner is building this to understand real enterprise backend
development, not merely to receive generated code.

Follow these rules strictly:

1.  Work phase by phase. Do not generate the entire project in one
    enormous response.
2.  Start with requirements, business rules, ER diagram, relationships,
    and schema.
3.  Explain every table and relationship in simple Hinglish.
4.  Explain why each foreign key exists and what can go wrong without
    it.
5.  Before each complex SQL query, explain the business question.
6.  Explain each JOIN step-by-step, including which rows are retained or
    excluded.
7.  Show small sample input rows and expected output for important
    queries.
8.  Explain common mistakes: duplicate rows after joins, NULL behaviour,
    incorrect GROUP BY, wrong join conditions, and aggregate inflation.
9.  For Spring Boot, explain the flow: Controller → Service → Repository
    → Database, and show where business rules belong.
10. Explain entity relationships and their SQL equivalents.
11. Explain generated SQL where useful.
12. Explain how to debug a query and inspect its execution plan.
13. Never use fake or incomplete code with comments such as
    `// implement later` for a required feature.
14. If a feature is too large, split it into small runnable steps.
15. Keep all code internally consistent: package names, table names,
    DTOs, entity fields, repository methods, and API paths must match.
16. Give commands to run the project on macOS and Windows when
    OS-specific commands are needed.
17. Maintain a progress checklist and state exactly what has been
    completed and what comes next.
18. Ask before making major architectural changes.

## 13. Delivery phases

Build in this order. Do not skip ahead.

### Phase 1 --- Requirements and database design

-   Confirm business rules and assumptions.
-   Create ER diagram.
-   Define all tables, keys, constraints, and indexes.
-   Explain normalization and relationships.

### Phase 2 --- MySQL implementation

-   Create database and tables.
-   Add migrations.
-   Insert realistic seed data.
-   Verify relationships and constraints.

### Phase 3 --- SQL mastery exercises

-   Deliver the 100+ exercises and solutions in the specified folders.
-   Verify queries against the actual schema and seed data.
-   Include expected result shapes.

### Phase 4 --- Spring Boot foundation

-   Create Maven project.
-   Configure MySQL and Flyway.
-   Add entities, repositories, DTOs, exception handling, and Swagger.
-   Build and test a health endpoint and first CRUD module.

### Phase 5 --- Core business modules

-   Customers, catalog, vendors, cart, and orders.
-   Add validations and integration tests.

### Phase 6 --- Transactions and complex workflows

-   Payments, inventory reservation, shipment, returns, and refunds.
-   Add locking, rollback, and idempotency.

### Phase 7 --- Reporting and optimization

-   Implement complex SQL reports.
-   Compare query plans.
-   Add and verify indexes.
-   Measure and document performance.

### Phase 8 --- Production-readiness basics

-   Docker Compose.
-   Logging and configuration profiles.
-   Tests and API documentation.
-   Security foundations and role-based authorization.
-   README with setup and troubleshooting instructions.

## 14. Definition of done

The project is not complete merely because the application starts.

It is complete when:

-   All documented tables and relationships exist in MySQL.
-   Seed data is sufficient to produce meaningful query results.
-   At least 100 SQL exercises run successfully against MySQL 8.
-   Complex reports return correct results and avoid duplicate-counting
    errors.
-   Core REST APIs work end-to-end.
-   Order placement is transactionally consistent.
-   Inventory concurrency is handled and tested.
-   Payment/refund states are consistent and auditable.
-   Automated tests cover important business rules.
-   Query optimization decisions are documented with EXPLAIN evidence.
-   A new developer can clone, configure, run, and understand the
    project using the README.

------------------------------------------------------------------------

# First instruction to the AI

**Start with Phase 1 only.**

Do not generate Spring Boot code yet.

First deliver:

1.  Business requirements and assumptions.
2.  Complete module-wise table list.
3.  ER diagram.
4.  Relationship explanation.
5.  Full table-by-table schema proposal with columns, data types,
    primary keys, foreign keys, constraints, and indexes.
6.  A review checklist to validate the design before generating SQL
    migrations.

Explain everything in natural Hinglish. Keep SQL keywords, Java
terminology, class names, and database terminology in English. Wait for
approval before moving to Phase 2.
