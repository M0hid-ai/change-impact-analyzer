package bank;

/** The same rate for every balance. */
public class FixedInterest implements InterestRule {

    private final int percent;

    public FixedInterest(int percent) {
        this.percent = percent;
    }

    @Override
    public long yearlyInterest(long balance) {
        return balance * percent / 100;
    }
}
