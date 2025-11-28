package com.assignment.orgmanager.util;

import com.assignment.orgmanager.dto.OrganizationResponse;
import com.assignment.orgmanager.dto.OrganizationSearchItem;
import com.assignment.orgmanager.entity.Organization;
import org.springframework.stereotype.Component;

/**
 * Utility class to map between Entity and DTOs.
 * Simple, manual mapping is used instead of a library like MapStruct for this assignment.
 */
@Component
public class MapperUtil {

    public OrganizationResponse toResponse(Organization entity) {
        OrganizationResponse dto = new OrganizationResponse();
        dto.setId(entity.getId());
        dto.setOrganizerCode(entity.getOrganizerCode());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setBusinessType(entity.getBusinessType());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    public OrganizationSearchItem toSearchItem(Organization entity) {
        OrganizationSearchItem dto = new OrganizationSearchItem();
        dto.setId(entity.getId());
        dto.setOrganizerCode(entity.getOrganizerCode());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        return dto;
    }
}