package library;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Members waiting for a title, first come first served. */
public final class ReservationQueue {

    private final Map<Isbn, Deque<Member>> waiting = new HashMap<>();

    public int join(Isbn isbn, Member member) {
        Deque<Member> queue = waiting.computeIfAbsent(isbn, key -> new ArrayDeque<>());
        if (queue.stream().anyMatch(other -> other.id().equals(member.id()))) {
            throw new LibraryException(member.name() + " is already waiting");
        }
        queue.add(member);
        return queue.size();
    }

    public Optional<Member> next(Isbn isbn) {
        Deque<Member> queue = waiting.get(isbn);
        return queue == null ? Optional.empty() : Optional.ofNullable(queue.poll());
    }

    public int length(Isbn isbn) {
        Deque<Member> queue = waiting.get(isbn);
        return queue == null ? 0 : queue.size();
    }
}
