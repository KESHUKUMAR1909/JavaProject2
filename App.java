package BankingManagement;


import java.util.HashMap;
import java.util.Scanner;

abstract class Account implements Comparable<Account> {

    private String accountNumber;
    private String accountHolderName;
    private double balance;
    private String accountType;

    // Constructor
    public Account(String accountNumber, String accountHolderName, double balance, String accountType) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
        this.accountType = accountType;
    }

    // Abstract method (implemented differently in subclasses)
    abstract double calculateInterest();

    // Deposit money
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            System.out.println("✅ Deposited ₹" + amount + ". New Balance: ₹" + this.balance);
        } else {
            System.out.println("❌ Invalid deposit amount!");
        }
    }

    // Withdraw money (with sufficient balance check)
    public void withdraw(double amount) {
        if (amount > 0 && amount <= this.balance) {
            this.balance -= amount;
            System.out.println("💸 Withdrawn ₹" + amount + ". Remaining Balance: ₹" + this.balance);
        } else {
            System.out.println("❌ Insufficient balance or invalid amount!");
        }
    }

    // Display account details
    public void displayAccountInfo() {
        System.out.println("\n🏦 Account Details:");
        System.out.println("Account Number: " + this.accountNumber);
        System.out.println("Account Holder Name: " + this.accountHolderName);
        System.out.println("Balance: ₹" + this.balance);
        System.out.println("Account Type: " + this.accountType);
    }

    // Getters and Setters
    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    // Implement Comparable to compare by balance
    @Override
    public int compareTo(Account other) {
        return Double.compare(this.balance, other.balance);
    }
}


class SavingsAccount extends Account {

    private double minimumBalance;

    // Constructor
    public SavingsAccount(String accountNumber, String accountHolderName, double balance, String accountType, double minimumBalance) {
        super(accountNumber, accountHolderName, balance, accountType);
        this.minimumBalance = minimumBalance;
    }

    // Getter for minimum balance
    public double getMinimumBalance() {
        return minimumBalance;
    }

    // Override: calculate 4% interest on current balance
    @Override
    double calculateInterest() {
        return getBalance() * 0.04; // 4% interest
    }

    // Override withdraw with minimum balance check
    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("❌ Invalid withdrawal amount!");
            return;
        }

        double newBalance = getBalance() - amount;

        if (newBalance < minimumBalance) {
            System.out.println("⚠️ Withdrawal denied! Minimum balance of ₹" + minimumBalance + " must be maintained.");
        } else {
            setBalance(newBalance);
            System.out.println("💸 Withdrawn ₹" + amount + ". Remaining Balance: ₹" + getBalance());
        }
    }
}

class CurrentAccount extends Account {

    private double overdraftLimit;

    // Constructor
    public CurrentAccount(String accountNumber, String accountHolderName, double balance, String accountType, double overdraftLimit) {
        super(accountNumber, accountHolderName, balance, accountType);
        this.overdraftLimit = overdraftLimit;
    }

    // Getter for overdraft limit
    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    // Override: No interest for current account
    @Override
    double calculateInterest() {
        return 0.0;
    }

    // Override: Allow withdrawal up to overdraft limit
    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("❌ Invalid withdrawal amount!");
            return;
        }

        double availableFunds = getBalance() + overdraftLimit;

        if (amount > availableFunds) {
            System.out.println("⚠️ Withdrawal denied! Exceeds overdraft limit of ₹" + overdraftLimit);
        } else {
            setBalance(getBalance() - amount);
            System.out.println("💸 Withdrawn ₹" + amount + ". Current Balance: ₹" + getBalance());
            if (getBalance() < 0) {
                System.out.println("⚠️ You are using overdraft of ₹" + Math.abs(getBalance()));
            }
        }
    }
}

class Bank {
    private HashMap<String, Account> accounts;
    private String accountType;
    final double minimumBalance = 5000;

    public Bank() {
        accounts = new HashMap<>();
    }

    public void createSavingsAccount(String accNo, String name, double initialDeposit) {
        if (accounts.containsKey(accNo)) {
            System.out.println("❌ Account with number " + accNo + " already exists!");
            return;
        }
        System.out.println("Welcome to the Savings Account Opening");
        accountType = "Saving";
        Account sa = new SavingsAccount(accNo, name, initialDeposit, accountType, minimumBalance);
        accounts.put(accNo, sa);
        System.out.println("✅ Savings Account created successfully for " + name + " with ₹" + initialDeposit);
    }

