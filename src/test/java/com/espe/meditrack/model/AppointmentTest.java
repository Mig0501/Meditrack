package com.espe.meditrack.model;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

public class AppointmentTest {

    @Test
    public void getters_conDatosValidos_devuelvenLoRecibidoEnConstructor() {
        // Arrange
        List<String> emails = Arrays.asList("a@mail.com", "b@mail.com");
        Appointment cita = new Appointment("A1", "Ana Torres", "Cardiologia", 45.0, emails);

        // Act
        String id = cita.getId();
        String nombre = cita.getPatientName();
        String especialidad = cita.getSpecialty();
        Double costo = cita.getCostUsd();
        List<String> correos = cita.getNotifyEmails();

        // Assert
        assertEquals("A1", id);
        assertEquals("Ana Torres", nombre);
        assertEquals("Cardiologia", especialidad);
        assertEquals(45.0, costo, 0.001);
        assertEquals(emails, correos);
    }

    @Test
    public void constructor_siSeModificaListaOriginalDespues_noAlteraElEstadoInterno() {
        // Arrange
        List<String> emailsOriginales = new ArrayList<>();
        emailsOriginales.add("a@mail.com");
        Appointment cita = new Appointment("A1", "Ana Torres", "Cardiologia", 45.0, emailsOriginales);

        // Act: se modifica la lista ORIGINAL después de construir el objeto
        emailsOriginales.add("intruso@mail.com");

        // Assert: el tamaño interno de la cita no cambió (copia defensiva en el constructor)
        assertEquals(1, cita.getNotifyEmails().size());
    }

    @Test
    public void getNotifyEmails_llamadoDosVeces_devuelveReferenciasDistintas() {
        // Arrange
        Appointment cita = new Appointment("A1", "Ana Torres", "Cardiologia", 45.0, Arrays.asList("a@mail.com"));

        // Act
        List<String> primeraLlamada = cita.getNotifyEmails();
        List<String> segundaLlamada = cita.getNotifyEmails();

        // Assert: no es la misma instancia de lista (copia defensiva en el getter)
        assertNotSame(primeraLlamada, segundaLlamada);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getNotifyEmails_alIntentarModificarla_lanzaUnsupportedOperationException() {
        // Arrange
        Appointment cita = new Appointment("A1", "Ana Torres", "Cardiologia", 45.0, Arrays.asList("a@mail.com"));

        // Act: la lista devuelta debe ser de solo lectura
        cita.getNotifyEmails().add("otro@mail.com");

        // Assert: se espera la excepción declarada en @Test(expected = ...)
    }
}