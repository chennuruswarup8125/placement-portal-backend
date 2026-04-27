package com.college.placement.service;

import com.college.placement.dto.EligibilityResult;
import com.college.placement.entity.Job;
import com.college.placement.entity.JobStatus;
import com.college.placement.entity.Student;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class EligibilityService {

    public EligibilityResult checkEligibility(Student student, Job job) {
        List<String> reasons = new ArrayList<>();
        boolean eligible = true;

        // 1. Check Job Status
        if (job.getStatus() != JobStatus.ACTIVE) {
            eligible = false;
            reasons.add("Job is not active");
        }

        // 2. Check Deadline
        if (job.getDeadline().isBefore(LocalDate.now())) {
            eligible = false;
            reasons.add("Deadline passed");
        }

        // 3. Check CGPA
        if (student.getCgpa() == null || student.getCgpa() < job.getMinCgpa()) {
            eligible = false;
            reasons.add("CGPA below requirement (" + job.getMinCgpa() + ")");
        }

        // 4. Check Branch
        if (student.getBranch() == null || !job.getEligibleBranches().contains(student.getBranch())) {
            eligible = false;
            reasons.add("Branch not eligible");
        }

        // 5. Check Graduation Year
        if (student.getGraduationYear() == null || !student.getGraduationYear().equals(job.getGraduationYear())) {
            eligible = false;
            reasons.add("Graduation Year mismatch (Requires " + job.getGraduationYear() + ")");
        }

        // 6. Check Resume
        if (!Boolean.TRUE.equals(student.getResumeUploaded())) {
            eligible = false;
            reasons.add("Resume not uploaded");
        }

        return new EligibilityResult(eligible, reasons);
    }
}
