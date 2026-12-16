package shelfwise.service;

import shelfwise.model.LibraryRequest;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class RequestQueue {
    private final Queue<LibraryRequest> queue = new LinkedList<>();
    private int nextId = 1;

    public synchronized void add(LibraryRequest request) {
        queue.offer(request);
    }

    public synchronized LibraryRequest poll() {
        return queue.poll();
    }

    public synchronized int size() {
        return queue.size();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized List<LibraryRequest> snapshot() {
        return new ArrayList<>(queue);
    }

    public synchronized String nextRequestId() {
        return String.format("R-%04d", nextId++);
    }

    public synchronized void clearAndAddAll(List<LibraryRequest> requests) {
        queue.clear();
        for (LibraryRequest request : requests) {
            queue.offer(request);
            nextId = Math.max(nextId, numberOf(request.getId()) + 1);
        }
    }

    private static int numberOf(String id) {
        try {
            return Integer.parseInt(id.substring(id.indexOf('-') + 1));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return 0;
        }
    }
}
