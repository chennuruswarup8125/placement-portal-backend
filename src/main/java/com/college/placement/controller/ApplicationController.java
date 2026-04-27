package com.college.placement.controller;

import com.college.placement.dto.ApplicationResponse;
import com.college.placement.dto.ApplyJobRequest;
import com.college.placement.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationResponse> applyJob(@AuthenticationPrincipal UserDetails userDetails,
                                                        @RequestBody ApplyJobRequest request) {
        try {
            return ResponseEntity.ok(applicationService.applyJob(userDetails.getUsername(), request));
        } catch (RuntimeException e) {
            // Basic error handling mapping; global handler can improve this
            if (e.getMessage().contains("already applied")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            } else if (e.getMessage().contains("Not eligible") || e.getMessage().contains("not found")) {
                return ResponseEntity.badRequest().build();
            }
            throw e;
        }
    }

    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(applicationService.getMyApplications(userDetails.getUsername()));
    }
}
