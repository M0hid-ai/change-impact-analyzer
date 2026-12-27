package shop;

/** The text printed for the customer. */
public class Receipt {

    public String print(Order order) {
        return "Order " + order.number() + ", total " + order.total().display();
    }
}
