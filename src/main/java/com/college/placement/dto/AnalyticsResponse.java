package com.college.placement.dto;

import com.college.placement.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    private long totalStudents;
    private long placedStudents;
    private long internshipOffers;
    private long fullTimeOffers;

    private List<CompanyPlacementCount> companyWisePlacements;

    private Map<ApplicationStatus, Long> statusDistribution;
}
