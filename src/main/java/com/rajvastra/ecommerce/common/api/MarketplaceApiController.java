package com.rajvastra.ecommerce.common.api;

import java.security.Principal;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class MarketplaceApiController {
    private final JdbcTemplate jdbc;
    public MarketplaceApiController(JdbcTemplate jdbc){this.jdbc=jdbc;}

    @GetMapping("/admin/dashboard") @PreAuthorize("hasRole('ADMIN')")
    public Map<String,Object> adminDashboard(){return Map.of("customers",count("customers"),"vendors",count("vendors"),"products",count("products"),"orders",count("orders"),"pendingProducts",countWhere("products","approval_status='PENDING'"),"revenue",jdbc.queryForObject("SELECT COALESCE(SUM(total_amount),0) FROM orders",java.math.BigDecimal.class));}

    @GetMapping("/vendors/dashboard") @PreAuthorize("hasRole('VENDOR')")
    public Map<String,Object> vendorDashboard(Principal principal){Long id=jdbc.queryForObject("SELECT vendor_id FROM users WHERE email=?",Long.class,principal.getName());return Map.of("products",jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE vendor_id=?",Integer.class,id),"pending",jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE vendor_id=? AND approval_status='PENDING'",Integer.class,id),"orders",jdbc.queryForObject("SELECT COUNT(DISTINCT order_id) FROM order_items WHERE vendor_id=?",Integer.class,id),"sales",jdbc.queryForObject("SELECT COALESCE(SUM(line_total),0) FROM order_items WHERE vendor_id=?",java.math.BigDecimal.class,id));}

    @GetMapping("/customers/dashboard") @PreAuthorize("hasRole('CUSTOMER')")
    public Map<String,Object> customerDashboard(Principal principal){Long id=jdbc.queryForObject("SELECT customer_id FROM users WHERE email=?",Long.class,principal.getName());return Map.of("profile",jdbc.queryForMap("SELECT id,full_name,email,phone,status FROM customers WHERE id=?",id),"orders",jdbc.queryForList("SELECT id,order_number,status,total_amount,created_at FROM orders WHERE customer_id=? ORDER BY id DESC",id));}

    private Integer count(String table){return jdbc.queryForObject("SELECT COUNT(*) FROM "+table,Integer.class);}
    private Integer countWhere(String table,String where){return jdbc.queryForObject("SELECT COUNT(*) FROM "+table+" WHERE "+where,Integer.class);}
}

