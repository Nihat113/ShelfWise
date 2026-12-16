package shelfwise.service;

import shelfwise.desk.IDesk;
import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.LogEntry;
import shelfwise.model.LogLevel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class LibraryEngine {
    public record Result(boolean success, String message) {
    }

    private final RequestQueue queue;
    private final InventoryManager inventory;
    private final List<IDesk> desks;
    private final Consumer<LogEntry> log;
    private final List<LibraryRequest> processed = new ArrayList<>();
    private int failedCount = 0;

    public LibraryEngine(RequestQueue queue, InventoryManager inventory,
                         List<IDesk> desks, Consumer<LogEntry> log) {
        this.queue = queue;
        this.inventory = inventory;
        this.desks = List.copyOf(desks);
        this.log = log;
    }

    public RequestQueue getQueue() {
        return queue;
    }

    public InventoryManager getInventory() {
        return inventory;
    }

    public int getProcessedCount() {
        return processed.size();
    }

    public int getFailedCount() {
        return failedCount;
    }

    public List<LibraryRequest> getProcessedRequests() {
        return Collections.unmodifiableList(new ArrayList<>(processed));
    }

    public Result processNext() {
        LibraryRequest request = queue.poll();
        if (request == null) {
            return new Result(false, "There are no pending requests.");
        }

        IDesk desk = findDesk(request);
        if (desk == null) {
            return fail(request, "no desk can handle " + request.getType());
        }

        try {
            desk.handle(request, inventory);
        } catch (InsufficientCopiesException e) {
            return fail(request, e.getMessage());
        }

        processed.add(request);
        String message = request.getClass().getSimpleName() + " #" + request.getId()
                + " (" + request.getMember().name() + ") handled by "
                + desk.getClass().getSimpleName() + ". Budget +$" + request.getFee();
        record(LogLevel.INFO, message);
        return new Result(true, message);
    }

    public BigDecimal restock(Book book, int quantity) throws InsufficientBudgetException {
        BigDecimal cost;
        try {
            cost = inventory.orderCopies(book, quantity);
        } catch (InsufficientBudgetException e) {
            record(LogLevel.ERROR, "Cannot order " + quantity + " copies of '"
                    + book.title() + "' - " + e.getMessage());
            throw e;
        }
        record(LogLevel.INFO, "Ordered " + quantity + " copies of '"
                + book.title() + "' for $" + cost);
        return cost;
    }

    private IDesk findDesk(LibraryRequest request) {
        for (IDesk desk : desks) {
            if (desk.canHandle(request)) {
                return desk;
            }
        }
        return null;
    }

    private Result fail(LibraryRequest request, String reason) {
        failedCount++;
        String message = "Cannot process #" + request.getId() + " - " + reason;
        record(LogLevel.ERROR, message);
        return new Result(false, message);
    }

    private void record(LogLevel level, String message) {
        log.accept(new LogEntry(LocalDateTime.now(), level, message));
    }
}
