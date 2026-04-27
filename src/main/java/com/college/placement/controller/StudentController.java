package com.college.placement.controller;

import com.college.placement.dto.StudentProfileRequest;
import com.college.placement.dto.StudentProfileResponse;
import com.college.placement.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/profile")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public ResponseEntity<StudentProfileResponse> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(studentService.getProfile(userDetails.getUsername()));
    }

    @PostMapping
    public ResponseEntity<StudentProfileResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody StudentProfileRequest request) {
        return ResponseEntity.ok(studentService.updateProfile(userDetails.getUsername(), request));
    }
}
