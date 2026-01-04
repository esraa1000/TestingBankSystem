package main;

public class TransactionProcessor {
    private final Account account;
    private final Client client;

    public TransactionProcessor(Account account, Client client1) {
        this.account = account;
        this.client = client1;
    }

    public boolean processDeposit(Account account, double amount) {
        if (client.getCreditScore() < 600) {
            return false; // Reject deposit for low credit score clients
        }
        return account.deposit(amount);
    }

    public boolean processWithdrawal(Account account, double amount) {
        if (client.getCreditScore() < 600) {
            return false; // Reject withdrawal for low credit score clients
        }
        return account.withdraw(amount);
    }
}
