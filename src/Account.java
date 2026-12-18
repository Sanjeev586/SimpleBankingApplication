import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Account {
    private final String accountNumber;
    private final String customerName;
    private final String pinHash;
    private BigDecimal balance;
    private final List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber, String customerName, String pinHash, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.pinHash = pinHash;
        this.balance = balance.setScale(2, RoundingMode.HALF_UP);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public String getPinHash() { return pinHash; }
    public BigDecimal getBalance() { return balance; }
    public List<Transaction> getTransactions() { return transactions; }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean withdraw(BigDecimal amount) {
        if (amount.compareTo(balance) > 0) return false;
        balance = balance.subtract(amount).setScale(2, RoundingMode.HALF_UP);
        return true;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
}
