package com.loanplatform.repository;

import com.loanplatform.domain.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for LoanApplication entity.
 * Provides CRUD operations and custom query methods for loan applications.
 */
@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {
    // Spring Data JPA provides basic CRUD operations automatically
    // Custom query methods can be added here if needed
}
