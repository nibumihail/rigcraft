package com.rigcraft.dto;

import com.rigcraft.entity.BuildStatus;
import com.rigcraft.entity.TargetUse;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PcBuildRequest {

    @NotBlank(message = "Numele sistemului este obligatoriu")
    @Size(max = 120, message = "Maxim 120 de caractere")
    private String buildName;

    @NotNull(message = "Selecteaza destinatia sistemului")
    private TargetUse targetUse;

    @NotNull(message = "Pretul de vanzare este obligatoriu")
    @DecimalMin(value = "0.01", message = "Pretul trebuie sa fie mai mare ca 0")
    private BigDecimal salePrice;

    @NotNull(message = "Selecteaza statusul")
    private BuildStatus status;
}