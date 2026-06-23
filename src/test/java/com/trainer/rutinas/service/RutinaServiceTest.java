package com.trainer.rutinas.service;

import com.trainer.rutinas.dto.EjercicioDTO;
import com.trainer.rutinas.dto.RutinaRequestDTO;
import com.trainer.rutinas.dto.RutinaResponseDTO;
import com.trainer.rutinas.model.EjercicioRutina;
import com.trainer.rutinas.model.Rutina;
import com.trainer.rutinas.repository.EjercicioRutinaRepository;
import com.trainer.rutinas.repository.RutinaRepository;
import com.trainer.rutinas.webclient.EjercicioClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RutinaServiceTest {

    @Mock
    private RutinaRepository rutinaRepository;

    @Mock
    private EjercicioRutinaRepository ejercicioRutinaRepository;

    @Mock
    private EjercicioClient ejercicioClient;

    @InjectMocks
    private RutinaService rutinaService;

    // ============================================================
    //  ejerciciosCheck()
    // ============================================================

    @Test
    void ejerciciosCheck_cuandoTodosLosIdsExisten_noLanzaExcepcion() {
        // ARRANGE
        List<Long> idsAPedir = List.of(1L, 2L);
        List<EjercicioDTO> ejerciciosQueExisten = List.of(
                new EjercicioDTO(1L, "Sentadilla"),
                new EjercicioDTO(2L, "Plancha")
        );
        when(ejercicioClient.getEjercicios(idsAPedir)).thenReturn(ejerciciosQueExisten);

        // ACT + ASSERT
        assertDoesNotThrow(() -> rutinaService.ejerciciosCheck(idsAPedir));
    }

    @Test
    void ejerciciosCheck_cuandoFaltaUnId_lanzaRuntimeException() {
        // ARRANGE
        List<Long> idsAPedir = List.of(1L, 2L, 99L); // el 99 no existe
        List<EjercicioDTO> ejerciciosQueExisten = List.of(
                new EjercicioDTO(1L, "Sentadilla"),
                new EjercicioDTO(2L, "Plancha")
        );
        when(ejercicioClient.getEjercicios(idsAPedir)).thenReturn(ejerciciosQueExisten);

        // ACT + ASSERT
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> rutinaService.ejerciciosCheck(idsAPedir)
        );
        assertTrue(exception.getMessage().contains("99"));
    }

    @Test
    void ejerciciosCheck_cuandoListaVacia_noLanzaExcepcion() {
        // ARRANGE
        List<Long> idsVacios = List.of();
        when(ejercicioClient.getEjercicios(idsVacios)).thenReturn(List.of());

        // ACT + ASSERT
        // Comportamiento intencional: rutina sin ejercicios es valida
        // (la usa UsuarioService para crear la "rutina vacia por defecto")
        assertDoesNotThrow(() -> rutinaService.ejerciciosCheck(idsVacios));
    }

    // ============================================================
    //  save()
    // ============================================================

    @Test
    void save_creaRutinaCorrectamente_yRetornaDTOConNombresDeEjercicios() {
        // ARRANGE
        RutinaRequestDTO dto = new RutinaRequestDTO("Rutina de fuerza", List.of(1L, 2L));

        List<EjercicioDTO> ejerciciosExistentes = List.of(
                new EjercicioDTO(1L, "Sentadilla"),
                new EjercicioDTO(2L, "Plancha")
        );

        // Para que ejerciciosCheck pase sin lanzar excepcion
        when(ejercicioClient.getEjercicios(List.of(1L, 2L))).thenReturn(ejerciciosExistentes);

        // El repository "guarda" y devuelve la rutina con id asignado
        Rutina rutinaGuardada = new Rutina(10L, "Rutina de fuerza", new ArrayList<>());
        when(rutinaRepository.save(any(Rutina.class))).thenReturn(rutinaGuardada);

        // Dentro de mapToDTO, busca las relaciones de esa rutina
        EjercicioRutina relacion1 = new EjercicioRutina(rutinaGuardada, 1L);
        EjercicioRutina relacion2 = new EjercicioRutina(rutinaGuardada, 2L);
        when(ejercicioRutinaRepository.findByRutinaId(10L))
                .thenReturn(List.of(relacion1, relacion2));

        // ACT
        RutinaResponseDTO resultado = rutinaService.save(dto);

        // ASSERT
        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Rutina de fuerza", resultado.getDescripcion());
        assertEquals(2, resultado.getEjercicios().size());
        assertTrue(resultado.getEjercicios().contains("Sentadilla"));
        assertTrue(resultado.getEjercicios().contains("Plancha"));

        verify(rutinaRepository, times(1)).save(any(Rutina.class));
    }

    @Test
    void save_cuandoEjercicioNoExiste_lanzaExcepcionYNoGuardaNada() {
        // ARRANGE
        RutinaRequestDTO dto = new RutinaRequestDTO("Rutina invalida", List.of(99L));

        when(ejercicioClient.getEjercicios(List.of(99L))).thenReturn(List.of()); // no existe

        // ACT + ASSERT
        assertThrows(RuntimeException.class, () -> rutinaService.save(dto));

        // El repository NUNCA debe ser llamado si la validacion falla antes
        verify(rutinaRepository, never()).save(any(Rutina.class));
    }

    // ============================================================
    //  findAll()
    // ============================================================

    @Test
    void findAll_retornaListaDeRutinasMapeadas() {
        // ARRANGE
        Rutina rutina1 = new Rutina(1L, "Rutina A", new ArrayList<>());
        Rutina rutina2 = new Rutina(2L, "Rutina B", new ArrayList<>());

        when(rutinaRepository.findAll()).thenReturn(List.of(rutina1, rutina2));

        // mapToDTO se llama para cada rutina, asi que necesitamos mockear ambas
        when(ejercicioRutinaRepository.findByRutinaId(1L)).thenReturn(List.of());
        when(ejercicioRutinaRepository.findByRutinaId(2L)).thenReturn(List.of());
        when(ejercicioClient.getEjercicios(List.of())).thenReturn(List.of());

        // ACT
        List<RutinaResponseDTO> resultado = rutinaService.findAll();

        // ASSERT
        assertEquals(2, resultado.size());
        assertEquals("Rutina A", resultado.get(0).getDescripcion());
        assertEquals("Rutina B", resultado.get(1).getDescripcion());
    }

    @Test
    void findAll_cuandoNoHayRutinas_retornaListaVacia() {
        // ARRANGE
        when(rutinaRepository.findAll()).thenReturn(List.of());

        // ACT
        List<RutinaResponseDTO> resultado = rutinaService.findAll();

        // ASSERT
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    // ============================================================
    //  findById()
    // ============================================================

    @Test
    void findById_cuandoExiste_retornaOptionalConElDTO() {
        // ARRANGE
        Rutina rutina = new Rutina(1L, "Rutina A", new ArrayList<>());
        when(rutinaRepository.findById(1L)).thenReturn(Optional.of(rutina));
        when(ejercicioRutinaRepository.findByRutinaId(1L)).thenReturn(List.of());
        when(ejercicioClient.getEjercicios(List.of())).thenReturn(List.of());

        // ACT
        Optional<RutinaResponseDTO> resultado = rutinaService.findById(1L);

        // ASSERT
        assertTrue(resultado.isPresent());
        assertEquals("Rutina A", resultado.get().getDescripcion());
    }

    @Test
    void findById_cuandoNoExiste_retornaOptionalVacio() {
        // ARRANGE
        when(rutinaRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT
        Optional<RutinaResponseDTO> resultado = rutinaService.findById(99L);

        // ASSERT
        assertTrue(resultado.isEmpty());
    }

    // ============================================================
    //  update()
    // ============================================================

    @Test
    void update_cuandoRutinaExiste_actualizaDescripcionYEjercicios() {
        // ARRANGE
        Rutina rutinaExistente = new Rutina(1L, "Rutina vieja", new ArrayList<>());
        RutinaRequestDTO dto = new RutinaRequestDTO("Rutina actualizada", List.of(3L));

        when(rutinaRepository.findById(1L)).thenReturn(Optional.of(rutinaExistente));
        when(ejercicioClient.getEjercicios(List.of(3L)))
                .thenReturn(List.of(new EjercicioDTO(3L, "Burpees")));
        when(rutinaRepository.save(any(Rutina.class))).thenReturn(rutinaExistente);
        when(ejercicioRutinaRepository.findByRutinaId(1L))
                .thenReturn(List.of(new EjercicioRutina(rutinaExistente, 3L)));

        // ACT
        Optional<RutinaResponseDTO> resultado = rutinaService.update(1L, dto);

        // ASSERT
        assertTrue(resultado.isPresent());
        assertEquals("Rutina actualizada", resultado.get().getDescripcion());
        assertEquals(List.of("Burpees"), resultado.get().getEjercicios());
    }

    @Test
    void update_cuandoRutinaNoExiste_retornaOptionalVacio() {
        // ARRANGE
        RutinaRequestDTO dto = new RutinaRequestDTO("No importa", List.of(1L));
        when(rutinaRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT
        Optional<RutinaResponseDTO> resultado = rutinaService.update(99L, dto);

        // ASSERT
        assertTrue(resultado.isEmpty());
        verify(rutinaRepository, never()).save(any(Rutina.class));
    }

    // ============================================================
    //  deleteById()
    // ============================================================

    @Test
    void deleteById_llamaAlRepositoryConElIdCorrecto() {
        // ACT
        rutinaService.deleteById(5L);

        // ASSERT
        verify(rutinaRepository, times(1)).deleteById(5L);
    }
}