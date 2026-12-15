package shelfwise.desk;

import shelfwise.model.LibraryRequest;
import shelfwise.service.InventoryManager;

public interface IDesk {
    boolean canHandle(LibraryRequest request);

    void handle(LibraryRequest request, InventoryManager inventory);
}
