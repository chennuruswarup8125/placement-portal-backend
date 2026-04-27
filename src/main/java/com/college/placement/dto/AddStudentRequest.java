package com.college.placement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddStudentRequest {
    private String name;
    private String rollNo;
    private String email; // Optional, can be derived, but good to have explicit
    private String branch;
    private Integer graduationYear;
}
