package com.loanplatform.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EmiCalculatorService.
 * Tests EMI calculation logic with various scenarios.
 */
class EmiCalculatorServiceTest {

    private EmiCalculatorService emiCalculatorService;

    @BeforeEach
    void setUp() {
        emiCalculatorService = new EmiCalculatorService();
    }

    @Test
    @DisplayName("Should calculate EMI correctly for standard loan")
    void shouldCalculateEmiForStandardLoan() {
        // Given
        BigDecimal principal = new BigDecimal("500000");
        BigDecimal annualRate = new BigDecimal("13.5");
        int tenureMonths = 36;

        // When
        BigDecimal emi = emiCalculatorService.calculateEmi(principal, annualRate, tenureMonths);

        // Then
        assertNotNull(emi);
        assertEquals(2, emi.scale());
        // Expected EMI should be approximately 16,834.23
        assertTrue(emi.compareTo(new BigDecimal("16800")) > 0);
        assertTrue(emi.compareTo(new BigDecimal("16900")) < 0);
    }

    @Test
    @DisplayName("Should calculate EMI correctly for zero interest rate")
    void shouldCalculateEmiForZeroInterestRate() {
        // Given
        BigDecimal principal = new BigDecimal("100000");
        BigDecimal annualRate = BigDecimal.ZERO;
        int tenureMonths = 12;

        // When
        BigDecimal emi = emiCalculatorService.calculateEmi(principal, annualRate, tenureMonths);

        // Then
        assertNotNull(emi);
        assertEquals(new BigDecimal("8333.33"), emi);
    }

    @Test
    @DisplayName("Should calculate EMI correctly for high interest rate")
    void shouldCalculateEmiForHighInterestRate() {
        // Given
        BigDecimal principal = new BigDecimal("1000000");
        BigDecimal annualRate = new BigDecimal("18.0");
        int tenureMonths = 60;

        // When
        BigDecimal emi = emiCalculatorService.calculateEmi(principal, annualRate, tenureMonths);

        // Then
        assertNotNull(emi);
        assertEquals(2, emi.scale());
        // Expected EMI should be approximately 25,393.41
        assertTrue(emi.compareTo(new BigDecimal("25000")) > 0);
        assertTrue(emi.compareTo(new BigDecimal("26000")) < 0);
    }

    @Test
    @DisplayName("Should calculate EMI correctly for short tenure")
    void shouldCalculateEmiForShortTenure() {
        // Given
        BigDecimal principal = new BigDecimal("100000");
        BigDecimal annualRate = new BigDecimal("12.0");
        int tenureMonths = 6;

        // When
        BigDecimal emi = emiCalculatorService.calculateEmi(principal, annualRate, tenureMonths);

        // Then
        assertNotNull(emi);
        assertEquals(2, emi.scale());
        // Expected EMI should be approximately 17,254.83
        assertTrue(emi.compareTo(new BigDecimal("17000")) > 0);
        assertTrue(emi.compareTo(new BigDecimal("17500")) < 0);
    }

    @Test
    @DisplayName("Should calculate EMI correctly for long tenure")
    void shouldCalculateEmiForLongTenure() {
        // Given
        BigDecimal principal = new BigDecimal("2000000");
        BigDecimal annualRate = new BigDecimal("14.0");
        int tenureMonths = 240;

        // When
        BigDecimal emi = emiCalculatorService.calculateEmi(principal, annualRate, tenureMonths);

        // Then
        assertNotNull(emi);
        assertEquals(2, emi.scale());
        // Expected EMI should be approximately 24,003.03
        assertTrue(emi.compareTo(new BigDecimal("23000")) > 0);
        assertTrue(emi.compareTo(new BigDecimal("25000")) < 0);
    }

    @Test
    @DisplayName("Should throw exception for null principal")
    void shouldThrowExceptionForNullPrincipal() {
        // Given
        BigDecimal annualRate = new BigDecimal("12.0");
        int tenureMonths = 12;

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            emiCalculatorService.calculateEmi(null, annualRate, tenureMonths);
        });
    }

    @Test
    @DisplayName("Should throw exception for null annual rate")
    void shouldThrowExceptionForNullAnnualRate() {
        // Given
        BigDecimal principal = new BigDecimal("100000");
        int tenureMonths = 12;

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            emiCalculatorService.calculateEmi(principal, null, tenureMonths);
        });
    }

    @Test
    @DisplayName("Should throw exception for zero tenure")
    void shouldThrowExceptionForZeroTenure() {
        // Given
        BigDecimal principal = new BigDecimal("100000");
        BigDecimal annualRate = new BigDecimal("12.0");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            emiCalculatorService.calculateEmi(principal, annualRate, 0);
        });
    }

    @Test
    @DisplayName("Should throw exception for negative tenure")
    void shouldThrowExceptionForNegativeTenure() {
        // Given
        BigDecimal principal = new BigDecimal("100000");
        BigDecimal annualRate = new BigDecimal("12.0");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            emiCalculatorService.calculateEmi(principal, annualRate, -12);
        });
    }

    @Test
    @DisplayName("Should calculate total payable correctly")
    void shouldCalculateTotalPayableCorrectly() {
        // Given
        BigDecimal emi = new BigDecimal("16834.23");
        int tenureMonths = 36;

        // When
        BigDecimal totalPayable = emiCalculatorService.calculateTotalPayable(emi, tenureMonths);

        // Then
        assertNotNull(totalPayable);
        assertEquals(new BigDecimal("606032.28"), totalPayable);
    }

    @Test
    @DisplayName("Should throw exception for null EMI in total payable calculation")
    void shouldThrowExceptionForNullEmiInTotalPayable() {
        // Given
        int tenureMonths = 36;

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            emiCalculatorService.calculateTotalPayable(null, tenureMonths);
        });
    }

    @Test
    @DisplayName("Should throw exception for zero tenure in total payable calculation")
    void shouldThrowExceptionForZeroTenureInTotalPayable() {
        // Given
        BigDecimal emi = new BigDecimal("16834.23");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            emiCalculatorService.calculateTotalPayable(emi, 0);
        });
    }
}
