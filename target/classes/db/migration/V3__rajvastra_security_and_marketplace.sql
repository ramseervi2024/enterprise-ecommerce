CREATE TABLE users (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 email VARCHAR(180) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 role VARCHAR(20) NOT NULL,
 enabled BOOLEAN NOT NULL DEFAULT TRUE,
 customer_id BIGINT NULL,
 vendor_id BIGINT NULL,
 employee_id BIGINT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_user_role CHECK(role IN ('CUSTOMER','VENDOR','ADMIN')),
 CONSTRAINT fk_user_customer FOREIGN KEY(customer_id) REFERENCES customers(id),
 CONSTRAINT fk_user_vendor FOREIGN KEY(vendor_id) REFERENCES vendors(id),
 CONSTRAINT fk_user_employee FOREIGN KEY(employee_id) REFERENCES employees(id)
);
CREATE UNIQUE INDEX uk_users_customer ON users(customer_id);
CREATE UNIQUE INDEX uk_users_vendor ON users(vendor_id);
CREATE UNIQUE INDEX uk_users_employee ON users(employee_id);

CREATE TABLE password_reset_tokens (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 user_id BIGINT NOT NULL,
 token VARCHAR(100) NOT NULL UNIQUE,
 expires_at TIMESTAMP NOT NULL,
 used BOOLEAN NOT NULL DEFAULT FALSE,
 CONSTRAINT fk_reset_user FOREIGN KEY(user_id) REFERENCES users(id)
);

CREATE TABLE wishlists (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 customer_id BIGINT NOT NULL,
 variant_id BIGINT NOT NULL,
 added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 UNIQUE KEY uk_wishlist(customer_id,variant_id),
 CONSTRAINT fk_wishlist_customer FOREIGN KEY(customer_id) REFERENCES customers(id),
 CONSTRAINT fk_wishlist_variant FOREIGN KEY(variant_id) REFERENCES product_variants(id)
);

CREATE TABLE banners (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 title VARCHAR(150) NOT NULL,
 subtitle VARCHAR(300),
 image_url VARCHAR(500) NOT NULL,
 link_url VARCHAR(500),
 position INT NOT NULL DEFAULT 1,
 active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE notifications (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 user_id BIGINT NOT NULL,
 title VARCHAR(150) NOT NULL,
 message VARCHAR(500) NOT NULL,
 read_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_notification_user FOREIGN KEY(user_id) REFERENCES users(id)
);

CREATE TABLE audit_logs (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 actor_user_id BIGINT NULL,
 action VARCHAR(100) NOT NULL,
 entity_type VARCHAR(100) NOT NULL,
 entity_id VARCHAR(100),
 details TEXT,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_audit_actor FOREIGN KEY(actor_user_id) REFERENCES users(id)
);

CREATE TABLE product_images (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 product_id BIGINT NOT NULL,
 image_url VARCHAR(500) NOT NULL,
 alt_text VARCHAR(200),
 sort_order INT NOT NULL DEFAULT 1,
 primary_image BOOLEAN NOT NULL DEFAULT FALSE,
 CONSTRAINT fk_product_image FOREIGN KEY(product_id) REFERENCES products(id)
);

ALTER TABLE products ADD COLUMN vendor_id BIGINT NULL;
ALTER TABLE products ADD COLUMN approval_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED';
ALTER TABLE products ADD COLUMN rejection_reason VARCHAR(500) NULL;
ALTER TABLE products ADD COLUMN discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0;
ALTER TABLE products ADD COLUMN fabric VARCHAR(100) NULL;
ALTER TABLE products ADD COLUMN craft_technique VARCHAR(100) NULL;
ALTER TABLE products ADD COLUMN regional_origin VARCHAR(100) NULL;
ALTER TABLE products ADD CONSTRAINT fk_product_vendor FOREIGN KEY(vendor_id) REFERENCES vendors(id);
ALTER TABLE products ADD CONSTRAINT chk_product_approval CHECK(approval_status IN ('PENDING','APPROVED','REJECTED'));

ALTER TABLE vendors ADD COLUMN application_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED';
ALTER TABLE vendors ADD COLUMN store_name VARCHAR(180) NULL;
ALTER TABLE vendors ADD COLUMN rejection_reason VARCHAR(500) NULL;
ALTER TABLE vendors ADD CONSTRAINT chk_vendor_application CHECK(application_status IN ('PENDING','APPROVED','REJECTED','SUSPENDED'));

ALTER TABLE product_variants ADD COLUMN size VARCHAR(50) NULL;
ALTER TABLE product_variants ADD COLUMN color VARCHAR(50) NULL;
ALTER TABLE product_variants ADD COLUMN stock_quantity INT NOT NULL DEFAULT 0;

INSERT INTO employees(department_id,employee_code,full_name,email,active)
SELECT id,'ADMIN-001','RAJVAStra Administrator','admin@rajvastra.in',TRUE FROM departments WHERE name='Engineering';

INSERT INTO users(email,password_hash,role,enabled,customer_id,vendor_id,employee_id)
SELECT 'admin@rajvastra.in','$2a$10$D2kre3DZ/rMpjXoPjue2uOzbDIo0dn4h1Ej3j.PN5NXrNESYesCki','ADMIN',TRUE,NULL,NULL,id
FROM employees WHERE email='admin@rajvastra.in';

INSERT INTO users(email,password_hash,role,enabled,customer_id,vendor_id,employee_id)
SELECT email,'$2a$10$D2kre3DZ/rMpjXoPjue2uOzbDIo0dn4h1Ej3j.PN5NXrNESYesCki','VENDOR',TRUE,NULL,id,NULL FROM vendors;

INSERT INTO users(email,password_hash,role,enabled,customer_id,vendor_id,employee_id)
SELECT email,'$2a$10$D2kre3DZ/rMpjXoPjue2uOzbDIo0dn4h1Ej3j.PN5NXrNESYesCki','CUSTOMER',TRUE,id,NULL,NULL FROM customers;

UPDATE products SET vendor_id=MOD(id-1,20)+1, fabric='Cotton', craft_technique='Block Print', regional_origin='Rajasthan', discount_percent=MOD(id,15);
UPDATE product_variants SET size=ELT(MOD(id,5)+1,'S','M','L','XL','Free Size'), color=ELT(MOD(id,6)+1,'Maroon','Cream','Mustard','Indigo','Rose','Sandstone'), stock_quantity=50+MOD(id,100);

INSERT INTO banners(title,subtitle,image_url,link_url,position,active) VALUES
('Rajasthan in every weave','Authentic sarees and artisan fashion','/images/bandhani.svg','/shop',1,TRUE),
('Festive Ghagra Collection','Handcrafted celebration wear','/images/ghagra.svg','/shop?category=Ghagra',2,TRUE);
