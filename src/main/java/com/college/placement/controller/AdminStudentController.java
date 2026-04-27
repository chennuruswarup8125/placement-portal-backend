package com.college.placement.controller;

import com.college.placement.dto.AddStudentRequest;
import com.college.placement.dto.StudentProfileResponse;
import com.college.placement.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
public class AdminStudentController {

    private final StudentService studentService;

    @GetMapping
    public ResponseEntity<List<StudentProfileResponse>> getAllStudents(
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Double minCgpa) {
        return ResponseEntity.ok(studentService.getAllStudents(branch, year, minCgpa));
    }

    @PostMapping
    public ResponseEntity<StudentProfileResponse> addStudent(@RequestBody AddStudentRequest request) {
        return ResponseEntity.ok(studentService.addStudent(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentProfileResponse> updateStudent(@PathVariable Long id, @RequestBody AddStudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk-upload")
    public ResponseEntity<Map<String, Object>> uploadStudents(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(studentService.uploadStudents(file));
    }
}
