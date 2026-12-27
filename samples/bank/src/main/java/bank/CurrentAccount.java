package bank;

/** An everyday account that may go below zero up to a limit. */
public class CurrentAccount extends Account {

    private final long overdraft;

    public CurrentAccount(String number, long overdraft) {
        super(number);
        this.overdraft = overdraft;
    }

    @Override
    protected long available() {
        return balance() + overdraft;
    }
}
