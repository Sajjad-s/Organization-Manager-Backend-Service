package com.assignment.orgmanager.controller;

import com.assignment.orgmanager.dto.OrganizationRequest;
import com.assignment.orgmanager.dto.OrganizationResponse;
import com.assignment.orgmanager.dto.OrganizationSearchItem;
import com.assignment.orgmanager.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller handling all Organization-related API endpoints.
 */
@RestController
@RequestMapping("/api/organizers")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    /**
     * API 1: POST /api/organizers
     * Creates a new organizer, handles validation, and conflict checking.
     */
    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganizer(@Valid @RequestBody OrganizationRequest request) {
        OrganizationResponse response = organizationService.createOrganizer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201 Created
    }

    /**
     * API 2: GET /api/organizers/{id}
     * Retrieves the full details of a single organizer by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getOrganizerById(@PathVariable Long id) {
        OrganizationResponse response = organizationService.getOrganizerById(id);
        return ResponseEntity.ok(response); // 200 OK
    }

    /**
     * API 3: GET /api/organizers/search
     * Provides a partial search function with pagination and sorting support.
     */
    @GetMapping("/search")
    public ResponseEntity<Page<OrganizationSearchItem>> searchOrganizers(
            @RequestParam(defaultValue = "") String q, // Search query string
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Page<OrganizationSearchItem> results = organizationService.searchOrganizers(q, page, size, sortBy, direction);
        return ResponseEntity.ok(results); // 200 OK
    }
}