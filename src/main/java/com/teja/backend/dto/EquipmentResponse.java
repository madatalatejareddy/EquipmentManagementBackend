package com.teja.backend.dto;

import com.teja.backend.model.Equipment;

public record EquipmentResponse(
    Long id,
    String name,
    String category,
    String serialNumber,
    String conditionStatus,
    Integer quantity
) {
    public static EquipmentResponse from(Equipment equipment) {
        return new EquipmentResponse(
            equipment.getId(),
            equipment.getName(),
            equipment.getCategory(),
            equipment.getSerialNumber(),
            equipment.getConditionStatus(),
            equipment.getQuantity()
        );
    }
}
