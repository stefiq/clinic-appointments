package com.clinic.clinic.repository;

import com.clinic.clinic.entity.Doctor;
import com.clinic.clinic.entity.Patient;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class DoctorRepository {
    private List<Doctor> listDoctors = new ArrayList<>();
    public List<Doctor> getListDoctors() {
        return this.listDoctors;
    }

    public void addDoctor(Doctor d){
        listDoctors.add(d);
    }

    public void deleteDoctor(Doctor d){
        listDoctors.remove(d);
    }
}
