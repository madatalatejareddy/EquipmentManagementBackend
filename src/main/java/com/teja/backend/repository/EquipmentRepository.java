package com.teja.backend.repository;

import com.teja.backend.model.Equipment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    Optional<Equipment> findBySerialNumber(String serialNumber);

    List<Equipment> findAllByActiveTrue();

    List<Equipment> findAllByActiveTrueAndQuantityGreaterThanOrderByNameAsc(Integer quantity);

    Optional<Equipment> findBySerialNumberAndActiveTrue(String serialNumber);
}
