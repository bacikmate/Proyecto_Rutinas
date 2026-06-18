package com.trainer.rutinas.webclient;

import com.trainer.rutinas.dto.EjercicioDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class EjercicioClient {

    private final WebClient webClient;

    private final String url = "http://localhost:8083/api/v1/";

    public EjercicioClient(){
        this.webClient = WebClient.builder().build();
    }

    public EjercicioDTO getEjercicio(Long id){
        return webClient.get()
                .uri(url + "ejercicios/{id}", id)
                .retrieve()
                .bodyToMono(EjercicioDTO.class)
                .block();
    }

    public List<EjercicioDTO> getEjercicios(List<Long> ids){
        return webClient.post()
                .uri(url + "ejercicios/batch")
                .bodyValue(ids)
                .retrieve()
                .bodyToFlux(EjercicioDTO.class)
                .collectList()
                .block();
    }
}
