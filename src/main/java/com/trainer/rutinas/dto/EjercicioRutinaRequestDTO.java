package com.trainer.rutinas.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EjercicioRutinaRequestDTO {
    @NotNull
    private Long rutinaId;
    @NotNull
    private Long ejercicioId;
}
