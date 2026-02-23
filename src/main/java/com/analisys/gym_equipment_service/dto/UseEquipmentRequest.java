package com.analisys.gym_equipment_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UseEquipmentRequest {

    @NotNull(message = "La cantidad a usar es obligatoria")
    @Min(value = 1, message = "La cantidad a usar debe ser al menos 1")
    private Integer cantidad;
}
