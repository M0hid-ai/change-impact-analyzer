package impact;

import impact.model.ProjectModel;
import impact.parser.ProjectParseException;
import impact.parser.ProjectParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Writes small Java projects to a temporary folder so that tests can analyse real source code. */
public final class ProjectFixture {

    private final Path root;

    public ProjectFixture(Path root) {
        this.root = root;
    }

    public ProjectFixture file(String relativePath, String source) {
        try {
            Path file = root.resolve(relativePath);
            Files.createDirectories(file.getParent());
            Files.writeString(file, source);
            return this;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Path root() {
        return root;
    }

    public ProjectModel parse() {
        try {
            return new ProjectParser().parse(root);
        } catch (ProjectParseException e) {
            throw new AssertionError(e);
        }
    }

    /** Price is used by Cart, Cart by Shop. Label is used by nobody. */
    public static ProjectFixture shop(Path root) {
        return new ProjectFixture(root)
                .file("shop/Price.java", """
                        package shop;
                        public class Price {
                            private final int cents;
                            public Price(int cents) { this.cents = cents; }
                            public int cents() { return cents; }
                            public String currency() { return "EUR"; }
                        }
                        """)
                .file("shop/Cart.java", """
                        package shop;
                        public class Cart {
                            private int total;
                            public void add(Price price) { total += price.cents(); }
                            public int total() { return total; }
                            public String note(Price price) { return price.currency(); }
                        }
                        """)
                .file("shop/Shop.java", """
                        package shop;
                        public class Shop {
                            private final Cart cart = new Cart();
                            public int checkout() { return cart.total(); }
                            public int buy(int cents) { cart.add(new Price(cents)); return cart.total(); }
                        }
                        """)
                .file("shop/Label.java", """
                        package shop;
                        public class Label {
                            public String text() { return "label"; }
                        }
                        """);
    }
}
