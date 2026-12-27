package bank;

/** Money that belongs to one customer. */
public abstract class Account {

    private final String number;
    private long balance;

    protected Account(String number) {
        this.number = number;
    }

    public String number() {
        return number;
    }

    public long balance() {
        return balance;
    }

    public void deposit(long cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("Deposit more than zero.");
        }
        balance += cents;
    }

    public void withdraw(long cents) {
        if (cents > available()) {
            throw new IllegalStateException("Not enough money in " + number + ".");
        }
        balance -= cents;
    }

    /** How much can be taken out now. */
    protected abstract long available();
}
