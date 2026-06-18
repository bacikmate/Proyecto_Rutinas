package com.trainer.rutinas.dto;

import com.trainer.rutinas.model.Rutina;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EjercicioRutinaResponseDTO {
    private Long rutinaId;
    private Long ejercicioId;
}
