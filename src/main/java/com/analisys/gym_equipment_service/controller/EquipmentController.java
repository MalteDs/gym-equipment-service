package com.analisys.gym_equipment_service.controller;

import com.analisys.gym_equipment_service.dto.EquipmentRequest;
import com.analisys.gym_equipment_service.dto.EquipmentResponse;
import com.analisys.gym_equipment_service.dto.UseEquipmentRequest;
import com.analisys.gym_equipment_service.model.EquipmentStatus;
import com.analisys.gym_equipment_service.service.EquipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    /**
     * GET /api/equipment - Obtener todos los equipos
     */
    @GetMapping
    public ResponseEntity<List<EquipmentResponse>> getAllEquipment() {
        return ResponseEntity.ok(equipmentService.getAllEquipment());
    }

    /**
     * GET /api/equipment/{id} - Obtener equipo por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<EquipmentResponse> getEquipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    /**
     * GET /api/equipment/status/{status} - Obtener equipos por estado
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<EquipmentResponse>> getEquipmentByStatus(@PathVariable EquipmentStatus status) {
        return ResponseEntity.ok(equipmentService.getEquipmentByStatus(status));
    }

    /**
     * GET /api/equipment/search?name={name} - Buscar equipos por nombre
     */
    @GetMapping("/search")
    public ResponseEntity<List<EquipmentResponse>> searchEquipment(@RequestParam String name) {
        return ResponseEntity.ok(equipmentService.searchByName(name));
    }

    /**
     * GET /api/equipment/available - Obtener solo equipos disponibles
     */
    @GetMapping("/available")
    public ResponseEntity<List<EquipmentResponse>> getAvailableEquipment() {
        return ResponseEntity.ok(equipmentService.getEquipmentByStatus(EquipmentStatus.DISPONIBLE));
    }

    /**
     * POST /api/equipment - Crear nuevo equipo
     */
    @PostMapping
    public ResponseEntity<EquipmentResponse> createEquipment(@Valid @RequestBody EquipmentRequest request) {
        EquipmentResponse created = equipmentService.createEquipment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/equipment/{id} - Actualizar equipo
     */
    @PutMapping("/{id}")
    public ResponseEntity<EquipmentResponse> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentRequest request) {
        return ResponseEntity.ok(equipmentService.updateEquipment(id, request));
    }

    /**
     * DELETE /api/equipment/{id} - Eliminar equipo
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/equipment/{id}/use - Usar equipo (reservar cantidad)
     * 
     * Valida las reglas de negocio:
     * - Un equipo no puede usarse si está en mantenimiento
     * - Solo equipos DISPONIBLES pueden ser usados
     * - No se puede usar más cantidad de la disponible
     * - Si la cantidad llega a 0, el estado cambia a EN_USO
     */
    @PostMapping("/{id}/use")
    public ResponseEntity<EquipmentResponse> useEquipment(
            @PathVariable Long id,
            @Valid @RequestBody UseEquipmentRequest request) {
        return ResponseEntity.ok(equipmentService.useEquipment(id, request.getCantidad()));
    }

    /**
     * POST /api/equipment/{id}/release - Liberar/devolver equipo
     */
    @PostMapping("/{id}/release")
    public ResponseEntity<EquipmentResponse> releaseEquipment(
            @PathVariable Long id,
            @Valid @RequestBody UseEquipmentRequest request) {
        return ResponseEntity.ok(equipmentService.releaseEquipment(id, request.getCantidad()));
    }

    /**
     * PUT /api/equipment/{id}/maintenance - Poner equipo en mantenimiento
     */
    @PutMapping("/{id}/maintenance")
    public ResponseEntity<EquipmentResponse> setMaintenance(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.setMaintenance(id));
    }

    /**
     * PUT /api/equipment/{id}/end-maintenance - Sacar equipo de mantenimiento
     */
    @PutMapping("/{id}/end-maintenance")
    public ResponseEntity<EquipmentResponse> endMaintenance(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.endMaintenance(id));
    }
}
