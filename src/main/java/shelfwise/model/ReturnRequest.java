package shelfwise.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class ReturnRequest extends LibraryRequest {
    private static final BigDecimal DAILY_FINE = new BigDecimal("0.50");

    private final Book book;
    private final int lateDays;

    public ReturnRequest(String id, Member member, LocalDateTime createdAt,
                         Book book, int lateDays) {
        super(id, member, createdAt);
        if (lateDays < 0) {
            throw new IllegalArgumentException("Late days cannot be negative.");
        }
        this.book = book;
        this.lateDays = lateDays;
    }

    public Book getBook() {
        return book;
    }

    public int getLateDays() {
        return lateDays;
    }
    @Override
    public RequestType getType(){
        return RequestType.RETURN;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        return Map.of();
    }

    @Override
    public BigDecimal getFee() {
        return DAILY_FINE.multiply(BigDecimal.valueOf(lateDays));
    }
}

