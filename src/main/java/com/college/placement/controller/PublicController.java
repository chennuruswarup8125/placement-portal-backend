package com.college.placement.controller;

import com.college.placement.dto.AnalyticsResponse;
import com.college.placement.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final AnalyticsService analyticsService;

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getPublicAnalytics() {
        // We reuse the AnalyticsService, which retrieves the high-level aggregated data.
        return ResponseEntity.ok(analyticsService.getAnalytics());
    }
}
