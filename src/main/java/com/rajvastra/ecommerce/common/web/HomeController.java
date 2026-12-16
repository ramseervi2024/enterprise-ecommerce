package com.rajvastra.ecommerce.common.web;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final JdbcTemplate jdbc;
    public HomeController(JdbcTemplate jdbc){this.jdbc=jdbc;}

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "RAJVAStra – Rajasthan Ethnic Fashion");
        model.addAttribute("categories",jdbc.queryForList("SELECT id,name,slug FROM categories ORDER BY id"));
        model.addAttribute("featured",jdbc.queryForList("SELECT p.id,p.name,p.base_price,p.discount_percent,p.fabric,p.vendor_id,COALESCE(MIN(v.stock_quantity),0) stock FROM products p JOIN product_variants v ON v.product_id=p.id WHERE p.active=TRUE AND p.approval_status='APPROVED' GROUP BY p.id,p.name,p.base_price,p.discount_percent,p.fabric,p.vendor_id ORDER BY p.id DESC LIMIT 8"));
        model.addAttribute("banners",jdbc.queryForList("SELECT title,subtitle,image_url,link_url FROM banners WHERE active=TRUE ORDER BY position"));
        return "home";
    }
}
