package prep.parkinglot.model;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class Floor {
    private final int floorNumber;

    private final List<Slot> slots;

    public Floor(int floorNumber, List<Slot> slots) {
        this.floorNumber = floorNumber;
        this.slots = slots.stream().sorted(Comparator.comparingInt(Slot::getSlotNumber)).toList();
    }
    public int getFloorNumber() {
        return floorNumber;
    }
    public Optional<Slot> getAvailableSlot(VehicleType vehicleType) {
        for  (Slot slot : slots) {
            if (slot.isAvailable() && slot.getType() == vehicleType) {
                return Optional.of(slot);
            }
        }
        return Optional.empty();
    }
    public int getAvailableSlotCount(VehicleType vehicleType) {
        int count = 0;
        for (Slot slot : slots) {
            if (slot.isAvailable() &&  slot.getType() == vehicleType) {
                count++;
            }
        }
        return count;
    }
    public void unpark(int slotNumber) {
        if (slotNumber < 1 || slotNumber > slots.size()) {
            throw new IllegalStateException("slot number out of range");
        }
        slots.get(slotNumber - 1).unpark();
    }


}
