package com.assignment.orgmanager.repository;

import com.assignment.orgmanager.entity.Organization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    /**
     * Finds an organization by ID, ensuring it has not been soft-deleted.
     */
    Optional<Organization> findByIdAndIsDeletedFalse(Long id);

    /**
     * Checks for the existence of an organization with a specific email, ignoring soft-deleted records.
     */
    boolean existsByEmailAndIsDeletedFalse(String email);

    /**
     * Checks for the existence of an organization with a specific phone, ignoring soft-deleted records.
     */
    boolean existsByPhoneAndIsDeletedFalse(String phone);

    /**
     * Custom query for searching non-deleted organizations by partial match
     * on name, email, or phone. Case-insensitive search is used.
     */
    @Query("SELECT o FROM Organization o WHERE o.isDeleted = false AND (" +
           "  LOWER(o.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "  LOWER(o.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "  LOWER(o.phone) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "  LOWER(o.organizerCode) LIKE LOWER(CONCAT('%', :query, '%')) " +
           ")")
    Page<Organization> searchByQuery(@Param("query") String query, Pageable pageable);

    /**
     * Finds the highest existing organizer code for auto-generation purposes.
     * Assumes organizer codes are generated sequentially.
     */
    @Query(value = "SELECT o.organizerCode FROM Organization o ORDER BY o.id DESC LIMIT 1", nativeQuery = true)
    Optional<String> findLastOrganizerCode();
}