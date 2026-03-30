package com.loanplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for Loan Evaluation Service.
 * This application provides REST APIs for evaluating loan applications
 * and determining approval based on defined business rules.
 */
@SpringBootApplication
public class LoanEvaluationApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoanEvaluationApplication.class, args);
    }
}
