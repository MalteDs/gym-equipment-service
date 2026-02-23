package com.analisys.gym_equipment_service.exception;

public class InsufficientQuantityException extends RuntimeException {
    
    public InsufficientQuantityException(int requested, int available) {
        super("Cantidad solicitada (" + requested + ") excede la disponible (" + available + ")");
    }
    
    public InsufficientQuantityException(String message) {
        super(message);
    }
}
