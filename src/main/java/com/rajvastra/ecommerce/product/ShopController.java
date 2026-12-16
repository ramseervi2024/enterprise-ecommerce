package com.rajvastra.ecommerce.product;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ShopController {
    private final JdbcTemplate jdbc;

    public ShopController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/shop")
    public String shop(@RequestParam(defaultValue="") String query,
                       @RequestParam(required=false) Long category,
                       @RequestParam(defaultValue="latest") String sort,
                       @RequestParam(defaultValue="0") int page,
                       Model model) {
        int size = 12;
        String orderBy = switch(sort) { case "priceLow" -> "p.base_price ASC"; case "priceHigh" -> "p.base_price DESC"; default -> "p.id DESC"; };
        String sql = "SELECT p.id,p.name,p.description,p.base_price,p.discount_percent,p.fabric,p.craft_technique,p.vendor_id,COALESCE(MIN(v.stock_quantity),0) stock FROM products p "
            + "JOIN product_variants v ON v.product_id=p.id "
            + (category == null ? "" : "JOIN product_categories pc ON pc.product_id=p.id AND pc.category_id=? ")
            + "WHERE p.active=TRUE AND p.approval_status='APPROVED' AND p.name LIKE ? GROUP BY p.id,p.name,p.description,p.base_price,p.discount_percent,p.fabric,p.craft_technique,p.vendor_id "
            + "ORDER BY "+orderBy+" LIMIT ? OFFSET ?";
        Object[] args;
        if(category==null) args = new Object[]{"%"+query+"%",size,size*page};
        else args = new Object[]{category,"%"+query+"%",size,size*page};
        List<Map<String,Object>> products = jdbc.queryForList(sql,args);
        model.addAttribute("products",products);
        model.addAttribute("categories",jdbc.queryForList("SELECT id,name,slug FROM categories WHERE parent_id IS NULL ORDER BY name"));
        model.addAttribute("query",query); model.addAttribute("category",category); model.addAttribute("sort",sort); model.addAttribute("page",page);
        return "shop/list";
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, Model model) {
        List<Map<String,Object>> products = jdbc.queryForList("SELECT p.*,v.name AS vendor_name FROM products p LEFT JOIN vendors v ON v.id=p.vendor_id WHERE p.id=? AND p.approval_status='APPROVED'",id);
        if(products.isEmpty()) return "error/404";
        model.addAttribute("product",products.get(0));
        model.addAttribute("variants",jdbc.queryForList("SELECT id,sku,variant_name,size,color,stock_quantity,price FROM product_variants WHERE product_id=?",id));
        model.addAttribute("reviews",jdbc.queryForList("SELECT r.rating,r.comment,r.created_at,c.full_name FROM product_reviews r JOIN customers c ON c.id=r.customer_id WHERE r.product_id=? ORDER BY r.created_at DESC LIMIT 10",id));
        return "shop/detail";
    }
}
