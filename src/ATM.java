import java.io.IOException;
import java.util.*;

public class ATM {
    private Scanner scanner = new Scanner(System.in);
    private DataStore ds;

    public ATM() {
        ds = new DataStore();
        try { ds.loadAccounts(); }
        catch (IOException e) { System.out.println("Failed to load accounts: " + e.getMessage()); }
    }

    public void start() {
        System.out.println("=== Simple ATM Simulation ===");
        while (true) {
            System.out.println("\n1) Login\n2) Exit");
            System.out.print("Choose: ");
            String opt = scanner.nextLine().trim();
            if (opt.equals("2")) { System.out.println("Bye"); break; }
            if (opt.equals("1")) loginFlow();
            else System.out.println("Invalid option.");
        }
    }

    private void loginFlow() {
        System.out.print("Enter account number: ");
        String accNo = scanner.nextLine().trim();
        Account acc = ds.getAccount(accNo);
        if (acc == null) { System.out.println("Account not found."); return; }
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine().trim();
        if (!acc.getPin().equals(pin)) { System.out.println("Invalid PIN."); return; }
        System.out.println("Welcome, " + acc.getName() + "!");
        userMenu(acc);
    }

    private void userMenu(Account acc) {
        boolean quit = false;
        while (!quit) {
            System.out.println("\n--- Menu ---");
            System.out.println("1) View Balance");
            System.out.println("2) Withdraw");
            System.out.println("3) Deposit");
            System.out.println("4) Transfer");
            System.out.println("5) Mini Statement");
            System.out.println("6) Change PIN");
            System.out.println("7) Logout");
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": viewBalance(acc); break;
                    case "2": withdraw(acc); break;
                    case "3": deposit(acc); break;
                    case "4": transfer(acc); break;
                    case "5": miniStatement(acc); break;
                    case "6": changePin(acc); break;
                    case "7": quit = true; break;
                    default: System.out.println("Invalid option.");
                }
            } catch (IOException e) { System.out.println("IO error: " + e.getMessage()); }
        }
    }

    private void viewBalance(Account acc) { System.out.println("Your balance: " + String.format("%.2f", acc.getBalance())); }

    private void withdraw(Account acc) throws IOException {
        System.out.print("Enter amount to withdraw: ");
        double amt = readDouble();
        if (amt <= 0) { System.out.println("Amount must be positive."); return; }
        if (amt > acc.getBalance()) { System.out.println("Insufficient funds."); return; }
        acc.setBalance(acc.getBalance() - amt);
        ds.saveAccounts();
        ds.appendTransaction(acc.getAccountNumber(), "WITHDRAW", amt, acc.getBalance());
        System.out.println("Withdraw successful. New balance: " + String.format("%.2f", acc.getBalance()));
    }

    private void deposit(Account acc) throws IOException {
        System.out.print("Enter amount to deposit: ");
        double amt = readDouble();
        if (amt <= 0) { System.out.println("Amount must be positive."); return; }
        acc.setBalance(acc.getBalance() + amt);
        ds.saveAccounts();
        ds.appendTransaction(acc.getAccountNumber(), "DEPOSIT", amt, acc.getBalance());
        System.out.println("Deposit successful. New balance: " + String.format("%.2f", acc.getBalance()));
    }

    private void transfer(Account acc) throws IOException {
        System.out.print("Enter recipient account number: ");
        String to = scanner.nextLine().trim();
        Account recipient = ds.getAccount(to);
        if (recipient == null) { System.out.println("Recipient not found."); return; }
        if (recipient.getAccountNumber().equals(acc.getAccountNumber())) { System.out.println("Cannot transfer to same account."); return; }
        System.out.print("Enter amount to transfer: ");
        double amt = readDouble();
        if (amt <= 0) { System.out.println("Amount must be positive."); return; }
        if (amt > acc.getBalance()) { System.out.println("Insufficient funds."); return; }
        acc.setBalance(acc.getBalance() - amt);
        recipient.setBalance(recipient.getBalance() + amt);
        ds.saveAccounts();
        ds.appendTransaction(acc.getAccountNumber(), "TRANSFER_OUT", amt, acc.getBalance());
        ds.appendTransaction(recipient.getAccountNumber(), "TRANSFER_IN", amt, recipient.getBalance());
        System.out.println("Transfer successful. New balance: " + String.format("%.2f", acc.getBalance()));
    }

    private void miniStatement(Account acc) throws IOException {
        List<String> lines = ds.getMiniStatement(acc.getAccountNumber(), 5);
        if (lines.isEmpty()) { System.out.println("No transactions yet."); return; }
        System.out.println("Last transactions:");
        for (String line : lines) System.out.println(line);
    }

    private void changePin(Account acc) throws IOException {
        System.out.print("Enter current PIN: ");
        String oldPin = scanner.nextLine().trim();
        if (!acc.getPin().equals(oldPin)) { System.out.println("Wrong PIN."); return; }
        System.out.print("Enter new PIN: ");
        String newPin = scanner.nextLine().trim();
        System.out.print("Confirm new PIN: ");
        String confirm = scanner.nextLine().trim();
        if (!newPin.equals(confirm)) { System.out.println("PINs do not match."); return; }
        acc.setPin(newPin);
        ds.saveAccounts();
        System.out.println("PIN changed successfully.");
    }

    private double readDouble() {
        while (true) {
            String s = scanner.nextLine().trim();
            try { return Double.parseDouble(s); } catch (NumberFormatException e) { System.out.print("Invalid number, try again: "); }
        }
    }

    public static void main(String[] args) {
        ATM atm = new ATM();
        atm.start();
    }
}


