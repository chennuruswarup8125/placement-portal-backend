package com.college.placement.dto;

import com.college.placement.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationAdminResponse {
    private Long applicationId;
    private String studentName;
    private String rollNo;
    private String branch;
    private Double cgpa;
    private String companyName;
    private String role;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private String resumeUrl; // Placeholder, as resume upload is boolean flag for now
}
