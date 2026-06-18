package com.trainer.rutinas.config;

import com.trainer.rutinas.model.EjercicioRutina;
import com.trainer.rutinas.model.Rutina;
import com.trainer.rutinas.repository.EjercicioRutinaRepository;
import com.trainer.rutinas.repository.RutinaRepository;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RutinaRepository rutinaRepository;
    private final EjercicioRutinaRepository ejercicioRutinaRepository;

    @Override
    public void run(String... args){
        if (rutinaRepository.count() > 0 && ejercicioRutinaRepository.count() > 0) {
            log.info(">>> DataInitializer: la BD ya tiene datos, se omite la carga inicial.");
            return;
        }
        log.info(">>> DataInitializer: BD vacía, insertando datos...");

        Rutina rut = new Rutina(null, "Rutina_desc_1", new ArrayList<>());
        EjercicioRutina temp1 = new EjercicioRutina(rut, 1L);
        EjercicioRutina temp2 = new EjercicioRutina(rut, 2L);
        rut.getEjercicioRutinas().add(temp1);
        rut.getEjercicioRutinas().add(temp2);
        rutinaRepository.save(rut);
        //ejercicioRutinaRepository.save(temp1);
        //ejercicioRutinaRepository.save(temp2);

        Rutina rut2 = new Rutina(null, "Rutina_desc_2", new ArrayList<>());
        EjercicioRutina temp3 = new EjercicioRutina(rut2, 1L);
        rut2.getEjercicioRutinas().add(temp3);
        rutinaRepository.save(rut2);
    }
}
