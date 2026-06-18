package com.trainer.rutinas.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ejercicio_rutina")
@IdClass(EjercicioRutinaId.class)
public class EjercicioRutina {
    @Id
    @ManyToOne
    @JoinColumn(name = "rutinaId")
    private Rutina rutina;

    @Id
    @Column(nullable = false)
    private Long ejercicioId;

}
