package shelfwise.exception;

import java.math.BigDecimal;

public class InsufficientBudgetException extends Exception {
    private final BigDecimal required;
    private final BigDecimal available;

    public InsufficientBudgetException(BigDecimal required, BigDecimal available) {
        super("Not enough budget: need $" + required + ", available $" + available);
        this.required = required;
        this.available = available;
    }

    public BigDecimal getRequired() {
        return required;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
