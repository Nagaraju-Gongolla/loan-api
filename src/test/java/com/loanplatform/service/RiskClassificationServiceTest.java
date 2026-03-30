package com.loanplatform.service;

import com.loanplatform.domain.LoanApplication.RiskBand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RiskClassificationService.
 * Tests risk classification and interest rate calculation logic.
 */
class RiskClassificationServiceTest {

    private RiskClassificationService riskClassificationService;

    @BeforeEach
    void setUp() {
        riskClassificationService = new RiskClassificationService();
    }

    @Test
    @DisplayName("Should classify LOW risk for credit score 750+")
    void shouldClassifyLowRiskForHighCreditScore() {
        // Given
        int creditScore = 800;

        // When
        RiskBand riskBand = riskClassificationService.classifyRisk(creditScore);

        // Then
        assertEquals(RiskBand.LOW, riskBand);
    }

    @Test
    @DisplayName("Should classify LOW risk for credit score exactly 750")
    void shouldClassifyLowRiskForCreditScore750() {
        // Given
        int creditScore = 750;

        // When
        RiskBand riskBand = riskClassificationService.classifyRisk(creditScore);

        // Then
        assertEquals(RiskBand.LOW, riskBand);
    }

    @Test
    @DisplayName("Should classify MEDIUM risk for credit score 650-749")
    void shouldClassifyMediumRiskForCreditScore650To749() {
        // Given
        int creditScore = 700;

        // When
        RiskBand riskBand = riskClassificationService.classifyRisk(creditScore);

        // Then
        assertEquals(RiskBand.MEDIUM, riskBand);
    }

    @Test
    @DisplayName("Should classify MEDIUM risk for credit score exactly 650")
    void shouldClassifyMediumRiskForCreditScore650() {
        // Given
        int creditScore = 650;

        // When
        RiskBand riskBand = riskClassificationService.classifyRisk(creditScore);

        // Then
        assertEquals(RiskBand.MEDIUM, riskBand);
    }

    @Test
    @DisplayName("Should classify HIGH risk for credit score 600-649")
    void shouldClassifyHighRiskForCreditScore600To649() {
        // Given
        int creditScore = 620;

        // When
        RiskBand riskBand = riskClassificationService.classifyRisk(creditScore);

        // Then
        assertEquals(RiskBand.HIGH, riskBand);
    }

    @Test
    @DisplayName("Should classify HIGH risk for credit score exactly 600")
    void shouldClassifyHighRiskForCreditScore600() {
        // Given
        int creditScore = 600;

        // When
        RiskBand riskBand = riskClassificationService.classifyRisk(creditScore);

        // Then
        assertEquals(RiskBand.HIGH, riskBand);
    }

    @Test
    @DisplayName("Should classify HIGH risk for credit score below 600")
    void shouldClassifyHighRiskForCreditScoreBelow600() {
        // Given
        int creditScore = 550;

        // When
        RiskBand riskBand = riskClassificationService.classifyRisk(creditScore);

        // Then
        assertEquals(RiskBand.HIGH, riskBand);
    }

    @Test
    @DisplayName("Should return 0% risk premium for LOW risk")
    void shouldReturnZeroRiskPremiumForLowRisk() {
        // Given
        RiskBand riskBand = RiskBand.LOW;

        // When
        BigDecimal riskPremium = riskClassificationService.getRiskPremium(riskBand);

        // Then
        assertEquals(BigDecimal.ZERO, riskPremium);
    }

    @Test
    @DisplayName("Should return 1.5% risk premium for MEDIUM risk")
    void shouldReturn1_5RiskPremiumForMediumRisk() {
        // Given
        RiskBand riskBand = RiskBand.MEDIUM;

        // When
        BigDecimal riskPremium = riskClassificationService.getRiskPremium(riskBand);

        // Then
        assertEquals(new BigDecimal("1.5"), riskPremium);
    }

    @Test
    @DisplayName("Should return 3% risk premium for HIGH risk")
    void shouldReturn3RiskPremiumForHighRisk() {
        // Given
        RiskBand riskBand = RiskBand.HIGH;

        // When
        BigDecimal riskPremium = riskClassificationService.getRiskPremium(riskBand);

        // Then
        assertEquals(new BigDecimal("3.0"), riskPremium);
    }

