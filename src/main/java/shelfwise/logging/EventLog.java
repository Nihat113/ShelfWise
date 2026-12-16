package shelfwise.logging;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Thread-safe in-memory history for entries such as LogEntry. */
public class EventLog<T> {
    private final List<T> entries = new ArrayList<>();

    public synchronized void add(T item) {
        entries.add(Objects.requireNonNull(item, "Log item cannot be null"));
    }

    public synchronized List<T> last(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Count cannot be negative");
        }
        int start = Math.max(0, entries.size() - count);
        return List.copyOf(entries.subList(start, entries.size()));
    }

    public synchronized List<T> all() {
        return List.copyOf(entries);
    }

    public synchronized int size() {
        return entries.size();
    }
}
