package library;

import java.time.LocalDate;

/** Forgives the first few late days. */
public final class GraceFinePolicy extends DailyFinePolicy {

    private final int graceDays;

    public GraceFinePolicy(long centsPerDay, long maximum, int graceDays) {
        super(centsPerDay, maximum);
        this.graceDays = graceDays;
    }

    @Override
    protected long chargeableDays(Loan loan, LocalDate returned) {
        return Math.max(0, super.chargeableDays(loan, returned) - graceDays);
    }
}
