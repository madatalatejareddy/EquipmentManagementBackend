package com.teja.backend.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.teja.backend.model.Equipment;
import com.teja.backend.model.User;
import com.teja.backend.repository.EquipmentRepository;
import com.teja.backend.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(
        UserRepository userRepository,
        EquipmentRepository equipmentRepository,
        PasswordEncoder passwordEncoder
    ) {
        return args -> {
            List<User> defaultUsers = List.of(
                new User(
                    null,
                    "admin",
                    "admin@gmail.com",
                    passwordEncoder.encode("admin123"),
                    "admin",
                    "System Admin"
                ),
                new User(
                    null,
                    "user",
                    "user@gmail.com",
                    passwordEncoder.encode("user123"),
                    "user",
                    "Equipment User"
                )
            );

            for (User user : defaultUsers) {
                User existingUser = userRepository.findByUsername(user.getUsername()).orElse(null);
                if (existingUser == null) {
                    userRepository.save(user);
                    continue;
                }

                if (existingUser.getEmail() == null || existingUser.getEmail().isBlank()) {
                    existingUser.setEmail(user.getEmail());
                }

                if (existingUser.getActive() == null || !existingUser.getActive()) {
                    existingUser.setActive(true);
                }

                userRepository.save(existingUser);
            }

            List<Equipment> existingEquipment = equipmentRepository.findAll();
            for (Equipment equipment : existingEquipment) {
                if (equipment.getActive() == null) {
                    equipment.setActive(true);
                    equipmentRepository.save(equipment);
                }
            }

//            if (equipmentRepository.findAllByActiveTrue().isEmpty()) {
//                equipmentRepository.saveAll(
//                    List.of(
//                        new com.teja.backend.model.Equipment(
//                            null,
//                            "Projector",
//                            "Electronics",
//                            "PROJ-1001",
//                            "Good",
//                            4
//                        ),
//                        new com.teja.backend.model.Equipment(
//                            null,
//                            "Cordless Drill",
//                            "Tools",
//                            "DRILL-2001",
//                            "Excellent",
//                            7
//                        )
//                    )
//                );
//            }
        };
    }
}
