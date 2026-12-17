package shelfwise.io;

import shelfwise.model.Book;
import shelfwise.model.BorrowRequest;
import shelfwise.model.CourseReadingPackRequest;
import shelfwise.model.LibraryRequest;
import shelfwise.model.Member;
import shelfwise.model.RequestType;
import shelfwise.model.ReservationRequest;
import shelfwise.model.ReturnRequest;
import shelfwise.service.InventoryManager;
import shelfwise.service.RequestQueue;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads and writes the complete pending simulation state in a text format. */
public class LibraryStateRepository {
    public void save(Path file, InventoryManager inventory, RequestQueue queue)
            throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("SHELFWISE_STATE_1"); writer.newLine();
            writer.write("BUDGET\t" + inventory.getBudget()); writer.newLine();
            for (Map.Entry<Book, Integer> entry : inventory.getStockSnapshot().entrySet()) {
                writer.write("BOOK\t" + escape(entry.getKey().isbn()) + "\t" + entry.getValue());
                writer.newLine();
            }
            for (LibraryRequest request : queue.snapshot()) {
                writer.write(serialize(request)); writer.newLine();
            }
        }
    }

    public void load(Path file, InventoryManager inventory, RequestQueue queue,
                     List<Book> catalog) throws IOException {
        Map<String, Book> booksByIsbn = new LinkedHashMap<>();
        for (Book book : catalog) booksByIsbn.put(book.isbn(), book);
        BigDecimal budget = null;
        Map<Book, Integer> copies = new LinkedHashMap<>();
        List<LibraryRequest> requests = new ArrayList<>();
        boolean headerSeen = false;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!headerSeen) {
                    if (!line.equals("SHELFWISE_STATE_1")) throw new IOException("Unrecognized save file format.");
                    headerSeen = true;
                    continue;
                }
                if (line.isBlank()) continue;
                String[] fields = line.split("\t", -1);
                try {
                    switch (fields[0]) {
                        case "BUDGET" -> {
                            require(fields, 2);
                            budget = new BigDecimal(fields[1]);
                            if (budget.signum() < 0) throw new IllegalArgumentException("Budget is negative");
                        }
                        case "BOOK" -> {
                            require(fields, 3);
                            Book book = booksByIsbn.get(unescape(fields[1]));
                            if (book == null) throw new IllegalArgumentException("Book is not in the catalog");
                            int count = Integer.parseInt(fields[2]);
                            if (count < 0) throw new IllegalArgumentException("Copy count is negative");
                            copies.put(book, count);
                        }
                        case "REQUEST" -> requests.add(parseRequest(fields, booksByIsbn));
                        default -> throw new IllegalArgumentException("Unknown save-file record: " + fields[0]);
                    }
                } catch (RuntimeException e) {
                    throw new IOException("Invalid save file row: " + line, e);
                }
            }
        }
        if (!headerSeen || budget == null || copies.size() != booksByIsbn.size()) {
            throw new IOException("Save file is incomplete.");
        }
        inventory.restoreState(budget, copies);
        queue.clearAndAddAll(requests);
    }

    private static String serialize(LibraryRequest request) {
        List<String> isbns;
        if (request instanceof ReturnRequest returned) {
            isbns = List.of(returned.getBook().isbn());
        } else if (request instanceof CourseReadingPackRequest pack) {
            isbns = pack.getBooks().stream().map(Book::isbn).toList();
        } else {
            isbns = request.getRequiredCopies().keySet().stream().map(Book::isbn).toList();
        }
        StringBuilder row = new StringBuilder("REQUEST\t").append(request.getType())
                .append('\t').append(escape(request.getId()))
                .append('\t').append(escape(request.getMember().id()))
                .append('\t').append(escape(request.getMember().name()))
                .append('\t').append(request.getCreatedAt())
                .append('\t').append(String.join(",", isbns));
        if (request instanceof ReturnRequest returned) row.append('\t').append(returned.getLateDays());
        return row.toString();
    }

    private static LibraryRequest parseRequest(String[] f, Map<String, Book> books)
            throws IOException {
        if (f.length < 7) throw new IllegalArgumentException("Request record is incomplete");
        RequestType type = RequestType.valueOf(f[1]);
        String id = unescape(f[2]);
        Member member = new Member(unescape(f[3]), unescape(f[4]));
        LocalDateTime created = LocalDateTime.parse(f[5]);
        List<Book> requested = new ArrayList<>();
        for (String isbn : f[6].split(",")) {
            Book book = books.get(isbn);
            if (book == null) throw new IllegalArgumentException("Request references unknown ISBN " + isbn);
            requested.add(book);
        }
        return switch (type) {
            case BORROW -> new BorrowRequest(id, member, created, one(requested));
            case RETURN -> {
                require(f, 8);
                yield new ReturnRequest(id, member, created, one(requested), Integer.parseInt(f[7]));
            }
            case RESERVATION -> new ReservationRequest(id, member, created, one(requested));
            case READING_PACK -> new CourseReadingPackRequest(id, member, created, requested);
        };
    }

    private static Book one(List<Book> books) {
        if (books.size() != 1) throw new IllegalArgumentException("This request must reference exactly one book");
        return books.get(0);
    }

    private static void require(String[] fields, int count) {
        if (fields.length != count) throw new IllegalArgumentException("Wrong number of fields");
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
    }

    private static String unescape(String value) {
        StringBuilder decoded = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                decoded.append(next == 't' ? '\t' : next == 'n' ? '\n' : next);
            } else decoded.append(c);
        }
        return decoded.toString();
    }
}

