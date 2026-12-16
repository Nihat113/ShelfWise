package shelfwise.service;

import shelfwise.model.Book;
import shelfwise.model.BorrowRequest;
import shelfwise.model.CourseReadingPackRequest;
import shelfwise.model.LibraryRequest;
import shelfwise.model.LogEntry;
import shelfwise.model.LogLevel;
import shelfwise.model.Member;
import shelfwise.model.RequestType;
import shelfwise.model.ReservationRequest;
import shelfwise.model.ReturnRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class RequestGenerator implements Runnable {
    private final RequestQueue queue;
    private final List<Book> catalog;
    private final List<Member> members;
    private final Consumer<LogEntry> log;
    private final int minDelayMs;
    private final int maxDelayMs;
    private final Random random = new Random();
    private volatile boolean running = true;
    private Thread thread;

    public RequestGenerator(RequestQueue queue, List<Book> catalog,
                            List<Member> members, Consumer<LogEntry> log) {
        this(queue, catalog, members, log, 3000, 5000);
    }

    public RequestGenerator(RequestQueue queue, List<Book> catalog, List<Member> members,
                            Consumer<LogEntry> log, int minDelayMs, int maxDelayMs) {
        if (catalog.size() < 3 || members.isEmpty() || minDelayMs > maxDelayMs) {
            throw new IllegalArgumentException("Generator needs 3+ books, 1+ member and a valid delay range");
        }
        this.queue = queue;
        this.catalog = List.copyOf(catalog);
        this.members = List.copyOf(members);
        this.log = log;
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
    }

    public static List<Member> defaultMembers() {
        String[] names = {"Aysel M.", "Nigar A.", "Murad K.", "Leyla H.",
                "Samir R.", "Aydin T.", "Nurane S.", "Kamran B."};
        List<Member> members = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            members.add(new Member(String.format("M-%03d", i + 1), names[i]));
        }
        return members;
    }

    public void start() {
        thread = new Thread(this, "request-generator");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
            try {
                thread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(minDelayMs + random.nextInt(maxDelayMs - minDelayMs + 1));
            } catch (InterruptedException e) {
                break;
            }
            if (!running) {
                break;
            }
            generateOne();
        }
    }

    private void generateOne() {
        Member member = members.get(random.nextInt(members.size()));
        LocalDateTime now = LocalDateTime.now();
        String id = queue.nextRequestId();
        RequestType type = RequestType.values()[random.nextInt(RequestType.values().length)];

        List<Book> books = (type == RequestType.READING_PACK)
                ? randomBooks(2 + random.nextInt(2))
                : List.of(randomBook());

        LibraryRequest request = switch (type) {
            case BORROW -> new BorrowRequest(id, member, now, books.get(0));
            case RETURN -> new ReturnRequest(id, member, now, books.get(0), random.nextInt(6));
            case RESERVATION -> new ReservationRequest(id, member, now, books.get(0));
            case READING_PACK -> new CourseReadingPackRequest(id, member, now, books);
        };

        queue.add(request);

        String titles = books.stream()
                .map(b -> "'" + b.title() + "'")
                .collect(Collectors.joining(", "));
        log.accept(new LogEntry(now, LogLevel.INFO,
                "New Request: " + type + " " + titles + " (" + member.name() + ") #" + id));
    }

    private Book randomBook() {
        return catalog.get(random.nextInt(catalog.size()));
    }

    private List<Book> randomBooks(int count) {
        List<Book> shuffled = new ArrayList<>(catalog);
        Collections.shuffle(shuffled, random);
        return new ArrayList<>(shuffled.subList(0, count));
    }
}
