package com.loanplatform.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Main entity representing a loan application.
 * This entity stores all loan application data for audit purposes.
 */
@Entity
@Table(name = "loan_applications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "name", column = @Column(name = "applicant_name")),
        @AttributeOverride(name = "age", column = @Column(name = "applicant_age")),
        @AttributeOverride(name = "monthlyIncome", column = @Column(name = "applicant_monthly_income")),
        @AttributeOverride(name = "employmentType", column = @Column(name = "applicant_employment_type")),
        @AttributeOverride(name = "creditScore", column = @Column(name = "applicant_credit_score"))
    })
    private Applicant applicant;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "loan_amount")),
        @AttributeOverride(name = "tenureMonths", column = @Column(name = "loan_tenure_months")),
        @AttributeOverride(name = "purpose", column = @Column(name = "loan_purpose"))
    })
    private Loan loan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Enumerated(EnumType.STRING)
    private RiskBand riskBand;

    @Column(precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(precision = 19, scale = 2)
    private BigDecimal emi;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalPayable;

    @Column
    private String rejectionReasons;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Enum representing the status of a loan application.
     */
    public enum ApplicationStatus {
        APPROVED,
        REJECTED
    }

    /**
     * Enum representing the risk band classification.
     */
    public enum RiskBand {
        LOW,
        MEDIUM,
        HIGH
    }
}
