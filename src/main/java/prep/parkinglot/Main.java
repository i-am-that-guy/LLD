package prep.parkinglot;

import prep.parkinglot.model.Floor;
import prep.parkinglot.model.Slot;
import prep.parkinglot.model.Ticket;
import prep.parkinglot.model.Vehicle;
import prep.parkinglot.pricing.HourlyPricingStrategy;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static prep.parkinglot.model.VehicleType.CAR;
import static prep.parkinglot.model.VehicleType.TRUCK;

public class Main {
    public static void main(String[] args) {
        Floor first = new Floor(1, List.of(new Slot(TRUCK, 1)));
        Floor second = new Floor(2, List.of(new Slot(CAR, 1)));
        ParkingLot lot = new ParkingLot(
                List.of(first, second),
                Clock.systemUTC(),
                Map.of(CAR, new HourlyPricingStrategy(2000),
                       TRUCK, new HourlyPricingStrategy(4000)),
                Map.of(CAR, List.of(CAR, TRUCK))
        );

        System.out.println("Initial availability " + lot.display());
        Ticket firstCar = lot.park(new Vehicle(CAR, "CAR-1")).orElseThrow();
        printTicket(firstCar);
        Ticket secondCar = lot.park(new Vehicle(CAR, "CAR-2")).orElseThrow();
        printTicket(secondCar);

        if (lot.park(new Vehicle(CAR, "CAR-3")).isEmpty()) {
            System.out.println("Lot full. No space for CAR-3");
        }
        System.out.println("After parking " + lot.display());

        long fee = lot.unpark(secondCar.id());
        System.out.printf("Ticket %d fee = %d paise%n", secondCar.id(), fee);
        System.out.println("After unparking " + lot.display());
    }

    private static void printTicket(Ticket ticket) {
        System.out.printf("%s received ticket %d for floor %d, slot %d%n",
                ticket.vehicle().licensePlate(), ticket.id(), ticket.floorNumber(), ticket.slotNumber());
    }
}
