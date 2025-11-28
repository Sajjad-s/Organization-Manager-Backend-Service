package com.assignment.orgmanager.dto;

import lombok.Data;

/**
 * Lightweight DTO for returning search results (e.g., from GET /api/organizers/search).
 */
@Data
public class OrganizationSearchItem {
    private Long id;
    private String organizerCode;
    private String name;
    private String email;
    private String phone;
}