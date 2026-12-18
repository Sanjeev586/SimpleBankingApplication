import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("       SIMPLE BANKING SYSTEM      ");
        System.out.println("          CORE JAVA ONLY          ");
        System.out.println("==================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1 -> createAccount();
                case 2 -> login();
                case 3 -> {
                    running = false;
                    System.out.println("Thank you for using Simple Banking System.");
                }
                default -> System.out.println("Invalid option. Please choose 1, 2 or 3.");
            }
        }
        scanner.close();
    }

    private static void createAccount() {
        System.out.println("\n--- Create New Account ---");
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine().trim();

        if (name.isBlank() || name.contains("|")) {
            System.out.println("Name cannot be empty or contain the | character.");
            return;
        }

        String pin = readPin("Create a 4-digit PIN: ");
        if (pin == null) return;

        Account account = bank.createAccount(name, pin);
        System.out.println("\nAccount created successfully!");
        System.out.println("Customer name : " + account.getCustomerName());
        System.out.println("Account number: " + account.getAccountNumber());
        System.out.println("Initial balance: " + money(account.getBalance()));
        System.out.println("Please remember your account number.");
    }

    private static void login() {
        System.out.println("\n--- Customer Login ---");
        System.out.print("Account number: ");
        String accountNumber = scanner.nextLine().trim();
        String pin = readPin("4-digit PIN: ");
        if (pin == null) return;

        Account account = bank.login(accountNumber, pin);
        if (account == null) {
            System.out.println("Invalid account number or PIN.");
            return;
        }

        System.out.println("\nWelcome, " + account.getCustomerName() + "!");
        accountMenu(account);
    }

    private static void accountMenu(Account account) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n========== ACCOUNT MENU ==========");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transaction History");
            System.out.println("5. Logout");

            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> System.out.println("Available balance: " + money(account.getBalance()));
                case 2 -> handleDeposit(account);
                case 3 -> handleWithdrawal(account);
                case 4 -> showTransactions(account);
                case 5 -> {
                    loggedIn = false;
                    System.out.println("You have been logged out.");
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void handleDeposit(Account account) {
        BigDecimal amount = readAmount("Enter deposit amount: ");
        if (amount == null) return;
        if (bank.deposit(account, amount)) {
            System.out.println("Deposit successful.");
            System.out.println("New balance: " + money(account.getBalance()));
        } else {
            System.out.println("Amount must be greater than zero and have at most 2 decimal places.");
        }
    }

    private static void handleWithdrawal(Account account) {
        BigDecimal amount = readAmount("Enter withdrawal amount: ");
        if (amount == null) return;
        if (bank.withdraw(account, amount)) {
            System.out.println("Withdrawal successful.");
            System.out.println("New balance: " + money(account.getBalance()));
        } else if (amount.compareTo(account.getBalance()) > 0) {
            System.out.println("Insufficient balance.");
        } else {
            System.out.println("Amount must be greater than zero and have at most 2 decimal places.");
        }
    }

    private static void showTransactions(Account account) {
        System.out.println("\n------------- TRANSACTION HISTORY -------------");
        if (account.getTransactions().isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.printf("%-10s | %-11s | %-11s | %s%n",
                "TYPE", "AMOUNT", "BALANCE", "DATE & TIME");
        for (Transaction transaction : account.getTransactions()) {
            System.out.println(transaction);
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private static BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            BigDecimal amount = new BigDecimal(input);
            if (amount.scale() < 0) amount = amount.setScale(0, RoundingMode.UNNECESSARY);
            return amount;
        } catch (NumberFormatException | ArithmeticException exception) {
            System.out.println("Please enter a valid numeric amount, for example 500 or 250.50.");
            return null;
        }
    }

    private static String readPin(String prompt) {
        System.out.print(prompt);
        String pin = scanner.nextLine().trim();
        if (!pin.matches("\\\\d{4}")) {
            System.out.println("PIN must contain exactly 4 digits.");
            return null;
        }
        return pin;
    }

    private static String money(BigDecimal amount) {
        return "₹" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
