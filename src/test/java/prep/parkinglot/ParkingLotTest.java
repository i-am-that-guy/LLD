package prep.parkinglot;

import org.junit.jupiter.api.Test;
import prep.parkinglot.model.Floor;
import prep.parkinglot.model.Slot;
import prep.parkinglot.model.Vehicle;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static prep.parkinglot.model.VehicleType.*;

class ParkingLotTest {
    @Test
    void missingPricingLeavesSlotAndNextTicketIdAvailable() {
        Slot bikeSlot = new Slot(BIKE, 1);
        Floor floor = new Floor(1, List.of(bikeSlot, new Slot(CAR, 2)));
        ParkingLot lot = new ParkingLot(List.of(floor), Clock.systemUTC(),
                Map.of(CAR, (entry, exit) -> 2000L), Map.of());

        assertThrows(IllegalStateException.class, () -> lot.park(new Vehicle(BIKE, "B")));
        assertTrue(bikeSlot.isAvailable());

        var ticket = lot.park(new Vehicle(CAR, "C")).orElseThrow();
        assertEquals(1L, ticket.id());
        assertEquals(2000L, lot.unpark(ticket.id()));
    }

    @Test
    void noMatchingSlotReturnsEmptyEvenWithoutPricing() {
        Floor floor = new Floor(1, List.of(new Slot(CAR, 1)));
        ParkingLot lot = new ParkingLot(List.of(floor), Clock.systemUTC(), Map.of(), Map.of());

        assertTrue(lot.park(new Vehicle(TRUCK, "T")).isEmpty());
    }
}
