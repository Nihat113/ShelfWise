package shelfwise.ui;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.io.LibraryStateRepository;
import shelfwise.logging.EventLog;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.LogEntry;
import shelfwise.service.InventoryManager;
import shelfwise.service.LibraryEngine;
import shelfwise.service.LibraryStatistics;
import shelfwise.service.RequestGenerator;
import shelfwise.service.RequestQueue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Console controls for the ShelfWise simulation. */
public class ConsoleMenu {
    private static final Path DEFAULT_SAVE = Path.of("data", "library_save.txt");
    private final LibraryEngine engine;
    private final RequestQueue queue;
    private final RequestGenerator generator;
    private final List<Book> catalog;
    private final EventLog<LogEntry> log;
    private final LibraryStateRepository repository;
    private final Scanner input;
    private final LibraryStatistics statistics;

    public ConsoleMenu(LibraryEngine engine, RequestQueue queue, RequestGenerator generator,
                       List<Book> catalog, EventLog<LogEntry> log,
                       LibraryStateRepository repository, Scanner input) {
        this.engine = engine; this.queue = queue; this.generator = generator;
        this.catalog = List.copyOf(catalog); this.log = log;
        this.repository = repository; this.input = input;
        this.statistics = new LibraryStatistics(engine);
    }

    public void run() {
        boolean done = false;
        while (!done) {
            showHeader();
            System.out.println("1. View Pending Requests\n2. Process Next Request\n3. View Inventory & Budget"
                    + "\n4. Order New Copies\n5. View Activity Log\n6. Library Statistics"
                    + "\n7. Save State\n8. Load State\n9. Exit");
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> showQueue();
                case 2 -> processNext();
                case 3 -> showInventory();
                case 4 -> orderCopies();
                case 5 -> showLog();
                case 6 -> System.out.println(statistics.buildReport());
                case 7 -> save();
                case 8 -> load();
                case 9 -> done = true;
                default -> System.out.println("Please choose a number from 1 to 9.");
            }
            if (!done) pause();
        }
        generator.stop();
        System.out.println("Request generator stopped. Goodbye.");
    }

    private void showHeader() {
        System.out.printf("%n========== SHELFWISE CITY LIBRARY ==========%nPending: %d | Budget: $%s | Processed: %d | Failed: %d%n",
                queue.size(), engine.getInventory().getBudget(), engine.getProcessedCount(), engine.getFailedCount());
    }

    private void showQueue() {
        List<LibraryRequest> pending = queue.snapshot();
        if (pending.isEmpty()) { System.out.println("No pending requests."); return; }
        pending.forEach(r -> System.out.printf("%s %s | %s (%s) | %s%n", r.getId(), r.getType(),
                r.getMember().name(), r.getMember().id(), r.getRequiredCopies().keySet().stream()
                        .map(Book::title).toList()));
    }

    private void processNext() {
        LibraryEngine.Result result = engine.processNext();
        System.out.println((result.success() ? "[OK] " : "[INFO] ") + result.message());
    }

    private void showInventory() {
        System.out.println("Budget: $" + engine.getInventory().getBudget());
        engine.getInventory().getCatalog().forEach(book -> System.out.printf("%s — %d copies | $%s each%n",
                book.title(), engine.getInventory().getCopies(book), book.price()));
    }

    private void orderCopies() {
        for (int i = 0; i < catalog.size(); i++) System.out.printf("%d. %s ($%s each)%n",
                i + 1, catalog.get(i).title(), catalog.get(i).price());
        int index = readInt("Book number (0 to cancel): ");
        if (index == 0) return;
        if (index < 1 || index > catalog.size()) { System.out.println("Invalid book number."); return; }
        int quantity = readInt("Quantity: ");
        if (quantity <= 0) { System.out.println("Quantity must be positive."); return; }
        try {
            System.out.println("Ordered for $" + engine.restock(catalog.get(index - 1), quantity));
        } catch (InsufficientBudgetException | IllegalArgumentException e) {
            System.out.println("Could not complete order: " + e.getMessage());
        }
    }

    private void showLog() {
        List<LogEntry> entries = log.last(10);
        if (entries.isEmpty()) { System.out.println("No activity recorded yet."); return; }
        entries.forEach(entry -> System.out.printf("%s | %s | %s%n", entry.time(), entry.level(), entry.message()));
    }

    private void save() {
        try { repository.save(DEFAULT_SAVE, engine.getInventory(), queue); System.out.println("Saved to " + DEFAULT_SAVE); }
        catch (IOException e) { System.out.println("Could not save state: " + e.getMessage()); }
    }

    private void load() {
        try {
            repository.load(DEFAULT_SAVE, engine.getInventory(), queue, catalog);
            System.out.println("Loaded state from " + DEFAULT_SAVE);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not load state; current state was kept: " + e.getMessage());
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try { return Integer.parseInt(line); }
            catch (NumberFormatException e) { System.out.println("Enter a whole number."); }
        }
    }

    private void pause() {
        System.out.print("Press Enter to continue...");
        input.nextLine();
    }
}
