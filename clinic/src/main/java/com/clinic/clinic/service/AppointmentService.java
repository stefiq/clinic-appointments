package com.clinic.clinic.service;

import com.clinic.clinic.entity.Appointment;
import com.clinic.clinic.entity.Doctor;
import com.clinic.clinic.repository.AppointmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AppointmentService {

  private final AppointmentRepository repo;
  private final PatientService patientService;
  private final DoctorService doctorService;

  public AppointmentService(
      AppointmentRepository repo, PatientService patientService, DoctorService doctorService) {
    this.repo = repo;
    this.patientService = patientService;
    this.doctorService = doctorService;
  }

  public List<Appointment> getAppointments() {
    return repo.getListAppointments();
  }

  public Appointment getAppointmentById(Long id) {
    for (Appointment a : repo.getListAppointments()) {
      if (Objects.equals(a.getId(), id)) {
        return a;
      }
    }

    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found with id " + id);
  }

  public Appointment addAppointment(Appointment a) {
    if (a.getId() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment ID is required");
    }

    // Verificam sa nu existe deja acelasi ID
    for (Appointment existing : repo.getListAppointments()) {
      if (Objects.equals(existing.getId(), a.getId())) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Appointment ID already exists");
      }
    }

    // O programare noua incepe cu status PENDING
    a.setStatus(Appointment.AppointmentStatus.PENDING);

    // Verificam regulile de business
    validateAppointment(a, null);

    // Salvam programarea
    repo.addAppointment(a);

    return a;
  }

  public void deleteAppointmentById(Long id) {
    Appointment appointment = getAppointmentById(id);

    repo.deleteAppointment(appointment);
  }

  public Appointment updateAppointment(Long id, Appointment newAppointment) {

    // Cautam programarea existenta (404 daca nu exista)
    Appointment existing = getAppointmentById(id);

    Appointment updated = new Appointment();

    updated.setId(existing.getId());
    updated.setPatientId(newAppointment.getPatientId());
    updated.setDoctorId(newAppointment.getDoctorId());
    updated.setStartTime(newAppointment.getStartTime());
    updated.setEndTime(newAppointment.getEndTime());
    updated.setReason(newAppointment.getReason());
    updated.setStatus(existing.getStatus());

    validateAppointment(updated, id);
    copyEditableFields(existing, updated);

    return existing;
  }

  public Appointment patchAppointment(Long id, Appointment changes) {

    Appointment existing = getAppointmentById(id);

    // Cream o copie de lucru
    Appointment updated = new Appointment();

    updated.setId(existing.getId());
    updated.setPatientId(existing.getPatientId());
    updated.setDoctorId(existing.getDoctorId());
    updated.setStartTime(existing.getStartTime());
    updated.setEndTime(existing.getEndTime());
    updated.setReason(existing.getReason());
    updated.setStatus(existing.getStatus());

    // Aplicam doar campurile nenule
    if (changes.getPatientId() != null) {
      updated.setPatientId(changes.getPatientId());
    }

    if (changes.getDoctorId() != null) {
      updated.setDoctorId(changes.getDoctorId());
    }

    if (changes.getStartTime() != null) {
      updated.setStartTime(changes.getStartTime());
    }

    if (changes.getEndTime() != null) {
      updated.setEndTime(changes.getEndTime());
    }

    if (changes.getReason() != null) {
      updated.setReason(changes.getReason());
    }

    // Validam inainte sa modificam obiectul original
    validateAppointment(updated, id);

    copyEditableFields(existing, updated);

    return existing;
  }

  private void validateAppointment(Appointment a, Long excludedId) {

    // Campuri obligatorii
    if (a.getPatientId() == null
        || a.getDoctorId() == null
        || a.getStartTime() == null
        || a.getEndTime() == null) {

      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Missing required appointment fields");
    }

    patientService.findPatientById(a.getPatientId());
    Doctor doctor = doctorService.getDoctorById(a.getDoctorId());

    // Doctorul trebuie sa fie activ
    if (!Boolean.TRUE.equals(doctor.getActive())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor is not active");
    }

    // Verificam intervalul orar
    if (!a.getStartTime().isBefore(a.getEndTime())) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Start time must be before end time");
    }

    // Nu permitem programari in trecut
    if (!a.getStartTime().isAfter(LocalDateTime.now())) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Appointment must be in the future");
    }

    // Verificam suprapunerile
    for (Appointment existing : repo.getListAppointments()) {

      // La PUT/PATCH ignoram programarea pe care o modificam
      if (excludedId != null && Objects.equals(existing.getId(), excludedId)) {
        continue;
      }

      // Ne intereseaza doar programarile aceluiasi doctor
      if (!Objects.equals(existing.getDoctorId(), a.getDoctorId())) {
        continue;
      }

      // Programarile anulate sau finalizate nu blocheaza intervalul
      if (existing.getStatus() != Appointment.AppointmentStatus.PENDING
          && existing.getStatus() != Appointment.AppointmentStatus.CONFIRMED) {
        continue;
      }

      // Verificam suprapunerea intervalelor
      boolean overlap =
          a.getStartTime().isBefore(existing.getEndTime())
              && a.getEndTime().isAfter(existing.getStartTime());

      if (overlap) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "Doctor already has an appointment in this interval");
      }
    }
  }

  private void copyEditableFields(Appointment target, Appointment source) {
    target.setPatientId(source.getPatientId());
    target.setDoctorId(source.getDoctorId());
    target.setStartTime(source.getStartTime());
    target.setEndTime(source.getEndTime());
    target.setReason(source.getReason());
  }

  public Appointment confirmAppointment(Long id) {

    Appointment a = getAppointmentById(id);

    // Doar programarile PENDING pot fi confirmate
    if (a.getStatus() != Appointment.AppointmentStatus.PENDING) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Only pending appointments can be confirmed");
    }

    // Nu confirmam o programare care a inceput deja
    if (a.getStartTime() == null || !a.getStartTime().isAfter(LocalDateTime.now())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot confirm a past appointment");
    }

    a.setStatus(Appointment.AppointmentStatus.CONFIRMED);

    return a;
  }

  public Appointment cancelAppointment(Long id) {

    Appointment a = getAppointmentById(id);

    if (a.getStatus() != Appointment.AppointmentStatus.PENDING
        && a.getStatus() != Appointment.AppointmentStatus.CONFIRMED) {

      throw new ResponseStatusException(HttpStatus.CONFLICT, "Appointment cannot be cancelled");
    }

    a.setStatus(Appointment.AppointmentStatus.CANCELLED);

    return a;
  }

  public Appointment completeAppointment(Long id) {

    Appointment a = getAppointmentById(id);

    if (a.getStatus() != Appointment.AppointmentStatus.CONFIRMED) {
      throw new ResponseStatusException(
              HttpStatus.CONFLICT,
              "Only confirmed appointments can be completed"
      );
    }

    if (a.getEndTime() == null ||
            a.getEndTime().isAfter(LocalDateTime.now())) {

      throw new ResponseStatusException(
              HttpStatus.CONFLICT,
              "Appointment has not finished yet"
      );
    }

    a.setStatus(Appointment.AppointmentStatus.COMPLETED);

    return a;
  }

  public Appointment rescheduleAppointment(Long id, Appointment changes) {

    Appointment a = getAppointmentById(id);

    // Nu reprogramam consultatii anulate sau finalizate
    if (a.getStatus() != Appointment.AppointmentStatus.PENDING &&
            a.getStatus() != Appointment.AppointmentStatus.CONFIRMED) {

      throw new ResponseStatusException(
              HttpStatus.CONFLICT,
              "Appointment cannot be rescheduled"
      );
    }

    // Verificam daca primim ambele date
    if (changes == null ||
            changes.getStartTime() == null ||
            changes.getEndTime() == null) {

      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Start time and end time are required"
      );
    }

    LocalDateTime start = changes.getStartTime();
    LocalDateTime end = changes.getEndTime();

    // Ora de inceput trebuie sa fie inainte de ora de sfarsit
    if (!start.isBefore(end)) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Invalid appointment interval"
      );
    }

    // Programarea trebuie sa fie in viitor
    if (!start.isAfter(LocalDateTime.now())) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Appointment must be in the future"
      );
    }

    // Doctorul trebuie sa fie activ
    Doctor doctor = doctorService.getDoctorById(a.getDoctorId());

    if (!Boolean.TRUE.equals(doctor.getActive())) {
      throw new ResponseStatusException(
              HttpStatus.CONFLICT,
              "Doctor is not active"
      );
    }

    // Verificam suprapunerile
    for (Appointment existing : repo.getListAppointments()) {

      // Ignoram programarea pe care o modificam
      if (Objects.equals(existing.getId(), id)) {
        continue;
      }

      // Verificam doar programarile aceluiasi doctor
      if (!Objects.equals(existing.getDoctorId(), a.getDoctorId())) {
        continue;
      }

      // Programarile anulate/finalizate nu blocheaza intervalul
      if (existing.getStatus() != Appointment.AppointmentStatus.PENDING &&
              existing.getStatus() != Appointment.AppointmentStatus.CONFIRMED) {
        continue;
      }

      // Verificam daca intervalele se suprapun
      boolean overlap =
              start.isBefore(existing.getEndTime()) &&
                      end.isAfter(existing.getStartTime());

      if (overlap) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Doctor already has an appointment at this time"
        );
      }
    }

    // Modificam datele doar dupa toate verificarile
    a.setStartTime(start);
    a.setEndTime(end);

    // Noua data necesita reconfirmare
    a.setStatus(Appointment.AppointmentStatus.PENDING);

    return a;
  }
}
