package com.college.placement.service;

import com.college.placement.dto.JobRequest;
import com.college.placement.dto.JobResponse;
import com.college.placement.entity.Company;
import com.college.placement.entity.Job;
import com.college.placement.entity.JobStatus;
import com.college.placement.repository.ApplicationRepository;
import com.college.placement.repository.CompanyRepository;
import com.college.placement.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;

    public JobResponse createJob(JobRequest request) {
        if (request.getDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Deadline must be in the future");
        }
        if (request.getMinCgpa() < 0 || request.getMinCgpa() > 10) {
            throw new IllegalArgumentException("Valid CGPA is between 0 and 10");
        }

        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        Job job = new Job();
        job.setCompany(company);
        job.setRole(request.getRole());
        job.setJobType(request.getJobType());
        job.setMinCgpa(request.getMinCgpa());
        job.setEligibleBranches(request.getEligibleBranches());
        job.setGraduationYear(request.getGraduationYear());
        job.setDeadline(request.getDeadline());
        job.setStatus(JobStatus.ACTIVE);

        return mapToResponse(jobRepository.save(job));
    }

    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public JobResponse updateJob(Long id, JobRequest request) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        job.setRole(request.getRole());
        job.setJobType(request.getJobType());
        job.setMinCgpa(request.getMinCgpa());
        job.setEligibleBranches(request.getEligibleBranches());
        job.setGraduationYear(request.getGraduationYear());
        job.setDeadline(request.getDeadline());
        
        return mapToResponse(jobRepository.save(job));
    }

    public void closeJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);
    }

    public void reopenJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        job.setStatus(JobStatus.ACTIVE);
        jobRepository.save(job);
    }

    private JobResponse mapToResponse(Job job) {
        long count = applicationRepository.countByJob(job);
        return new JobResponse(
                job.getJobId(),
                job.getCompany().getCompanyId(),
                job.getCompany().getName(),
                job.getRole(),
                job.getJobType(),
                job.getMinCgpa(),
                job.getEligibleBranches(),
                job.getGraduationYear(),
                job.getDeadline(),
                job.getStatus(),
                count
        );
    }
}
