package com.rajvastra.ecommerce.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductApiController {
    private final JdbcTemplate jdbc;
    public ProductApiController(JdbcTemplate jdbc){this.jdbc=jdbc;}

    @GetMapping
    public List<Map<String,Object>> list(@RequestParam(defaultValue="") String query){return jdbc.queryForList("SELECT id,name,base_price,fabric,craft_technique,regional_origin,approval_status,active FROM products WHERE active=TRUE AND approval_status='APPROVED' AND name LIKE ? ORDER BY id DESC","%"+query+"%");}

    @GetMapping("/{id}")
    public Map<String,Object> get(@PathVariable Long id){return jdbc.queryForMap("SELECT id,name,description,base_price,discount_percent,fabric,craft_technique,regional_origin,approval_status,active,vendor_id FROM products WHERE id=?",id);}

    @PostMapping
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(@Valid @RequestBody ProductRequest request,Principal principal){
        Long vendorId=null;
        if(principal!=null&&principal.getName()!=null){vendorId=jdbc.query("SELECT vendor_id FROM users WHERE email=?",rs->{if(rs.next()) return rs.getObject("vendor_id",Long.class);return null;},principal.getName());}
        String slug=request.name().toLowerCase().replaceAll("[^a-z0-9]+","-");
        jdbc.update("INSERT INTO products(vendor_id,name,slug,description,base_price,active,approval_status,fabric,craft_technique,regional_origin,discount_percent) VALUES(?,?,?,?,?,?, 'PENDING',?,?,?,?)",vendorId,request.name(),slug,request.description(),request.price(),false,request.fabric(),request.craft(),request.region(),request.discount());
        Long id=jdbc.queryForObject("SELECT id FROM products WHERE slug=?",Long.class,slug);
        return get(id);
    }

    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    public Map<String,Object> update(@PathVariable Long id,@Valid @RequestBody ProductRequest request,Principal principal){
        if(isVendorPrincipal(principal)){jdbc.update("UPDATE products SET name=?,description=?,base_price=?,fabric=?,craft_technique=?,regional_origin=?,discount_percent=? WHERE id=? AND vendor_id=(SELECT vendor_id FROM users WHERE email=?)",request.name(),request.description(),request.price(),request.fabric(),request.craft(),request.region(),request.discount(),id,principal.getName());}
        else jdbc.update("UPDATE products SET name=?,description=?,base_price=?,fabric=?,craft_technique=?,regional_origin=?,discount_percent=? WHERE id=?",request.name(),request.description(),request.price(),request.fabric(),request.craft(),request.region(),request.discount(),id);
        return get(id);
    }

    @PatchMapping("/{id}/status") @PreAuthorize("hasRole('ADMIN')")
    public Map<String,Object> status(@PathVariable Long id,@RequestParam String status,@RequestParam(required=false) String reason){jdbc.update("UPDATE products SET approval_status=?,rejection_reason=? WHERE id=?",status,reason,id);return get(id);}

    @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,Principal principal){if(isVendorPrincipal(principal))jdbc.update("DELETE FROM products WHERE id=? AND vendor_id=(SELECT vendor_id FROM users WHERE email=?)",id,principal.getName());else jdbc.update("DELETE FROM products WHERE id=?",id);}

    private boolean isVendorPrincipal(Principal principal){return principal!=null&&"VENDOR".equals(jdbc.queryForObject("SELECT role FROM users WHERE email=?",String.class,principal.getName()));}

    public record ProductRequest(@NotBlank String name,String description,@Positive BigDecimal price,BigDecimal discount,
                                 String fabric,String craft,String region){ }
}
