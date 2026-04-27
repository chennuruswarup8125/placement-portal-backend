package com.college.placement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "students")
@Getter
@Setter
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String name;
    private String rollNo;
    private String branch;
    private Double cgpa;
    private Integer graduationYear;

    @ElementCollection
    private List<String> skills;

    private Boolean resumeUploaded;
    
    @Column(length = 1000)
    private String resumeUrl;

    @Column(length = 1000)
    private String photoUrl;
}
