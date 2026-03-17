package com.analisys.gym_equipment_service.messaging.listener;

import com.analisys.gym_equipment_service.config.RabbitMQConfig;
import com.analisys.gym_equipment_service.messaging.event.InscripcionCreadaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InscripcionNotificationsListener {

    private static final Logger log = LoggerFactory.getLogger(InscripcionNotificationsListener.class);

    @RabbitListener(queues = RabbitMQConfig.QUEUE_INSCRIPCIONES_NOTIF)
    public void onInscripcionCreada(InscripcionCreadaEvent event) {
        log.info(
                "Notificación inscripción creada: miembroId={}, nombre={}, email={}, fechaInscripcion={}, occurredAt={}",
                event.miembroId(),
                event.nombre(),
                event.email(),
                event.fechaInscripcion(),
                event.occurredAt()
        );
    }
}
