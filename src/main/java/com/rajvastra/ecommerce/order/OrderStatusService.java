package com.rajvastra.ecommerce.order;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderStatusService {
    private final JdbcTemplate jdbc;

    public OrderStatusService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private static final Map<String, Set<String>> NEXT = Map.ofEntries(
        Map.entry("CREATED", Set.of("CONFIRMED","CANCELLED")),
        Map.entry("CONFIRMED", Set.of("PACKED","CANCELLED")),
        Map.entry("PACKED", Set.of("SHIPPED","CANCELLED")),
        Map.entry("SHIPPED", Set.of("OUT_FOR_DELIVERY","DELIVERED","CANCELLED")),
        Map.entry("OUT_FOR_DELIVERY", Set.of("DELIVERED","CANCELLED")),
        Map.entry("DELIVERED", Set.of("RETURN_REQUESTED")),
        Map.entry("CANCELLED", Set.of()),
        Map.entry("RETURN_REQUESTED", Set.of("RETURN_APPROVED","RETURN_REJECTED")),
        Map.entry("RETURN_APPROVED", Set.of("REFUND_COMPLETED")),
        Map.entry("RETURN_REJECTED", Set.of()),
        Map.entry("REFUND_COMPLETED", Set.of())
    );

    @Transactional
    public void updateStatus(Long orderId, String currentStatus, String newStatus, String actor) {
        if (currentStatus == null) {
            currentStatus = jdbc.queryForObject("SELECT status FROM orders WHERE id=?", String.class, orderId);
        }
        Set<String> allowed = NEXT.getOrDefault(currentStatus, Set.of());
        if (!allowed.contains(newStatus)) {
            throw new IllegalArgumentException("Cannot change order status from " + currentStatus + " to " + newStatus);
        }
        jdbc.update("UPDATE orders SET status=? WHERE id=?", newStatus, orderId);
        jdbc.update("INSERT INTO order_status_history(order_id,status) VALUES(?,?)", orderId, newStatus);

        if (newStatus.equals("SHIPPED") || newStatus.equals("OUT_FOR_DELIVERY") || newStatus.equals("DELIVERED")) {
            int shipments = jdbc.queryForObject("SELECT COUNT(*) FROM shipments WHERE order_id=?", Integer.class, orderId);
            if (shipments == 0) {
                jdbc.update("INSERT INTO shipments(order_id,tracking_number,status,shipped_at,delivered_at) VALUES(?,?,?,?,?)",
                    orderId, "RVTRK-" + orderId, newStatus,
                    newStatus.equals("SHIPPED") || newStatus.equals("OUT_FOR_DELIVERY") || newStatus.equals("DELIVERED") ? new java.sql.Timestamp(System.currentTimeMillis()) : null,
                    newStatus.equals("DELIVERED") ? new java.sql.Timestamp(System.currentTimeMillis()) : null);
            } else {
                jdbc.update("UPDATE shipments SET status=?, shipped_at=COALESCE(shipped_at,?), delivered_at=? WHERE order_id=?",
                    newStatus,
                    newStatus.equals("SHIPPED") || newStatus.equals("OUT_FOR_DELIVERY") || newStatus.equals("DELIVERED") ? new java.sql.Timestamp(System.currentTimeMillis()) : null,
                    newStatus.equals("DELIVERED") ? new java.sql.Timestamp(System.currentTimeMillis()) : null,
                    orderId);
            }
            jdbc.update("INSERT INTO shipment_status_history(shipment_id,status) SELECT id,? FROM shipments WHERE order_id=?", newStatus, orderId);
        }

        jdbc.update("INSERT INTO notifications(user_id,title,message) SELECT u.id,?,? FROM users u JOIN orders o ON o.customer_id=u.customer_id WHERE o.id=?",
            "Order " + newStatus, "Your order status changed to " + newStatus + ".", orderId);
    }

    public List<Map<String, Object>> timeline(Long orderId) {
        return jdbc.queryForList("SELECT status,changed_at FROM order_status_history WHERE order_id=? ORDER BY changed_at,id", orderId);
    }

    public boolean belongsToVendor(Long orderId, Long vendorId) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM order_items WHERE order_id=? AND vendor_id=?", Integer.class, orderId, vendorId);
        return count != null && count > 0;
    }

    public boolean belongsToCustomer(Long orderId, Long customerId) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE id=? AND customer_id=?", Integer.class, orderId, customerId);
        return count != null && count > 0;
    }

    public java.util.Set<String> allowedNextStatuses(String currentStatus) {
        return NEXT.getOrDefault(currentStatus, java.util.Set.of());
    }
}