package shop;

/** Pays from a balance that was bought in advance. */
public class GiftCard implements PaymentMethod {

    private long balance;

    public GiftCard(Price value) {
        this.balance = value.cents();
    }

    @Override
    public void pay(Price amount) {
        if (amount.cents() > balance) {
            throw new IllegalStateException("The gift card does not cover " + amount.display() + ".");
        }
        balance -= amount.cents();
    }
}
