package com.clinic.clinic.entity;

import lombok.*;

@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class Doctor {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String specialization;
    private Integer yearsOfExperience;
    private Integer consultationDuration; //aprox duration of a consultation
    private Boolean active; //can it still have more appoinments?
}
