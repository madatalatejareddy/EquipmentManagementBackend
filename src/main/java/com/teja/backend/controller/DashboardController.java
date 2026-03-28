package com.teja.backend.controller;

import com.teja.backend.dto.DashboardResponse;
import com.teja.backend.model.User;
import com.teja.backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final AuthService authService;

    public DashboardController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/admin/dashboard")
    public ResponseEntity<DashboardResponse> adminDashboard(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        User user = authService.authorizeRequest(authorizationHeader, "admin");
        return ResponseEntity.ok(
            new DashboardResponse(
                "Welcome to the admin dashboard, " + user.getName() + ".",
                user.getRole()
            )
        );
    }

    @GetMapping("/user/dashboard")
    public ResponseEntity<DashboardResponse> userDashboard(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        User user = authService.authorizeRequest(authorizationHeader, "user");
        return ResponseEntity.ok(
            new DashboardResponse(
                "Welcome to the user dashboard, " + user.getName() + ".",
                user.getRole()
            )
        );
    }
}