    public void createCurrentAccount(String accNo, String name, double initialDeposit) {
        if (accounts.containsKey(accNo)) {
            System.out.println("❌ Account with number " + accNo + " already exists!");
            return;
        }

        CurrentAccount ca = new CurrentAccount(accNo, name, initialDeposit, "Current", 1000.0);
        accounts.put(accNo, ca);
        System.out.println("✅ Current Account created successfully for " + name + " with ₹" + initialDeposit);
    }

    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public void displayAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("⚠️ No accounts found in the bank!");
            return;
        }

        System.out.println("\n🏦 ==== All Bank Accounts ====");
        for (Account acc : accounts.values()) {
            acc.displayAccountInfo();
            System.out.println("---------------------------");
        }
    }

    public void depositMoney(String accNo, double amount) {
        Account acc = getAccount(accNo);
        if (acc == null) {
            System.out.println("❌ Account not found!");
            return;
        }
        acc.deposit(amount);
    }

    public void withdrawMoney(String accNo, double amount) {
        Account acc = getAccount(accNo);
        if (acc == null) {
            System.out.println("❌ Account not found!");
            return;
        }
        acc.withdraw(amount);
    }

    public void transferMoney(String fromAccNo, String toAccNo, double amount) {
        Account fromAcc = getAccount(fromAccNo);
        Account toAcc = getAccount(toAccNo);

        if (fromAcc == null || toAcc == null) {
            System.out.println("❌ One or both accounts not found!");
            return;
        }

        if (amount <= 0) {
            System.out.println("❌ Invalid transfer amount!");
            return;
        }

        double initialFromBalance = fromAcc.getBalance();
        fromAcc.withdraw(amount);

        // Check if withdrawal was successful (balance actually changed)
        if (fromAcc.getBalance() < initialFromBalance - amount + 0.01) {
            // withdrawal failed due to insufficient balance or min balance check
            System.out.println("❌ Transfer failed due to insufficient balance.");
            return;
        }

        toAcc.deposit(amount);
        System.out.println("✅ ₹" + amount + " transferred successfully from " + fromAccNo + " to " + toAccNo);
    }


    // Apply interest to all savings accounts
    public void applyInterestToAll() {
        for (Account acc : accounts.values()) {
            double interest = acc.calculateInterest();
            if (interest > 0) {
                acc.deposit(interest);
                System.out.println("💰 Interest of ₹" + interest + " added to account " + acc.getAccountNumber());
            }
        }
    }

    // Calculate total bank balance (sum of all account balances)
    public double getTotalBankBalance() {
        double total = 0;
        for (Account acc : accounts.values()) {
            total += acc.getBalance();
        }
        return total;
    }


}


public class App {
    public static void main(String[] args) {

    Bank bank = new Bank();
    Scanner sc = new Scanner(System.in);
    boolean running = true;

        System.out.println("\n💠===== WELCOME TO BANKING MANAGEMENT SYSTEM =====💠");

        while (running) {
        System.out.println("\n🔹===== MAIN MENU =====🔹");
        System.out.println("1️⃣  Create Savings Account");
        System.out.println("2️⃣  Create Current Account");
        System.out.println("3️⃣  Deposit Money");
        System.out.println("4️⃣  Withdraw Money");
        System.out.println("5️⃣  Transfer Money");
        System.out.println("6️⃣  Apply Interest to All Accounts");
        System.out.println("7️⃣  Display All Accounts");
        System.out.println("8️⃣  Show Total Bank Balance");
        System.out.println("9️⃣  Exit");
        System.out.print("👉 Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine(); // consume newline

        switch (choice) {
            case 1: {
                System.out.print("Enter Account Number: ");
                String accNo = sc.nextLine();
                System.out.print("Enter Account Holder Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Initial Deposit: ₹");
                double amount = sc.nextDouble();

                bank.createSavingsAccount(accNo, name, amount);
                break;
            }

            case 2: {
                System.out.print("Enter Account Number: ");
                String accNo = sc.nextLine();
                System.out.print("Enter Account Holder Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Initial Deposit: ₹");
                double amount = sc.nextDouble();

                bank.createCurrentAccount(accNo, name, amount);
                break;
            }

            case 3: {
                System.out.print("Enter Account Number: ");
                String accNo = sc.nextLine();
                System.out.print("Enter Amount to Deposit: ₹");
                double amount = sc.nextDouble();

                bank.depositMoney(accNo, amount);
                break;
            }

            case 4: {
                System.out.print("Enter Account Number: ");
                String accNo = sc.nextLine();
                System.out.print("Enter Amount to Withdraw: ₹");
                double amount = sc.nextDouble();

                bank.withdrawMoney(accNo, amount);
                break;
            }

            case 5: {
                System.out.print("Enter Sender Account Number: ");
                String fromAcc = sc.nextLine();
                System.out.print("Enter Receiver Account Number: ");
                String toAcc = sc.nextLine();
                System.out.print("Enter Transfer Amount: ₹");
                double amount = sc.nextDouble();

                bank.transferMoney(fromAcc, toAcc, amount);
                break;
            }

            case 6: {
                bank.applyInterestToAll();
                break;
            }

            case 7: {
                bank.displayAllAccounts();
                break;
            }

            case 8: {
                System.out.println("🏦 Total Bank Balance: ₹" + bank.getTotalBankBalance());
                break;
            }

            case 9: {
                running = false;
                System.out.println("\n👋 Thank you for using the Banking Management System!");
                break;
            }

            default:
                System.out.println("❌ Invalid choice! Please try again.");
        }
    }

        sc.close();
}
}
