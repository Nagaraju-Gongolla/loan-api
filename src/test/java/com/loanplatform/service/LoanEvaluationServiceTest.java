package com.loanplatform.service;

import com.loanplatform.domain.LoanApplication;
import com.loanplatform.dto.ApplicantRequest;
import com.loanplatform.dto.LoanApplicationRequest;
import com.loanplatform.dto.LoanApplicationResponse;
import com.loanplatform.dto.LoanRequest;
import com.loanplatform.repository.LoanApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for LoanEvaluationService.
 * Tests the main loan evaluation logic with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
class LoanEvaluationServiceTest {

    @Mock
    private EmiCalculatorService emiCalculatorService;

    @Mock
    private RiskClassificationService riskClassificationService;

    @Mock
    private LoanApplicationRepository loanApplicationRepository;

    @InjectMocks
    private LoanEvaluationService loanEvaluationService;

    private LoanApplicationRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = LoanApplicationRequest.builder()
                .applicant(ApplicantRequest.builder()
                        .name("John Doe")
                        .age(30)
                        .monthlyIncome(new BigDecimal("75000"))
                        .employmentType("SALARIED")
                        .creditScore(720)
                        .build())
                .loan(LoanRequest.builder()
                        .amount(new BigDecimal("500000"))
                        .tenureMonths(36)
                        .purpose("PERSONAL")
                        .build())
                .build();
    }

    @Test
    @DisplayName("Should approve loan application when all criteria are met")
    void shouldApproveLoanApplicationWhenAllCriteriaMet() {
        // Given
        when(riskClassificationService.classifyRisk(720))
                .thenReturn(LoanApplication.RiskBand.MEDIUM);
        when(riskClassificationService.calculateInterestRate(
                any(), any(), any()))
                .thenReturn(new BigDecimal("13.5"));
        when(emiCalculatorService.calculateEmi(any(), any(), any()))
                .thenReturn(new BigDecimal("16834.23"));
        when(emiCalculatorService.calculateTotalPayable(any(), any()))
                .thenReturn(new BigDecimal("606032.28"));
        when(loanApplicationRepository.save(any()))
                .thenReturn(LoanApplication.builder()
                        .id(java.util.UUID.randomUUID())
                        .status(LoanApplication.ApplicationStatus.APPROVED)
                        .riskBand(LoanApplication.RiskBand.MEDIUM)
                        .interestRate(new BigDecimal("13.5"))
                        .emi(new BigDecimal("16834.23"))
                        .totalPayable(new BigDecimal("606032.28"))
                        .build());

        // When
        LoanApplicationResponse response = loanEvaluationService.evaluateApplication(validRequest);

        // Then
        assertNotNull(response);
        assertEquals("APPROVED", response.getStatus());
        assertNotNull(response.getApplicationId());
        assertEquals("MEDIUM", response.getRiskBand());
        assertNotNull(response.getOffer());
        assertEquals(new BigDecimal("13.5"), response.getOffer().getInterestRate());
        assertEquals(36, response.getOffer().getTenureMonths());
        assertEquals(new BigDecimal("16834.23"), response.getOffer().getEmi());
        assertEquals(new BigDecimal("606032.28"), response.getOffer().getTotalPayable());
        assertNull(response.getRejectionReasons());
    }

    @Test
    @DisplayName("Should reject loan application when credit score is below 600")
    void shouldRejectLoanApplicationWhenCreditScoreBelow600() {
        // Given
        LoanApplicationRequest request = LoanApplicationRequest.builder()
                .applicant(ApplicantRequest.builder()
                        .name("Jane Doe")
                        .age(35)
                        .monthlyIncome(new BigDecimal("80000"))
                        .employmentType("SALARIED")
                        .creditScore(550)
                        .build())
                .loan(LoanRequest.builder()
                        .amount(new BigDecimal("300000"))
                        .tenureMonths(24)
                        .purpose("PERSONAL")
                        .build())
                .build();

        when(riskClassificationService.classifyRisk(550))
                .thenReturn(LoanApplication.RiskBand.HIGH);
        when(riskClassificationService.calculateInterestRate(
                any(), any(), any()))
                .thenReturn(new BigDecimal("15.0"));
        when(emiCalculatorService.calculateEmi(any(), any(), any()))
                .thenReturn(new BigDecimal("14500.00"));
        when(emiCalculatorService.calculateTotalPayable(any(), any()))
                .thenReturn(new BigDecimal("348000.00"));
        when(loanApplicationRepository.save(any()))
                .thenReturn(LoanApplication.builder()
                        .id(java.util.UUID.randomUUID())
                        .status(LoanApplication.ApplicationStatus.REJECTED)
                        .rejectionReasons("CREDIT_SCORE_BELOW_600")
                        .build());

        // When
        LoanApplicationResponse response = loanEvaluationService.evaluateApplication(request);

        // Then
        assertNotNull(response);
        assertEquals("REJECTED", response.getStatus());
        assertNotNull(response.getApplicationId());
        assertNull(response.getRiskBand());
        assertNull(response.getOffer());
        assertNotNull(response.getRejectionReasons());
        assertTrue(response.getRejectionReasons().contains("CREDIT_SCORE_BELOW_600"));
    }

    @Test
    @DisplayName("Should reject loan application when age + tenure exceeds 65")
    void shouldRejectLoanApplicationWhenAgeTenureExceeds65() {
        // Given
        LoanApplicationRequest request = LoanApplicationRequest.builder()
                .applicant(ApplicantRequest.builder()
                        .name("Old Applicant")
                        .age(58)
                        .monthlyIncome(new BigDecimal("100000"))
                        .employmentType("SALARIED")
                        .creditScore(750)
                        .build())
                .loan(LoanRequest.builder()
                        .amount(new BigDecimal("500000"))
                        .tenureMonths(96) // 8 years, age at maturity = 58 + 8 = 66
                        .purpose("HOME")
                        .build())
                .build();

        when(riskClassificationService.classifyRisk(750))
                .thenReturn(LoanApplication.RiskBand.LOW);
        when(riskClassificationService.calculateInterestRate(
                any(), any(), any()))
                .thenReturn(new BigDecimal("12.0"));
        when(emiCalculatorService.calculateEmi(any(), any(), any()))
                .thenReturn(new BigDecimal("8000.00"));
        when(emiCalculatorService.calculateTotalPayable(any(), any()))
                .thenReturn(new BigDecimal("768000.00"));
        when(loanApplicationRepository.save(any()))
                .thenReturn(LoanApplication.builder()
                        .id(java.util.UUID.randomUUID())
                        .status(LoanApplication.ApplicationStatus.REJECTED)
                        .rejectionReasons("AGE_TENURE_LIMIT_EXCEEDED")
                        .build());

        // When
        LoanApplicationResponse response = loanEvaluationService.evaluateApplication(request);

        // Then
        assertNotNull(response);
        assertEquals("REJECTED", response.getStatus());
        assertNotNull(response.getRejectionReasons());
        assertTrue(response.getRejectionReasons().contains("AGE_TENURE_LIMIT_EXCEEDED"));
    }

    @Test
    @DisplayName("Should reject loan application when EMI exceeds 60% of income")
    void shouldRejectLoanApplicationWhenEmiExceeds60PercentOfIncome() {
        // Given
        LoanApplicationRequest request = LoanApplicationRequest.builder()
                .applicant(ApplicantRequest.builder()
                        .name("Low Income Applicant")
                        .age(30)
                        .monthlyIncome(new BigDecimal("30000"))
                        .employmentType("SALARIED")
                        .creditScore(700)
                        .build())
                .loan(LoanRequest.builder()
                        .amount(new BigDecimal("1000000"))
                        .tenureMonths(60)
                        .purpose("HOME")
                        .build())
                .build();

        when(riskClassificationService.classifyRisk(700))
                .thenReturn(LoanApplication.RiskBand.MEDIUM);
        when(riskClassificationService.calculateInterestRate(
                any(), any(), any()))
                .thenReturn(new BigDecimal("13.5"));
        when(emiCalculatorService.calculateEmi(any(), any(), any()))
                .thenReturn(new BigDecimal("22000.00")); // 73.33% of income
        when(emiCalculatorService.calculateTotalPayable(any(), any()))
                .thenReturn(new BigDecimal("1320000.00"));
        when(loanApplicationRepository.save(any()))
                .thenReturn(LoanApplication.builder()
                        .id(java.util.UUID.randomUUID())
                        .status(LoanApplication.ApplicationStatus.REJECTED)
                        .rejectionReasons("EMI_EXCEEDS_60_PERCENT")
                        .build());

        // When
        LoanApplicationResponse response = loanEvaluationService.evaluateApplication(request);

        // Then
        assertNotNull(response);
        assertEquals("REJECTED", response.getStatus());
        assertNotNull(response.getRejectionReasons());
        assertTrue(response.getRejectionReasons().contains("EMI_EXCEEDS_60_PERCENT"));
    }

    @Test
    @DisplayName("Should reject loan application when EMI exceeds 50% of income")
    void shouldRejectLoanApplicationWhenEmiExceeds50PercentOfIncome() {
        // Given
        LoanApplicationRequest request = LoanApplicationRequest.builder()
                .applicant(ApplicantRequest.builder()
                        .name("Medium Income Applicant")
                        .age(35)
                        .monthlyIncome(new BigDecimal("50000"))
                        .employmentType("SALARIED")
                        .creditScore(720)
                        .build())
                .loan(LoanRequest.builder()
                        .amount(new BigDecimal("800000"))
                        .tenureMonths(48)
                        .purpose("AUTO")
                        .build())
                .build();

        when(riskClassificationService.classifyRisk(720))
                .thenReturn(LoanApplication.RiskBand.MEDIUM);
        when(riskClassificationService.calculateInterestRate(
                any(), any(), any()))
                .thenReturn(new BigDecimal("13.5"));
        when(emiCalculatorService.calculateEmi(any(), any(), any()))
                .thenReturn(new BigDecimal("27000.00")); // 54% of income
        when(emiCalculatorService.calculateTotalPayable(any(), any()))
                .thenReturn(new BigDecimal("1296000.00"));
        when(loanApplicationRepository.save(any()))
                .thenReturn(LoanApplication.builder()
                        .id(java.util.UUID.randomUUID())
                        .status(LoanApplication.ApplicationStatus.REJECTED)
                        .rejectionReasons("EMI_EXCEEDS_50_PERCENT")
                        .build());

        // When
        LoanApplicationResponse response = loanEvaluationService.evaluateApplication(request);

        // Then
        assertNotNull(response);
        assertEquals("REJECTED", response.getStatus());
        assertNotNull(response.getRejectionReasons());
        assertTrue(response.getRejectionReasons().contains("EMI_EXCEEDS_50_PERCENT"));
    }

    @Test
    @DisplayName("Should approve loan application for SELF_EMPLOYED with large loan")
    void shouldApproveLoanApplicationForSelfEmployedWithLargeLoan() {
        // Given
        LoanApplicationRequest request = LoanApplicationRequest.builder()
                .applicant(ApplicantRequest.builder()
                        .name("Self Employed Applicant")
                        .age(40)
                        .monthlyIncome(new BigDecimal("150000"))
                        .employmentType("SELF_EMPLOYED")
                        .creditScore(780)
                        .build())
                .loan(LoanRequest.builder()
                        .amount(new BigDecimal("2000000"))
                        .tenureMonths(120)
                        .purpose("HOME")
                        .build())
                .build();

        when(riskClassificationService.classifyRisk(780))
                .thenReturn(LoanApplication.RiskBand.LOW);
        when(riskClassificationService.calculateInterestRate(
                any(), any(), any()))
                .thenReturn(new BigDecimal("13.5")); // 12% + 0% + 1% + 0.5%
        when(emiCalculatorService.calculateEmi(any(), any(), any()))
                .thenReturn(new BigDecimal("30000.00")); // 20% of income
        when(emiCalculatorService.calculateTotalPayable(any(), any()))
                .thenReturn(new BigDecimal("3600000.00"));
        when(loanApplicationRepository.save(any()))
                .thenReturn(LoanApplication.builder()
                        .id(java.util.UUID.randomUUID())
                        .status(LoanApplication.ApplicationStatus.APPROVED)
                        .riskBand(LoanApplication.RiskBand.LOW)
                        .interestRate(new BigDecimal("13.5"))
                        .emi(new BigDecimal("30000.00"))
                        .totalPayable(new BigDecimal("3600000.00"))
                        .build());

        // When
        LoanApplicationResponse response = loanEvaluationService.evaluateApplication(request);

        // Then
        assertNotNull(response);
        assertEquals("APPROVED", response.getStatus());
        assertNotNull(response.getOffer());
        assertEquals(new BigDecimal("13.5"), response.getOffer().getInterestRate());
    }
}
