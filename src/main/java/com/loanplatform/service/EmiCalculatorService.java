package com.loanplatform.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Service for calculating Equated Monthly Installment (EMI).
 * Uses the standard EMI formula: EMI = P * r * (1+r)^n / ((1+r)^n - 1)
 */
@Service
public class EmiCalculatorService {

    private static final int CALCULATION_SCALE = 10;
    private static final int RESULT_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final MathContext MATH_CONTEXT = new MathContext(20, RoundingMode.HALF_UP);

    /**
     * Calculates the EMI for a loan.
     *
     * @param principal       The loan amount (P)
     * @param annualRate      The annual interest rate in percentage
     * @param tenureMonths    The loan tenure in months (n)
     * @return The calculated EMI amount
     */
    public BigDecimal calculateEmi(BigDecimal principal, BigDecimal annualRate, int tenureMonths) {
        if (principal == null || annualRate == null || tenureMonths <= 0) {
            throw new IllegalArgumentException("Invalid input parameters for EMI calculation");
        }

        // Convert annual rate to monthly rate (r = annualRate / 12 / 100)
        BigDecimal monthlyRate = annualRate
                .divide(BigDecimal.valueOf(12), CALCULATION_SCALE, ROUNDING_MODE)
                .divide(BigDecimal.valueOf(100), CALCULATION_SCALE, ROUNDING_MODE);

        // If interest rate is 0, EMI is simply principal / tenure
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal
                    .divide(BigDecimal.valueOf(tenureMonths), RESULT_SCALE, ROUNDING_MODE);
        }

        // Calculate (1+r)^n
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate, MATH_CONTEXT);
        BigDecimal power = onePlusRate.pow(tenureMonths, MATH_CONTEXT);

        // Calculate EMI = P * r * (1+r)^n / ((1+r)^n - 1)
        BigDecimal numerator = principal
                .multiply(monthlyRate, MATH_CONTEXT)
                .multiply(power, MATH_CONTEXT);

        BigDecimal denominator = power.subtract(BigDecimal.ONE, MATH_CONTEXT);

        BigDecimal emi = numerator.divide(denominator, CALCULATION_SCALE, ROUNDING_MODE);

        return emi.setScale(RESULT_SCALE, ROUNDING_MODE);
    }

    /**
     * Calculates the total payable amount for a loan.
     *
     * @param emi          The monthly EMI amount
     * @param tenureMonths The loan tenure in months
     * @return The total payable amount
     */
    public BigDecimal calculateTotalPayable(BigDecimal emi, int tenureMonths) {
        if (emi == null || tenureMonths <= 0) {
            throw new IllegalArgumentException("Invalid input parameters for total payable calculation");
        }

        return emi.multiply(BigDecimal.valueOf(tenureMonths))
                .setScale(RESULT_SCALE, ROUNDING_MODE);
    }
}
