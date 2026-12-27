package shop;

/** A way to pay. */
public interface PaymentMethod {

    void pay(Price amount);
}
