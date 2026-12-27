package library;

/** A title the library owns. */
public final class Book {

    private final Isbn isbn;
    private final String title;
    private final String author;

    public Book(Isbn isbn, String title, String author) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
    }

    public Isbn isbn() {
        return isbn;
    }

    public String title() {
        return title;
    }

    public String author() {
        return author;
    }

    public String describe() {
        return title + " by " + author;
    }
}
