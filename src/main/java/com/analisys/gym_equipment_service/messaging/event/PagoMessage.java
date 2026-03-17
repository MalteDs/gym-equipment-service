package com.analisys.gym_equipment_service.messaging.event;

import java.time.Instant;

public record PagoMessage(
        Long miembroId,
        String referencia,
        Double monto,
        String metodo,
        boolean forceFail,
        Instant occurredAt
) {
}
