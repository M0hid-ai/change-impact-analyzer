package shop;

/** The customer pays the driver, so the shop only notes what is owed. */
public class CashOnDelivery implements PaymentMethod {

    private Price owed = Price.ZERO;

    @Override
    public void pay(Price amount) {
        owed = owed.plus(amount);
    }

    public Price owed() {
        return owed;
    }
}
