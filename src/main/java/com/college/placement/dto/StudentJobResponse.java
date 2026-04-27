package com.college.placement.dto;

import com.college.placement.entity.JobType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentJobResponse {

    private Long jobId;
    private String companyName;
    private String role;
    private JobType jobType;
    private Double minCgpa;
    private List<String> eligibleBranches;
    private Integer graduationYear;
    private LocalDate deadline;

    private EligibilityResult eligibility;
}
