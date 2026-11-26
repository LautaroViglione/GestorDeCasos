package com.example.demo.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final JdbcTemplate jdbcTemplate;

    public UsuarioDetailsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT id, username, password, rol, activo FROM usuarios WHERE username = ? LIMIT 1",
            username
        );

        if (rows.isEmpty()) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }

        Map<String, Object> row = rows.get(0);

        Object activoObj = row.get("activo");
        boolean activo = Boolean.TRUE.equals(activoObj)
            || "true".equalsIgnoreCase(String.valueOf(activoObj))
            || "t".equalsIgnoreCase(String.valueOf(activoObj))
            || "1".equals(String.valueOf(activoObj));

        String rol = row.get("rol") != null ? row.get("rol").toString().trim().toUpperCase() : "ABOGADO";
        String rolConPrefijo = rol.startsWith("ROLE_") ? rol : "ROLE_" + rol;

        return User.builder()
            .username(row.get("username").toString())
            .password(row.get("password").toString())
            .authorities(List.of(new SimpleGrantedAuthority(rolConPrefijo)))
            .disabled(!activo)
            .build();
    }
}
