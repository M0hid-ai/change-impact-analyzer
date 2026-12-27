package library;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All titles, by ISBN. */
public final class Catalog {

    private final Map<Isbn, Book> books = new LinkedHashMap<>();

    public void add(Book book) {
        if (books.putIfAbsent(book.isbn(), book) != null) {
            throw new LibraryException("Already in catalog: " + book.title());
        }
    }

    public Book find(Isbn isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new LibraryException("Not in catalog: " + isbn.formatted());
        }
        return book;
    }

    public Collection<Book> all() {
        return List.copyOf(books.values());
    }
}
