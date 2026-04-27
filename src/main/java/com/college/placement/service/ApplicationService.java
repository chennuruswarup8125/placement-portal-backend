package com.college.placement.service;

import com.college.placement.dto.ApplicationResponse;
import com.college.placement.dto.ApplyJobRequest;
import com.college.placement.dto.EligibilityResult;
import com.college.placement.entity.*;
import com.college.placement.repository.ApplicationRepository;
import com.college.placement.repository.JobRepository;
import com.college.placement.repository.StudentRepository;
import com.college.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final EligibilityService eligibilityService;

    @Transactional
    public ApplicationResponse applyJob(String email, ApplyJobRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Student student = studentRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Student profile not found. Please complete your profile first."));

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // 1. Check if already applied
        if (applicationRepository.existsByStudentAndJob(student, job)) {
            throw new RuntimeException("You have already applied for this job."); // Should be 409
        }

        // 2. Check Eligibility (Server Side Enforcement)
        EligibilityResult eligibility = eligibilityService.checkEligibility(student, job);
        if (!eligibility.isEligible()) {
            throw new RuntimeException("Not eligible: " + String.join(", ", eligibility.getReasons())); // Should be 400
        }

        // 3. Create Application
        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(LocalDate.now());

        return mapToResponse(applicationRepository.save(application));
    }

    public List<ApplicationResponse> getMyApplications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Student student = studentRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        return applicationRepository.findByStudent(student).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ApplicationResponse mapToResponse(Application application) {
        return new ApplicationResponse(
                application.getApplicationId(),
                application.getJob().getJobId(),
                application.getJob().getCompany().getName(),
                application.getJob().getRole(),
                application.getStatus(),
                application.getAppliedDate(),
                application.getRemarks()
        );
    }
}
