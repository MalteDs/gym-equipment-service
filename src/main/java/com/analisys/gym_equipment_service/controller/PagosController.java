package com.analisys.gym_equipment_service.controller;

import com.analisys.gym_equipment_service.config.RabbitMQConfig;
import com.analisys.gym_equipment_service.messaging.event.PagoMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
public class PagosController {

    private final RabbitTemplate rabbitTemplate;

    public PagosController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/publicar")
    public ResponseEntity<Map<String, Object>> publicarPago(@RequestBody PagoMessage pago) {
        PagoMessage payload = new PagoMessage(
                pago.miembroId(),
                pago.referencia(),
                pago.monto(),
                pago.metodo(),
                pago.forceFail(),
                pago.occurredAt() != null ? pago.occurredAt() : Instant.now()
        );

        rabbitTemplate.convertAndSend("", RabbitMQConfig.QUEUE_PAGOS, payload);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("mensaje", "Pago publicado a pagos-queue");
        resp.put("queue", RabbitMQConfig.QUEUE_PAGOS);
        resp.put("pago", payload);
        return ResponseEntity.ok(resp);
    }
}
