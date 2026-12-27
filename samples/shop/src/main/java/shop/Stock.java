package shop;

import java.util.HashMap;
import java.util.Map;

/** How many of each product are on the shelf. */
public class Stock {

    private final Map<String, Integer> amounts = new HashMap<>();

    public void add(Product product, int count) {
        amounts.merge(product.code(), count, Integer::sum);
    }

    public boolean has(Product product, int count) {
        return amounts.getOrDefault(product.code(), 0) >= count;
    }

    public void take(Product product, int count) {
        if (!has(product, count)) {
            throw new IllegalStateException("Not enough stock of " + product.name() + ".");
        }
        amounts.merge(product.code(), -count, Integer::sum);
    }
}
