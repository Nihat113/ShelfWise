package shelfwise;

import shelfwise.desk.AcademicServicesDesk;
import shelfwise.desk.CirculationDesk;
import shelfwise.desk.IDesk;
import shelfwise.desk.ReservationDesk;
import shelfwise.io.LibraryStateRepository;
import shelfwise.logging.ActivityLogger;
import shelfwise.logging.EventLog;
import shelfwise.model.Book;
import shelfwise.model.Genre;
import shelfwise.model.LogEntry;
import shelfwise.service.InventoryManager;
import shelfwise.service.LibraryEngine;
import shelfwise.service.RequestGenerator;
import shelfwise.service.RequestQueue;
import shelfwise.ui.ConsoleMenu;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/** Starts the ShelfWise library simulation. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        List<Book> catalog = defaultCatalog();
        InventoryManager inventory = new InventoryManager(catalog, 3, new BigDecimal("312.50"));
        RequestQueue queue = new RequestQueue();
        LibraryStateRepository repository = new LibraryStateRepository();

        if (args.length > 0) {
            Path saveFile = Path.of(args[0]);
            try {
                repository.load(saveFile, inventory, queue, catalog);
                System.out.println("Loaded saved library state from " + saveFile);
            } catch (Exception e) {
                System.out.println("Could not load '" + saveFile + "'; starting with default state: " + e.getMessage());
            }
        }

        EventLog<LogEntry> history = new EventLog<>();
        ActivityLogger logger = new ActivityLogger(history, Path.of("data", "activity.log"));
        List<IDesk> desks = List.of(new CirculationDesk(), new ReservationDesk(), new AcademicServicesDesk());
        LibraryEngine engine = new LibraryEngine(queue, inventory, desks, logger);
        RequestGenerator generator = new RequestGenerator(queue, catalog,
                RequestGenerator.defaultMembers(), logger);
        logger.accept(new LogEntry(java.time.LocalDateTime.now(), shelfwise.model.LogLevel.INFO,
                "ShelfWise simulation started."));

        try (Scanner input = new Scanner(System.in)) {
            generator.start();
            try {
                new ConsoleMenu(engine, queue, generator, catalog, history, repository, input).run();
            } finally {
                generator.stop();
            }
        }
    }

    private static List<Book> defaultCatalog() {
        return List.of(
                new Book("9780134685991", "Effective Java", "Joshua Bloch", Genre.PROGRAMMING, new BigDecimal("45.00")),
                new Book("9780132350884", "Clean Code", "Robert C. Martin", Genre.PROGRAMMING, new BigDecimal("38.00")),
                new Book("9781492056355", "Learning Java", "Marc Loy", Genre.PROGRAMMING, new BigDecimal("42.00")),
                new Book("9780135957059", "The Pragmatic Programmer", "David Thomas", Genre.PROGRAMMING, new BigDecimal("40.00")),
                new Book("9780306406157", "A Brief History of Time", "Stephen Hawking", Genre.SCIENCE, new BigDecimal("25.00")),
                new Book("9780062316097", "Sapiens", "Yuval Noah Harari", Genre.HISTORY, new BigDecimal("30.00"))
        );
    }
}
