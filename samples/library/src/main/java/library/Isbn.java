package library;

/** A valid 13-digit ISBN. */
public record Isbn(String digits) {

    public Isbn {
        digits = digits.replace("-", "");
        if (!isValid(digits)) {
            throw new LibraryException("Invalid ISBN: " + digits);
        }
    }

    static boolean isValid(String digits) {
        if (!digits.matches("\\d{13}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            int digit = digits.charAt(i) - '0';
            sum += i % 2 == 0 ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }

    public String formatted() {
        return digits.substring(0, 3) + "-" + digits.substring(3);
    }
}
