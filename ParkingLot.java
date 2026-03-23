import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ParkingLot {
    private final List<Slot> slots;
    private final AtomicInteger ticketCounter = new AtomicInteger(1);
    private final AtomicInteger billCounter = new AtomicInteger(1);

    public ParkingLot(List<Slot> slots) {
        this.slots = slots;
    }

    public Ticket park(Vehicle vehicle, long entryTime, SlotType requestedSlotType, int entryGateID) {
        List<SlotType> compatibleSlotTypes = getCompatibleSlotTypes(requestedSlotType);

        Slot assignedSlot = null;

        while (assignedSlot == null) {
            int minDistance = Integer.MAX_VALUE;
            Slot candidateSlot = null;

            // Find nearest available compatible slot
            for (SlotType slotType : compatibleSlotTypes) {
                for (Slot slot : slots) {
                    if (slot.isAvailable() && slot.getType() == slotType) {
                        int distance = slot.getDistanceToGate(entryGateID);
                        if (distance < minDistance) {
                            minDistance = distance;
                            candidateSlot = slot;
                        }
                    }
                }
                if (candidateSlot != null) {
                    break; // Found slot in current preferred type
                }
            }

            if (candidateSlot == null) {
                throw new RuntimeException("No available slots for the given vehicle type.");
            }

            if (candidateSlot.tryOccupy()) {
                assignedSlot = candidateSlot;
            }
        }

        String ticketId = "TKT-" + ticketCounter.getAndIncrement();
        Ticket ticket = new Ticket(ticketId, vehicle, assignedSlot, entryTime);
        System.out.println("Allocated Slot " + assignedSlot.getId() + " of type " + assignedSlot.getType()
                + " for vehicle " + vehicle.getLicensePlate());
        return ticket;
    }

    public Map<SlotType, Integer> status() {
        Map<SlotType, Integer> statusMap = new HashMap<>();
        for (SlotType type : SlotType.values()) {
            statusMap.put(type, 0);
        }

        for (Slot slot : slots) {
            if (slot.isAvailable()) {
                statusMap.put(slot.getType(), statusMap.get(slot.getType()) + 1);
            }
        }
        return statusMap;
    }

    public Bill exit(Ticket ticket, long exitTime) {
        if (exitTime < ticket.getEntryTime()) {
            throw new IllegalArgumentException("Exit time cannot be before entry time.");
        }

        Slot slot = ticket.getAllocatedSlot();
        slot.vacate();

        long durationMills = exitTime - ticket.getEntryTime();
        double hours = Math.ceil(durationMills / (1000.0 * 60 * 60)); // round up to whole hour
        if (hours == 0)
            hours = 1; // Minimum charge for 1 hour

        double amount = hours * slot.getType().getHourlyRate();

        String billId = "BILL-" + billCounter.getAndIncrement();
        Bill bill = new Bill(billId, ticket, exitTime, amount);
        System.out.println("Generated bill amount: " + amount + " for ticket " + ticket.getTicketId());

        return bill;
    }

    private List<SlotType> getCompatibleSlotTypes(SlotType requestedType) {
        return switch (requestedType) {
            case SMALL -> Arrays.asList(SlotType.SMALL, SlotType.MEDIUM, SlotType.LARGE);
            case MEDIUM -> Arrays.asList(SlotType.MEDIUM, SlotType.LARGE);
            case LARGE -> Arrays.asList(SlotType.LARGE);
        };
    }
}