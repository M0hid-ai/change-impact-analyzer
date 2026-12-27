package library;

/** Sends a message to a member. */
public interface Notifier {

    void send(Member member, String message);
}
