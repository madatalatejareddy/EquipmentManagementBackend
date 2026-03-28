package com.teja.backend.service;

import com.teja.backend.dto.AdminUserRequest;
import com.teja.backend.dto.AdminUserResponse;
import com.teja.backend.dto.EquipmentRequest;
import com.teja.backend.dto.EquipmentResponse;
import com.teja.backend.exception.ApiException;
import com.teja.backend.model.Equipment;
import com.teja.backend.model.User;
import com.teja.backend.repository.EquipmentRepository;
import com.teja.backend.repository.UserRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminManagementService {

    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminManagementService(
        EquipmentRepository equipmentRepository,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<EquipmentResponse> listEquipment() {
        return equipmentRepository.findAllByActiveTrue().stream().map(EquipmentResponse::from).toList();
    }

    @Transactional
    public EquipmentResponse createEquipment(EquipmentRequest request) {
        ensureSerialNumberAvailable(request.serialNumber().trim(), null);

        Equipment equipment = new Equipment(
            null,
            request.name().trim(),
            request.category().trim(),
            request.serialNumber().trim(),
            request.conditionStatus().trim(),
            request.quantity()
        );
        return EquipmentResponse.from(saveEquipment(equipment));
    }

    @Transactional
    public EquipmentResponse updateEquipment(Long id, EquipmentRequest request) {
        Equipment equipment = equipmentRepository
            .findById(id)
            .filter(Equipment::getActive)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Equipment not found."));

        ensureSerialNumberAvailable(request.serialNumber().trim(), id);

        equipment.setName(request.name().trim());
        equipment.setCategory(request.category().trim());
        equipment.setSerialNumber(request.serialNumber().trim());
        equipment.setConditionStatus(request.conditionStatus().trim());
        equipment.setQuantity(request.quantity());

        return EquipmentResponse.from(saveEquipment(equipment));
    }

    @Transactional
    public void deleteEquipment(Long id) {
        Equipment equipment = equipmentRepository.findById(id).filter(Equipment::getActive).orElse(null);
        if (equipment == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Equipment not found.");
        }

        equipment.setActive(false);
        equipmentRepository.save(equipment);
    }

    public List<AdminUserResponse> listUsers() {
        return userRepository.findAllByActiveTrue().stream().map(AdminUserResponse::from).toList();
    }

    @Transactional
    public AdminUserResponse createUser(AdminUserRequest request) {
        validatePasswordForCreate(request.password());
        validateUniqueUserFields(request.username().trim(), request.email().trim(), null);

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(request.email().trim());
        user.setUsername(request.username().trim());
        user.setRole(normalizeRole(request.role()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        return AdminUserResponse.from(saveUser(user));
    }

    @Transactional
    public AdminUserResponse updateUser(Long id, AdminUserRequest request, Long currentAdminId) {
        User user = userRepository
            .findById(id)
            .filter(User::getActive)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        validateUniqueUserFields(request.username().trim(), request.email().trim(), id);

        user.setName(request.name().trim());
        user.setEmail(request.email().trim());
        user.setUsername(request.username().trim());
        user.setRole(normalizeRole(request.role()));

        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password().trim()));
        }

        if (currentAdminId != null && currentAdminId.equals(user.getId()) && !"admin".equals(user.getRole())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot remove your own admin role.");
        }

        return AdminUserResponse.from(saveUser(user));
    }

    @Transactional
    public void deleteUser(Long id, Long currentAdminId) {
        if (currentAdminId != null && currentAdminId.equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot delete your own account.");
        }

        User user = userRepository.findById(id).filter(User::getActive).orElse(null);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found.");
        }

        user.setActive(false);
        userRepository.save(user);
    }

    private String normalizeRole(String role) {
        String normalizedRole = role.trim().toLowerCase();
        if (!"admin".equals(normalizedRole) && !"user".equals(normalizedRole)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Role must be admin or user.");
        }

        return normalizedRole;
    }

    private void validatePasswordForCreate(String password) {
        if (password == null || password.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password is required.");
        }
    }

    private void validateUniqueUserFields(String username, String email, Long currentUserId) {
        userRepository.findByUsernameAndActiveTrue(username).ifPresent((existingUser) -> {
            if (!existingUser.getId().equals(currentUserId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Username already exists.");
            }
        });

        userRepository.findByEmailAndActiveTrue(email).ifPresent((existingUser) -> {
            if (!existingUser.getId().equals(currentUserId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Email already exists.");
            }
        });
    }

    private void ensureSerialNumberAvailable(String serialNumber, Long currentEquipmentId) {
        equipmentRepository.findBySerialNumberAndActiveTrue(serialNumber).ifPresent((equipment) -> {
            if (!equipment.getId().equals(currentEquipmentId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Serial number already exists.");
            }
        });
    }

    private Equipment saveEquipment(Equipment equipment) {
        try {
            return equipmentRepository.save(equipment);
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unable to save equipment.");
        }
    }

    private User saveUser(User user) {
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unable to save user.");
        }
    }
}
