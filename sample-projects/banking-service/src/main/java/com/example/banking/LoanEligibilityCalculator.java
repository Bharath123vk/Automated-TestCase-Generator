package com.example.banking;

public class LoanEligibilityCalculator {

    public enum Decision {
        APPROVED_PREMIUM,
        APPROVED_STANDARD,
        REJECTED_BAD_CREDIT,
        REJECTED_AGE_LIMIT,
        REJECTED_HIGH_DTI,
        INVALID_INPUT
    }

    public Decision assess(int age, int creditScore, double annualIncome, double totalMonthlyDebt) {
        if (age < 18 || age > 75) {
            return Decision.REJECTED_AGE_LIMIT;
        }

        if (creditScore < 300 || creditScore > 850) {
            return Decision.INVALID_INPUT;
        }

        if (annualIncome <= 0.0 || totalMonthlyDebt < 0.0) {
            return Decision.INVALID_INPUT;
        }

        if (creditScore < 580) {
            return Decision.REJECTED_BAD_CREDIT;
        }

        double monthlyIncome = annualIncome / 12.0;
        double dtiRatio = totalMonthlyDebt / monthlyIncome;

        if (dtiRatio > 0.43) {
            return Decision.REJECTED_HIGH_DTI;
        }

        if (creditScore >= 740 && dtiRatio <= 0.28) {
            return Decision.APPROVED_PREMIUM;
        }

        return Decision.APPROVED_STANDARD;
    }

    public double calculateMaxBorrowableAmount(Decision decision, double annualIncome) {
        if (decision == null) {
            throw new NullPointerException("Decision cannot be null");
        }

        switch (decision) {
            case APPROVED_PREMIUM:
                return annualIncome * 4.5;
            case APPROVED_STANDARD:
                return annualIncome * 3.0;
            case REJECTED_BAD_CREDIT:
            case REJECTED_AGE_LIMIT:
            case REJECTED_HIGH_DTI:
            case INVALID_INPUT:
            default:
                return 0.0;
        }
    }
}
