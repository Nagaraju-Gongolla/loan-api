package com.loanplatform.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for the complete loan application request.
 * Contains both applicant and loan information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationRequest {

    @NotNull(message = "Applicant information is required")
    @Valid
    private ApplicantRequest applicant;

    @NotNull(message = "Loan information is required")
    @Valid
    private LoanRequest loan;
}
