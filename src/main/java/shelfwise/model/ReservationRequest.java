package shelfwise.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class ReservationRequest extends LibraryRequest {
    private static final BigDecimal FEE = new BigDecimal("1.00");

    private final Book book;

    public ReservationRequest(String id, Member member, LocalDateTime createdAt,
                              Book book) {
        super(id, member, createdAt);
        this.book = book;
    }

    public Book getBook() {
        return book;
    }
    @Override
    public RequestType getType(){
        return RequestType.RESERVATION;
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