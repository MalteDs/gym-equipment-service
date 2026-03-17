package com.analisys.gym_equipment_service.messaging.event;

import java.time.LocalDateTime;

public record InscripcionCreadaEvent(
        Long miembroId,
        String nombre,
        String email,
        LocalDateTime fechaInscripcion,
        LocalDateTime occurredAt
) {
}
