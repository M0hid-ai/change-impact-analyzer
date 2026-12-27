package bank;

/** An account that earns interest. */
public class SavingsAccount extends Account {

    private final InterestRule rule;

    public SavingsAccount(String number, InterestRule rule) {
        super(number);
        this.rule = rule;
    }

    @Override
    protected long available() {
        return balance();
    }

    public void addYearlyInterest() {
        long interest = rule.yearlyInterest(balance());
        if (interest > 0) {
            deposit(interest);
        }
    }
}
