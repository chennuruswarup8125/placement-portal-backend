package com.college.placement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "jobs")
@Getter
@Setter
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long jobId;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    private String role;

    @Enumerated(EnumType.STRING)
    private JobType jobType;

    private Double minCgpa;

    @ElementCollection
    private List<String> eligibleBranches;

    private Integer graduationYear;

    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    private JobStatus status;
}
