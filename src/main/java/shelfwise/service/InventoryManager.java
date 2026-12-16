package shelfwise.service;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.Book;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class InventoryManager {
    private final Map<Book, Integer> copies = new HashMap<>();
    private BigDecimal budget;

    public InventoryManager(List<Book> catalog, int initialCopiesPerBook, BigDecimal initialBudget) {
        if (initialCopiesPerBook < 0 || initialBudget.signum() < 0) {
            throw new IllegalArgumentException("Initial copies and budget cannot be negative");
        }
        for (Book b : catalog) {
            copies.put(b, initialCopiesPerBook);
        }
        this.budget = money(initialBudget);
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public int getCopies(Book book) {
        return copies.getOrDefault(book, 0);
    }

    public List<Book> getCatalog() {
        return copies.keySet().stream()
                .sorted((a, b) -> a.title().compareToIgnoreCase(b.title()))
                .toList();
    }

    public Map<Book, Integer> getStockSnapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(copies));
    }

    public boolean hasCopies(Map<Book, Integer> needed) {
        for (Map.Entry<Book, Integer> e : needed.entrySet()) {
            if (getCopies(e.getKey()) < e.getValue()) {
                return false;
            }
        }
        return true;
    }

    private void checkCopies(Map<Book, Integer> needed) throws InsufficientCopiesException {
        for (Map.Entry<Book, Integer> e : needed.entrySet()) {
            int available = getCopies(e.getKey());
            if (available < e.getValue()) {
                throw new InsufficientCopiesException(e.getKey(), e.getValue(), available);
            }
        }
    }

    public void removeCopies(Map<Book, Integer> needed) throws InsufficientCopiesException {
        checkCopies(needed);
        for (Map.Entry<Book, Integer> e : needed.entrySet()) {
            copies.merge(e.getKey(), -e.getValue(), Integer::sum);
        }
    }

    public void addCopies(Map<Book, Integer> returned) {
        for (Map.Entry<Book, Integer> e : returned.entrySet()) {
            if (e.getValue() < 0) {
                throw new IllegalArgumentException("Cannot add a negative number of copies");
            }
            copies.merge(e.getKey(), e.getValue(), Integer::sum);
        }
    }

    public void addCopies(Book book, int quantity) {
        addCopies(Map.of(book, quantity));
    }

    public void addIncome(BigDecimal amount) {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Income cannot be negative");
        }
        budget = money(budget.add(amount));
    }

    public BigDecimal orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (!copies.containsKey(book)) {
            throw new IllegalArgumentException("Book is not in the catalog: " + book.title());
        }
        BigDecimal cost = money(book.price().multiply(BigDecimal.valueOf(quantity)));
        if (budget.compareTo(cost) < 0) {
            throw new InsufficientBudgetException(cost, budget);
        }
        budget = money(budget.subtract(cost));
        copies.merge(book, quantity, Integer::sum);
        return cost;
    }

    public void restoreState(BigDecimal newBudget, Map<Book, Integer> newCopies) {
        if (newBudget.signum() < 0) {
            throw new IllegalArgumentException("Loaded budget is negative");
        }
        for (Integer n : newCopies.values()) {
            if (n == null || n < 0) {
                throw new IllegalArgumentException("Loaded copy count is negative");
            }
        }
        copies.clear();
        copies.putAll(newCopies);
        budget = money(newBudget);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
