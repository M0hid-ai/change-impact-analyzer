package shop;

/** Turns a cart into an order. */
public class Checkout {

    private final Stock stock;
    private final TaxRule tax;
    private int nextNumber = 1;

    public Checkout(Stock stock, TaxRule tax) {
        this.stock = stock;
        this.tax = tax;
    }

    public Price total(Cart cart) {
        Price subtotal = cart.subtotal();
        return subtotal.plus(tax.taxOn(subtotal));
    }

    public Order placeOrder(Cart cart, PaymentMethod payment) {
        Price total = total(cart);
        cart.lines().forEach(stock::take);
        payment.pay(total);
        return new Order(nextNumber++, total);
    }
}
