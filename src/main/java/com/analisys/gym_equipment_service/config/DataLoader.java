package com.analisys.gym_equipment_service.config;

import com.analisys.gym_equipment_service.model.Equipment;
import com.analisys.gym_equipment_service.model.EquipmentStatus;
import com.analisys.gym_equipment_service.repository.EquipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final EquipmentRepository equipmentRepository;

    @Override
    public void run(String... args) {
        if (equipmentRepository.count() == 0) {
            log.info("Cargando datos de prueba...");
            
            equipmentRepository.save(Equipment.builder()
                    .nombre("Bicicleta Estática")
                    .descripcion("Bicicleta para ejercicio cardiovascular")
                    .cantidadTotal(10)
                    .cantidadDisponible(10)
                    .estado(EquipmentStatus.DISPONIBLE)
                    .build());

            equipmentRepository.save(Equipment.builder()
                    .nombre("Caminadora")
                    .descripcion("Caminadora eléctrica profesional")
                    .cantidadTotal(8)
                    .cantidadDisponible(8)
                    .estado(EquipmentStatus.DISPONIBLE)
                    .build());

            equipmentRepository.save(Equipment.builder()
                    .nombre("Mancuernas 10kg")
                    .descripcion("Par de mancuernas de 10 kilogramos")
                    .cantidadTotal(20)
                    .cantidadDisponible(20)
                    .estado(EquipmentStatus.DISPONIBLE)
                    .build());

            equipmentRepository.save(Equipment.builder()
                    .nombre("Banco de Pesas")
                    .descripcion("Banco ajustable para ejercicios con pesas")
                    .cantidadTotal(5)
                    .cantidadDisponible(5)
                    .estado(EquipmentStatus.DISPONIBLE)
                    .build());

            equipmentRepository.save(Equipment.builder()
                    .nombre("Elíptica")
                    .descripcion("Máquina elíptica para cardio de bajo impacto")
                    .cantidadTotal(6)
                    .cantidadDisponible(6)
                    .estado(EquipmentStatus.DISPONIBLE)
                    .build());

            log.info("Datos de prueba cargados: {} equipos", equipmentRepository.count());
        }
    }
}
