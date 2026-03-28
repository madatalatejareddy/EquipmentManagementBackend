package com.teja.backend.service;

import com.teja.backend.dto.EquipmentResponse;
import com.teja.backend.dto.RentalRequest;
import com.teja.backend.dto.RentalResponse;
import com.teja.backend.exception.ApiException;
import com.teja.backend.model.Equipment;
import com.teja.backend.model.Rental;
import com.teja.backend.model.User;
import com.teja.backend.repository.EquipmentRepository;
import com.teja.backend.repository.RentalRepository;
import com.teja.backend.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserRentalService {

    private static final int MAX_ACTIVE_RENTALS = 3;

    private final EquipmentRepository equipmentRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public UserRentalService(
        EquipmentRepository equipmentRepository,
        RentalRepository rentalRepository,
        UserRepository userRepository
    ) {
        this.equipmentRepository = equipmentRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    public List<EquipmentResponse> searchAvailableEquipment(
        String search,
        String category,
        String conditionStatus
    ) {
        String normalizedSearch = normalize(search);
        String normalizedCategory = normalize(category);
        String normalizedCondition = normalize(conditionStatus);

        return equipmentRepository
            .findAllByActiveTrueAndQuantityGreaterThanOrderByNameAsc(0)
            .stream()
            .filter((equipment) -> matches(equipment.getName(), normalizedSearch) ||
                matches(equipment.getCategory(), normalizedSearch) ||
                matches(equipment.getSerialNumber(), normalizedSearch))
            .filter((equipment) -> normalizedCategory.isEmpty() || containsIgnoreCase(
                equipment.getCategory(),
                normalizedCategory
            ))
            .filter((equipment) -> normalizedCondition.isEmpty() || containsIgnoreCase(
                equipment.getConditionStatus(),
                normalizedCondition
            ))
            .map(EquipmentResponse::from)
            .toList();
    }

    public List<RentalResponse> listUserRentals(Long userId) {
        return rentalRepository.findByUserIdOrderByRentedAtDesc(userId).stream().map(RentalResponse::from).toList();
    }

    @Transactional
    public RentalResponse rentEquipment(Long userId, RentalRequest request) {
        User user = userRepository
            .findById(userId)
            .filter(User::getActive)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        if (rentalRepository.countByUserIdAndReturnedAtIsNull(userId) >= MAX_ACTIVE_RENTALS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can only rent up to 3 items at a time.");
        }

        if (rentalRepository.existsByUserIdAndReturnedAtIsNullAndDueDateBefore(userId, LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Return overdue equipment before renting another item.");
        }

        Equipment equipment = equipmentRepository
            .findById(request.equipmentId())
            .filter(Equipment::getActive)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Equipment not found."));

        if (equipment.getQuantity() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This equipment is currently unavailable.");
        }

        equipment.setQuantity(equipment.getQuantity() - 1);
        equipmentRepository.save(equipment);

        Rental rental = new Rental();
        rental.setUser(user);
        rental.setEquipment(equipment);
        rental.setRentalDays(request.rentalDays());
        rental.setRentedAt(LocalDateTime.now());
        rental.setDueDate(LocalDate.now().plusDays(request.rentalDays()));

        return RentalResponse.from(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse returnRental(Long userId, Long rentalId) {
        Rental rental = rentalRepository
            .findByIdAndUserId(rentalId, userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Rental record not found."));

        if (rental.getReturnedAt() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This equipment has already been returned.");
        }

        Equipment equipment = rental.getEquipment();
        equipment.setQuantity(equipment.getQuantity() + 1);
        equipmentRepository.save(equipment);

        rental.setReturnedAt(LocalDateTime.now());
        return RentalResponse.from(rentalRepository.save(rental));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private boolean matches(String value, String query) {
        return query.isEmpty() || containsIgnoreCase(value, query);
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}
