package com.elu.wihauthservice.feign.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectSummaryDto {
    private UUID projectId;
    private String projectName;
    private String organizationName;
    private int memberCount;
    private Map<RoleType, Long> roleBreakdown;
    private Status status;
    private Date startDate;
    private Date endDate;
}