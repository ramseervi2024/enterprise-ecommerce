INSERT INTO departments(name) VALUES ('Operations'),('Finance'),('Engineering');
INSERT INTO roles(name) VALUES ('ADMIN'),('VENDOR'),('CUSTOMER');
INSERT INTO permissions(name) VALUES ('PRODUCT_READ'),('PRODUCT_WRITE'),('ORDER_READ'),('ORDER_WRITE');
INSERT INTO customer_groups(name,description) VALUES ('Retail','Standard retail customers'),('Wholesale','Bulk buyers'),('VIP','High-value customers');
INSERT INTO brands(name,description) VALUES ('Rajvastra','Fashion label'),('Northstar','Outdoor goods'),('UrbanTech','Consumer electronics');
INSERT INTO categories(parent_id,name,slug) VALUES (NULL,'Fashion','fashion'),(NULL,'Electronics','electronics'),(NULL,'Home','home'),(NULL,'Sports','sports');
INSERT INTO product_attributes(name) VALUES ('Size'),('Color'),('Material'),('Storage');
INSERT INTO product_attribute_values(attribute_id,value) SELECT id,'Standard' FROM product_attributes;
INSERT INTO warehouses(code,name,city,active) VALUES ('WH-MUM','Mumbai Central Warehouse','Mumbai',TRUE),('WH-BLR','Bengaluru Warehouse','Bengaluru',TRUE),('WH-DEL','Delhi Warehouse','Delhi',TRUE);
INSERT INTO delivery_partners(name,tracking_url_template,active) VALUES ('RajExpress','https://tracking.example/RJ/{tracking}',TRUE),('SwiftShip','https://tracking.example/SS/{tracking}',TRUE);
INSERT INTO vendors(name,email,status,commission_percent)
WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i<20)
SELECT CONCAT('Vendor ',LPAD(i,2,'0')),CONCAT('vendor',i,'@example.com'),'APPROVED',10.00 FROM n;
INSERT INTO customers(email,password_hash,full_name,phone,status)
WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i<100)
SELECT CONCAT('customer',i,'@example.com'),'$2a$10$seedOnlyNoRealPassword',CONCAT('Customer ',LPAD(i,3,'0')),CONCAT('+91-900000',LPAD(i,4,'0')),'ACTIVE' FROM n;
INSERT INTO customer_profiles(customer_id,date_of_birth,preferred_language,loyalty_tier)
SELECT id,DATE_ADD('1985-01-01',INTERVAL MOD(id,9000) DAY),'en',ELT(MOD(id,3)+1,'BRONZE','SILVER','GOLD') FROM customers;
INSERT INTO customer_addresses(customer_id,label,recipient_name,phone,line1,city,state,postal_code,country,is_default)
WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i<100)
SELECT i, 'Home', CONCAT('Customer ',LPAD(i,3,'0')), CONCAT('+91-900000',LPAD(i,4,'0')), CONCAT(i,' Market Road'),'Mumbai','Maharashtra',CONCAT('400',LPAD(i,3,'0')),'India',TRUE FROM n;
INSERT INTO products(brand_id,name,slug,description,base_price,active)
WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i<200)
SELECT MOD(i-1,3)+1,CONCAT('Product ',LPAD(i,3,'0')),CONCAT('product-',LPAD(i,3,'0')),CONCAT('Seed product ',i,' for learning enterprise SQL and e-commerce workflows.'),ROUND(99+(i*7.37),2),TRUE FROM n;
INSERT INTO product_variants(product_id,sku,variant_name,price,active)
SELECT id,CONCAT('SKU-',LPAD(id,4,'0')),'Standard',base_price,TRUE FROM products;
INSERT INTO product_categories(product_id,category_id)
SELECT id,MOD(id-1,4)+1 FROM products;
INSERT INTO vendor_products(vendor_id,product_id,is_primary)
SELECT MOD(p.id-1,20)+1,p.id,TRUE FROM products p;
INSERT INTO inventory(warehouse_id,variant_id,quantity_on_hand,reserved_quantity,version)
SELECT w.id,v.id,100,0,0 FROM warehouses w CROSS JOIN product_variants v;
INSERT INTO coupons(code,discount_percent,minimum_amount,valid_from,valid_to,active)
VALUES ('WELCOME10',10.00,500.00,'2026-01-01 00:00:00','2027-12-31 23:59:59',TRUE),('MEGA20',20.00,2000.00,'2026-01-01 00:00:00','2027-12-31 23:59:59',TRUE);

