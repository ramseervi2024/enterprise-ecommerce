INSERT INTO orders(customer_id,shipping_address_id,order_number,status,subtotal,discount_amount,tax_amount,shipping_amount,total_amount,created_at)
SELECT i,i,CONCAT('RV-DEMO-',LPAD(i,3,'0')),ELT(i,'CREATED','CONFIRMED','PACKED','SHIPPED','OUT_FOR_DELIVERY','DELIVERED','CANCELLED','RETURN_REQUESTED','RETURN_APPROVED','REFUND_COMPLETED','CONFIRMED','DELIVERED'),pv.price,0.00,0.00,99.00,pv.price+99.00,DATE_SUB(NOW(),INTERVAL i DAY)
FROM (SELECT 1 i UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12) n
JOIN product_variants pv ON pv.id=n.i
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.order_number=CONCAT('RV-DEMO-',LPAD(n.i,3,'0')));

INSERT INTO order_items(order_id,variant_id,vendor_id,quantity,unit_price,line_total)
SELECT o.id,pv.id,p.vendor_id,1,pv.price,pv.price
FROM orders o
JOIN product_variants pv ON pv.id=CAST(SUBSTRING(o.order_number,9,3) AS UNSIGNED)
JOIN products p ON p.id=pv.product_id
WHERE o.order_number LIKE 'RV-DEMO-%'
AND NOT EXISTS (SELECT 1 FROM order_items oi WHERE oi.order_id=o.id);

INSERT INTO order_status_history(order_id,status,changed_at)
SELECT o.id,o.status,o.created_at FROM orders o WHERE o.order_number LIKE 'RV-DEMO-%'
AND NOT EXISTS (SELECT 1 FROM order_status_history osh WHERE osh.order_id=o.id);

INSERT INTO payments(order_id,amount,method,status,idempotency_key)
SELECT o.id,o.total_amount,'MOCK','SUCCESS',CONCAT('seed-payment-',o.id)
FROM orders o WHERE o.order_number LIKE 'RV-DEMO-%'
AND NOT EXISTS (SELECT 1 FROM payments p WHERE p.order_id=o.id);

INSERT INTO shipments(order_id,tracking_number,status,shipped_at,delivered_at)
SELECT o.id,CONCAT('RVTRK-DEMO-',o.id),o.status,
       CASE WHEN o.status IN ('SHIPPED','OUT_FOR_DELIVERY','DELIVERED','RETURN_REQUESTED','RETURN_APPROVED','REFUND_COMPLETED') THEN o.created_at ELSE NULL END,
       CASE WHEN o.status IN ('DELIVERED','RETURN_REQUESTED','RETURN_APPROVED','REFUND_COMPLETED') THEN NOW() ELSE NULL END
FROM orders o WHERE o.order_number LIKE 'RV-DEMO-%'
AND o.status NOT IN ('CREATED','CONFIRMED','PACKED','CANCELLED')
AND NOT EXISTS (SELECT 1 FROM shipments s WHERE s.order_id=o.id);
