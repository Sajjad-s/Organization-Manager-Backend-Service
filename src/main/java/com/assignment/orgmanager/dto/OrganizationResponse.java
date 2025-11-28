package com.assignment.orgmanager.dto;

import com.assignment.orgmanager.entity.OrganizationStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for returning full Organization data (e.g., from GET /api/organizers/{id}).
 */
@Data
public class OrganizationResponse {
    private Long id;
    private String organizerCode;
    private String name;
    private String email;
    private String phone;
    private String businessType;
    private OrganizationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}