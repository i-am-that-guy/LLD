package prep.parkinglot;

import prep.parkinglot.model.*;
import prep.parkinglot.pricing.PricingStrategy;

import java.time.Clock;
import java.util.*;

public class ParkingLot {
    private final Map<VehicleType, List<VehicleType>> slotPreferences = new EnumMap<>(VehicleType.class);
    private final Map<VehicleType, PricingStrategy> pricingStrategies = new EnumMap<>(VehicleType.class);
    private final Map<Long, Ticket> activeTickets = new HashMap<>();
    private long nextTicketId = 1;
    private final Clock clock;
    private final List<Floor> floors;

    public ParkingLot(List<Floor> floors,  Clock clock, Map<VehicleType, PricingStrategy> pricingStrategies, Map<VehicleType, List<VehicleType>> slotPreferences) {
        this.floors = floors.stream().sorted(Comparator.comparingInt(Floor::getFloorNumber)).toList();
        this.clock = clock;
        this.pricingStrategies.putAll(pricingStrategies);
        for(VehicleType vehicleType : VehicleType.values()) {
            List<VehicleType> preferences = slotPreferences.getOrDefault(vehicleType, List.of(vehicleType));
            this.slotPreferences.put(vehicleType, List.copyOf(preferences));
        }
    }

    public synchronized Optional<Ticket> park(Vehicle vehicle) {
        for (VehicleType preferredType : slotPreferences.get(vehicle.type())) {
            for (Floor floor : floors) {
                Optional<Slot> availableSlot = floor.getAvailableSlot(preferredType);
                if (availableSlot.isEmpty()) {
                    continue;
                }
                if (pricingStrategies.get(vehicle.type()) == null) {
                    throw new IllegalStateException("Pricing strategy not configured for " + vehicle.type());
                }
                Slot slot = availableSlot.get();
                slot.park(vehicle);
                Ticket ticket = new Ticket(nextTicketId++, clock.instant(), vehicle, floor.getFloorNumber(), slot.getSlotNumber());
                activeTickets.put(ticket.id(), ticket);
                return Optional.of(ticket);
            }
        }
        return Optional.empty();
    }
    public synchronized long unpark(long ticketId) {
        Ticket ticket = activeTickets.get(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("ticket id not found");
        }
        PricingStrategy pricingStrategy = pricingStrategies.get(ticket.vehicle().type());
        long feesInPaise = pricingStrategy.calculateFee(ticket.entryTime(), clock.instant());
        Floor floor = floors.get(ticket.floorNumber() - 1);
        floor.unpark(ticket.slotNumber());
        activeTickets.remove(ticket.id());
        return feesInPaise;

    }
    public synchronized Map<Integer, Map<VehicleType, Integer>> display() {
        Map<Integer, Map<VehicleType, Integer>> availabilityData = new LinkedHashMap<>();

        for (Floor floor : floors) {
            Map<VehicleType, Integer> floorData = new EnumMap<>(VehicleType.class);
            for (VehicleType vehicleType : VehicleType.values()) {
                floorData.put(vehicleType, floor.getAvailableSlotCount(vehicleType));
            }
            availabilityData.put(floor.getFloorNumber(), floorData);
        }
        return availabilityData;
    }


}
