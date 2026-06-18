package com.trainer.rutinas.dto;

import com.trainer.rutinas.model.EjercicioRutina;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutinaResponseDTO {
    private Long id;
    private String descripcion;
    private List<String> ejercicios;
}
