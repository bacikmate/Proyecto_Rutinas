package com.trainer.rutinas.service;

import com.trainer.rutinas.dto.EjercicioDTO;
import com.trainer.rutinas.dto.RutinaRequestDTO;
import com.trainer.rutinas.dto.RutinaResponseDTO;
import com.trainer.rutinas.model.EjercicioRutina;
import com.trainer.rutinas.model.Rutina;
import com.trainer.rutinas.repository.EjercicioRutinaRepository;
import com.trainer.rutinas.repository.RutinaRepository;
import com.trainer.rutinas.webclient.EjercicioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RutinaService {

    private final RutinaRepository rutinaRepository;
    private final EjercicioRutinaRepository ejercicioRutinaRepository;
    private final EjercicioClient ejercicioClient;

    public RutinaResponseDTO mapToDTO(Rutina rutina){
        List<String> ejercicios = ejercicioClient.getEjercicios(
                        ejercicioRutinaRepository.findByRutinaId(rutina.getId()).stream()
                                .map(EjercicioRutina::getEjercicioId)
                                .toList()).stream()
                .map(EjercicioDTO::getNombre)
                .toList();

        return new RutinaResponseDTO(
                rutina.getId(),
                rutina.getDescripcion(),
                ejercicios);
    }

    public RutinaResponseDTO mapToDTO(Rutina rutina, List<Long> ejercicios_id){
        List<String> ejercicios = ejercicioClient.getEjercicios(ejercicios_id).stream()
                .map(EjercicioDTO::getNombre)
                .toList();
        return new RutinaResponseDTO(
                rutina.getId(),
                rutina.getDescripcion(),
                ejercicios);
    }

    public List<RutinaResponseDTO> findAll(){
        return rutinaRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    public Optional<RutinaResponseDTO> findById(Long id){
        return rutinaRepository.findById(id).map(this::mapToDTO);
    }

    public RutinaResponseDTO save(RutinaRequestDTO dto){
        ejerciciosCheck(dto.getEjercicios_id());
        Rutina rut = new Rutina(null, dto.getDescripcion(), null);
        List<EjercicioRutina> ejercicioRutinaList = new ArrayList<>();
        dto.getEjercicios_id().forEach( id -> ejercicioRutinaList.add(new EjercicioRutina(rut, id)));
        rut.setEjercicioRutinas(ejercicioRutinaList);
        return mapToDTO(rutinaRepository.save(rut));
    }

    public Optional<RutinaResponseDTO> update(Long id, RutinaRequestDTO dto){
        return rutinaRepository.findById(id).map( rutina -> {
            rutina.setId(id);
            rutina.setDescripcion(dto.getDescripcion());
            rutina.getEjercicioRutinas().clear();
            ejerciciosCheck(dto.getEjercicios_id());

            List<EjercicioRutina> ejercicioRutinaList = new ArrayList<>();
            dto.getEjercicios_id().forEach( ej_id -> ejercicioRutinaList.add(new EjercicioRutina(rutina, ej_id)));
            rutina.getEjercicioRutinas().addAll(ejercicioRutinaList);
            return mapToDTO(rutinaRepository.save(rutina));
        });
    }

    public void deleteById(Long id){
        rutinaRepository.deleteById(id);
    }

    public void ejerciciosCheck(List<Long> ids){
        List<EjercicioDTO> ej_encontradas = ejercicioClient.getEjercicios(ids).stream().map( ej -> new EjercicioDTO(ej.getId(), ej.getNombre())).toList();
        Set<Long> ids_econtradas = ej_encontradas.stream().map(EjercicioDTO::getId).collect(Collectors.toSet());

        List<Long> ids_faltantes = ids.stream()
                .filter(id -> !ids_econtradas.contains(id))
                .toList();

        if(!ids_faltantes.isEmpty()){
            throw new RuntimeException("Uno o mas ejercicios no encontrados con id(s): " + ids_faltantes.toString());
        }
    }
}
