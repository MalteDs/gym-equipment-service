package com.analisys.gym_equipment_service.service;

import com.analisys.gym_equipment_service.dto.EquipmentResponse;
import com.analisys.gym_equipment_service.exception.EquipmentNotFoundException;
import com.analisys.gym_equipment_service.model.Equipment;
import com.analisys.gym_equipment_service.model.EquipmentUsage;
import com.analisys.gym_equipment_service.repository.EquipmentRepository;
import com.analisys.gym_equipment_service.repository.EquipmentUsageRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EquipmentUsageService {

    private static final Logger log = LoggerFactory.getLogger(EquipmentUsageService.class);

    private final EquipmentUsageRepository usageRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentService equipmentService;

    public EquipmentResponse usarEquipoPorMiembro(Long miembroId, Long equipmentId, int cantidad) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException(equipmentId));

        // Delegar la lógica de uso al servicio existente (decrementa cantidad disponible)
        EquipmentResponse response = equipmentService.useEquipment(equipmentId, cantidad);

        // Registrar o actualizar el uso del miembro
        Optional<EquipmentUsage> existente = usageRepository.findByMiembroIdAndEquipmentId(miembroId, equipmentId);
        if (existente.isPresent()) {
            EquipmentUsage usage = existente.get();
            usage.setCantidad(usage.getCantidad() + cantidad);
            usageRepository.save(usage);
        } else {
            EquipmentUsage usage = EquipmentUsage.builder()
                    .miembroId(miembroId)
                    .equipment(equipment)
                    .cantidad(cantidad)
                    .build();
            usageRepository.save(usage);
        }

        log.info("Miembro {} usa {} unidad(es) del equipo {} ({})", miembroId, cantidad, equipmentId, equipment.getNombre());
        return response;
    }

    public EquipmentResponse liberarEquipoPorMiembro(Long miembroId, Long equipmentId, int cantidad) {
        EquipmentUsage usage = usageRepository.findByMiembroIdAndEquipmentId(miembroId, equipmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El miembro " + miembroId + " no tiene registrado uso del equipo " + equipmentId));

        if (cantidad > usage.getCantidad()) {
            throw new IllegalArgumentException(
                    "No se pueden liberar " + cantidad + " unidades. El miembro solo tiene " + usage.getCantidad() + " en uso");
        }

        // Delegar la liberación al servicio existente
        EquipmentResponse response = equipmentService.releaseEquipment(equipmentId, cantidad);

        if (cantidad >= usage.getCantidad()) {
            usageRepository.delete(usage);
        } else {
            usage.setCantidad(usage.getCantidad() - cantidad);
            usageRepository.save(usage);
        }

        log.info("Miembro {} liberó {} unidad(es) del equipo {}", miembroId, cantidad, equipmentId);
        return response;
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> obtenerEquiposPorMiembro(Long miembroId) {
        return usageRepository.findByMiembroId(miembroId).stream()
                .map(usage -> EquipmentResponse.fromEntity(usage.getEquipment()))
                .toList();
    }
}
