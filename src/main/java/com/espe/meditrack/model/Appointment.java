package com.espe.meditrack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entidad 100% inmutable: clase final, atributos private final, sin setters.
 * La lista notifyEmails recibe una copia defensiva tanto en el constructor
 * como en el getter, para que nadie fuera de la clase pueda alterar el
 * estado interno del objeto una vez creado.
 */
public final class Appointment {

    private final String id;
    private final String patientName;
    private final String specialty;
    private final Double costUsd;
    private final List<String> notifyEmails;

    public Appointment(String id, String patientName, String specialty,
                        Double costUsd, List<String> notifyEmails) {
        this.id = id;
        this.patientName = patientName;
        this.specialty = specialty;
        this.costUsd = costUsd;
        // Copia defensiva #1 (constructor): si el llamador sigue teniendo
        // una referencia a la lista original y la modifica después de
        // crear el objeto, el estado interno de Appointment no se ve afectado.
        this.notifyEmails = new ArrayList<>(notifyEmails);
    }

    public String getId() {
        return id;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public Double getCostUsd() {
        return costUsd;
    }

    public List<String> getNotifyEmails() {
        // Copia defensiva #2 (getter): se entrega una copia envuelta en
        // una vista de solo lectura, así que ni siquiera el consumidor del
        // getter puede mutar la lista interna original.
        return Collections.unmodifiableList(new ArrayList<>(notifyEmails));
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id='" + id + '\'' +
                ", patientName='" + patientName + '\'' +
                ", specialty='" + specialty + '\'' +
                ", costUsd=" + costUsd +
                ", notifyEmails=" + notifyEmails +
                '}';
    }
}
