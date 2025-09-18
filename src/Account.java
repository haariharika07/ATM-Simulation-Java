
public class Account {
    private String accountNumber;
    private String name;
    private String pin;
    private double balance;

    public Account(String accountNumber, String name, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public String toCSV() {
        String safeName = name.replace(",", "");
        return accountNumber + "," + safeName + "," + pin + "," + balance;
    }

    public static Account fromCSV(String line) {
        String[] parts = line.split(",");
        if (parts.length < 4) return null;
        String accNo = parts[0];
        String nm = parts[1];
        String pin = parts[2];
        double bal = 0;
        try { bal = Double.parseDouble(parts[3]); } catch (NumberFormatException e) {}
        return new Account(accNo, nm, pin, bal);
    }
}
