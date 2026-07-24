package com.espe.meditrack.service;

import com.espe.meditrack.model.Appointment;
import org.junit.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.Arrays;
import java.util.Collections;

public class AppointmentServiceTest {

    @Test
    public void getValidAppointments_debeEmitirSoloLasTresValidas() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act
        Flux<Appointment> flujo = service.getValidAppointments();

        // Assert
        StepVerifier.create(flujo)
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    public void filterValid_siTodasLasCitasSonInvalidas_emiteSoloLaCitaPorDefecto() {
        // Arrange
        AppointmentService service = new AppointmentService();
        Flux<Appointment> todasInvalidas = Flux.just(
                new Appointment("X1", "Test1", "General", 0.0, Arrays.asList("x@mail.com")), // costo 0
                new Appointment("X2", "Test2", "General", 10.0, Collections.emptyList())      // sin correos
        );

        // Act
        Flux<Appointment> resultado = service.filterValid(todasInvalidas);

        // Assert
        StepVerifier.create(resultado)
                .expectNextMatches(cita -> "N/A".equals(cita.getId()))
                .verifyComplete();
    }

    @Test
    public void findById_conIdExistente_emiteLaCitaCorrespondiente() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act & Assert
        StepVerifier.create(service.findById("A1"))
                .expectNextMatches(cita -> "A1".equals(cita.getId()))
                .verifyComplete();
    }

    @Test
    public void findById_conIdInexistente_terminaEnError() {
        // Arrange
        AppointmentService service = new AppointmentService();

        // Act & Assert
        StepVerifier.create(service.findById("NO_EXISTE"))
                .verifyError(IllegalArgumentException.class);
    }
}
