package com.teja.backend.controller;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "ok",
            "service", "backend"
        );
    }

    @GetMapping("/modules")
    public Map<String, List<String>> modules() {
        return Map.of(
            "modules",
            List.of("login", "admin-dashboard", "user-dashboard", "rental-return")
        );
    }
}
