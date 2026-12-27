package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/** The products a customer wants to buy. */
public class Cart {

    private final Map<Product, Integer> lines = new LinkedHashMap<>();

    public void add(Product product, int count) {
        lines.merge(product, count, Integer::sum);
    }

    public Map<Product, Integer> lines() {
        return Map.copyOf(lines);
    }

    public Price subtotal() {
        Price sum = Price.ZERO;
        for (var line : lines.entrySet()) {
            sum = sum.plus(line.getKey().price().times(line.getValue()));
        }
        return sum;
    }
}
