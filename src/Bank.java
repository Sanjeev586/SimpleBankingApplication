import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Bank {
    private static final Path DATA_DIR = Path.of("data");
    private static final Path ACCOUNTS_FILE = DATA_DIR.resolve("accounts.txt");
    private static final Path TRANSACTIONS_FILE = DATA_DIR.resolve("transactions.txt");
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Map<String, Account> accounts = new HashMap<>();

    public Bank() {
        loadData();
    }

    public Account createAccount(String name, String pin) {
        String accountNumber = generateAccountNumber();
        Account account = new Account(accountNumber, name, hashPin(pin), BigDecimal.ZERO);
        accounts.put(accountNumber, account);
        saveAccounts();
        return account;
    }

    public Account login(String accountNumber, String pin) {
        Account account = accounts.get(accountNumber);
        if (account == null || !account.getPinHash().equals(hashPin(pin))) {
            return null;
        }
        return account;
    }

    public boolean deposit(Account account, BigDecimal amount) {
        if (!isValidAmount(amount)) return false;
        account.deposit(amount);
        record(account, "DEPOSIT", amount);
        saveAll();
        return true;
    }

    public boolean withdraw(Account account, BigDecimal amount) {
        if (!isValidAmount(amount) || !account.withdraw(amount)) return false;
        record(account, "WITHDRAW", amount);
        saveAll();
        return true;
    }

    private boolean isValidAmount(BigDecimal amount) {
        return amount != null
                && amount.compareTo(BigDecimal.ZERO) > 0
                && amount.scale() <= 2;
    }

    private void record(Account account, String type, BigDecimal amount) {
        account.addTransaction(new Transaction(
                type, amount, account.getBalance(), LocalDateTime.now()));
    }

    private String generateAccountNumber() {
        long max = 100000;
        for (String number : accounts.keySet()) {
            try {
                max = Math.max(max, Long.parseLong(number));
            } catch (NumberFormatException ignored) {
                // Ignore malformed account numbers loaded from an old data file.
            }
        }
        return String.valueOf(max + 1);
    }

    private String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pin.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    private void loadData() {
        try {
            Files.createDirectories(DATA_DIR);
            if (Files.exists(ACCOUNTS_FILE)) {
                for (String line : Files.readAllLines(ACCOUNTS_FILE, StandardCharsets.UTF_8)) {
                    String[] parts = line.split("\\\\|", -1);
                    if (parts.length != 4) continue;
                    try {
                        String name = new String(Base64.getDecoder().decode(parts[1]),
                                StandardCharsets.UTF_8);
                        Account account = new Account(parts[0], name, parts[2],
                                new BigDecimal(parts[3]));
                        accounts.put(parts[0], account);
                    } catch (IllegalArgumentException ignored) {
                        // Skip malformed records instead of stopping the application.
                    }
                }
            }

            if (Files.exists(TRANSACTIONS_FILE)) {
                for (String line : Files.readAllLines(TRANSACTIONS_FILE, StandardCharsets.UTF_8)) {
                    String[] parts = line.split("\\\\|", -1);
                    if (parts.length != 5) continue;
                    Account account = accounts.get(parts[0]);
                    if (account == null) continue;
                    try {
                        account.addTransaction(new Transaction(
                                parts[1], new BigDecimal(parts[2]),
                                new BigDecimal(parts[3]), LocalDateTime.parse(parts[4], FORMAT)));
                    } catch (RuntimeException ignored) {
                        // Skip malformed transaction records.
                    }
                }
            }
        } catch (IOException exception) {
            System.out.println("Warning: Could not load saved data: " + exception.getMessage());
        }
    }

    private void saveAll() {
        saveAccounts();
        saveTransactions();
    }

    private void saveAccounts() {
        List<String> lines = new ArrayList<>();
        for (Account account : accounts.values()) {
            String encodedName = Base64.getEncoder().encodeToString(
                    account.getCustomerName().getBytes(StandardCharsets.UTF_8));
            lines.add(String.join("|", account.getAccountNumber(), encodedName,
                    account.getPinHash(), account.getBalance().toPlainString()));
        }
        writeFile(ACCOUNTS_FILE, lines);
    }

    private void saveTransactions() {
        List<String> lines = new ArrayList<>();
        for (Account account : accounts.values()) {
            for (Transaction transaction : account.getTransactions()) {
                lines.add(String.join("|",
                        account.getAccountNumber(),
                        transaction.getType(),
                        transaction.getAmount().toPlainString(),
                        transaction.getBalanceAfter().toPlainString(),
                        transaction.getDateTime().format(FORMAT)));
            }
        }
        writeFile(TRANSACTIONS_FILE, lines);
    }

    private void writeFile(Path path, List<String> lines) {
        try {
            Files.createDirectories(DATA_DIR);
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.out.println("Warning: Could not save " + path + ": " + exception.getMessage());
        }
    }
}
