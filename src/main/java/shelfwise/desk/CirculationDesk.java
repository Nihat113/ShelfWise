package shelfwise.desk;

import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.model.ReturnRequest;
import shelfwise.service.InventoryManager;


public class CirculationDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        RequestType type = request.getType();
        return type == RequestType.BORROW || type == RequestType.RETURN;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory) {
        if (request instanceof ReturnRequest returnRequest) {
            inventory.addCopies(returnRequest.getBook(), 1);
        } else {
            inventory.removeCopies(request.getRequiredCopies());
        }

        inventory.addIncome(request.getFee());
    }
}
