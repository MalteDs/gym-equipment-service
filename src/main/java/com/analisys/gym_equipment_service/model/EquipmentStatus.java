package com.analisys.gym_equipment_service.model;

// estados de un equipo de gimnasio
public enum EquipmentStatus {
    DISPONIBLE,    // El equipo está disponible para usar
    EN_USO,        // El equipo está completamente en uso (cantidad disponible = 0)
    MANTENIMIENTO  // El equipo está en mantenimiento y no puede usarse
}
