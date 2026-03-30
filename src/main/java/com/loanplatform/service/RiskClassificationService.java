package com.loanplatform.service;

import com.loanplatform.domain.LoanApplication.RiskBand;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Service for classifying loan applications into risk bands.
 * Risk bands are determined based on credit score.
 */
@Service
public class RiskClassificationService {

    /**
     * Classifies a loan application into a risk band based on credit score.
     *
     * @param creditScore The applicant's credit score
     * @return The risk band classification
     */
    public RiskBand classifyRisk(int creditScore) {
        if (creditScore >= 750) {
            return RiskBand.LOW;
        } else if (creditScore >= 650) {
            return RiskBand.MEDIUM;
        } else if (creditScore >= 600) {
            return RiskBand.HIGH;
        } else {
            // Credit score below 600 is rejected, but we still return HIGH for classification
            return RiskBand.HIGH;
        }
    }

    /**
     * Calculates the risk premium based on risk band.
     *
     * @param riskBand The risk band classification
     * @return The risk premium percentage
     */
    public BigDecimal getRiskPremium(RiskBand riskBand) {
        switch (riskBand) {
            case LOW:
                return BigDecimal.ZERO;
            case MEDIUM:
                return new BigDecimal("1.5");
            case HIGH:
                return new BigDecimal("3.0");
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * Calculates the employment premium based on employment type.
     *
     * @param employmentType The applicant's employment type
     * @return The employment premium percentage
     */
    public BigDecimal getEmploymentPremium(String employmentType) {
        if ("SELF_EMPLOYED".equalsIgnoreCase(employmentType)) {
            return new BigDecimal("1.0");
        }
        return BigDecimal.ZERO;
    }

    /**
     * Calculates the loan size premium based on loan amount.
     *
     * @param loanAmount The loan amount
     * @return The loan size premium percentage
     */
    public BigDecimal getLoanSizePremium(BigDecimal loanAmount) {
        if (loanAmount.compareTo(new BigDecimal("1000000")) > 0) {
            return new BigDecimal("0.5");
        }
        return BigDecimal.ZERO;
    }

    /**
     * Calculates the final interest rate based on all premiums.
     *
     * @param riskBand       The risk band classification
     * @param employmentType The applicant's employment type
     * @param loanAmount     The loan amount
     * @return The final interest rate percentage
     */
    public BigDecimal calculateInterestRate(RiskBand riskBand, String employmentType, BigDecimal loanAmount) {
        BigDecimal baseRate = new BigDecimal("12.0");
        BigDecimal riskPremium = getRiskPremium(riskBand);
        BigDecimal employmentPremium = getEmploymentPremium(employmentType);
        BigDecimal loanSizePremium = getLoanSizePremium(loanAmount);

        return baseRate
                .add(riskPremium)
                .add(employmentPremium)
                .add(loanSizePremium);
    }
}
