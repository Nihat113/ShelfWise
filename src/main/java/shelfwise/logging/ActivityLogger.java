package shelfwise.logging;

import shelfwise.model.LogEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Consumer;

/** Sends log entries to memory and appends them to a human-readable file. */
public class ActivityLogger implements Consumer<LogEntry> {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final EventLog<LogEntry> history;
    private final Path file;

    public ActivityLogger(EventLog<LogEntry> history, Path file) {
        this.history = Objects.requireNonNull(history, "History is required");
        this.file = Objects.requireNonNull(file, "Log file path is required");
    }

    @Override
    public synchronized void accept(LogEntry entry) {
        Objects.requireNonNull(entry, "Log entry cannot be null");
        history.add(entry);
        String line = FORMAT.format(entry.time()) + " | " + entry.level()
                + " | " + entry.message() + System.lineSeparator();
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Could not write activity log: " + e.getMessage());
        }
    }
}
