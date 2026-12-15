package shelfwise.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public abstract class LibraryRequest {
    private final String id;
    private final Member member;
    private final LocalDateTime createdAt;

    protected LibraryRequest(String id, Member member, LocalDateTime createdAt) {
        this.id = id;
        this.member = member;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public abstract RequestType getType();

    public abstract Map<Book, Integer> getRequiredCopies();

    public abstract BigDecimal getFee();
}