package shop;

/** Buys two things and prints the receipt. */
public final class ShopApp {

    public static void main(String[] args) {
        Product mug = new Product("M1", "Mug", new Price(850));
        Product lamp = new Product("L1", "Lamp", new Price(2400));
        Stock stock = new Stock();
        stock.add(mug, 10);
        stock.add(lamp, 2);
        Cart cart = new Cart();
        cart.add(mug, 2);
        cart.add(lamp, 1);
        Checkout checkout = new Checkout(stock, new TaxRule(10));
        Order order = checkout.placeOrder(cart, new GiftCard(new Price(10000)));
        System.out.println(new Receipt().print(order));
    }
}
