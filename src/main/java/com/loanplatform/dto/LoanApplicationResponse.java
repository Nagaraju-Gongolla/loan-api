package com.loanplatform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * DTO for the complete loan application response.
 * Contains application status, risk band, offer details (if approved),
 * or rejection reasons (if rejected).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanApplicationResponse {

    private UUID applicationId;
    private String status;
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String riskBand;
    private OfferResponse offer;
    private List<String> rejectionReasons;
}
