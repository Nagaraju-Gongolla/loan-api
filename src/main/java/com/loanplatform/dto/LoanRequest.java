package com.loanplatform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for loan information in the loan application request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequest {

    @NotNull(message = "Loan amount is required")
    @Positive(message = "Loan amount must be greater than 0")
    @Min(value = 10000, message = "Loan amount must be at least 10,000")
    @Max(value = 5000000, message = "Loan amount must not exceed 5,000,000")
    private BigDecimal amount;

    @NotNull(message = "Tenure months is required")
    @Min(value = 6, message = "Tenure must be at least 6 months")
    @Max(value = 360, message = "Tenure must not exceed 360 months")
    private Integer tenureMonths;

    @NotNull(message = "Loan purpose is required")
    @Pattern(regexp = "PERSONAL|HOME|AUTO", message = "Loan purpose must be either PERSONAL, HOME, or AUTO")
    private String purpose;
}
