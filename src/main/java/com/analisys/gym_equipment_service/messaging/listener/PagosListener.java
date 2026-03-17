package com.analisys.gym_equipment_service.messaging.listener;

import com.analisys.gym_equipment_service.config.RabbitMQConfig;
import com.analisys.gym_equipment_service.messaging.event.PagoMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PagosListener {

    private static final Logger log = LoggerFactory.getLogger(PagosListener.class);

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PAGOS, containerFactory = "pagosRabbitListenerContainerFactory")
    public void procesarPago(PagoMessage pago) {
        if (pago == null) {
            throw new IllegalArgumentException("Pago nulo");
        }

        if (pago.forceFail()) {
            log.warn("Pago marcado para fallo (forceFail=true), referencia={}", pago.referencia());
            throw new RuntimeException("Fallo simulado de pago");
        }

        if (pago.monto() == null || pago.monto() <= 0) {
            throw new IllegalArgumentException("Monto inválido: " + pago.monto());
        }

        if (pago.miembroId() == null) {
            throw new IllegalArgumentException("miembroId es requerido");
        }

        log.info(
                "Pago procesado OK: miembroId={}, referencia={}, monto={}, metodo={}, occurredAt={}",
                pago.miembroId(),
                pago.referencia(),
                pago.monto(),
                pago.metodo(),
                pago.occurredAt()
        );
    }
}
