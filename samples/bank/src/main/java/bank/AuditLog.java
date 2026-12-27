package bank;

import java.util.ArrayList;
import java.util.List;

/** Remembers what happened. */
public class AuditLog {

    private final List<String> entries = new ArrayList<>();

    public void record(String entry) {
        entries.add(entry);
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
