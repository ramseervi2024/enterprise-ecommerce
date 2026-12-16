package com.rajvastra.ecommerce.customer;

import com.rajvastra.ecommerce.order.OrderStatusService;
import java.math.BigDecimal;
import java.security.Principal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {
    private final JdbcTemplate jdbc;
    private final OrderStatusService orderStatusService;
    public CustomerController(JdbcTemplate jdbc,OrderStatusService orderStatusService){this.jdbc=jdbc;this.orderStatusService=orderStatusService;}

    private Long customerId(Principal principal){return jdbc.queryForObject("SELECT customer_id FROM users WHERE email=?",Long.class,principal.getName());}

    @GetMapping
    public String dashboard(Principal principal,Model model){Long cid=customerId(principal);model.addAttribute("customer",jdbc.queryForMap("SELECT id,full_name,email,phone FROM customers WHERE id=?",cid));model.addAttribute("orders",jdbc.queryForList("SELECT id,order_number,status,total_amount,created_at FROM orders WHERE customer_id=? ORDER BY id DESC",cid));return "customer/dashboard";}

    @GetMapping("/cart") public String cart(Principal principal,Model model){Long cid=customerId(principal);model.addAttribute("items",jdbc.queryForList("SELECT ci.id,ci.quantity,pv.id variant_id,p.name,pv.variant_name,pv.size,pv.color,pv.price FROM cart_items ci JOIN carts c ON c.id=ci.cart_id JOIN product_variants pv ON pv.id=ci.variant_id JOIN products p ON p.id=pv.product_id WHERE c.customer_id=?",cid));return "customer/cart";}

    @PostMapping("/cart/add")
    public String addCart(Principal principal,@RequestParam Long variantId,@RequestParam(defaultValue="1") int quantity){Long cid=customerId(principal);jdbc.update("INSERT INTO carts(customer_id) SELECT ? WHERE NOT EXISTS(SELECT 1 FROM carts WHERE customer_id=?)",cid,cid);jdbc.update("INSERT INTO cart_items(cart_id,variant_id,quantity) SELECT id,?,? FROM carts WHERE customer_id=? ON DUPLICATE KEY UPDATE quantity=quantity+?",variantId,quantity,cid,quantity);return "redirect:/customer/cart";}

    @PostMapping("/cart/{id}/quantity")
    public String quantity(Principal principal,@PathVariable Long id,@RequestParam int quantity){if(quantity>0)jdbc.update("UPDATE cart_items ci JOIN carts c ON c.id=ci.cart_id SET ci.quantity=? WHERE ci.id=? AND c.customer_id=?",quantity,id,customerId(principal));return "redirect:/customer/cart";}

    @PostMapping("/cart/{id}/remove")
    public String remove(Principal principal,@PathVariable Long id){jdbc.update("DELETE ci FROM cart_items ci JOIN carts c ON c.id=ci.cart_id WHERE ci.id=? AND c.customer_id=?",id,customerId(principal));return "redirect:/customer/cart";}

    @GetMapping("/checkout") public String checkout(Principal principal,Model model){Long cid=customerId(principal);model.addAttribute("addresses",jdbc.queryForList("SELECT id,label,recipient_name,line1,city,state,postal_code,country FROM customer_addresses WHERE customer_id=?",cid));model.addAttribute("items",jdbc.queryForList("SELECT ci.quantity,pv.id variant_id,p.name,pv.price,p.vendor_id FROM cart_items ci JOIN carts c ON c.id=ci.cart_id JOIN product_variants pv ON pv.id=ci.variant_id JOIN products p ON p.id=pv.product_id WHERE c.customer_id=?",cid));return "customer/checkout";}

    @PostMapping("/checkout")
    @Transactional
    public String checkout(Principal principal,@RequestParam(required=false) Long addressId,Model model){
        Long cid=customerId(principal); List<Long> addressIds=jdbc.queryForList("SELECT id FROM customer_addresses WHERE customer_id=? ORDER BY is_default DESC,id LIMIT 1",Long.class,cid);
        if(addressId==null&&addressIds.isEmpty()) throw new IllegalStateException("Add a delivery address before checkout"); if(addressId==null) addressId=addressIds.get(0); final Long finalAddressId=addressId;
        List<java.util.Map<String,Object>> items=jdbc.queryForList("SELECT ci.quantity,pv.id variant_id,pv.price,p.vendor_id FROM cart_items ci JOIN carts c ON c.id=ci.cart_id JOIN product_variants pv ON pv.id=ci.variant_id JOIN products p ON p.id=pv.product_id WHERE c.customer_id=?",cid); if(items.isEmpty()) throw new IllegalStateException("Cart is empty");
        BigDecimal subtotal=BigDecimal.ZERO;
        for(java.util.Map<String,Object> item:items){int qty=((Number)item.get("quantity")).intValue();BigDecimal price=(BigDecimal)item.get("price");subtotal=subtotal.add(price.multiply(BigDecimal.valueOf(qty)));List<Integer> available=jdbc.queryForList("SELECT quantity_on_hand-reserved_quantity FROM inventory WHERE variant_id=? AND quantity_on_hand-reserved_quantity>=? ORDER BY quantity_on_hand DESC LIMIT 1",Integer.class,item.get("variant_id"),qty);if(available.isEmpty())throw new IllegalStateException("Insufficient stock for variant "+item.get("variant_id"));jdbc.update("UPDATE inventory SET quantity_on_hand=quantity_on_hand-?,reserved_quantity=reserved_quantity+0,version=version+1 WHERE variant_id=? AND quantity_on_hand-reserved_quantity>=?",qty,item.get("variant_id"),qty);}
        BigDecimal shipping=new BigDecimal("99");BigDecimal total=subtotal.add(shipping);final BigDecimal finalSubtotal=subtotal;String orderNumber="RV-"+System.currentTimeMillis()+"-"+cid;KeyHolder key=new GeneratedKeyHolder();
        jdbc.update(con->{PreparedStatement ps=con.prepareStatement("INSERT INTO orders(customer_id,shipping_address_id,order_number,status,subtotal,discount_amount,tax_amount,shipping_amount,total_amount) VALUES(?,?,?,?,?,?,0,?,?)",Statement.RETURN_GENERATED_KEYS);ps.setLong(1,cid);ps.setLong(2,finalAddressId);ps.setString(3,orderNumber);ps.setString(4,"CREATED");ps.setBigDecimal(5,finalSubtotal);ps.setBigDecimal(6,BigDecimal.ZERO);ps.setBigDecimal(7,shipping);ps.setBigDecimal(8,total);return ps;},key);Long orderId=key.getKey().longValue();
        for(java.util.Map<String,Object> item:items){int qty=((Number)item.get("quantity")).intValue();BigDecimal price=(BigDecimal)item.get("price");jdbc.update("INSERT INTO order_items(order_id,variant_id,vendor_id,quantity,unit_price,line_total) VALUES(?,?,?,?,?,?)",orderId,item.get("variant_id"),item.get("vendor_id"),qty,price,price.multiply(BigDecimal.valueOf(qty)));}
        jdbc.update("INSERT INTO order_status_history(order_id,status) VALUES(?,?)",orderId,"CREATED");jdbc.update("INSERT INTO payments(order_id,amount,method,status,idempotency_key) VALUES(?,?,?,?,?)",orderId,total,"MOCK","SUCCESS",UUID.randomUUID().toString());jdbc.update("DELETE ci FROM cart_items ci JOIN carts c ON c.id=ci.cart_id WHERE c.customer_id=?",cid);model.addAttribute("orderNumber",orderNumber);model.addAttribute("orderId",orderId);model.addAttribute("total",total);return "customer/order-confirmation";
    }

    @GetMapping("/orders") public String orders(Principal principal,Model model){model.addAttribute("orders",jdbc.queryForList("SELECT id,order_number,status,total_amount,created_at FROM orders WHERE customer_id=? ORDER BY id DESC",customerId(principal)));return "customer/orders";}

    @GetMapping("/orders/{id}")
    public String orderDetail(Principal principal,@PathVariable Long id,Model model){Long cid=customerId(principal);if(!orderStatusService.belongsToCustomer(id,cid))throw new org.springframework.security.access.AccessDeniedException("Order belongs to another customer");model.addAttribute("order",jdbc.queryForMap("SELECT o.*,ca.line1,ca.city,ca.state,ca.postal_code FROM orders o JOIN customer_addresses ca ON ca.id=o.shipping_address_id WHERE o.id=?",id));model.addAttribute("items",jdbc.queryForList("SELECT oi.*,p.name,pv.sku,pv.size,pv.color,v.name vendor_name FROM order_items oi JOIN product_variants pv ON pv.id=oi.variant_id JOIN products p ON p.id=pv.product_id JOIN vendors v ON v.id=oi.vendor_id WHERE oi.order_id=?",id));model.addAttribute("timeline",orderStatusService.timeline(id));return "customer/order-detail";}

    @PostMapping("/orders/{id}/cancel")
    @Transactional
    public String cancel(Principal principal,@PathVariable Long id){Long cid=customerId(principal);if(!orderStatusService.belongsToCustomer(id,cid))throw new org.springframework.security.access.AccessDeniedException("Order belongs to another customer");String current=jdbc.queryForObject("SELECT status FROM orders WHERE id=?",String.class,id);if(!Set.of("CREATED","CONFIRMED").contains(current))throw new IllegalArgumentException("Only newly placed or confirmed orders can be cancelled");jdbc.queryForList("SELECT variant_id,quantity FROM order_items WHERE order_id=?",java.util.Map.class,id).forEach(item->{Long variantId=((Number)item.get("variant_id")).longValue();int qty=((Number)item.get("quantity")).intValue();jdbc.update("UPDATE inventory SET quantity_on_hand=quantity_on_hand+?,reserved_quantity=GREATEST(reserved_quantity-?,0),version=version+1 WHERE variant_id=?",qty,qty,variantId);});orderStatusService.updateStatus(id,current,"CANCELLED","CUSTOMER:"+cid);return "redirect:/customer/orders/"+id;}

    @PostMapping("/orders/{id}/return")
    public String requestReturn(Principal principal,@PathVariable Long id,@RequestParam String reason){Long cid=customerId(principal);if(!orderStatusService.belongsToCustomer(id,cid))throw new org.springframework.security.access.AccessDeniedException("Order belongs to another customer");String current=jdbc.queryForObject("SELECT status FROM orders WHERE id=?",String.class,id);if(!"DELIVERED".equals(current))throw new IllegalArgumentException("Only delivered orders can be returned");Integer existing=jdbc.queryForObject("SELECT COUNT(*) FROM returns WHERE order_id=?",Integer.class,id);if(existing==0)jdbc.update("INSERT INTO returns(order_id,customer_id,reason,status) VALUES(?,?,?,?)",id,cid,reason,"REQUESTED");orderStatusService.updateStatus(id,current,"RETURN_REQUESTED","CUSTOMER:"+cid);return "redirect:/customer/orders/"+id;}
}