package com.assignment.orgmanager.service;

import com.assignment.orgmanager.dto.OrganizationRequest;
import com.assignment.orgmanager.dto.OrganizationResponse;
import com.assignment.orgmanager.dto.OrganizationSearchItem;
import com.assignment.orgmanager.entity.Organization;
import com.assignment.orgmanager.exception.ConflictException;
import com.assignment.orgmanager.exception.NotFoundException;
import com.assignment.orgmanager.repository.OrganizationRepository;
import com.assignment.orgmanager.util.MapperUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Service layer for Organization business logic, validation, and auto-generation.
 */
@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final MapperUtil mapperUtil;
    private final AtomicLong nextCodeNumber;

    public OrganizationService(OrganizationRepository organizationRepository, MapperUtil mapperUtil) {
        this.organizationRepository = organizationRepository;
        this.mapperUtil = mapperUtil;
        // Initialize the next code number by checking the database on startup
        this.nextCodeNumber = new AtomicLong(initializeNextCodeNumber());
    }

    /**
     * Finds the starting number for organizerCode generation based on the last record in the database.
     * @return The next ID number to use.
     */
    private long initializeNextCodeNumber() {
        return organizationRepository.findLastOrganizerCode()
                .map(this::extractNumberFromCode)
                .orElse(0L) + 1;
    }

    /**
     * Extracts the sequential number from the "ORGXXXXX" format.
     */
    private long extractNumberFromCode(String code) {
        try {
            return Long.parseLong(code.substring(3)); // e.g., "ORG00001" -> "00001" -> 1
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            // Log this error in a real app
            System.err.println("Error parsing organizer code: " + code + ". Starting sequence from 1.");
            return 0L;
        }
    }

    /**
     * Generates the next sequential organizer code (e.g., ORG00001).
     * @return The new unique organizer code string.
     */
    private String generateOrganizerCode() {
        long nextId = nextCodeNumber.getAndIncrement();
        return String.format("ORG%05d", nextId);
    }

    /**
     * Creates a new Organization after performing uniqueness checks and code generation.
     * @param request The DTO containing organizer details.
     * @return The created Organization as a response DTO.
     */
    @Transactional
    public OrganizationResponse createOrganizer(OrganizationRequest request) {
        // 1. Uniqueness check
        if (organizationRepository.existsByEmailAndIsDeletedFalse(request.getEmail())) {
            throw new ConflictException("Organizer already exists with email: " + request.getEmail());
        }
        if (organizationRepository.existsByPhoneAndIsDeletedFalse(request.getPhone())) {
            throw new ConflictException("Organizer already exists with phone: " + request.getPhone());
        }

        // 2. Map and set auto-generated fields
        Organization newOrg = new Organization();
        newOrg.setOrganizerCode(generateOrganizerCode());
        newOrg.setName(request.getName());
        newOrg.setEmail(request.getEmail());
        newOrg.setPhone(request.getPhone());
        newOrg.setBusinessType(request.getBusinessType());
        // status and isDeleted default values are set in the Entity

        // 3. Save
        Organization savedOrg = organizationRepository.save(newOrg);

        // 4. Map to response DTO
        return mapperUtil.toResponse(savedOrg);
    }

    /**
     * Retrieves a single organization by ID.
     * @param id The ID of the organization.
     * @return The full Organization as a response DTO.
     */
    public OrganizationResponse getOrganizerById(Long id) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Organizer not found with id: " + id));
        return mapperUtil.toResponse(organization);
    }

    /**
     * Searches organizations by partial match on name, email, or phone, with pagination and sorting.
     * @param query The search string.
     * @param page The page number (0-indexed).
     * @param size The number of items per page.
     * @param sortBy The field to sort by (e.g., name, organizerCode).
     * @param direction The sort direction (asc/desc).
     * @return A paginated list of lightweight search item DTOs.
     */
    public Page<OrganizationSearchItem> searchOrganizers(String query, int page, int size, String sortBy, String direction) {
        // Default to 'name' if sortBy is invalid or empty
        String sortField = (sortBy == null || sortBy.trim().isEmpty()) ? "name" : sortBy.trim();

        // Convert direction string to Sort.Direction
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;

        // Create Pageable object
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortField));

        // Execute the custom search query
        Page<Organization> organizationPage = organizationRepository.searchByQuery(query, pageable);

        // Map the result page to the lightweight DTO
        return organizationPage.map(mapperUtil::toSearchItem);
    }
}