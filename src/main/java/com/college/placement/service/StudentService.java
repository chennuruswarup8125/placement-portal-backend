package com.college.placement.service;

import com.college.placement.dto.StudentProfileRequest;
import com.college.placement.dto.StudentProfileResponse;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import com.college.placement.repository.ApplicationRepository;
import com.college.placement.repository.StudentRepository;
import com.college.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.college.placement.dto.AddStudentRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.college.placement.entity.Role;
import java.util.ArrayList;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    @Transactional
    public StudentProfileResponse addStudent(AddStudentRequest request) {
        // 1. Check if user exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // 2. Create User
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode("password")); // Default password
        user.setRole(Role.STUDENT);
        user = userRepository.save(user);

        // 3. Create Student
        Student student = new Student();
        student.setUser(user);
        student.setName(request.getName());
        student.setRollNo(request.getRollNo());
        student.setBranch(request.getBranch());
        student.setGraduationYear(request.getGraduationYear());
        student.setResumeUploaded(false);
        student.setSkills(new ArrayList<>());
        
        studentRepository.save(student);

        return mapToResponse(student);
    }

    @Transactional
    public Map<String, Object> uploadStudents(MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        int successCount = 0;
        int failureCount = 0;
        List<String> errors = new ArrayList<>();

        try (Reader reader = new InputStreamReader(file.getInputStream());
             CSVReader csvReader = new CSVReader(reader)) {

            String[] header = csvReader.readNext(); // Skip header
            String[] record;

            while ((record = csvReader.readNext()) != null) {
                try {
                    // Expected Format: Name, RollNo, Branch, GraduationYear, CGPA
                    if (record.length < 5) continue;

                    String name = record[0].trim();
                    String rollNo = record[1].trim();
                    String branch = record[2].trim();
                    Integer graduationYear = Integer.parseInt(record[3].trim());
                    Double cgpa = Double.parseDouble(record[4].trim());
                    String email = rollNo + "@college.edu";

                    if (userRepository.findByEmail(email).isPresent()) {
                        failureCount++;
                        errors.add("Roll No " + rollNo + ": Already exists");
                        continue;
                    }

                    // Create User
                    User user = new User();
                    user.setEmail(email);
                    user.setPassword(passwordEncoder.encode("password"));
                    user.setRole(Role.STUDENT);
                    user = userRepository.save(user);

                    // Create Student
                    Student student = new Student();
                    student.setUser(user);
                    student.setName(name);
                    student.setRollNo(rollNo);
                    student.setBranch(branch);
                    student.setGraduationYear(graduationYear);
                    student.setCgpa(cgpa);
                    student.setResumeUploaded(false);
                    student.setSkills(new ArrayList<>());
                    
                    studentRepository.save(student);
                    successCount++;

                } catch (Exception e) {
                    failureCount++;
                    errors.add("Row Error: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse CSV file: " + e.getMessage());
        }

        response.put("success", successCount);
        response.put("failed", failureCount);
        response.put("errors", errors);
        return response;
    }

    public List<StudentProfileResponse> getAllStudents(String branch, Integer year, Double minCgpa) {
        // Normalize empty strings to null for the query
        String filterBranch = (branch != null && !branch.isEmpty()) ? branch : null;
        
        List<Student> students = studentRepository.findStudentsWithFilters(filterBranch, year, minCgpa);
        return students.stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Delete associated applications first to satisfy FK constraints
        applicationRepository.deleteByStudent(student);

        // Delete User as well (Cascade typically handles this if configured, but manual deletion is safer for User-centric auth)
        // Here Student -> User. If we delete Student, User remains? Usually User is parent.
        // Actually Student has @OneToOne User.
        User user = student.getUser();
        studentRepository.delete(student);
        if (user != null) {
            userRepository.delete(user);
        }
    }

    @Transactional
    public StudentProfileResponse updateStudent(Long id, AddStudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        student.setName(request.getName());
        student.setRollNo(request.getRollNo());
        student.setBranch(request.getBranch());
        student.setGraduationYear(request.getGraduationYear());
        // For Admin update, we might allow email update too?
        // Changing email requires changing User email too.
        if (!student.getUser().getEmail().equals(request.getEmail())) {
             if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                 throw new RuntimeException("Email already exists");
             }
             student.getUser().setEmail(request.getEmail());
             userRepository.save(student.getUser());
        }

        studentRepository.save(student);
        return mapToResponse(student);
    }

    public StudentProfileResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Student student = studentRepository.findByUser(user)
                .orElse(new Student()); // Return empty if not created yet

        return mapToResponse(student);
    }

    @Transactional
    public StudentProfileResponse updateProfile(String email, StudentProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getCgpa() != null && (request.getCgpa() < 0 || request.getCgpa() > 10)) {
            throw new IllegalArgumentException("CGPA must be between 0 and 10");
        }

        Student student = studentRepository.findByUser(user)
                .orElse(new Student());

        student.setUser(user);
        student.setName(request.getName());
        student.setRollNo(request.getRollNo());
        student.setBranch(request.getBranch());
        student.setCgpa(request.getCgpa());
        student.setGraduationYear(request.getGraduationYear());
        student.setSkills(request.getSkills() != null ? request.getSkills() : new ArrayList<>());
        student.setResumeUploaded(request.getResumeUploaded());
        if (request.getResumeUrl() != null) {
            student.setResumeUrl(request.getResumeUrl());
        }
        if (request.getPhotoUrl() != null) {
            student.setPhotoUrl(request.getPhotoUrl());
        }

        studentRepository.save(student);

        return mapToResponse(student);
    }

    private StudentProfileResponse mapToResponse(Student student) {
        int completion = calculateCompletion(student);
        return new StudentProfileResponse(
                student.getId(),
                student.getName(),
                student.getRollNo(),
                student.getBranch(),
                student.getCgpa(),
                student.getGraduationYear(),
                student.getSkills(),
                student.getResumeUploaded(),
                student.getResumeUrl(),
                student.getPhotoUrl(),
                completion
        );
    }

    private int calculateCompletion(Student student) {
        if (student.getId() == null) return 0;

        int total = 8; // Added photoUrl
        int filled = 0;

        if (student.getName() != null && !student.getName().isEmpty()) filled++;
        if (student.getRollNo() != null && !student.getRollNo().isEmpty()) filled++;
        if (student.getBranch() != null && !student.getBranch().isEmpty()) filled++;
        if (student.getCgpa() != null) filled++;
        if (student.getGraduationYear() != null) filled++;
        if (student.getSkills() != null && !student.getSkills().isEmpty()) filled++;
        if (Boolean.TRUE.equals(student.getResumeUploaded())) filled++;
        if (student.getPhotoUrl() != null && !student.getPhotoUrl().isEmpty()) filled++;

        return (int) (((double) filled / total) * 100);
    }
}
