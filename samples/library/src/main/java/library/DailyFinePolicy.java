package library;

import java.time.LocalDate;

/** Charges a fixed amount for every late day, up to a maximum. */
public class DailyFinePolicy implements FinePolicy {

    private final long centsPerDay;
    private final long maximum;

    public DailyFinePolicy(long centsPerDay, long maximum) {
        this.centsPerDay = centsPerDay;
        this.maximum = maximum;
    }

    @Override
    public long fineFor(Loan loan, LocalDate returned) {
        return Math.min(maximum(), chargeableDays(loan, returned) * centsPerDay);
    }

    protected long chargeableDays(Loan loan, LocalDate returned) {
        return loan.daysLate(returned);
    }

    public long maximum() {
        return maximum;
    }
}
