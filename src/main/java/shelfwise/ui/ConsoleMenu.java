package shelfwise.ui;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.io.LibraryStateRepository;
import shelfwise.logging.EventLog;
import shelfwise.model.Book;
import shelfwise.model.CourseReadingPackRequest;
import shelfwise.model.LibraryRequest;
import shelfwise.model.LogEntry;
import shelfwise.model.ReturnRequest;
import shelfwise.service.LibraryEngine;
import shelfwise.service.LibraryStatistics;
import shelfwise.service.RequestGenerator;
import shelfwise.service.RequestQueue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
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
        this.engine = engine;
        this.queue = queue;
        this.generator = generator;
        this.catalog = List.copyOf(catalog);
        this.log = log;
        this.repository = repository;
        this.input = input;
        this.statistics = new LibraryStatistics(engine);
    }

    public void run() {
        boolean done = false;
        while (!done) {
            renderMenu();
            int choice = readInt("Select an option");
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
        clearScreen();
        System.out.println(center("ShelfWise has closed. Thank you!", terminalWidth()));
    }

    private void renderMenu() {
        clearScreen();
        int width = Math.min(74, Math.max(40, terminalWidth() - 4));
        int inner = width - 2;
        String[] rows = {
                menuRow("1  Pending requests", "5  Activity log", inner),
                menuRow("2  Process next", "6  Statistics", inner),
                menuRow("3  Inventory & budget", "7  Save state", inner),
                menuRow("4  Order copies", "8  Load state", inner),
                menuRow("9  Exit", "", inner)
        };
        int contentHeight = 11;
        int topPadding = Math.max(0, (terminalHeight() - contentHeight) / 2);
        for (int i = 0; i < topPadding; i++) System.out.println();

        printBottom(width);
        printBoxLine("SHELFWISE CITY LIBRARY", width);
        String status = "Pending " + queue.size() + " | Budget $"
                + engine.getInventory().getBudget() + " | Done "
                + engine.getProcessedCount() + " | Failed " + engine.getFailedCount();
        printBoxLine(status, width);
        printBottom(width);
        for (String row : rows) printBoxLine(row, width);
        printBottom(width);
        System.out.print("\n" + center("Choice (1-9): ", terminalWidth()));
    }
    private String menuRow(String left, String right, int innerWidth) {
        int gap = 2;
        int leftWidth = (innerWidth - gap) / 2;
        int rightWidth = innerWidth - gap - leftWidth;
        String row = String.format("%-" + leftWidth + "s" + " ".repeat(gap)
                + "%-" + rightWidth + "s", left, right);
        return row.length() <= innerWidth ? row : row.substring(0, innerWidth);
    }
    private void printBoxLine(String text, int width) {
        int inner = width - 2;
        String value = text.length() > inner ? text.substring(0, inner) : text;
        int leftPadding = (inner - value.length()) / 2;
        int rightPadding = inner - value.length() - leftPadding;
        String padded = " ".repeat(leftPadding) + value + " ".repeat(rightPadding);
        System.out.println(center("|" + padded + "|", terminalWidth()));
    }

    private void printBottom(int width) {
        System.out.println(center("+" + "-".repeat(width - 2) + "+", terminalWidth()));
    }

    private String center(String text, int totalWidth) {
        int padding = Math.max(0, (totalWidth - text.length()) / 2);
        return " ".repeat(padding) + text;
    }

    private int terminalWidth() {
        return readDimension("COLUMNS", 80, 40, 120);
    }

    private int terminalHeight() {
        return readDimension("LINES", 24, 12, 60);
    }

    private int readDimension(String name, int fallback, int minimum, int maximum) {
        try {
            int value = Integer.parseInt(System.getenv().getOrDefault(name, ""));
            return Math.max(minimum, Math.min(maximum, value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void clearScreen() {
        System.out.print("\u001B[2J\u001B[H");
        System.out.flush();
    }

    private void showQueue() {
        List<LibraryRequest> pending = queue.snapshot();
        if (pending.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }
        for (LibraryRequest request : pending) {
            List<Book> requestedBooks;
            if (request instanceof ReturnRequest returned) {
                requestedBooks = List.of(returned.getBook());
            } else if (request instanceof CourseReadingPackRequest pack) {
                requestedBooks = pack.getBooks();
            } else {
                requestedBooks = List.copyOf(request.getRequiredCopies().keySet());
            }
            String detail = requestedBooks.stream().map(Book::title).collect(java.util.stream.Collectors.joining(", "));
            if (request instanceof ReturnRequest returned) {
                detail += " (" + returned.getLateDays() + " late days)";
            }
            System.out.printf("%s %s | %s (%s) | %s%n", request.getId(), request.getType(),
                    request.getMember().name(), request.getMember().id(), detail);
        }
    }
    private void processNext() {
        LibraryEngine.Result result = engine.processNext();
        System.out.println((result.success() ? "[OK] " : "[INFO] ") + result.message());
    }

    private void showInventory() {
        System.out.println("Budget: $" + engine.getInventory().getBudget());
        engine.getInventory().getCatalog().forEach(book -> System.out.printf("%s - %d copies | $%s each%n",
                book.title(), engine.getInventory().getCopies(book), book.price()));
    }

    private void orderCopies() {
        for (int i = 0; i < catalog.size(); i++) {
            System.out.printf("%d. %s ($%s each)%n", i + 1, catalog.get(i).title(), catalog.get(i).price());
        }
        int index = readInt("Book number (0 to cancel)");
        if (index == 0) return;
        if (index < 1 || index > catalog.size()) {
            System.out.println("Invalid book number.");
            return;
        }
        int quantity = readInt("Quantity");
        if (quantity <= 0) {
            System.out.println("Quantity must be positive.");
            return;
        }
        try {
            System.out.println("Ordered for $" + engine.restock(catalog.get(index - 1), quantity));
        } catch (InsufficientBudgetException | IllegalArgumentException e) {
            System.out.println("Could not complete order: " + e.getMessage());
        }
    }

    private void showLog() {
        List<LogEntry> entries = log.last(10);
        if (entries.isEmpty()) {
            System.out.println("No activity recorded yet.");
            return;
        }
        entries.forEach(entry -> System.out.printf("%s | %s | %s%n", entry.time(), entry.level(), entry.message()));
    }

    private void save() {
        try {
            repository.save(DEFAULT_SAVE, engine.getInventory(), queue);
            System.out.println("Saved to " + DEFAULT_SAVE);
        } catch (IOException e) {
            System.out.println("Could not save state: " + e.getMessage());
        }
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
            System.out.print(prompt + ": ");
            String line = input.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private void pause() {
        System.out.print("Press Enter to return to the menu...");
        input.nextLine();
    }
}

