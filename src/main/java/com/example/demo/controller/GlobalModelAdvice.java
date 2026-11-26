package com.example.demo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalModelAdvice {

    private final JdbcTemplate jdbcTemplate;

    public GlobalModelAdvice(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @ModelAttribute
    public void addGlobalAttributes(HttpServletRequest request, Authentication authentication, Model model) {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            model.addAttribute("_csrf", csrfToken);
        }

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            String username = authentication.getName();
            try {
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT nombre, apellido, rol FROM usuarios WHERE username = ? LIMIT 1",
                    username
                );
                if (!rows.isEmpty()) {
                    Map<String, Object> row = rows.get(0);
                    String nombre = (row.get("nombre") != null ? row.get("nombre").toString() : "")
                        + (row.get("apellido") != null ? " " + row.get("apellido").toString() : "");
                    model.addAttribute("usuarioNombre", nombre.trim().isEmpty() ? username : nombre.trim());
                    model.addAttribute("usuarioRol", row.get("rol") != null ? row.get("rol").toString() : "ABOGADO");
                    return;
                }
            } catch (Exception ignored) {
            }
            model.addAttribute("usuarioNombre", username);
            model.addAttribute("usuarioRol", "ABOGADO");
        }
    }
}
