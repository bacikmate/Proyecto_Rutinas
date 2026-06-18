package com.trainer.rutinas.service;

import com.trainer.rutinas.dto.EjercicioRutinaRequestDTO;
import com.trainer.rutinas.dto.EjercicioRutinaResponseDTO;
import com.trainer.rutinas.model.EjercicioRutina;
import com.trainer.rutinas.model.EjercicioRutinaId;
import com.trainer.rutinas.repository.EjercicioRutinaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EjercicioRutinaService {

    private final EjercicioRutinaRepository ejercicioRutinaRepository;

    public EjercicioRutinaResponseDTO mapToDTO(EjercicioRutina ejercicioRutina){
        return new EjercicioRutinaResponseDTO(ejercicioRutina.getRutina().getId(), ejercicioRutina.getEjercicioId());
    }

    public List<EjercicioRutinaResponseDTO> findAll(){
        return ejercicioRutinaRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    public Optional<EjercicioRutina> findById(EjercicioRutinaId id){
        return ejercicioRutinaRepository.findById(id);
    }

    public List<EjercicioRutinaResponseDTO> findByRutinaId(Long id){
        return ejercicioRutinaRepository.findByRutinaId(id).stream().map(this::mapToDTO).toList();
    }

    public EjercicioRutinaResponseDTO save(EjercicioRutina ej_rut){
        return mapToDTO(ejercicioRutinaRepository.save(ej_rut));
    }

    public void deleteById(Long id){
        ejercicioRutinaRepository.deleteByRutinaId(id);
    }

}
