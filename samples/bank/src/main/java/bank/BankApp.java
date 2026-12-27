package bank;

import java.util.List;

/** Moves some money and runs the year-end job. */
public final class BankApp {

    public static void main(String[] args) {
        AuditLog log = new AuditLog();
        CurrentAccount current = new CurrentAccount("C-100", 5_000);
        SavingsAccount savings = new SavingsAccount("S-200", new TieredInterest());
        current.deposit(80_000);
        new TransferService(log).transfer(current, savings, 50_000);
        new YearEndJob(log).run(List.of(savings));
        log.entries().forEach(System.out::println);
        System.out.println("Savings: " + savings.balance());
    }
}
