package com.rajvastra.ecommerce.security;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    private final JdbcTemplate jdbc;

    public DatabaseUserDetailsService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserDetailsRow> rows = jdbc.query("SELECT email,password_hash,role,enabled FROM users WHERE email=?",
            (rs,n) -> new UserDetailsRow(rs.getString("email"), rs.getString("password_hash"), rs.getString("role"), rs.getBoolean("enabled")), username);
        if (rows.isEmpty()) throw new UsernameNotFoundException("Unknown account: " + username);
        UserDetailsRow row = rows.get(0);
        return User.withUsername(row.email()).password(row.passwordHash()).authorities(List.of(new SimpleGrantedAuthority("ROLE_" + row.role())))
            .disabled(!row.enabled()).build();
    }

    private record UserDetailsRow(String email, String passwordHash, String role, boolean enabled) {}
}

