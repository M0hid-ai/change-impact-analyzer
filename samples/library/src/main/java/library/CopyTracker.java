package library;

import java.util.HashMap;
import java.util.Map;

/** Counts the copies of each title that are on the shelf. */
public final class CopyTracker {

    private final Map<Isbn, Integer> onShelf = new HashMap<>();

    public void addCopies(Isbn isbn, int count) {
        if (count < 1) {
            throw new LibraryException("At least one copy is needed");
        }
        onShelf.merge(isbn, count, Integer::sum);
    }

    public int available(Isbn isbn) {
        return onShelf.getOrDefault(isbn, 0);
    }

    public void take(Isbn isbn) {
        if (available(isbn) == 0) {
            throw new LibraryException("No copy on the shelf");
        }
        onShelf.merge(isbn, -1, Integer::sum);
    }

    public void putBack(Isbn isbn) {
        onShelf.merge(isbn, 1, Integer::sum);
    }
}
