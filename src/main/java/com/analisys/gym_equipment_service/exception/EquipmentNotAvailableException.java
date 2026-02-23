package com.analisys.gym_equipment_service.exception;

public class EquipmentNotAvailableException extends RuntimeException {
    
    public EquipmentNotAvailableException(String message) {
        super(message);
    }
}
