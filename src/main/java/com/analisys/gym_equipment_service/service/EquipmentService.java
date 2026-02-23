package com.analisys.gym_equipment_service.service;

import com.analisys.gym_equipment_service.dto.EquipmentRequest;
import com.analisys.gym_equipment_service.dto.EquipmentResponse;
import com.analisys.gym_equipment_service.exception.EquipmentNotAvailableException;
import com.analisys.gym_equipment_service.exception.EquipmentNotFoundException;
import com.analisys.gym_equipment_service.exception.InsufficientQuantityException;
import com.analisys.gym_equipment_service.model.Equipment;
import com.analisys.gym_equipment_service.model.EquipmentStatus;
import com.analisys.gym_equipment_service.repository.EquipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;

    /**
     * Obtiene todos los equipos.
     */
    public List<EquipmentResponse> getAllEquipment() {
        return equipmentRepository.findAll().stream()
                .map(EquipmentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un equipo por ID.
     */
    public EquipmentResponse getEquipmentById(Long id) {
        Equipment equipment = findEquipmentById(id);
        return EquipmentResponse.fromEntity(equipment);
    }

    /**
     * Obtiene equipos por estado.
     */
    public List<EquipmentResponse> getEquipmentByStatus(EquipmentStatus status) {
        return equipmentRepository.findByEstado(status).stream()
                .map(EquipmentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Crea un nuevo equipo.
     * El equipo se crea con estado DISPONIBLE y cantidad disponible igual a la cantidad total.
     */
    public EquipmentResponse createEquipment(EquipmentRequest request) {
        Equipment equipment = Equipment.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .cantidadTotal(request.getCantidad())
                .cantidadDisponible(request.getCantidad())
                .estado(EquipmentStatus.DISPONIBLE)
                .build();
        
        Equipment saved = equipmentRepository.save(equipment);
        return EquipmentResponse.fromEntity(saved);
    }

    /**
     * Actualiza un equipo existente.
     */
    public EquipmentResponse updateEquipment(Long id, EquipmentRequest request) {
        Equipment equipment = findEquipmentById(id);
        
        equipment.setNombre(request.getNombre());
        equipment.setDescripcion(request.getDescripcion());
        
        // Si se actualiza la cantidad total, ajustar la disponible proporcionalmente
        int oldTotal = equipment.getCantidadTotal();
        int newTotal = request.getCantidad();
        int inUse = oldTotal - equipment.getCantidadDisponible();
        
        equipment.setCantidadTotal(newTotal);
        equipment.setCantidadDisponible(Math.max(0, newTotal - inUse));
        
        // Actualizar estado si es necesario
        updateEquipmentStatus(equipment);
        
        Equipment saved = equipmentRepository.save(equipment);
        return EquipmentResponse.fromEntity(saved);
    }

    /**
     * Elimina un equipo.
     */
    public void deleteEquipment(Long id) {
        if (!equipmentRepository.existsById(id)) {
            throw new EquipmentNotFoundException(id);
        }
        equipmentRepository.deleteById(id);
    }

    /**
     * Usar un equipo (reservar cantidad).
     * 
     * REGLAS DE NEGOCIO:
     * 1. Un equipo no puede usarse si está en mantenimiento
     * 2. Solo equipos DISPONIBLES pueden ser usados
     * 3. No se puede usar más cantidad de la disponible
     * 4. Si la cantidad disponible llega a 0, el estado cambia a EN_USO
     */
    public EquipmentResponse useEquipment(Long id, int quantity) {
        Equipment equipment = findEquipmentById(id);
        
        // Regla 1 y 2: Verificar que el equipo esté DISPONIBLE (no en mantenimiento ni en uso)
        if (equipment.isInMaintenance()) {
            throw new EquipmentNotAvailableException(
                "El equipo '" + equipment.getNombre() + "' está en mantenimiento y no puede usarse"
            );
        }
        
        if (equipment.getEstado() != EquipmentStatus.DISPONIBLE) {
            throw new EquipmentNotAvailableException(
                "El equipo '" + equipment.getNombre() + "' no está disponible. Estado actual: " + equipment.getEstado()
            );
        }
        
        // Regla 3: Verificar que hay cantidad suficiente
        if (quantity > equipment.getCantidadDisponible()) {
            throw new InsufficientQuantityException(quantity, equipment.getCantidadDisponible());
        }
        
        // Reducir cantidad disponible
        equipment.setCantidadDisponible(equipment.getCantidadDisponible() - quantity);
        
        // Regla 4: Si la cantidad disponible llega a 0, cambiar estado a EN_USO
        if (equipment.getCantidadDisponible() == 0) {
            equipment.setEstado(EquipmentStatus.EN_USO);
        }
        
        Equipment saved = equipmentRepository.save(equipment);
        return EquipmentResponse.fromEntity(saved);
    }

    /**
     * Liberar/devolver un equipo (devolver cantidad).
     * Incrementa la cantidad disponible y actualiza el estado si es necesario.
     */
    public EquipmentResponse releaseEquipment(Long id, int quantity) {
        Equipment equipment = findEquipmentById(id);
        
        // Calcular la cantidad máxima que se puede devolver
        int currentlyInUse = equipment.getCantidadTotal() - equipment.getCantidadDisponible();
        
        if (quantity > currentlyInUse) {
            throw new InsufficientQuantityException(
                "No se pueden devolver " + quantity + " unidades. Solo hay " + currentlyInUse + " en uso"
            );
        }
        
        // No se puede liberar si está en mantenimiento
        if (equipment.isInMaintenance()) {
            throw new EquipmentNotAvailableException(
                "No se puede liberar el equipo '" + equipment.getNombre() + "' mientras está en mantenimiento"
            );
        }
        
        // Incrementar cantidad disponible
        equipment.setCantidadDisponible(equipment.getCantidadDisponible() + quantity);
        
        // Si hay equipos disponibles y estaba EN_USO, cambiar a DISPONIBLE
        if (equipment.getCantidadDisponible() > 0 && equipment.getEstado() == EquipmentStatus.EN_USO) {
            equipment.setEstado(EquipmentStatus.DISPONIBLE);
        }
        
        Equipment saved = equipmentRepository.save(equipment);
        return EquipmentResponse.fromEntity(saved);
    }

    /**
     * Poner un equipo en mantenimiento.
     * 
     * REGLA DE NEGOCIO:
     * 4. Un equipo puede ponerse en mantenimiento
     */
    public EquipmentResponse setMaintenance(Long id) {
        Equipment equipment = findEquipmentById(id);
        equipment.setEstado(EquipmentStatus.MANTENIMIENTO);
        Equipment saved = equipmentRepository.save(equipment);
        return EquipmentResponse.fromEntity(saved);
    }

    /**
     * Sacar un equipo de mantenimiento.
     * El estado se determina según la cantidad disponible.
     */
    public EquipmentResponse endMaintenance(Long id) {
        Equipment equipment = findEquipmentById(id);
        
        if (!equipment.isInMaintenance()) {
            throw new EquipmentNotAvailableException(
                "El equipo '" + equipment.getNombre() + "' no está en mantenimiento"
            );
        }
        
        // Determinar el nuevo estado basándose en la cantidad disponible
        if (equipment.getCantidadDisponible() > 0) {
            equipment.setEstado(EquipmentStatus.DISPONIBLE);
        } else {
            equipment.setEstado(EquipmentStatus.EN_USO);
        }
        
        Equipment saved = equipmentRepository.save(equipment);
        return EquipmentResponse.fromEntity(saved);
    }

    /**
     * Busca equipos por nombre.
     */
    public List<EquipmentResponse> searchByName(String name) {
        return equipmentRepository.findByNombreContainingIgnoreCase(name).stream()
                .map(EquipmentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // === Métodos auxiliares ===

    private Equipment findEquipmentById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));
    }

    private void updateEquipmentStatus(Equipment equipment) {
        if (equipment.getEstado() != EquipmentStatus.MANTENIMIENTO) {
            if (equipment.getCantidadDisponible() == 0) {
                equipment.setEstado(EquipmentStatus.EN_USO);
            } else {
                equipment.setEstado(EquipmentStatus.DISPONIBLE);
            }
        }
    }
}
