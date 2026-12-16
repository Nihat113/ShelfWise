package shelfwise.model;

import java.time.LocalDateTime;

public record LogEntry(LocalDateTime time, LogLevel level, String message) {
}
