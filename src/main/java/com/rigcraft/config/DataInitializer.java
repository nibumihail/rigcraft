package com.rigcraft.config;

import com.rigcraft.entity.*;
import com.rigcraft.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDatabase(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ComponentRepository componentRepository,
            PcBuildRepository pcBuildRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() == 0) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@rigcraft.ro")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .enabled(true)
                        .build();

                User editor = User.builder()
                        .username("editor")
                        .email("editor@rigcraft.ro")
                        .password(passwordEncoder.encode("editor123"))
                        .role(Role.EDITOR)
                        .enabled(true)
                        .build();

                User viewer = User.builder()
                        .username("viewer")
                        .email("viewer@rigcraft.ro")
                        .password(passwordEncoder.encode("viewer123"))
                        .role(Role.VIEWER)
                        .enabled(true)
                        .build();

                userRepository.saveAll(List.of(admin, editor, viewer));
            }

            if (categoryRepository.count() == 0) {
                Category cpu = categoryRepository.save(Category.builder().name("CPU").description("Procesoare desktop").build());
                Category gpu = categoryRepository.save(Category.builder().name("GPU").description("Placi video dedicate").build());
                Category ram = categoryRepository.save(Category.builder().name("RAM").description("Memorii DDR4 / DDR5").build());
                Category ssd = categoryRepository.save(Category.builder().name("SSD").description("Stocare NVMe / SATA").build());
                Category mobo = categoryRepository.save(Category.builder().name("Motherboard").description("Placi de baza").build());
                Category psu = categoryRepository.save(Category.builder().name("PSU").description("Surse de alimentare").build());
                Category pcCase = categoryRepository.save(Category.builder().name("Case").description("Carcase PC").build());

                Component i5 = componentRepository.save(Component.builder()
                        .name("Core i5-14400F")
                        .brand("Intel")
                        .specs("LGA1700, 10C/16T, 4.7GHz")
                        .conditionType(ConditionType.NEW)
                        .tdpWatts(65)
                        .purchasePrice(new BigDecimal("920.00"))
                        .stockQuantity(6)
                        .category(cpu)
                        .build());

                Component ryzen5 = componentRepository.save(Component.builder()
                        .name("Ryzen 5 5600")
                        .brand("AMD")
                        .specs("AM4, 6C/12T, 4.4GHz")
                        .conditionType(ConditionType.REFURBISHED)
                        .tdpWatts(65)
                        .purchasePrice(new BigDecimal("480.00"))
                        .stockQuantity(8)
                        .category(cpu)
                        .build());

                Component rtx4060Ti = componentRepository.save(Component.builder()
                        .name("GeForce RTX 4060 Ti 8GB")
                        .brand("NVIDIA")
                        .specs("8GB GDDR6, PCIe 4.0, DLSS 3")
                        .conditionType(ConditionType.NEW)
                        .tdpWatts(160)
                        .purchasePrice(new BigDecimal("1950.00"))
                        .stockQuantity(4)
                        .category(gpu)
                        .build());

                Component rx6600 = componentRepository.save(Component.builder()
                        .name("Radeon RX 6600 8GB")
                        .brand("AMD")
                        .specs("8GB GDDR6, PCIe 4.0")
                        .conditionType(ConditionType.REFURBISHED)
                        .tdpWatts(132)
                        .purchasePrice(new BigDecimal("780.00"))
                        .stockQuantity(5)
                        .category(gpu)
                        .build());

                Component ram32 = componentRepository.save(Component.builder()
                        .name("Vengeance 32GB DDR5 6000MHz")
                        .brand("Corsair")
                        .specs("2x16GB, CL36, EXPO/XMP")
                        .conditionType(ConditionType.NEW)
                        .tdpWatts(10)
                        .purchasePrice(new BigDecimal("520.00"))
                        .stockQuantity(10)
                        .category(ram)
                        .build());

                Component ram16 = componentRepository.save(Component.builder()
                        .name("Fury Beast 16GB DDR4 3200MHz")
                        .brand("Kingston")
                        .specs("2x8GB, CL16")
                        .conditionType(ConditionType.REFURBISHED)
                        .tdpWatts(8)
                        .purchasePrice(new BigDecimal("170.00"))
                        .stockQuantity(12)
                        .category(ram)
                        .build());

                Component ssd1tb = componentRepository.save(Component.builder()
                        .name("990 EVO 1TB NVMe")
                        .brand("Samsung")
                        .specs("PCIe 4.0 M.2, 5000 MB/s")
                        .conditionType(ConditionType.NEW)
                        .tdpWatts(5)
                        .purchasePrice(new BigDecimal("360.00"))
                        .stockQuantity(9)
                        .category(ssd)
                        .build());

                Component moboB760 = componentRepository.save(Component.builder()
                        .name("PRO B760M-P DDR5")
                        .brand("MSI")
                        .specs("LGA1700, mATX, DDR5")
                        .conditionType(ConditionType.NEW)
                        .tdpWatts(35)
                        .purchasePrice(new BigDecimal("540.00"))
                        .stockQuantity(5)
                        .category(mobo)
                        .build());

                Component moboB550 = componentRepository.save(Component.builder()
                        .name("B550M DS3H")
                        .brand("Gigabyte")
                        .specs("AM4, mATX, DDR4")
                        .conditionType(ConditionType.REFURBISHED)
                        .tdpWatts(30)
                        .purchasePrice(new BigDecimal("320.00"))
                        .stockQuantity(6)
                        .category(mobo)
                        .build());

                Component psu650 = componentRepository.save(Component.builder()
                        .name("MWE Bronze 650W V2")
                        .brand("Cooler Master")
                        .specs("80+ Bronze, 650W")
                        .conditionType(ConditionType.NEW)
                        .tdpWatts(0)
                        .purchasePrice(new BigDecimal("310.00"))
                        .stockQuantity(7)
                        .category(psu)
                        .build());

                Component caseMesh = componentRepository.save(Component.builder()
                        .name("4000D Airflow")
                        .brand("Corsair")
                        .specs("Mid-Tower ATX, Mesh Front")
                        .conditionType(ConditionType.NEW)
                        .tdpWatts(10)
                        .purchasePrice(new BigDecimal("420.00"))
                        .stockQuantity(5)
                        .category(pcCase)
                        .build());

                User editorUser = userRepository.findByUsername("editor").orElse(null);

                PcBuild gamingBuild = PcBuild.builder()
                        .buildName("RigCraft Shadow 4060Ti")
                        .targetUse(TargetUse.GAMING)
                        .salePrice(new BigDecimal("5950.00"))
                        .status(BuildStatus.READY_FOR_SALE)
                        .createdBy(editorUser)
                        .build();

                gamingBuild.getItems().addAll(List.of(
                        BuildItem.builder().pcBuild(gamingBuild).component(i5).quantity(1).build(),
                        BuildItem.builder().pcBuild(gamingBuild).component(rtx4060Ti).quantity(1).build(),
                        BuildItem.builder().pcBuild(gamingBuild).component(ram32).quantity(1).build(),
                        BuildItem.builder().pcBuild(gamingBuild).component(ssd1tb).quantity(1).build(),
                        BuildItem.builder().pcBuild(gamingBuild).component(moboB760).quantity(1).build(),
                        BuildItem.builder().pcBuild(gamingBuild).component(psu650).quantity(1).build(),
                        BuildItem.builder().pcBuild(gamingBuild).component(caseMesh).quantity(1).build()
                ));

                PcBuild budgetBuild = PcBuild.builder()
                        .buildName("RigCraft Refurb Value 6600")
                        .targetUse(TargetUse.GAMING)
                        .salePrice(new BigDecimal("3250.00"))
                        .status(BuildStatus.SOLD)
                        .createdBy(editorUser)
                        .build();

                budgetBuild.getItems().addAll(List.of(
                        BuildItem.builder().pcBuild(budgetBuild).component(ryzen5).quantity(1).build(),
                        BuildItem.builder().pcBuild(budgetBuild).component(rx6600).quantity(1).build(),
                        BuildItem.builder().pcBuild(budgetBuild).component(ram16).quantity(1).build(),
                        BuildItem.builder().pcBuild(budgetBuild).component(ssd1tb).quantity(1).build(),
                        BuildItem.builder().pcBuild(budgetBuild).component(moboB550).quantity(1).build(),
                        BuildItem.builder().pcBuild(budgetBuild).component(psu650).quantity(1).build()
                ));

                pcBuildRepository.saveAll(List.of(gamingBuild, budgetBuild));
            }
        };
    }
}