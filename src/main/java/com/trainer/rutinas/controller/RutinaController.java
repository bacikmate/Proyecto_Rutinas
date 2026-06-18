package com.trainer.rutinas.controller;

import com.trainer.rutinas.dto.RutinaRequestDTO;
import com.trainer.rutinas.dto.RutinaResponseDTO;
import com.trainer.rutinas.service.RutinaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "Rutinas", description = "API REST para gestión y asignación de rutinas")
@SecurityRequirement(name = "Bearer Token")
@Slf4j
@RestController
@RequestMapping("/api/v1/rutinas")
@RequiredArgsConstructor
public class RutinaController {

    private final RutinaService rutinaService;

    @Operation(summary = "Obtener todas las rutinas", description = "Requiere estar autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<RutinaResponseDTO>> getAll() {
        List<RutinaResponseDTO> rutinas = rutinaService.findAll();
        if (rutinas.isEmpty()) {
            log.info("No se ha encontrado ninguna rutina.");
        } else {
            log.info("Se han encontrado {} rutinas.", rutinas.size());
        }
        return ResponseEntity.ok(rutinas);
    }

    @Operation(summary = "Obtener rutina por ID", description = "Accesible por USER y ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rutina encontrada"),
            @ApiResponse(responseCode = "404", description = "Rutina no encontrada"),
            @ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<RutinaResponseDTO> getById(@PathVariable Long id) {
        Optional<RutinaResponseDTO> rutina = rutinaService.findById(id);
        if (rutina.isPresent()) {
            log.info("Se ha encontrado la rutina con id {}", id);
            return ResponseEntity.ok(rutina.get());
        } else {
            log.error("No se ha encontrado la rutina con id {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Crear rutina", description = "Registra una nueva rutina con sus ejercicios asociados")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Rutina creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o ejercicios no encontrados")
    })
    @PostMapping
    public ResponseEntity<RutinaResponseDTO> save(@Valid @RequestBody RutinaRequestDTO dto) {
        RutinaResponseDTO rutina = rutinaService.save(dto);
        log.info("Se ha creado una rutina con el id {}", rutina.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(rutina);
    }

    @Operation(summary = "Actualizar rutina", description = "Actualiza la descripción y ejercicios de una rutina")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rutina actualizada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Rutina no encontrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<RutinaResponseDTO> update(@PathVariable Long id, @Valid @RequestBody RutinaRequestDTO dto) {
        Optional<RutinaResponseDTO> rutina = rutinaService.update(id, dto);
        if (rutina.isPresent()) {
            log.info("Se ha editado la rutina con el id {}", id);
            return ResponseEntity.ok(rutina.get());
        } else {
            log.info("No se ha podido encontrar la rutina con el id {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Eliminar rutina", description = "Elimina una rutina según su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Rutina eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Rutina no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (rutinaService.findById(id).isEmpty()) {
            log.info("No se ha podido encontrar la rutina con id {}", id);
            return ResponseEntity.notFound().build();
        }
        rutinaService.deleteById(id);
        log.info("Se ha eliminado la rutina con id {}", id);
        return ResponseEntity.noContent().build();
    }
}