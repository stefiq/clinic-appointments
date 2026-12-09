package com.clinic.clinic.controller;

import com.clinic.clinic.entity.Doctor;
import com.clinic.clinic.service.DoctorService;
import jakarta.websocket.server.PathParam;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.print.Doc;
import java.util.List;

@RestController
public class DoctorController {
    private final DoctorService service;

    public DoctorController(DoctorService service) {
        this.service = service;
    }

    @GetMapping("/doctors")
    public List<Doctor> getDoctors(){
        return service.getDoctors();
    }

    @GetMapping("/doctors/{id}")
    public Doctor getDoctorById(@PathVariable Long id){
        return service.getDoctorById(id);
    }

    @PostMapping("/doctors")
    public ResponseEntity<Doctor> addDoctor(@RequestBody Doctor d){
        service.addDoctor(d);
        return ResponseEntity.status(HttpStatus.CREATED).body(d);
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<Doctor> deleteDoctorById(@PathVariable Long id){
        Doctor d = service.deleteDoctorById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(d);
    }

    @PutMapping("/doctors/{id}")
    public Doctor updateDoctor(@PathVariable Long id, @RequestBody Doctor doctor) {
        return service.updateDoctor(id, doctor);
    }

    @PatchMapping("/doctors/{id}")
    public Doctor patchDoctor(@PathVariable Long id, @RequestBody Doctor doctor) {

        return service.patchDoctor(id, doctor);
    }
}
