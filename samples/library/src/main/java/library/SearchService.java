package library;

import java.util.List;
import java.util.Locale;

/** Finds books by part of the title or author. */
public final class SearchService {

    private final Catalog catalog;

    public SearchService(Catalog catalog) {
        this.catalog = catalog;
    }

    public List<Book> search(String text) {
        String wanted = normalize(text);
        return catalog.all().stream()
                .filter(book -> normalize(book.title()).contains(wanted) || normalize(book.author()).contains(wanted))
                .toList();
    }

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
