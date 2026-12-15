package shelfwise.model;
import java.math.BigDecimal;

public record Book(String isbn,
                   String title,
                   String author,
                   Genre genre,
                   BigDecimal price) {
}
