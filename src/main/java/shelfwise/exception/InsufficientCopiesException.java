package shelfwise.exception;

import shelfwise.model.Book;

public class InsufficientCopiesException extends Exception {
    private final Book book;
    private final int requested;
    private final int available;

    public InsufficientCopiesException(Book book, int requested, int available) {
        super("Not enough copies of '" + book.title() + "': requested "
                + requested + ", available " + available);
        this.book = book;
        this.requested = requested;
        this.available = available;
    }

    public Book getBook() {
        return book;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
}
