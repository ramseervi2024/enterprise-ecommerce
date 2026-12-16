package com.rajvastra.ecommerce.vendor;

import com.rajvastra.ecommerce.order.OrderStatusService;
import java.security.Principal;
import java.util.Set;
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
@RequestMapping("/vendor")
@PreAuthorize("hasRole('VENDOR')")
public class VendorController {
    private final JdbcTemplate jdbc;
    private final OrderStatusService orderStatusService;
    public VendorController(JdbcTemplate jdbc, OrderStatusService orderStatusService) { this.jdbc=jdbc; this.orderStatusService=orderStatusService; }

    private Long vendorId(Principal principal) {
        return jdbc.queryForObject("SELECT vendor_id FROM users WHERE email=?",Long.class,principal.getName());
    }

    @GetMapping
    public String dashboard(Principal principal,Model model) {
        Long vid=vendorId(principal);
        model.addAttribute("vendor",jdbc.queryForMap("SELECT id,name,store_name,application_status,commission_percent FROM vendors WHERE id=?",vid));
        model.addAttribute("products",jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE vendor_id=?",Integer.class,vid));
        model.addAttribute("pending",jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE vendor_id=? AND approval_status='PENDING'",Integer.class,vid));
        model.addAttribute("orders",jdbc.queryForObject("SELECT COUNT(DISTINCT o.id) FROM orders o JOIN order_items oi ON oi.order_id=o.id WHERE oi.vendor_id=?",Integer.class,vid));
        model.addAttribute("sales",jdbc.queryForObject("SELECT COALESCE(SUM(oi.line_total),0) FROM order_items oi WHERE oi.vendor_id=?",java.math.BigDecimal.class,vid));
        model.addAttribute("lowStock",jdbc.queryForObject("SELECT COUNT(*) FROM inventory i JOIN product_variants pv ON pv.id=i.variant_id WHERE pv.product_id IN (SELECT id FROM products WHERE vendor_id=?) AND i.quantity_on_hand-i.reserved_quantity<10",Integer.class,vid));
        return "vendor/dashboard";
    }

    @GetMapping("/products") public String products(Principal principal,Model model) {
        model.addAttribute("products",jdbc.queryForList("SELECT id,name,base_price,approval_status,rejection_reason,active FROM products WHERE vendor_id=? ORDER BY id DESC",vendorId(principal))); return "vendor/products";
    }

    @GetMapping("/products/new") public String newProduct(Model model){ model.addAttribute("categories",jdbc.queryForList("SELECT id,name FROM categories")); return "vendor/product-form"; }

    @PostMapping("/products")
    public String createProduct(Principal principal,@RequestParam String name,@RequestParam java.math.BigDecimal price,@RequestParam(defaultValue="Cotton") String fabric,@RequestParam(defaultValue="Block Print") String craft,@RequestParam(defaultValue="Rajasthan") String region,@RequestParam Long category) {
        Long vid=vendorId(principal); String slug=name.toLowerCase().replaceAll("[^a-z0-9]+","-").replaceAll("(^-|-$)","")+"-"+System.currentTimeMillis();
        org.springframework.jdbc.support.KeyHolder key=new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbc.update(con->{java.sql.PreparedStatement ps=con.prepareStatement("INSERT INTO products(vendor_id,brand_id,name,slug,description,base_price,active,approval_status,fabric,craft_technique,regional_origin) VALUES(?,?,?,?,?,?,?,?,?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS);ps.setLong(1,vid);ps.setNull(2,java.sql.Types.BIGINT);ps.setString(3,name);ps.setString(4,slug);ps.setString(5,name+" handcrafted Rajasthan fashion product");ps.setBigDecimal(6,price);ps.setBoolean(7,false);ps.setString(8,"PENDING");ps.setString(9,fabric);ps.setString(10,craft);ps.setString(11,region);return ps;},key);
        Long pid=key.getKey().longValue(); jdbc.update("INSERT INTO product_categories(product_id,category_id) VALUES(?,?)",pid,category); jdbc.update("INSERT INTO product_variants(product_id,sku,variant_name,price,active,size,color,stock_quantity) VALUES(?,?,?,?,TRUE,?,?,?)",pid,"SKU-"+pid,"Standard",price,"Free Size","Standard",0); return "redirect:/vendor/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(Principal principal,@PathVariable Long id){ jdbc.update("DELETE FROM products WHERE id=? AND vendor_id=?",id,vendorId(principal)); return "redirect:/vendor/products"; }

    @GetMapping("/orders") public String orders(Principal principal,Model model){
        Long vid=vendorId(principal); model.addAttribute("orders",jdbc.queryForList("SELECT DISTINCT o.id,o.order_number,o.status,o.total_amount,o.created_at,c.full_name FROM orders o JOIN order_items oi ON oi.order_id=o.id JOIN customers c ON c.id=o.customer_id WHERE oi.vendor_id=? ORDER BY o.id DESC",vid)); return "vendor/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(Principal principal,@PathVariable Long id,Model model){
        Long vid=vendorId(principal); if(!orderStatusService.belongsToVendor(id,vid)) throw new org.springframework.security.access.AccessDeniedException("Order belongs to another vendor");
        model.addAttribute("order",jdbc.queryForMap("SELECT o.*,c.full_name,c.email FROM orders o JOIN customers c ON c.id=o.customer_id WHERE o.id=?",id));
        model.addAttribute("items",jdbc.queryForList("SELECT oi.*,p.name,pv.sku,pv.size,pv.color FROM order_items oi JOIN product_variants pv ON pv.id=oi.variant_id JOIN products p ON p.id=pv.product_id WHERE oi.order_id=? AND oi.vendor_id=?",id,vid));
        model.addAttribute("timeline",orderStatusService.timeline(id));
        String currentStatus=jdbc.queryForObject("SELECT status FROM orders WHERE id=?",String.class,id);
        java.util.Set<String> allowed=orderStatusService.allowedNextStatuses(currentStatus);
        allowed=allowed.stream().filter(Set.of("CONFIRMED","PACKED","SHIPPED","OUT_FOR_DELIVERY")::contains).collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
        model.addAttribute("statuses",allowed);
        model.addAttribute("statusMessage",allowed.isEmpty()?"No further vendor action is available.":null);
        return "vendor/order-detail";
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatus(Principal principal,@PathVariable Long id,@RequestParam(required=false) String status){
        Long vid=vendorId(principal); if(!orderStatusService.belongsToVendor(id,vid)) throw new org.springframework.security.access.AccessDeniedException("Order belongs to another vendor");
        if(status==null||status.isBlank()) return "redirect:/vendor/orders/"+id+"?error=no-status";
        if(!Set.of("CONFIRMED","PACKED","SHIPPED","OUT_FOR_DELIVERY").contains(status)) return "redirect:/vendor/orders/"+id+"?error=invalid-status";
        String current=jdbc.queryForObject("SELECT status FROM orders WHERE id=?",String.class,id);
        if(!orderStatusService.allowedNextStatuses(current).contains(status)) return "redirect:/vendor/orders/"+id+"?error=invalid-transition";
        try { orderStatusService.updateStatus(id,current,status,"VENDOR:"+vid); }
        catch (IllegalArgumentException ex) { return "redirect:/vendor/orders/"+id+"?error=invalid-transition"; }
        return "redirect:/vendor/orders/"+id+"?updated=true";
    }

    @GetMapping("/orders/{id}/status")
    public String statusUrl(Principal principal,@PathVariable Long id){
        Long vid=vendorId(principal);
        if(!orderStatusService.belongsToVendor(id,vid)) throw new org.springframework.security.access.AccessDeniedException("Order belongs to another vendor");
        return "redirect:/vendor/orders/"+id;
    }

}