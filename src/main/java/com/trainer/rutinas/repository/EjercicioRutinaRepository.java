package com.trainer.rutinas.repository;

import com.trainer.rutinas.model.EjercicioRutina;
import com.trainer.rutinas.model.EjercicioRutinaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EjercicioRutinaRepository extends JpaRepository<EjercicioRutina, EjercicioRutinaId> {

    public List<EjercicioRutina> findByRutinaId (Long id);

    public List<EjercicioRutina> findByEjercicioId(Long id);

    public void deleteByRutinaId(Long id);
}
