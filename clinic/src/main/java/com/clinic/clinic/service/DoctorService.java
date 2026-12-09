package com.clinic.clinic.service;

import com.clinic.clinic.entity.Doctor;
import com.clinic.clinic.repository.DoctorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class DoctorService {
    private final DoctorRepository repo;

    public DoctorService(DoctorRepository repo) {
        this.repo = repo;
    }

    public List<Doctor> getDoctors(){
        return repo.getListDoctors();
    }

    public Doctor getDoctorById(Long id){
        for(Doctor d : repo.getListDoctors()){
            if(Objects.equals(d.getId(), id)){
                return d;
            }
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Doctor not found.");
    }

    public Doctor addDoctor(Doctor d){
        repo.addDoctor(d);
        return d;
    }

    public Doctor deleteDoctorById(Long id){
        Doctor d = getDoctorById(id);
        repo.deleteDoctor(d);
        return d;
    }

    public Doctor updateDoctor(Long id, Doctor newDoctor) {
        Doctor doctor = getDoctorById(id);

        doctor.setFirstName(newDoctor.getFirstName());
        doctor.setLastName(newDoctor.getLastName());
        doctor.setEmail(newDoctor.getEmail());
        doctor.setPhoneNumber(newDoctor.getPhoneNumber());
        doctor.setSpecialization(newDoctor.getSpecialization());
        doctor.setYearsOfExperience(newDoctor.getYearsOfExperience());
        doctor.setConsultationDuration(newDoctor.getConsultationDuration());
        doctor.setActive(newDoctor.getActive());

        return doctor;
    }

    public Doctor patchDoctor(Long id, Doctor newDoctor) {
        Doctor doctor = getDoctorById(id);

        if (newDoctor.getFirstName() != null)
            doctor.setFirstName(newDoctor.getFirstName());

        if (newDoctor.getLastName() != null)
            doctor.setLastName(newDoctor.getLastName());

        if (newDoctor.getEmail() != null)
            doctor.setEmail(newDoctor.getEmail());

        if (newDoctor.getPhoneNumber() != null)
            doctor.setPhoneNumber(newDoctor.getPhoneNumber());

        if (newDoctor.getSpecialization() != null)
            doctor.setSpecialization(newDoctor.getSpecialization());

        if (newDoctor.getYearsOfExperience() != null)
            doctor.setYearsOfExperience(newDoctor.getYearsOfExperience());

        if (newDoctor.getConsultationDuration() != null)
            doctor.setConsultationDuration(newDoctor.getConsultationDuration());

        if (newDoctor.getActive() != null)
            doctor.setActive(newDoctor.getActive());

        return doctor;
    }
}
