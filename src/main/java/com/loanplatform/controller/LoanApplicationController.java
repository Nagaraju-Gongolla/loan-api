package com.loanplatform.controller;

import com.loanplatform.dto.LoanApplicationRequest;
import com.loanplatform.dto.LoanApplicationResponse;
import com.loanplatform.service.LoanEvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for loan application operations.
 * Provides endpoints for creating and evaluating loan applications.
 */
@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
@Slf4j
public class LoanApplicationController {

    private final LoanEvaluationService loanEvaluationService;

    /**
     * Creates and evaluates a new loan application.
     *
     * @param request The loan application request containing applicant and loan details
     * @return The loan application response with decision (APPROVED or REJECTED)
     */
    @PostMapping
    public ResponseEntity<LoanApplicationResponse> createApplication(
            @Valid @RequestBody LoanApplicationRequest request) {
        
        log.info("Received loan application request for applicant: {}", 
                request.getApplicant().getName());
        
        LoanApplicationResponse response = loanEvaluationService.evaluateApplication(request);
        
        log.info("Loan application {} evaluated with status: {}", 
                response.getApplicationId(), response.getStatus());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
