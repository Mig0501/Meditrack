package com.espe.meditrack.service;

import com.espe.meditrack.model.Appointment;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class AppointmentService {

    public Flux<Appointment> getValidAppointments() {
        return filterValid(Flux.fromIterable(buildSampleAppointments()));
    }

    Flux<Appointment> filterValid(Flux<Appointment> source) {
        return source
                // filter: descarta las citas que no cumplen la regla de negocio
                // (costo > 0 y al menos un correo de notificación registrado).
                .filter(a -> a.getCostUsd() != null && a.getCostUsd() > 0
                        && !a.getNotifyEmails().isEmpty())
                // map: transforma cada cita válida (especialidad en mayúsculas)
                // creando un nuevo objeto inmutable, sin mutar el original.
                .map(a -> new Appointment(a.getId(), a.getPatientName(),
                        a.getSpecialty().toUpperCase(), a.getCostUsd(), a.getNotifyEmails()))
                // defaultIfEmpty: si el filtro deja el flujo vacío (ninguna cita
                // válida), se emite una cita "genérica" en lugar de completar
                // sin datos, para que el consumidor siempre reciba algo explícito.
                .defaultIfEmpty(new Appointment("N/A", "Sin citas", "GENERAL", 0.0, Collections.emptyList()));
    }

    public Mono<Appointment> findById(String id) {
        return getValidAppointments()
                // filter: dentro del flujo ya validado, nos quedamos con la
                // cita cuyo id coincide con el solicitado.
                .filter(a -> a.getId().equals(id))
                .next() // toma el primer elemento que cumpla el filtro (Mono<Appointment>)
                // switchIfEmpty: si next() no encontró ninguna coincidencia,
                // se sustituye el Mono vacío por uno que termina en error,
                // resolviendo el caso "no encontrado" de forma reactiva.
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Cita no encontrada: " + id)));
    }

    private List<Appointment> buildSampleAppointments() {
        return Arrays.asList(
                new Appointment("A1", "Ana Torres", "Cardiologia", 45.0, Arrays.asList("ana@mail.com")),
                new Appointment("A2", "Luis Perez", "Pediatria", 30.0, Arrays.asList("luis@mail.com", "familia@mail.com")),
                new Appointment("A3", "Maria Gomez", "Dermatologia", 0.0, Arrays.asList("maria@mail.com")), // inválida: costo 0
                new Appointment("A4", "Jose Ruiz", "Neurologia", 60.0, Collections.emptyList()), // inválida: sin correos
                new Appointment("A5", "Sofia Leon", "Oftalmologia", 25.0, Arrays.asList("sofia@mail.com"))
        );
    }
}
