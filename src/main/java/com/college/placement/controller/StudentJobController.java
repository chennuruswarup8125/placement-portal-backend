package com.college.placement.controller;

import com.college.placement.dto.EligibilityResult;
import com.college.placement.dto.StudentJobResponse;
import com.college.placement.entity.Job;
import com.college.placement.entity.JobStatus;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import com.college.placement.repository.JobRepository;
import com.college.placement.repository.StudentRepository;
import com.college.placement.repository.UserRepository;
import com.college.placement.service.EligibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student/jobs")
@RequiredArgsConstructor
public class StudentJobController {

    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final EligibilityService eligibilityService;

    @GetMapping
    public ResponseEntity<List<StudentJobResponse>> getJobs(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Student student = studentRepository.findByUser(user)
                .orElse(null);

        // If student profile is missing, return empty list or handle as per requirement.
        // Returning jobs but marked as ineligible due to "Profile incomplete" is better UX.
        // However, prompt said "return empty list" if no jobs, but logic implies we should check eligibility if possible.
        // If student is null, we can't check eligibility properly against their data.
        // Let's create a dummy student check or return specific reason if student profile is not found.
        
        List<Job> activeJobs = jobRepository.findByStatus(JobStatus.ACTIVE);
        
        if (student == null) {
            // Profile incompletel return jobs marked ineligible
             return ResponseEntity.ok(activeJobs.stream().map(job -> {
                EligibilityResult result = new EligibilityResult(false, Collections.singletonList("Profile incomplete"));
                return mapToResponse(job, result);
            }).collect(Collectors.toList()));
        }

        List<StudentJobResponse> response = activeJobs.stream().map(job -> {
            EligibilityResult result = eligibilityService.checkEligibility(student, job);
            return mapToResponse(job, result);
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    private StudentJobResponse mapToResponse(Job job, EligibilityResult eligibility) {
        return new StudentJobResponse(
                job.getJobId(),
                job.getCompany().getName(),
                job.getRole(),
                job.getJobType(),
                job.getMinCgpa(),
                job.getEligibleBranches(),
                job.getGraduationYear(),
                job.getDeadline(),
                eligibility
        );
    }
}
