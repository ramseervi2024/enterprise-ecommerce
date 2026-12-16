# Enterprise Multi-Vendor E-Commerce

## Selected specification
RAJVAStra — Rajasthan Ethnic Fashion Marketplace, based on the three-step Spring Boot / Thymeleaf / MySQL specification.

## Demo accounts
- Admin: `admin@rajvastra.in` / `password`
- Vendor: `vendor1@example.com` / `password`
- Customer: `customer1@example.com` / `password`

## Run
1. `docker compose up -d mysql`
2. `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`
3. `mvn spring-boot:run`
4. Customer shop: `http://localhost:8081/`
5. Swagger: `http://localhost:8081/swagger-ui.html`

## Implementation status
- Foundation, MySQL/Flyway schema, seed data, security and role routing are implemented.
- Customer registration/login, dynamic shop, product detail, cart, checkout and order pages are implemented.
- Admin dashboard, product moderation, vendors, customers and order management routes are implemented.
- Vendor dashboard, product submission and vendor order isolation are implemented.
- Database-backed product APIs and admin/vendor/customer dashboard APIs are implemented.
- Remaining production enhancements should include more JPA entities, complete address/wishlist/review/return APIs and full integration test coverage.

## Verify
- `mvn test`
- Public products: `curl http://localhost:8081/api/v1/products`
- Admin API: `curl -u admin@rajvastra.in:password http://localhost:8081/api/v1/admin/dashboard`
- Vendor API: `curl -u vendor1@example.com:password http://localhost:8081/api/v1/vendors/dashboard`
