import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadSafetyTest {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Initializing Thread Safety Test...");

        // Provide only 10 SMALL slots
        int totalSlots = 10;
        List<Slot> slots = new ArrayList<>();
        for (int i = 1; i <= totalSlots; i++) {
            Map<Integer, Integer> dist = new HashMap<>();
            dist.put(1, i * 10);
            slots.add(new Slot(i, SlotType.SMALL, dist));
        }

        ParkingLot parkingLot = new ParkingLot(slots);

        int numberOfConcurrentRequests = 50; // 50 vehicles trying to park simultaneously
        ExecutorService executor = Executors.newFixedThreadPool(numberOfConcurrentRequests);
        CountDownLatch latch = new CountDownLatch(numberOfConcurrentRequests);

        AtomicInteger successfulParks = new AtomicInteger(0);
        AtomicInteger failedParks = new AtomicInteger(0);

        System.out.println("Starting concurrent parking requests...");
        for (int i = 0; i < numberOfConcurrentRequests; i++) {
            int vehicleId = i;
            executor.submit(() -> {
                try {
                    Vehicle bike = new Vehicle("BIKE-" + vehicleId, VehicleType.TWO_WHEELER);
                    long entryTime = System.currentTimeMillis();
                    // All vehicles try to hit gate 1 and ask for SMALL slot
                    parkingLot.park(bike, entryTime, SlotType.SMALL, 1);
                    successfulParks.incrementAndGet();
                } catch (RuntimeException e) {
                    // We expect (numberOfConcurrentRequests - totalSlots) failures
                    failedParks.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        // Wait for all threads to finish
        latch.await();
        executor.shutdown();

        System.out.println("\n--- Results ---");
        System.out.println("Total Slots Available: " + totalSlots);
        System.out.println("Concurrent Requests: " + numberOfConcurrentRequests);
        System.out.println("Successful Parks: " + successfulParks.get());
        System.out.println("Failed Parks (No space left): " + failedParks.get());

        // Verification
        if (successfulParks.get() == totalSlots && failedParks.get() == (numberOfConcurrentRequests - totalSlots)) {
            System.out.println("✅ THREAD SAFETY TEST PASSED: Exactly " + totalSlots
                    + " vehicles parked perfectly without race conditions.");
        } else {
            System.out.println("❌ THREAD SAFETY TEST FAILED!");
        }

        System.out.println("\n--- Final Status ---");
        System.out.println(parkingLot.status());
    }
}
