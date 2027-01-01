package prep.parkinglot.model;

public class Slot {
    private final int slotNumber;
    private final VehicleType type;
    private Vehicle vehicle;

    public Slot(VehicleType type, int slotNumber) {
        this.type = type;
        this.slotNumber = slotNumber;
    }
    public boolean isAvailable() {
        return vehicle == null;
    }
    public void park(Vehicle vehicle){
        if (!isAvailable()) {
            throw new IllegalStateException("slot already occupied");
        }
        this.vehicle = vehicle;
    }
    public void unpark(){
        if (isAvailable()) {
            throw new IllegalStateException("slot already empty");
        }
        this.vehicle = null;
    }
    public int getSlotNumber() {
        return slotNumber;
    }
    public VehicleType getType() {
        return type;
    }
}
