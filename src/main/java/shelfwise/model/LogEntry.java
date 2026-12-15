package shelfwise.model;

import java.time.LocalDateTime;

public record LogEntry(LocalDateTime time, String level, String message) {}

