package com.analisys.gym_equipment_service.repository;

import com.analisys.gym_equipment_service.model.EquipmentUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentUsageRepository extends JpaRepository<EquipmentUsage, Long> {
    List<EquipmentUsage> findByMiembroId(Long miembroId);
    Optional<EquipmentUsage> findByMiembroIdAndEquipmentId(Long miembroId, Long equipmentId);
    void deleteByMiembroIdAndEquipmentId(Long miembroId, Long equipmentId);
}
