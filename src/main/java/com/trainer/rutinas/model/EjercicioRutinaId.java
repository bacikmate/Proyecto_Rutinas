package com.trainer.rutinas.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class EjercicioRutinaId implements Serializable {
    private Long rutina;
    private Long ejercicioId;
}
