package com.example.banking;

public class AccountService {

    private String accountId;
    private double balance;
    private double overdraftLimit;
    private boolean active;

    public AccountService() {
        this("ACC-1001", 0.0, 500.0);
    }

    public AccountService(String accountId, double initialBalance, double overdraftLimit) {
        if (initialBalance < 0.0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        if (overdraftLimit < 0.0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }
        this.accountId = accountId;
        this.balance = initialBalance;
        this.overdraftLimit = overdraftLimit;
        this.active = true;
    }

    public double deposit(double amount) {
        if (!active) {
            throw new IllegalStateException("Cannot deposit to an inactive account");
        }
        if (amount <= 0.0) {
            throw new IllegalArgumentException("Deposit amount must be strictly positive");
        }
        this.balance += amount;
        return this.balance;
    }

    public double withdraw(double amount) {
        if (!active) {
            throw new IllegalStateException("Cannot withdraw from an inactive account");
        }
        if (amount <= 0.0) {
            throw new IllegalArgumentException("Withdrawal amount must be strictly positive");
        }
        if (this.balance - amount < -this.overdraftLimit) {
            throw new IllegalArgumentException("Withdrawal exceeds overdraft limit of " + overdraftLimit);
        }
        this.balance -= amount;
        return this.balance;
    }

    public boolean transfer(AccountService targetAccount, double amount) {
        if (targetAccount == null) {
            throw new NullPointerException("Target account cannot be null");
        }
        if (this == targetAccount) {
            throw new IllegalArgumentException("Cannot transfer funds to the same account");
        }
        if (amount <= 0.0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (this.balance - amount < -this.overdraftLimit) {
            return false;
        }

        this.withdraw(amount);
        targetAccount.deposit(amount);
        return true;
    }

    public double calculateInterest(int months, double annualRate) {
        if (months < 0) {
            throw new IllegalArgumentException("Months cannot be negative");
        }
        if (annualRate < 0.0 || annualRate > 1.0) {
            throw new IllegalArgumentException("Annual rate must be between 0.0 and 1.0");
        }
        if (this.balance <= 0.0) {
            return 0.0;
        }

        double accumulatedInterest = 0.0;
        double monthlyRate = annualRate / 12.0;
        for (int i = 0; i < months; i++) {
            accumulatedInterest += (this.balance + accumulatedInterest) * monthlyRate;
        }
        return accumulatedInterest;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public String getAccountId() { return accountId; }
    public double getBalance() { return balance; }
    public double getOverdraftLimit() { return overdraftLimit; }
    public boolean isActive() { return active; }
}
