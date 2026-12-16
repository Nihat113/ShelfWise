package shelfwise.service;

import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class LibraryStatistics {
    private static final int LOW_STOCK_LIMIT = 2;

    private final LibraryEngine engine;

    public LibraryStatistics(LibraryEngine engine) {
        this.engine = engine;
    }

    public String buildReport() {
        List<LibraryRequest> processed = engine.getProcessedRequests();

        BigDecimal income = processed.stream()
                .map(LibraryRequest::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<RequestType, Long> perType = processed.stream()
                .collect(Collectors.groupingBy(LibraryRequest::getType,
                        () -> new TreeMap<>(), Collectors.counting()));

        String mostRequested = processed.stream()
                .flatMap(r -> r.getRequiredCopies().keySet().stream())
                .collect(Collectors.groupingBy(Book::title, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.<String, Long>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .map(e -> e.getKey() + " (requested: " + e.getValue() + ")")
                .orElse("none yet");

        String lowStock = engine.getInventory().getStockSnapshot().entrySet().stream()
                .filter(e -> e.getValue() < LOW_STOCK_LIMIT)
                .map(Map.Entry::getKey)
                .sorted(Comparator.comparing(Book::title, String.CASE_INSENSITIVE_ORDER))
                .map(b -> b.title() + " (" + engine.getInventory().getCopies(b) + ")")
                .collect(Collectors.joining(", "));

        String perTypeText = perType.isEmpty() ? "none yet" : perType.entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining(", "));

        return "Processed requests: " + processed.size() + "\n"
                + "Failed requests: " + engine.getFailedCount() + "\n"
                + "Total income: $" + income + "\n"
                + "Processed per type: " + perTypeText + "\n"
                + "Most requested book: " + mostRequested + "\n"
                + "Books with fewer than " + LOW_STOCK_LIMIT + " copies: "
                + (lowStock.isEmpty() ? "none" : lowStock);
    }
}
