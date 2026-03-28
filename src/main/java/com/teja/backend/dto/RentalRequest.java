package com.teja.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RentalRequest(
    @NotNull(message = "Equipment is required.") Long equipmentId,
    @NotNull(message = "Rental duration is required.")
    @Min(value = 1, message = "Rental duration must be at least 1 day.")
    @Max(value = 30, message = "Rental duration cannot exceed 30 days.")
    Integer rentalDays
) {
}
