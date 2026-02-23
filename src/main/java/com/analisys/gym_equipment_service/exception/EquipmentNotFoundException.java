package com.analisys.gym_equipment_service.exception;

public class EquipmentNotFoundException extends RuntimeException {
    
    public EquipmentNotFoundException(Long id) {
        super("Equipo no encontrado con ID: " + id);
    }
    
    public EquipmentNotFoundException(String message) {
        super(message);
    }
}
