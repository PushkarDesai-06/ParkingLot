import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        System.out.println("Initializing Parking Lot...");

        List<Slot> slots = new ArrayList<>();

        // Gate 1 distances
        Map<Integer, Integer> distGate1Slot1 = new HashMap<>();
        distGate1Slot1.put(1, 10);
        Map<Integer, Integer> distGate1Slot2 = new HashMap<>();
        distGate1Slot2.put(1, 20);
        Map<Integer, Integer> distGate1Slot3 = new HashMap<>();
        distGate1Slot3.put(1, 30);
        Map<Integer, Integer> distGate1Slot4 = new HashMap<>();
        distGate1Slot4.put(1, 40);

        // Add some slots
        slots.add(new Slot(1, SlotType.SMALL, distGate1Slot1));
        slots.add(new Slot(2, SlotType.SMALL, distGate1Slot2));
        slots.add(new Slot(3, SlotType.MEDIUM, distGate1Slot3));
        slots.add(new Slot(4, SlotType.LARGE, distGate1Slot4));

        ParkingLot parkingLot = new ParkingLot(slots);

        System.out.println("\n--- Current Status ---");
        System.out.println(parkingLot.status());

        System.out.println("\n--- Parking Vehicles ---");
        Vehicle bike1 = new Vehicle("BIKE-123", VehicleType.TWO_WHEELER);
        Vehicle car1 = new Vehicle("CAR-456", VehicleType.CAR);
        Vehicle bus1 = new Vehicle("BUS-789", VehicleType.BUS);
        Vehicle bike2 = new Vehicle("BIKE-999", VehicleType.TWO_WHEELER);

        long currentTime = System.currentTimeMillis();

        Ticket t1 = parkingLot.park(bike1, currentTime, SlotType.SMALL, 1);
        Ticket t2 = parkingLot.park(car1, currentTime, SlotType.MEDIUM, 1);
        Ticket t3 = parkingLot.park(bus1, currentTime, SlotType.LARGE, 1);

        // Testing fallback: Small slot full, bikes should go to medium or large.
        // Actually, there's another small slot (slot 2) available. Let's take it.
        Ticket t4 = parkingLot.park(bike2, currentTime, SlotType.SMALL, 1);

        System.out.println("\n--- Current Status After Parking ---");
        System.out.println(parkingLot.status());

        System.out.println("\n--- Exiting Vehicles ---");
        // Simulate exiting 2 hours later
        long exitTime = currentTime + (2 * 60 * 60 * 1000);

        Bill b1 = parkingLot.exit(t1, exitTime);
        System.out.println("Vehicle " + b1.getTicket().getVehicle().getLicensePlate() + " paid: ₹" + b1.getAmount());

        Bill b2 = parkingLot.exit(t2, exitTime);
        System.out.println("Vehicle " + b2.getTicket().getVehicle().getLicensePlate() + " paid: ₹" + b2.getAmount());

        System.out.println("\n--- Final Status ---");
        System.out.println(parkingLot.status());
    }
}
