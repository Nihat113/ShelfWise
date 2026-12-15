package shelfwise.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class BorrowRequest extends LibraryRequest {
    private static final BigDecimal FEE = new BigDecimal("2.00");

            private final Book book;
    public BorrowRequest(String id, Member member, LocalDateTime createdAt, Book book) {
        super(id, member, createdAt);
        this.book = book;
    }
    public Book getBook() {
        return book;
    }

    @Override
    public RequestType getType() {
        return RequestType.BORROW;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        return Map.of(book, 1);
    }

    @Override
    public BigDecimal getFee() {
        return FEE;
    }

}
