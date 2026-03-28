package com.teja.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record EquipmentRequest(
    @NotBlank(message = "Equipment name is required.") String name,
    @NotBlank(message = "Category is required.") String category,
    @NotBlank(message = "Serial number is required.") String serialNumber,
    @NotBlank(message = "Condition is required.") String conditionStatus,
    @Min(value = 0, message = "Quantity must be 0 or more.") Integer quantity
) {
}
