import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

public class DataStore {
    private static final String ACCOUNTS_FILE = "accounts.csv";
    private static final String TX_DIR = "transactions";
    private Map<String, Account> accounts = new HashMap<>();

    // Load accounts from CSV (creates sample accounts if file not present)
    public void loadAccounts() throws IOException {
        Path p = Paths.get(ACCOUNTS_FILE);
        if (Files.notExists(p)) {
            Files.createFile(p);
            List<String> sample = Arrays.asList(
                "1001,John Doe,1234,5000.0",
                "1002,Jane Smith,2345,3000.0"
            );
            Files.write(p, sample, StandardCharsets.UTF_8);
            Path tdir = Paths.get(TX_DIR);
            if (Files.notExists(tdir)) Files.createDirectory(tdir);
        }
        List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            Account a = Account.fromCSV(line);
            if (a != null) accounts.put(a.getAccountNumber(), a);
        }
    }

    // Save all accounts back to CSV
    public void saveAccounts() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Account a : accounts.values()) lines.add(a.toCSV());
        Files.write(Paths.get(ACCOUNTS_FILE), lines, StandardCharsets.UTF_8);
    }

    public Map<String, Account> getAccounts() { return accounts; }
    public Account getAccount(String accNo) { return accounts.get(accNo); }
    public void addAccount(Account a) { accounts.put(a.getAccountNumber(), a); try { saveAccounts(); } catch(Exception e) {} }

    // Append a transaction line to transactions/<accNo>_tx.txt
    public void appendTransaction(String accNo, String type, double amount, double balanceAfter) throws IOException {
        Path tdir = Paths.get(TX_DIR);
        if (Files.notExists(tdir)) Files.createDirectories(tdir);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String line = timestamp + "," + type + "," + amount + "," + balanceAfter;
        Path f = tdir.resolve(accNo + "_tx.txt");
        Files.write(f, Arrays.asList(line), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    // Return last n lines of transaction file (mini-statement)
    public List<String> getMiniStatement(String accNo, int n) throws IOException {
        Path f = Paths.get(TX_DIR).resolve(accNo + "_tx.txt");
        if (Files.notExists(f)) return Collections.emptyList();
        List<String> lines = Files.readAllLines(f, StandardCharsets.UTF_8);
        int start = Math.max(0, lines.size() - n);
        return lines.subList(start, lines.size());
    }
}

