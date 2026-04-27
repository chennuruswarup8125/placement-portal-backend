package com.college.placement.service;

import com.college.placement.dto.AnalyticsResponse;
import com.college.placement.dto.CompanyPlacementCount;
import com.college.placement.entity.ApplicationStatus;
import com.college.placement.entity.JobType;
import com.college.placement.repository.ApplicationRepository;
import com.college.placement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;

    public AnalyticsResponse getAnalytics() {
        long totalStudents = studentRepository.count();
        long placedStudents = applicationRepository.countPlacedStudents();
        long internshipOffers = applicationRepository.countByJobTypeAndStatus(JobType.INTERNSHIP);
        long fullTimeOffers = applicationRepository.countByJobTypeAndStatus(JobType.FULL_TIME);

        List<CompanyPlacementCount> companyPlacements = applicationRepository.findCompanyPlacements().stream()
                .limit(6)
                .collect(Collectors.toList());

        List<Object[]> statusCounts = applicationRepository.countStatusDistribution();
        Map<ApplicationStatus, Long> statusDistribution = new HashMap<>();

        // Initialize all statuses with 0 to ensure frontend gets all keys
        for (ApplicationStatus status : ApplicationStatus.values()) {
            statusDistribution.put(status, 0L);
        }

        for (Object[] result : statusCounts) {
            ApplicationStatus status = (ApplicationStatus) result[0];
            Long count = (Long) result[1];
            statusDistribution.put(status, count);
        }

        return new AnalyticsResponse(
                totalStudents,
                placedStudents,
                internshipOffers,
                fullTimeOffers,
                companyPlacements,
                statusDistribution
        );
    }
}
