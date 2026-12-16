package shelfwise.desk;

import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

public class AcademicServicesDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return request.getType() == RequestType.READING_PACK;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException {
        inventory.removeCopies(request.getRequiredCopies());
        inventory.addIncome(request.getFee());
    }
}
