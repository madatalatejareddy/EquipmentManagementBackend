package com.teja.backend.dto;

import com.teja.backend.model.Rental;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RentalResponse(
    Long id,
    Long equipmentId,
    String equipmentName,
    String category,
    String serialNumber,
    String conditionStatus,
    Integer rentalDays,
    LocalDateTime rentedAt,
    LocalDate dueDate,
    LocalDateTime returnedAt,
    boolean overdue
) {
    public static RentalResponse from(Rental rental) {
        boolean overdue = rental.getReturnedAt() == null && rental.getDueDate().isBefore(LocalDate.now());

        return new RentalResponse(
            rental.getId(),
            rental.getEquipment().getId(),
            rental.getEquipment().getName(),
            rental.getEquipment().getCategory(),
            rental.getEquipment().getSerialNumber(),
            rental.getEquipment().getConditionStatus(),
            rental.getRentalDays(),
            rental.getRentedAt(),
            rental.getDueDate(),
            rental.getReturnedAt(),
            overdue
        );
    }
}
