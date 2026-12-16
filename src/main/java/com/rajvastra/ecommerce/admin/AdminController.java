package com.rajvastra.ecommerce.admin;

import com.rajvastra.ecommerce.order.OrderStatusService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final JdbcTemplate jdbc;
    private final OrderStatusService orderStatusService;
    public AdminController(JdbcTemplate jdbc, OrderStatusService orderStatusService) { this.jdbc=jdbc; this.orderStatusService=orderStatusService; }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("customers",jdbc.queryForObject("SELECT COUNT(*) FROM customers",Integer.class));
        model.addAttribute("vendors",jdbc.queryForObject("SELECT COUNT(*) FROM vendors",Integer.class));
        model.addAttribute("products",jdbc.queryForObject("SELECT COUNT(*) FROM products",Integer.class));
        model.addAttribute("pendingProducts",jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE approval_status='PENDING'",Integer.class));
        model.addAttribute("orders",jdbc.queryForObject("SELECT COUNT(*) FROM orders",Integer.class));
        model.addAttribute("revenue",jdbc.queryForObject("SELECT COALESCE(SUM(total_amount),0) FROM orders",java.math.BigDecimal.class));
        model.addAttribute("pendingReturns",jdbc.queryForObject("SELECT COUNT(*) FROM returns WHERE status='REQUESTED'",Integer.class));
        model.addAttribute("recentOrders",jdbc.queryForList("SELECT id,order_number,status,total_amount,created_at FROM orders ORDER BY id DESC LIMIT 10"));
        model.addAttribute("pendingVendors",jdbc.queryForList("SELECT id,name,email,application_status FROM vendors WHERE application_status='PENDING'"));
        return "admin/dashboard";
    }

    @GetMapping("/products") public String products(Model model) {
        model.addAttribute("products",jdbc.queryForList("SELECT p.id,p.name,p.base_price,p.approval_status,p.active,v.name vendor_name FROM products p LEFT JOIN vendors v ON v.id=p.vendor_id ORDER BY p.id DESC"));
        return "admin/products";
    }

    @PostMapping("/products/{id}/approval")
    public String approveProduct(@PathVariable Long id,@RequestParam String action,@RequestParam(required=false) String reason) {
        if("APPROVED".equals(action)) jdbc.update("UPDATE products SET approval_status='APPROVED',rejection_reason=NULL,active=TRUE WHERE id=?",id);
        else jdbc.update("UPDATE products SET approval_status='REJECTED',rejection_reason=?,active=FALSE WHERE id=?",reason,id);
        return "redirect:/admin/products";
    }

    @GetMapping("/vendors") public String vendors(Model model) {
        model.addAttribute("vendors",jdbc.queryForList("SELECT id,name,email,status,application_status,commission_percent,store_name FROM vendors ORDER BY id"));
        return "admin/vendors";
    }

    @PostMapping("/vendors/{id}/status")
    public String vendorStatus(@PathVariable Long id,@RequestParam String status,@RequestParam(required=false) String reason) {
        jdbc.update("UPDATE vendors SET application_status=?,rejection_reason=? WHERE id=?",status,reason,id);
        return "redirect:/admin/vendors";
    }

    @GetMapping("/customers") public String customers(Model model) {
        model.addAttribute("customers",jdbc.queryForList("SELECT id,email,full_name,phone,status,created_at FROM customers ORDER BY id"));
        return "admin/customers";
    }

    @GetMapping("/orders") public String orders(Model model) {
        model.addAttribute("orders",jdbc.queryForList("SELECT o.id,o.order_number,o.status,o.total_amount,o.created_at,c.full_name FROM orders o JOIN customers c ON c.id=o.customer_id ORDER BY o.id DESC"));
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        model.addAttribute("order",jdbc.queryForMap("SELECT o.*,c.full_name,c.email,ca.line1,ca.city,ca.state,ca.postal_code FROM orders o JOIN customers c ON c.id=o.customer_id JOIN customer_addresses ca ON ca.id=o.shipping_address_id WHERE o.id=?",id));
        model.addAttribute("items",jdbc.queryForList("SELECT oi.*,p.name,pv.sku,pv.size,pv.color,v.name vendor_name FROM order_items oi JOIN product_variants pv ON pv.id=oi.variant_id JOIN products p ON p.id=pv.product_id JOIN vendors v ON v.id=oi.vendor_id WHERE oi.order_id=?",id));
        model.addAttribute("timeline",orderStatusService.timeline(id));
        String currentStatus=jdbc.queryForObject("SELECT status FROM orders WHERE id=?",String.class,id);
        model.addAttribute("statuses",orderStatusService.allowedNextStatuses(currentStatus));
        model.addAttribute("statusMessage",orderStatusService.allowedNextStatuses(currentStatus).isEmpty()?"No further status action is available.":null);
        return "admin/order-detail";
    }

    @GetMapping("/orders/{id}/status")
    public String statusUrl(@PathVariable Long id){ return "redirect:/admin/orders/"+id; }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,@RequestParam(required=false) String status) {
        if(status==null||status.isBlank()) return "redirect:/admin/orders/"+id+"?error=no-status";
        String current=jdbc.queryForObject("SELECT status FROM orders WHERE id=?",String.class,id);
        if(!orderStatusService.allowedNextStatuses(current).contains(status)) return "redirect:/admin/orders/"+id+"?error=invalid-transition";
        try { orderStatusService.updateStatus(id,current,status,"ADMIN"); }
        catch (IllegalArgumentException ex) { return "redirect:/admin/orders/"+id+"?error=invalid-transition"; }
        return "redirect:/admin/orders/"+id+"?updated=true";
    }

    @GetMapping("/categories") public String categories(Model model) {
        model.addAttribute("categories",jdbc.queryForList("SELECT id,name,slug,parent_id FROM categories ORDER BY id"));
        return "admin/categories";
    }
}