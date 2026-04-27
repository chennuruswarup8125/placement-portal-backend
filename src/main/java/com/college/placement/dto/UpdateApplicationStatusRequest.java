package com.college.placement.dto;

import com.college.placement.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateApplicationStatusRequest {
    private ApplicationStatus newStatus;
    private String remarks;
}
