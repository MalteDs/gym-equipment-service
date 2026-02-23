package com.analisys.gym_equipment_service.repository;

import com.analisys.gym_equipment_service.model.Equipment;
import com.analisys.gym_equipment_service.model.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    
    List<Equipment> findByEstado(EquipmentStatus estado);
    
    List<Equipment> findByNombreContainingIgnoreCase(String nombre);
}
