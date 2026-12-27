package shop;

/** Works out sales tax. */
public class TaxRule {

    private final int percent;

    public TaxRule(int percent) {
        this.percent = percent;
    }

    public Price taxOn(Price amount) {
        return amount.percent(percent);
    }
}
