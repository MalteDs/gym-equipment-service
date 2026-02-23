package com.analisys.gym_equipment_service.dto;

import com.analisys.gym_equipment_service.model.Equipment;
import com.analisys.gym_equipment_service.model.EquipmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EquipmentResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private Integer cantidadTotal;
    private Integer cantidadDisponible;
    private EquipmentStatus estado;
    private boolean disponible;

    public static EquipmentResponse fromEntity(Equipment equipment) {
        return EquipmentResponse.builder()
                .id(equipment.getId())
                .nombre(equipment.getNombre())
                .descripcion(equipment.getDescripcion())
                .cantidadTotal(equipment.getCantidadTotal())
                .cantidadDisponible(equipment.getCantidadDisponible())
                .estado(equipment.getEstado())
                .disponible(equipment.isAvailable())
                .build();
    }
}
