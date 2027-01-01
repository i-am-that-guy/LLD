package prep.parkinglot.model;

import java.time.Instant;

public record Ticket(long id, Instant entryTime, Vehicle vehicle, int floorNumber, int slotNumber) {}
