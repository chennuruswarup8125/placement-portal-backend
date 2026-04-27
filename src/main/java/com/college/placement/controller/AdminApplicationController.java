package com.college.placement.controller;

import com.college.placement.dto.ApplicationAdminResponse;
import com.college.placement.dto.UpdateApplicationStatusRequest;
import com.college.placement.service.ApplicationAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/applications")
@RequiredArgsConstructor
public class AdminApplicationController {

    private final ApplicationAdminService applicationAdminService;

    @GetMapping
    public ResponseEntity<List<ApplicationAdminResponse>> getApplicationsByJob(@RequestParam Long jobId) {
        return ResponseEntity.ok(applicationAdminService.getApplicationsByJob(jobId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApplicationAdminResponse> updateApplicationStatus(
            @PathVariable Long id,
            @RequestBody UpdateApplicationStatusRequest request) {
        try {
            return ResponseEntity.ok(applicationAdminService.updateApplicationStatus(id, request.getNewStatus(), request.getRemarks()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build(); // Or meaningful error message
        }
    }
}
