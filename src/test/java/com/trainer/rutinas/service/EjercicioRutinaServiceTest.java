package com.trainer.rutinas.service;

import com.trainer.rutinas.dto.EjercicioRutinaResponseDTO;
import com.trainer.rutinas.model.EjercicioRutina;
import com.trainer.rutinas.model.EjercicioRutinaId;
import com.trainer.rutinas.model.Rutina;
import com.trainer.rutinas.repository.EjercicioRutinaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EjercicioRutinaServiceTest {

    @Mock
    private EjercicioRutinaRepository ejercicioRutinaRepository;

    @InjectMocks
    private EjercicioRutinaService ejercicioRutinaService;

    // ============================================================
    //  mapToDTO()
    // ============================================================

    @Test
    void mapToDTO_convierteCorrectamenteARutinaYEjercicioId() {
        // ARRANGE
        Rutina rutina = new Rutina(1L, "Rutina A", null);
        EjercicioRutina ejercicioRutina = new EjercicioRutina(rutina, 5L);

        // ACT
        EjercicioRutinaResponseDTO resultado = ejercicioRutinaService.mapToDTO(ejercicioRutina);

        // ASSERT
        assertEquals(1L, resultado.getRutinaId());
        assertEquals(5L, resultado.getEjercicioId());
    }

    // ============================================================
    //  findAll()
    // ============================================================

    @Test
    void findAll_retornaListaDeRelacionesMapeadas() {
        // ARRANGE
        Rutina rutina = new Rutina(1L, "Rutina A", null);
        EjercicioRutina rel1 = new EjercicioRutina(rutina, 1L);
        EjercicioRutina rel2 = new EjercicioRutina(rutina, 2L);

        when(ejercicioRutinaRepository.findAll()).thenReturn(List.of(rel1, rel2));

        // ACT
        List<EjercicioRutinaResponseDTO> resultado = ejercicioRutinaService.findAll();

        // ASSERT
        assertEquals(2, resultado.size());
        assertEquals(1L, resultado.get(0).getEjercicioId());
        assertEquals(2L, resultado.get(1).getEjercicioId());
    }

    @Test
    void findAll_cuandoNoHayRelaciones_retornaListaVacia() {
        // ARRANGE
        when(ejercicioRutinaRepository.findAll()).thenReturn(List.of());

        // ACT
        List<EjercicioRutinaResponseDTO> resultado = ejercicioRutinaService.findAll();

        // ASSERT
        assertTrue(resultado.isEmpty());
    }

    // ============================================================
    //  findById()
    // ============================================================

    @Test
    void findById_cuandoExiste_retornaOptionalConLaRelacion() {
        // ARRANGE
        Rutina rutina = new Rutina(1L, "Rutina A", null);
        EjercicioRutina relacion = new EjercicioRutina(rutina, 1L);
        EjercicioRutinaId id = new EjercicioRutinaId(1L, 1L);

        when(ejercicioRutinaRepository.findById(id)).thenReturn(Optional.of(relacion));

        // ACT
        Optional<EjercicioRutina> resultado = ejercicioRutinaService.findById(id);

        // ASSERT
        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getEjercicioId());
    }

    @Test
    void findById_cuandoNoExiste_retornaOptionalVacio() {
        // ARRANGE
        EjercicioRutinaId id = new EjercicioRutinaId(99L, 99L);
        when(ejercicioRutinaRepository.findById(id)).thenReturn(Optional.empty());

        // ACT
        Optional<EjercicioRutina> resultado = ejercicioRutinaService.findById(id);

        // ASSERT
        assertTrue(resultado.isEmpty());
    }

    // ============================================================
    //  findByRutinaId()
    // ============================================================

    @Test
    void findByRutinaId_retornaSoloLasRelacionesDeEsaRutina() {
        // ARRANGE
        Rutina rutina = new Rutina(1L, "Rutina A", null);
        EjercicioRutina rel1 = new EjercicioRutina(rutina, 1L);
        EjercicioRutina rel2 = new EjercicioRutina(rutina, 2L);

        when(ejercicioRutinaRepository.findByRutinaId(1L)).thenReturn(List.of(rel1, rel2));

        // ACT
        List<EjercicioRutinaResponseDTO> resultado = ejercicioRutinaService.findByRutinaId(1L);

        // ASSERT
        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().allMatch(r -> r.getRutinaId().equals(1L)));
    }

    @Test
    void findByRutinaId_cuandoRutinaSinEjercicios_retornaListaVacia() {
        // ARRANGE
        when(ejercicioRutinaRepository.findByRutinaId(1L)).thenReturn(List.of());

        // ACT
        List<EjercicioRutinaResponseDTO> resultado = ejercicioRutinaService.findByRutinaId(1L);

        // ASSERT
        assertTrue(resultado.isEmpty());
    }

    // ============================================================
    //  save()
    // ============================================================

    @Test
    void save_guardaYRetornaDTOMapeado() {
        // ARRANGE
        Rutina rutina = new Rutina(1L, "Rutina A", null);
        EjercicioRutina nuevaRelacion = new EjercicioRutina(rutina, 3L);

        when(ejercicioRutinaRepository.save(nuevaRelacion)).thenReturn(nuevaRelacion);

        // ACT
        EjercicioRutinaResponseDTO resultado = ejercicioRutinaService.save(nuevaRelacion);

        // ASSERT
        assertEquals(1L, resultado.getRutinaId());
        assertEquals(3L, resultado.getEjercicioId());
        verify(ejercicioRutinaRepository, times(1)).save(nuevaRelacion);
    }

    // ============================================================
    //  deleteById()
    // ============================================================

    @Test
    void deleteById_llamaADeleteByRutinaIdConElIdCorrecto() {
        // ACT
        ejercicioRutinaService.deleteById(7L);

        // ASSERT
        verify(ejercicioRutinaRepository, times(1)).deleteByRutinaId(7L);
    }
}