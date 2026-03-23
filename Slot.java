import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class Slot {
    private final int id;
    private final SlotType type;
    private final AtomicBoolean available;
    private final Map<Integer, Integer> distancesFromGates;

    public Slot(int id, SlotType type, Map<Integer, Integer> distancesFromGates) {
        this.id = id;
        this.type = type;
        this.available = new AtomicBoolean(true);
        this.distancesFromGates = distancesFromGates;
    }

    public int getId() {
        return id;
    }

    public SlotType getType() {
        return type;
    }

    public boolean isAvailable() {
        return available.get();
    }

    public boolean tryOccupy() {
        return available.compareAndSet(true, false);
    }

    public void vacate() {
        this.available.set(true);
    }

    public int getDistanceToGate(int gateId) {
        return distancesFromGates.getOrDefault(gateId, Integer.MAX_VALUE);
    }
}