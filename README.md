# Multilevel Parking Lot Design

## **Class Diagram**

```mermaid
classDiagram
    class SlotType {
        <<enumeration>>
        SMALL
        MEDIUM
        LARGE
        + double getHourlyRate()
    }

    class VehicleType {
        <<enumeration>>
        TWO_WHEELER
        CAR
        BUS
    }

    class Vehicle {
        - String licensePlate
        - VehicleType type
        + getLicensePlate() String
        + getType() VehicleType
    }

    class Slot {
        - int id
        - SlotType type
        - boolean available
        - Map<Integer, Integer> distancesFromGates
        + isAvailable() boolean
        + setAvailable(boolean)
        + getDistanceToGate(int) int
        + getType() SlotType
    }

    class Ticket {
        - String ticketId
        - Vehicle vehicle
        - Slot allocatedSlot
        - long entryTime
        + getTicketId() String
        + getAllocatedSlot() Slot
        + getEntryTime() long
    }

    class Bill {
        - String billId
        - Ticket ticket
        - long exitTime
        - double amount
        + getAmount() double
    }

    class ParkingLot {
        - List<Slot> slots
        - int ticketCounter
        - int billCounter
        + park(Vehicle, long, SlotType, int) Ticket
        + status() Map~SlotType, Integer~
        + exit(Ticket, long) Bill
        - getCompatibleSlotTypes(SlotType) List~SlotType~
    }

    ParkingLot "1" *-- "*" Slot 
    Slot "*" --> "1" SlotType 
    Vehicle "*" --> "1" VehicleType 
    Ticket "*" o-- "1" Vehicle 
    Ticket "*" o-- "1" Slot 
    Bill "1" *-- "1" Ticket 
```

## **Approach and Explanation**

1. **Classes and Data Structures:**
   - **Enums (`SlotType`, `VehicleType`)**: Represent fixed parameters. `SlotType` also encapsulates the hourly rate assigned to that slot category.
   - **`Vehicle`**: Stores vehicle details such as its license plate.
   - **`Slot`**: Keeps track of its availability and stores a mapping from `gateId` to the `distance` from that gate. This mapping is vital for determining the nearest available slot (Requirement #5).
   - **`Ticket` & `Bill`**: Wrap details for an entry (vehicle + assigned slot + time) and exit (ticket + exit time + calculated cost), respectively.

2. **Core Operations (`ParkingLot`):**
   - **`park(vehicleDetails, entryTime, requestedSlotType, entryGateID)`**:
     - First, the method finds compatible slot types for the requested type (e.g., small slots fall back to medium, then large).
     - It iterates through the permitted types in order. For each valid slot type, it finds all available slots and selects the one with the minimum distance to the provided `entryGateID`.
     - Upon finding the slot, marks it as unavailable and yields a properly populated `Ticket`.
   - **`status()`**: Iterates through all existing slots and counts how many slots of each `SlotType` are presently `.isAvailable()`.
   - **`exit(ticket, exitTime)`**:
     - Calculates the elapsed time using milliseconds and converts it into partial or whole hours using `Math.ceil()`.
     - Multiplies the total hours by the hourly rate specific to the `allocatedSlotType` encoded inside the `Ticket`, achieving decoupling between billing and the actual vehicle footprint (Requirement #7).
     - Returns a `Bill` containing the final tally and vacates the `Slot` for future use.

3. **Fallback Mechanism (Requirement #6):**
   - The fallback array mappings prioritize saving larger slots unless absolutely necessary: `SMALL -> [SMALL, MEDIUM, LARGE]`, `MEDIUM -> [MEDIUM, LARGE]`, and `LARGE -> [LARGE]`. When searching for a slot, the system iterates sequentially across these allowed dimensions ensuring fair and compliant placement.
