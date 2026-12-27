package shop;

/** An amount of money in cents, so that no rounding errors build up. */
public record Price(long cents) {

    public static final Price ZERO = new Price(0);

    public Price {
        if (cents < 0) {
            throw new IllegalArgumentException("A price cannot be negative.");
        }
    }

    public Price plus(Price other) {
        return new Price(cents + other.cents);
    }

    public Price times(int count) {
        return new Price(cents * count);
    }

    public Price percent(int percent) {
        return new Price(cents * percent / 100);
    }

    public String display() {
        return "$%d.%02d".formatted(cents / 100, cents % 100);
    }
}
