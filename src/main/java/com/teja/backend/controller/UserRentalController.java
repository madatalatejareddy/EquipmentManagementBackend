package com.teja.backend.controller;

import com.teja.backend.dto.EquipmentResponse;
import com.teja.backend.dto.RentalRequest;
import com.teja.backend.dto.RentalResponse;
import com.teja.backend.model.User;
import com.teja.backend.service.AuthService;
import com.teja.backend.service.UserRentalService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserRentalController {

    private final AuthService authService;
    private final UserRentalService userRentalService;

    public UserRentalController(AuthService authService, UserRentalService userRentalService) {
        this.authService = authService;
        this.userRentalService = userRentalService;
    }

    @GetMapping("/equipment")
    public ResponseEntity<List<EquipmentResponse>> searchEquipment(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String condition
    ) {
        authService.authorizeRequest(authorizationHeader, "user");
        return ResponseEntity.ok(userRentalService.searchAvailableEquipment(search, category, condition));
    }

    @GetMapping("/rentals")
    public ResponseEntity<List<RentalResponse>> listRentals(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        User user = authService.authorizeRequest(authorizationHeader, "user");
        return ResponseEntity.ok(userRentalService.listUserRentals(user.getId()));
    }

    @PostMapping("/rentals")
    public ResponseEntity<RentalResponse> rentEquipment(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @Valid @RequestBody RentalRequest request
    ) {
        User user = authService.authorizeRequest(authorizationHeader, "user");
        return ResponseEntity.ok(userRentalService.rentEquipment(user.getId(), request));
    }

    @PostMapping("/rentals/{rentalId}/return")
    public ResponseEntity<RentalResponse> returnEquipment(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @PathVariable Long rentalId
    ) {
        User user = authService.authorizeRequest(authorizationHeader, "user");
        return ResponseEntity.ok(userRentalService.returnRental(user.getId(), rentalId));
    }
}
