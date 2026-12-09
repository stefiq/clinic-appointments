package com.clinic.clinic.repository;

import com.clinic.clinic.entity.Appointment;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class AppointmentRepository {

    private final List<Appointment> listAppointments = new ArrayList<>();

    public List<Appointment> getListAppointments() {
        return listAppointments;
    }

    public void addAppointment(Appointment appointment) {
        listAppointments.add(appointment);
    }

    public void deleteAppointment(Appointment appointment) {
        listAppointments.remove(appointment);
    }
}