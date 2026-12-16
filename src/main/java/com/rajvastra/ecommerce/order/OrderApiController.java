package com.rajvastra.ecommerce.order;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderApiController {
    private final JdbcTemplate jdbc;
    private final OrderStatusService service;

    public OrderApiController(JdbcTemplate jdbc, OrderStatusService service) { this.jdbc=jdbc; this.service=service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENDOR','CUSTOMER')")
    public List<Map<String,Object>> list(Principal principal) {
        Map<String,Object> user=jdbc.queryForMap("SELECT role,customer_id,vendor_id FROM users WHERE email=?",principal.getName());
        String role=(String)user.get("role");
        if("ADMIN".equals(role)) return jdbc.queryForList("SELECT o.*,c.full_name FROM orders o JOIN customers c ON c.id=o.customer_id ORDER BY o.id DESC");
        if("VENDOR".equals(role)) { Long vid=((Number)user.get("vendor_id")).longValue(); return jdbc.queryForList("SELECT DISTINCT o.*,c.full_name FROM orders o JOIN order_items oi ON oi.order_id=o.id JOIN customers c ON c.id=o.customer_id WHERE oi.vendor_id=? ORDER BY o.id DESC",vid); }
        Long cid=((Number)user.get("customer_id")).longValue(); return jdbc.queryForList("SELECT * FROM orders WHERE customer_id=? ORDER BY id DESC",cid);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','VENDOR','CUSTOMER')")
    public Map<String,Object> detail(Principal principal,@PathVariable Long id) {
        Map<String,Object> user=jdbc.queryForMap("SELECT role,customer_id,vendor_id FROM users WHERE email=?",principal.getName());
        String role=(String)user.get("role");
        if("VENDOR".equals(role)&&!service.belongsToVendor(id,((Number)user.get("vendor_id")).longValue())) throw new org.springframework.security.access.AccessDeniedException("Order belongs to another vendor");
        if("CUSTOMER".equals(role)&&!service.belongsToCustomer(id,((Number)user.get("customer_id")).longValue())) throw new org.springframework.security.access.AccessDeniedException("Order belongs to another customer");
        Map<String,Object> order=jdbc.queryForMap("SELECT * FROM orders WHERE id=?",id);
        order.put("timeline",service.timeline(id));
        order.put("items",jdbc.queryForList("SELECT oi.*,p.name FROM order_items oi JOIN product_variants pv ON pv.id=oi.variant_id JOIN products p ON p.id=pv.product_id WHERE oi.order_id=?",id));
        return order;
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','VENDOR')")
    public Map<String,Object> status(Principal principal,@PathVariable Long id,@RequestParam String status) {
        Map<String,Object> user=jdbc.queryForMap("SELECT role,vendor_id FROM users WHERE email=?",principal.getName());
        if("VENDOR".equals(user.get("role"))) {
            Long vid=((Number)user.get("vendor_id")).longValue();
            if(!service.belongsToVendor(id,vid)) throw new org.springframework.security.access.AccessDeniedException("Order belongs to another vendor");
            if(!java.util.Set.of("CONFIRMED","PACKED","SHIPPED","OUT_FOR_DELIVERY").contains(status)) throw new IllegalArgumentException("Vendor cannot set this status");
        }
        String current=jdbc.queryForObject("SELECT status FROM orders WHERE id=?",String.class,id);
        service.updateStatus(id,current,status,(String)user.get("role"));
        return detail(principal,id);
    }
}

