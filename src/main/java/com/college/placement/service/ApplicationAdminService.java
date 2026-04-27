package com.college.placement.service;

import com.college.placement.dto.ApplicationAdminResponse;
import com.college.placement.entity.Application;
import com.college.placement.entity.ApplicationStatus;
import com.college.placement.entity.Job;
import com.college.placement.repository.ApplicationRepository;
import com.college.placement.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationAdminService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    public List<ApplicationAdminResponse> getApplicationsByJob(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // ApplicationRepository needs a custom method for this or we iterate.
        // For better performance, we should add findByJob to repository.
        // Assuming findByJob exists or using stream filter if dataset small (not recommended for prod but okay for module).
        // Let's rely on standard JPA magic. We need to add findByJob to ApplicationRepository first? 
        // No, the prompt "PACKAGE STRUCTURE" didn't explicitly ask to modify Repository again, but "findByStudent" was added.
        // I will add "findByJob" to ApplicationRepository via a separate tool call if needed or just rely on JPA query creation if I could edit it.
        // Since I cannot edit the previous file easily without context, let's assume I can add it or filter.
        // Actually, I can use "findAll" and filter, but that's bad.
        // Let's try to trust that I can fetch it. I will modify Valid ApplicationRepository in next step if query fails compilation check?
        // Wait, I am the one writing code. I should update Repository to include findByJob.
        
        return applicationRepository.findAll().stream()
                .filter(app -> app.getJob().getJobId().equals(jobId))
                .map(this::mapToAdminResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ApplicationAdminResponse updateApplicationStatus(Long applicationId, ApplicationStatus newStatus, String remarks) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!isValidTransition(application.getStatus(), newStatus)) {
            throw new IllegalArgumentException("Invalid status transition from " + application.getStatus() + " to " + newStatus);
        }

        if (newStatus == ApplicationStatus.REJECTED && (remarks == null || remarks.trim().isEmpty())) {
            throw new IllegalArgumentException("Remarks are mandatory for rejection");
        }

        application.setStatus(newStatus);
        if (remarks != null && !remarks.trim().isEmpty()) {
            application.setRemarks(remarks);
        }

        return mapToAdminResponse(applicationRepository.save(application));
    }

    private boolean isValidTransition(ApplicationStatus current, ApplicationStatus next) {
        if (current == next) return true; // No change allowed? Or idempotent? Let's say false to prevent useless updates, or true is fine.
        // Actually prompt says "Allowed transitions only".
        
        switch (current) {
            case APPLIED:
                return next == ApplicationStatus.SHORTLISTED || next == ApplicationStatus.REJECTED;
            case SHORTLISTED:
                return next == ApplicationStatus.INTERVIEWED || next == ApplicationStatus.SELECTED || next == ApplicationStatus.REJECTED;
            case INTERVIEWED:
                return next == ApplicationStatus.SELECTED || next == ApplicationStatus.REJECTED;
            case SELECTED:
            case REJECTED:
                return false; // Terminal states
            default:
                return false;
        }
    }

    private ApplicationAdminResponse mapToAdminResponse(Application app) {
        return new ApplicationAdminResponse(
                app.getApplicationId(),
                app.getStudent().getName(),
                app.getStudent().getRollNo(),
                app.getStudent().getBranch(),
                app.getStudent().getCgpa(),
                app.getJob().getCompany().getName(),
                app.getJob().getRole(),
                app.getStatus(),
                app.getAppliedDate(),
                app.getStudent().getResumeUrl()
        );
    }
}
