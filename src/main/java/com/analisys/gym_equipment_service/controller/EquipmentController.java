package com.analisys.gym_equipment_service.controller;

import com.analisys.gym_equipment_service.dto.EquipmentRequest;
import com.analisys.gym_equipment_service.dto.EquipmentResponse;
import com.analisys.gym_equipment_service.dto.ErrorResponse;
import com.analisys.gym_equipment_service.dto.UseEquipmentRequest;
import com.analisys.gym_equipment_service.model.EquipmentStatus;
import com.analisys.gym_equipment_service.service.EquipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@Tag(name = "Equipment", description = "API para gestión de equipos del gimnasio")
@SecurityRequirement(name = "bearer-jwt")
public class EquipmentController {

    private final EquipmentService equipmentService;

    @Operation(summary = "Obtener todos los equipos", 
               description = "Retorna una lista de todos los equipos registrados en el gimnasio")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de equipos obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado", 
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "No autorizado", 
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER', 'MEMBER')")
    public ResponseEntity<List<EquipmentResponse>> getAllEquipment() {
        return ResponseEntity.ok(equipmentService.getAllEquipment());
    }

    @Operation(summary = "Obtener equipo por ID", 
               description = "Retorna un equipo específico basado en su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Equipo encontrado"),
        @ApiResponse(responseCode = "404", description = "Equipo no encontrado", 
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER', 'MEMBER')")
    public ResponseEntity<EquipmentResponse> getEquipmentById(
            @Parameter(description = "ID del equipo", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    @Operation(summary = "Obtener equipos por estado", 
               description = "Filtra equipos por su estado actual (DISPONIBLE, EN_USO, MANTENIMIENTO)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de equipos filtrada por estado")
    })
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER', 'MEMBER')")
    public ResponseEntity<List<EquipmentResponse>> getEquipmentByStatus(
            @Parameter(description = "Estado del equipo", required = true) @PathVariable EquipmentStatus status) {
        return ResponseEntity.ok(equipmentService.getEquipmentByStatus(status));
    }

    @Operation(summary = "Buscar equipos por nombre", 
               description = "Busca equipos cuyo nombre contenga el texto especificado")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER', 'MEMBER')")
    public ResponseEntity<List<EquipmentResponse>> searchEquipment(
            @Parameter(description = "Nombre o parte del nombre a buscar") @RequestParam String name) {
        return ResponseEntity.ok(equipmentService.searchByName(name));
    }

    @Operation(summary = "Obtener equipos disponibles", 
               description = "Retorna solo los equipos con estado DISPONIBLE")
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER', 'MEMBER')")
    public ResponseEntity<List<EquipmentResponse>> getAvailableEquipment() {
        return ResponseEntity.ok(equipmentService.getEquipmentByStatus(EquipmentStatus.DISPONIBLE));
    }

    @Operation(summary = "Crear nuevo equipo", 
               description = "Registra un nuevo equipo en el inventario del gimnasio")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Equipo creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", 
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<EquipmentResponse> createEquipment(
            @Valid @RequestBody EquipmentRequest request) {
        EquipmentResponse created = equipmentService.createEquipment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Actualizar equipo", 
               description = "Actualiza los datos de un equipo existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Equipo actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Equipo no encontrado")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<EquipmentResponse> updateEquipment(
            @Parameter(description = "ID del equipo") @PathVariable Long id,
            @Valid @RequestBody EquipmentRequest request) {
        return ResponseEntity.ok(equipmentService.updateEquipment(id, request));
    }

    @Operation(summary = "Eliminar equipo", 
               description = "Elimina permanentemente un equipo del inventario. Solo ADMIN.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Equipo eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Equipo no encontrado"),
        @ApiResponse(responseCode = "403", description = "Solo administradores pueden eliminar")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEquipment(
            @Parameter(description = "ID del equipo") @PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Usar equipo", 
               description = """
                   Reserva una cantidad específica de un equipo para uso.
                   Reglas de negocio:
                   - Solo equipos DISPONIBLES pueden ser usados
                   - No se puede usar más cantidad de la disponible
                   - Si la cantidad llega a 0, el estado cambia a EN_USO
                   """)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Equipo reservado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Cantidad no disponible o equipo en mantenimiento")
    })
    @PostMapping("/{id}/use")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<EquipmentResponse> useEquipment(
            @Parameter(description = "ID del equipo") @PathVariable Long id,
            @Valid @RequestBody UseEquipmentRequest request) {
        return ResponseEntity.ok(equipmentService.useEquipment(id, request.getCantidad()));
    }

    @Operation(summary = "Liberar equipo", 
               description = "Devuelve una cantidad de equipo previamente reservado")
    @PostMapping("/{id}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<EquipmentResponse> releaseEquipment(
            @Parameter(description = "ID del equipo") @PathVariable Long id,
            @Valid @RequestBody UseEquipmentRequest request) {
        return ResponseEntity.ok(equipmentService.releaseEquipment(id, request.getCantidad()));
    }

    @Operation(summary = "Poner en mantenimiento", 
               description = "Cambia el estado del equipo a MANTENIMIENTO. Solo ADMIN.")
    @PutMapping("/{id}/maintenance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EquipmentResponse> setMaintenance(
            @Parameter(description = "ID del equipo") @PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.setMaintenance(id));
    }

    @Operation(summary = "Finalizar mantenimiento", 
               description = "Saca el equipo de mantenimiento y lo pone DISPONIBLE. Solo ADMIN.")
    @PutMapping("/{id}/end-maintenance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EquipmentResponse> endMaintenance(
            @Parameter(description = "ID del equipo") @PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.endMaintenance(id));
    }
}
