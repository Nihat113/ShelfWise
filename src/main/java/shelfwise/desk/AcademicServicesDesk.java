package shelfwise.desk;

import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

public class AcademicServicesDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return request.getType() == RequestType.READING_PACK;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory) {
        inventory.removeCopies(request.getRequiredCopies());
        inventory.addIncome(request.getFee());
    }
}

