package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CourseReadingPackRequest extends LibraryRequest {
    private static final BigDecimal FEE = new BigDecimal("3.00");

    private final List<Book> books;

    public CourseReadingPackRequest(String id, Member member,
                                    LocalDateTime createdAt, List<Book> books) {
        super(id, member, createdAt);
        this.books = List.copyOf(books);

        if (this.books.size() < 2 || this.books.size() > 3) {
            throw new IllegalArgumentException("A reading pack needs 2 or 3 books.");
        }

        long distinctIsbns = this.books.stream()
                .map(Book::isbn)
                .distinct()
                .count();

        if (distinctIsbns != this.books.size()) {
            throw new IllegalArgumentException("Books in a reading pack must be different.");
        }
    }

    public List<Book> getBooks() {
        return books;
    }

    @Override
    public RequestType getType() {
        return RequestType.READING_PACK;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        Map<Book, Integer> requiredCopies = new HashMap<>();
        for (Book book : books) {
            requiredCopies.put(book, 1);
        }
        return requiredCopies;
    }

    @Override
    public BigDecimal getFee() {
        return FEE;
    }
}
