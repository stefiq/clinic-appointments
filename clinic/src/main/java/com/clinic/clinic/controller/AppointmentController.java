package com.clinic.clinic.controller;

import com.clinic.clinic.entity.Appointment;
import com.clinic.clinic.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AppointmentController {

  private final AppointmentService service;

  public AppointmentController(AppointmentService service) {
    this.service = service;
  }

  @GetMapping("/appointments")
  public List<Appointment> getAppointments() {
    return service.getAppointments();
  }

  @GetMapping("/appointments/{id}")
  public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
    Appointment appointment = service.getAppointmentById(id);

    return ResponseEntity.ok(appointment);
  }

  // POST - creare programare
  @PostMapping("/appointments")
  public ResponseEntity<Appointment> addAppointment(@RequestBody Appointment appointment) {

    Appointment saved = service.addAppointment(appointment);

    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
  }

  // PUT - modificare completa
  @PutMapping("/appointments/{id}")
  public ResponseEntity<Appointment> updateAppointment(
      @PathVariable Long id, @RequestBody Appointment appointment) {

    Appointment updated = service.updateAppointment(id, appointment);

    return ResponseEntity.ok(updated);
  }

  // PATCH - modificare partiala
  @PatchMapping("/appointments/{id}")
  public ResponseEntity<Appointment> patchAppointment(
      @PathVariable Long id, @RequestBody Appointment appointment) {
    Appointment updated = service.patchAppointment(id, appointment);

    return ResponseEntity.ok(updated);
  }

  @DeleteMapping("/appointments/{id}")
  public ResponseEntity<Void> deleteAppointmentById(@PathVariable Long id) {
    service.deleteAppointmentById(id);

    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/appointments/{id}/confirm")
  public ResponseEntity<Appointment> confirmAppointment(@PathVariable Long id) {
    Appointment a = service.confirmAppointment(id);

    return ResponseEntity.ok(a);
  }

  @PatchMapping("/appointments/{id}/cancel")
  public ResponseEntity<Appointment> cancelAppointment(@PathVariable Long id) {

    Appointment a = service.cancelAppointment(id);

    return ResponseEntity.ok(a);
  }

  @PatchMapping("/appointments/{id}/complete")
  public ResponseEntity<Appointment> completeAppointment(@PathVariable Long id) {

    Appointment a = service.completeAppointment(id);

    return ResponseEntity.ok(a);
  }

  @PatchMapping("/appointments/{id}/reschedule")
  public ResponseEntity<Appointment> rescheduleAppointment(
          @PathVariable Long id,
          @RequestBody Appointment changes) {

    Appointment a = service.rescheduleAppointment(id, changes);

    return ResponseEntity.ok(a);
  }
}
