package library;

import java.util.ArrayList;
import java.util.List;

/** Keeps messages in memory instead of sending them. */
public final class MessageLog implements Notifier {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void send(Member member, String message) {
        messages.add(member.name() + ": " + message);
    }

    public List<String> messages() {
        return List.copyOf(messages);
    }
}
