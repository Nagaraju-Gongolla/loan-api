package com.loanplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for loan offer details in the response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferResponse {

    private BigDecimal interestRate;
    private Integer tenureMonths;
    private BigDecimal emi;
    private BigDecimal totalPayable;
}