    @Test
    @DisplayName("Should return 0% employment premium for SALARIED")
    void shouldReturnZeroEmploymentPremiumForSalaried() {
        // Given
        String employmentType = "SALARIED";

        // When
        BigDecimal employmentPremium = riskClassificationService.getEmploymentPremium(employmentType);

        // Then
        assertEquals(BigDecimal.ZERO, employmentPremium);
    }

    @Test
    @DisplayName("Should return 1% employment premium for SELF_EMPLOYED")
    void shouldReturn1EmploymentPremiumForSelfEmployed() {
        // Given
        String employmentType = "SELF_EMPLOYED";

        // When
        BigDecimal employmentPremium = riskClassificationService.getEmploymentPremium(employmentType);

        // Then
        assertEquals(new BigDecimal("1.0"), employmentPremium);
    }

    @Test
    @DisplayName("Should return 0% loan size premium for loan amount <= 1,000,000")
    void shouldReturnZeroLoanSizePremiumForAmountLessThanOrEqualTo1Million() {
        // Given
        BigDecimal loanAmount = new BigDecimal("1000000");

        // When
        BigDecimal loanSizePremium = riskClassificationService.getLoanSizePremium(loanAmount);

        // Then
        assertEquals(BigDecimal.ZERO, loanSizePremium);
    }

    @Test
    @DisplayName("Should return 0.5% loan size premium for loan amount > 1,000,000")
    void shouldReturn0_5LoanSizePremiumForAmountGreaterThan1Million() {
        // Given
        BigDecimal loanAmount = new BigDecimal("1500000");

        // When
        BigDecimal loanSizePremium = riskClassificationService.getLoanSizePremium(loanAmount);

        // Then
        assertEquals(new BigDecimal("0.5"), loanSizePremium);
    }

    @Test
    @DisplayName("Should calculate correct interest rate for LOW risk SALARIED small loan")
    void shouldCalculateCorrectInterestRateForLowRiskSalariedSmallLoan() {
        // Given
        RiskBand riskBand = RiskBand.LOW;
        String employmentType = "SALARIED";
        BigDecimal loanAmount = new BigDecimal("500000");

        // When
        BigDecimal interestRate = riskClassificationService.calculateInterestRate(
                riskBand, employmentType, loanAmount);

        // Then
        // Base rate (12%) + Risk premium (0%) + Employment premium (0%) + Loan size premium (0%) = 12%
        assertEquals(new BigDecimal("12.0"), interestRate);
    }

    @Test
    @DisplayName("Should calculate correct interest rate for MEDIUM risk SELF_EMPLOYED large loan")
    void shouldCalculateCorrectInterestRateForMediumRiskSelfEmployedLargeLoan() {
        // Given
        RiskBand riskBand = RiskBand.MEDIUM;
        String employmentType = "SELF_EMPLOYED";
        BigDecimal loanAmount = new BigDecimal("1500000");

        // When
        BigDecimal interestRate = riskClassificationService.calculateInterestRate(
                riskBand, employmentType, loanAmount);

        // Then
        // Base rate (12%) + Risk premium (1.5%) + Employment premium (1%) + Loan size premium (0.5%) = 15%
        assertEquals(new BigDecimal("15.0"), interestRate);
    }

    @Test
    @DisplayName("Should calculate correct interest rate for HIGH risk SELF_EMPLOYED large loan")
    void shouldCalculateCorrectInterestRateForHighRiskSelfEmployedLargeLoan() {
        // Given
        RiskBand riskBand = RiskBand.HIGH;
        String employmentType = "SELF_EMPLOYED";
        BigDecimal loanAmount = new BigDecimal("2000000");

        // When
        BigDecimal interestRate = riskClassificationService.calculateInterestRate(
                riskBand, employmentType, loanAmount);

        // Then
        // Base rate (12%) + Risk premium (3%) + Employment premium (1%) + Loan size premium (0.5%) = 16.5%
        assertEquals(new BigDecimal("16.5"), interestRate);
    }
}
