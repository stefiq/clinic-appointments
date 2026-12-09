package com.clinic.clinic.controller;

import com.clinic.clinic.entity.Patient;
import com.clinic.clinic.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PatientController {

  private final PatientService service;

  public PatientController(PatientService s) {
    this.service = s;
  }

  //accepts querys
  @GetMapping("/patients")
  public List<Patient> seeAllPatients(
      @RequestParam(required = false) String firstName,
      @RequestParam(required = false) String lastName) {
      return service.seeAllPatients(firstName,lastName);
  }

  @GetMapping("/patients/{id}")
  public Patient findPatientById(@PathVariable long id) {
    return service.findPatientById(id);
  }

  @PostMapping("/patients")
  public ResponseEntity<Patient> addPatient(@RequestBody Patient p) {
    service.addPatient(p);
    return ResponseEntity.status(HttpStatus.CREATED).body(p);
  }

  @DeleteMapping("/patients/{id}")
  public ResponseEntity<Void> deletePatientById(@PathVariable long id) {
    service.deletePatientById(id);

    return ResponseEntity.noContent().build();
  }

  @PutMapping("/patients/{id}")
  public Patient changePatientInfo(@PathVariable long id, @RequestBody Patient p) {
    return service.changePatientInfo(id, p);
  }

  // setezi un camp daca in cerere nu e null;
  @PatchMapping("/patients/{id}")
  public Patient changePatientField(@PathVariable long id, @RequestBody Patient p) {
    return service.changePatientField(id, p);
  }
}
