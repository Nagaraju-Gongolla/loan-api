package com.loanplatform.service;

import com.loanplatform.domain.Applicant;
import com.loanplatform.domain.Loan;
import com.loanplatform.domain.LoanApplication;
import com.loanplatform.domain.LoanApplication.ApplicationStatus;
import com.loanplatform.domain.LoanApplication.RiskBand;
import com.loanplatform.dto.LoanApplicationRequest;
import com.loanplatform.dto.LoanApplicationResponse;
import com.loanplatform.dto.OfferResponse;
import com.loanplatform.repository.LoanApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Main service for evaluating loan applications.
 * Orchestrates the entire loan evaluation process including:
 * - Validation of business rules
 * - Risk classification
 * - Interest rate calculation
 * - EMI calculation
 * - Eligibility determination
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoanEvaluationService {

    private static final int RESULT_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final BigDecimal EMI_INCOME_THRESHOLD = new BigDecimal("0.50");
    private static final BigDecimal EMI_REJECTION_THRESHOLD = new BigDecimal("0.60");
    private static final int MAX_AGE_AT_MATURITY = 65;

    private final EmiCalculatorService emiCalculatorService;
    private final RiskClassificationService riskClassificationService;
    private final LoanApplicationRepository loanApplicationRepository;

    /**
     * Evaluates a loan application and returns the result.
     *
     * @param request The loan application request
     * @return The loan application response with decision
     */
    @Transactional
    public LoanApplicationResponse evaluateApplication(LoanApplicationRequest request) {
        log.info("Evaluating loan application for applicant: {}", request.getApplicant().getName());

        // Convert request to domain objects
        Applicant applicant = mapToApplicant(request);
        Loan loan = mapToLoan(request);

        // Validate business rules and collect rejection reasons
        List<String> rejectionReasons = validateBusinessRules(applicant, loan);

        // Classify risk band
        RiskBand riskBand = riskClassificationService.classifyRisk(applicant.getCreditScore());

        // Calculate interest rate
        BigDecimal interestRate = riskClassificationService.calculateInterestRate(
                riskBand,
                applicant.getEmploymentType().name(),
                loan.getAmount()
        );

        // Calculate EMI
        BigDecimal emi = emiCalculatorService.calculateEmi(
                loan.getAmount(),
                interestRate,
                loan.getTenureMonths()
        );

        // Calculate total payable
        BigDecimal totalPayable = emiCalculatorService.calculateTotalPayable(emi, loan.getTenureMonths());

        // Check EMI eligibility (EMI must be <= 50% of monthly income for approval)
        BigDecimal emiToIncomeRatio = emi.divide(applicant.getMonthlyIncome(), 4, ROUNDING_MODE);
        if (emiToIncomeRatio.compareTo(EMI_INCOME_THRESHOLD) > 0) {
            rejectionReasons.add("EMI_EXCEEDS_50_PERCENT");
        }

        // Determine application status
        ApplicationStatus status = rejectionReasons.isEmpty() ? ApplicationStatus.APPROVED : ApplicationStatus.REJECTED;

        // Create and save loan application
        LoanApplication loanApplication = LoanApplication.builder()
                .applicant(applicant)
                .loan(loan)
                .status(status)
                .riskBand(status == ApplicationStatus.APPROVED ? riskBand : null)
                .interestRate(status == ApplicationStatus.APPROVED ? interestRate : null)
                .emi(status == ApplicationStatus.APPROVED ? emi : null)
                .totalPayable(status == ApplicationStatus.APPROVED ? totalPayable : null)
                .rejectionReasons(status == ApplicationStatus.REJECTED ? String.join(",", rejectionReasons) : null)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        LoanApplication savedApplication = loanApplicationRepository.save(loanApplication);
        log.info("Loan application {} evaluated with status: {}", savedApplication.getId(), status);

        // Build response
        return buildResponse(savedApplication, riskBand, interestRate, emi, totalPayable, rejectionReasons);
    }

    /**
     * Validates business rules and returns a list of rejection reasons.
     *
     * @param applicant The applicant information
     * @param loan      The loan information
     * @return List of rejection reasons (empty if all rules pass)
     */
    private List<String> validateBusinessRules(Applicant applicant, Loan loan) {
        List<String> rejectionReasons = new ArrayList<>();

        // Check credit score (must be >= 600)
        if (applicant.getCreditScore() < 600) {
            rejectionReasons.add("CREDIT_SCORE_BELOW_600");
        }

        // Check age at maturity (age + tenure/12 <= 65)
        int ageAtMaturity = applicant.getAge() + (loan.getTenureMonths() / 12);
        if (ageAtMaturity > MAX_AGE_AT_MATURITY) {
            rejectionReasons.add("AGE_TENURE_LIMIT_EXCEEDED");
        }

        // Check if EMI exceeds 60% of monthly income (immediate rejection)
        BigDecimal interestRate = riskClassificationService.calculateInterestRate(
                riskClassificationService.classifyRisk(applicant.getCreditScore()),
                applicant.getEmploymentType().name(),
                loan.getAmount()
        );

        BigDecimal emi = emiCalculatorService.calculateEmi(
                loan.getAmount(),
                interestRate,
                loan.getTenureMonths()
        );

        BigDecimal emiToIncomeRatio = emi.divide(applicant.getMonthlyIncome(), 4, ROUNDING_MODE);
        if (emiToIncomeRatio.compareTo(EMI_REJECTION_THRESHOLD) > 0) {
            rejectionReasons.add("EMI_EXCEEDS_60_PERCENT");
        }

        return rejectionReasons;
    }

    /**
     * Maps the request DTO to an Applicant domain object.
     */
    private Applicant mapToApplicant(LoanApplicationRequest request) {
        return Applicant.builder()
                .name(request.getApplicant().getName())
                .age(request.getApplicant().getAge())
                .monthlyIncome(request.getApplicant().getMonthlyIncome())
                .employmentType(Applicant.EmploymentType.valueOf(request.getApplicant().getEmploymentType()))
                .creditScore(request.getApplicant().getCreditScore())
                .build();
    }

    /**
     * Maps the request DTO to a Loan domain object.
     */
    private Loan mapToLoan(LoanApplicationRequest request) {
        return Loan.builder()
                .amount(request.getLoan().getAmount())
                .tenureMonths(request.getLoan().getTenureMonths())
                .purpose(Loan.LoanPurpose.valueOf(request.getLoan().getPurpose()))
                .build();
    }

    /**
     * Builds the response DTO from the saved loan application.
     */
    private LoanApplicationResponse buildResponse(
            LoanApplication loanApplication,
            RiskBand riskBand,
            BigDecimal interestRate,
            BigDecimal emi,
            BigDecimal totalPayable,
            List<String> rejectionReasons) {

        LoanApplicationResponse.LoanApplicationResponseBuilder responseBuilder = LoanApplicationResponse.builder()
                .applicationId(loanApplication.getId())
                .status(loanApplication.getStatus().name());

        if (loanApplication.getStatus() == ApplicationStatus.APPROVED) {
            responseBuilder
                    .riskBand(riskBand.name())
                    .offer(OfferResponse.builder()
                            .interestRate(interestRate)
                            .tenureMonths(loanApplication.getLoan().getTenureMonths())
                            .emi(emi)
                            .totalPayable(totalPayable)
                            .build());
        } else {
            responseBuilder.rejectionReasons(rejectionReasons);
        }

        return responseBuilder.build();
    }
}
