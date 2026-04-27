package com.college.placement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileResponse {
    
    private Long id;
    private String name;
    private String rollNo;
    private String branch;
    private Double cgpa;
    private Integer graduationYear;
    private List<String> skills;
    private Boolean resumeUploaded;
    private String resumeUrl;
    private String photoUrl;
    private int completionPercentage;
}
