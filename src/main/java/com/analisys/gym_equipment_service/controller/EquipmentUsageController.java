package com.analisys.gym_equipment_service.controller;

import com.analisys.gym_equipment_service.dto.EquipmentResponse;
import com.analisys.gym_equipment_service.service.EquipmentUsageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@Tag(name = "Equipment - Uso por Miembro", description = "Tracking de uso de equipos por miembro")
@SecurityRequirement(name = "bearer-jwt")
public class EquipmentUsageController {

    private final EquipmentUsageService usageService;

    @Operation(summary = "Registrar uso de equipo por un miembro")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Uso registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Equipo no encontrado")
    })
    @PostMapping("/{equipmentId}/use-by-member")
    public ResponseEntity<EquipmentResponse> usarEquipoPorMiembro(
            @Parameter(description = "ID del equipo") @PathVariable Long equipmentId,
            @RequestBody Map<String, Object> body) {
        Long miembroId = ((Number) body.get("miembroId")).longValue();
        int cantidad = body.containsKey("cantidad") ? ((Number) body.get("cantidad")).intValue() : 1;
        return ResponseEntity.ok(usageService.usarEquipoPorMiembro(miembroId, equipmentId, cantidad));
    }

    @Operation(summary = "Liberar equipo usado por un miembro")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Equipo liberado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping("/{equipmentId}/release-by-member")
    public ResponseEntity<EquipmentResponse> liberarEquipoPorMiembro(
            @Parameter(description = "ID del equipo") @PathVariable Long equipmentId,
            @RequestBody Map<String, Object> body) {
        Long miembroId = ((Number) body.get("miembroId")).longValue();
        int cantidad = body.containsKey("cantidad") ? ((Number) body.get("cantidad")).intValue() : 1;
        return ResponseEntity.ok(usageService.liberarEquipoPorMiembro(miembroId, equipmentId, cantidad));
    }

    @Operation(summary = "Obtener equipos usados por un miembro",
            description = "Retorna los equipos que un miembro tiene actualmente en uso")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de equipos del miembro")
    })
    @GetMapping("/miembro/{miembroId}")
    public ResponseEntity<List<EquipmentResponse>> obtenerEquiposPorMiembro(
            @Parameter(description = "ID del miembro") @PathVariable Long miembroId) {
        return ResponseEntity.ok(usageService.obtenerEquiposPorMiembro(miembroId));
    }
}
