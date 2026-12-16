-- Business question: list customers with their default shipping address
-- Tables: customers, customer_addresses
-- SQL concept: INNER JOIN
-- Run only after Flyway V2 seed migration.
SELECT c.id, c.full_name, c.email, ca.city, ca.state, ca.postal_code
FROM customers c
INNER JOIN customer_addresses ca ON ca.customer_id = c.id
WHERE ca.is_default = TRUE
ORDER BY c.id
LIMIT 20;

-- Expected columns: id, full_name, email, city, state, postal_code
-- Common mistake: joining without the is_default filter can produce a cartesian-style row fan-out if a customer has several addresses.

