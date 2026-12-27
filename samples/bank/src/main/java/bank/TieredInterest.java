package bank;

/** A better rate for the part of the balance above a limit. */
public class TieredInterest implements InterestRule {

    private static final long LIMIT = 1_000_000;

    @Override
    public long yearlyInterest(long balance) {
        long normal = Math.min(balance, LIMIT);
        long extra = Math.max(0, balance - LIMIT);
        return normal * 2 / 100 + extra * 4 / 100;
    }
}
