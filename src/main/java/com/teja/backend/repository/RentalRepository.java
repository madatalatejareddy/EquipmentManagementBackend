package com.teja.backend.repository;

import com.teja.backend.model.Rental;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUserIdOrderByRentedAtDesc(Long userId);

    long countByUserIdAndReturnedAtIsNull(Long userId);

    boolean existsByUserIdAndReturnedAtIsNullAndDueDateBefore(Long userId, LocalDate dueDate);

    Optional<Rental> findByIdAndUserId(Long id, Long userId);
}
