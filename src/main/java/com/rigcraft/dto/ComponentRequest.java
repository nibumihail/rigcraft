package com.rigcraft.dto;

import com.rigcraft.entity.ConditionType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComponentRequest {

    @NotBlank(message = "Numele componentei este obligatoriu")
    @Size(max = 120, message = "Maxim 120 de caractere")
    private String name;

    @NotBlank(message = "Brandul este obligatoriu")
    @Size(max = 60, message = "Maxim 60 de caractere")
    private String brand;

    @Size(max = 255, message = "Maxim 255 de caractere")
    private String specs;

    @NotNull(message = "Selecteaza starea piesei")
    private ConditionType conditionType;

    @NotNull(message = "TDP-ul este obligatoriu")
    @Min(value = 0, message = "TDP-ul nu poate fi negativ")
    private Integer tdpWatts;

    @NotNull(message = "Pretul de achizitie este obligatoriu")
    @DecimalMin(value = "0.01", message = "Pretul trebuie sa fie mai mare ca 0")
    private BigDecimal purchasePrice;

    @NotNull(message = "Stocul este obligatoriu")
    @Min(value = 0, message = "Stocul nu poate fi negativ")
    private Integer stockQuantity;

    @NotNull(message = "Selecteaza categoria")
    private Long categoryId;
}