package library;

/** Lets members wait for a book and tells them when it is back. */
public final class ReservationService {

    private final CopyTracker copies;
    private final ReservationQueue queue;
    private final Notifier notifier;

    public ReservationService(CopyTracker copies, ReservationQueue queue, Notifier notifier) {
        this.copies = copies;
        this.queue = queue;
        this.notifier = notifier;
    }

    public int reserve(Member member, Book book) {
        if (copies.available(book.isbn()) > 0) {
            throw new LibraryException("A copy is on the shelf");
        }
        return queue.join(book.isbn(), member);
    }

    public void bookReturned(Book book) {
        queue.next(book.isbn())
                .ifPresent(member -> notifier.send(member, book.describe() + " is ready for you"));
    }
}
