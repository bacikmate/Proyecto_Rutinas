package com.trainer.rutinas.controller;

import com.trainer.rutinas.dto.EjercicioRutinaResponseDTO;
import com.trainer.rutinas.service.EjercicioRutinaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Ejercicio Rutina", description = "Consulta de la relación entre ejercicios y rutinas")
@RestController
@RequestMapping("/api/v1/ejercicio_rutina")
@RequiredArgsConstructor
public class EjercicioRutinaController {

    /**
     * Controller no se implementa para tablas join pero lo implemente para poder hacer gets en postman
     * los valores en si son manejados por cascada por la relacion con rutina.
     */

    private final EjercicioRutinaService ejercicioRutinaService;

    @Operation(summary = "Obtener todas las relaciones ejercicio-rutina")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente")
    })
    @GetMapping
    public ResponseEntity<List<EjercicioRutinaResponseDTO>> getAll() {
        return ResponseEntity.ok(ejercicioRutinaService.findAll());
    }

    @Operation(summary = "Obtener ejercicios de una rutina por ID de rutina")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente")
    })
    @GetMapping("/rutina/{id}")
    public ResponseEntity<List<EjercicioRutinaResponseDTO>> getByRutinaId(@PathVariable Long id) {
        return ResponseEntity.ok(ejercicioRutinaService.findByRutinaId(id));
    }
}