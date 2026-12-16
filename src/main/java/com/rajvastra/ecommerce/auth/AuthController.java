package com.rajvastra.ecommerce.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    public AuthController(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login") public String login() { return "auth/login"; }

    @GetMapping("/register") public String register(Model model) {
        model.addAttribute("registration", new RegistrationRequest("","","",""));
        return "auth/register";
    }

    @PostMapping("/register")
    @Transactional
    public String register(@Valid @ModelAttribute("registration") RegistrationRequest request,
                           BindingResult binding, Model model) {
        if (binding.hasErrors()) return "auth/register";
        String email = request.email().trim().toLowerCase();
        Integer exists = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email=?", Integer.class, email);
        if (exists != null && exists > 0) {
            binding.rejectValue("email", "email.taken", "This email is already registered");
            return "auth/register";
        }
        KeyHolder customerKey = new GeneratedKeyHolder();
        jdbc.update(con -> { PreparedStatement ps = con.prepareStatement("INSERT INTO customers(email,password_hash,full_name,phone,status) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS); ps.setString(1,email); ps.setString(2,passwordEncoder.encode(request.password())); ps.setString(3,request.fullName().trim()); ps.setString(4,request.phone()); ps.setString(5,"ACTIVE"); return ps; }, customerKey);
        Long customerId = customerKey.getKey().longValue();
        jdbc.update("INSERT INTO users(email,password_hash,role,enabled,customer_id) VALUES(?,?,?,?,?)", email,passwordEncoder.encode(request.password()),"CUSTOMER",true,customerId);
        jdbc.update("INSERT INTO customer_profiles(customer_id,preferred_language,loyalty_tier) VALUES(?,?,?)",customerId,"en","BRONZE");
        jdbc.update("INSERT INTO carts(customer_id) VALUES(?)",customerId);
        model.addAttribute("registered", true);
        return "auth/login";
    }

    @GetMapping("/forgot-password") public String forgot() { return "auth/forgot-password"; }

    @PostMapping("/forgot-password")
    @Transactional
    public String forgotPassword(@org.springframework.web.bind.annotation.RequestParam String email, Model model) {
        List<Long> ids = jdbc.queryForList("SELECT id FROM users WHERE email=?",Long.class,email.trim().toLowerCase());
        if (!ids.isEmpty()) {
            jdbc.update("INSERT INTO password_reset_tokens(user_id,token,expires_at) VALUES(?,?,DATE_ADD(NOW(),INTERVAL 30 MINUTE))",ids.get(0),UUID.randomUUID().toString());
        }
        model.addAttribute("message","If the account exists, reset instructions have been generated.");
        return "auth/forgot-password";
    }

    public record RegistrationRequest(@NotBlank @Size(max=150) String fullName,
                                      @NotBlank @Email String email,
                                      @Size(max=30) String phone,
                                      @NotBlank @Size(min=8,max=100) String password) {}
}
