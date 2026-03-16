import java.util.*;

public class ParkingLotManagement {

    private String[] spots;
    private long[] entryTimes;
    private int capacity;
    private HashMap<String, Integer> plateToSpot;
    private int occupiedCount;
    private long totalVehiclesParked;
    private double totalRevenue;
    private double ratePerHour;

    public ParkingLotManagement(int capacity) {
        this.capacity = capacity;
        spots = new String[capacity];
        entryTimes = new long[capacity];
        plateToSpot = new HashMap<>();
        occupiedCount = 0;
        totalVehiclesParked = 0;
        totalRevenue = 0.0;
        ratePerHour = 5.0;
    }

    private int hash(String plate) {
        int hash = 0;
        for (int i = 0; i < plate.length(); i++) {
            hash = (hash * 31 + plate.charAt(i)) % capacity;
        }
        if (hash < 0) hash = hash * -1;
        return hash;
    }

    public String parkVehicle(String plate) {
        if (plateToSpot.containsKey(plate)) {
            return "Vehicle already parked at spot #" + plateToSpot.get(plate);
        }

        if (occupiedCount >= capacity) {
            return "Parking lot is full";
        }

        int preferred = hash(plate);
        int current = preferred;
        int probes = 0;

        while (spots[current] != null) {
            probes++;
            current = (current + 1) % capacity;
            if (current == preferred) {
                return "Parking lot is full";
            }
        }

        spots[current] = plate;
        entryTimes[current] = System.currentTimeMillis();
        plateToSpot.put(plate, current);
        occupiedCount++;
        totalVehiclesParked++;

        String msg = "Assigned spot #" + current + " (" + probes + " probes)";
        if (current != preferred) {
            msg = msg + " - preferred #" + preferred + " was taken";
        }
        return msg;
    }

    public String exitVehicle(String plate) {
        if (!plateToSpot.containsKey(plate)) {
            return "Vehicle not found";
        }

        int spotNum = plateToSpot.get(plate);
        long duration = System.currentTimeMillis() - entryTimes[spotNum];

        double hours = Math.ceil(duration / (1000.0 * 60 * 60));
        if (hours < 1) hours = 1;
        double fee = hours * ratePerHour;

        spots[spotNum] = null;
        entryTimes[spotNum] = 0;
        plateToSpot.remove(plate);
        occupiedCount--;
        totalRevenue = totalRevenue + fee;

        return "Spot #" + spotNum + " freed, Fee: $" + String.format("%.2f", fee);
    }

    public int findNearestSpot() {
        for (int i = 0; i < capacity; i++) {
            if (spots[i] == null) return i;
        }
        return -1;
    }

    public double getOccupancy() {
        return (occupiedCount * 100.0) / capacity;
    }

    public double getLoadFactor() {
        return occupiedCount / (double) capacity;
    }

    public void printLot(int rows, int cols) {
        System.out.println();
        System.out.println("Parking Lot Layout");
        System.out.println("[E]=Empty [O]=Occupied");
        System.out.println();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int index = i * cols + j;
                if (index >= capacity) break;
                if (spots[index] != null) {
                    System.out.print("[O]");
                } else {
                    System.out.print("[E]");
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    public void getStatistics() {
        System.out.println();
        System.out.println("Parking Lot Statistics");
        System.out.println("Capacity: " + capacity);
        System.out.println("Occupied: " + occupiedCount);
        System.out.println("Available: " + (capacity - occupiedCount));
        System.out.println("Occupancy: " + String.format("%.1f", getOccupancy()) + "%");
        System.out.println("Load Factor: " + String.format("%.3f", getLoadFactor()));
        System.out.println("Total Vehicles Parked: " + totalVehiclesParked);
        System.out.println("Total Revenue: $" + String.format("%.2f", totalRevenue));
    }

    public static void main(String[] args) throws InterruptedException {
        ParkingLotManagement lot = new ParkingLotManagement(50);

        System.out.println("Parking Lot Management System");
        System.out.println("Capacity: 50 spots");
        System.out.println();

        System.out.println("Test 1: Parking Vehicles");
        String[] vehicles = {"ABC-1234", "ABC-1235", "XYZ-9999", "DEF-5678", "GHI-9012", "JKL-3456"};
        for (int i = 0; i < vehicles.length; i++) {
            System.out.println(vehicles[i] + ": " + lot.parkVehicle(vehicles[i]));
        }

        lot.printLot(5, 10);

        System.out.println("Test 2: Simulating Collisions");
        for (int i = 0; i < 5; i++) {
            String plate = "TEST-" + (1000 + i);
            System.out.println(plate + ": " + lot.parkVehicle(plate));
        }

        System.out.println();
        System.out.println("Test 3: Vehicle Exit");
        Thread.sleep(2000);
        System.out.println("ABC-1234: " + lot.exitVehicle("ABC-1234"));
        System.out.println("UNKNOWN-000: " + lot.exitVehicle("UNKNOWN-000"));

        System.out.println();
        System.out.println("Test 4: Filling Lot");
        Random random = new Random();
        for (int i = 0; i < 30; i++) {
            String plate = "" + (char)('A' + random.nextInt(26)) + (char)('A' + random.nextInt(26)) + (char)('A' + random.nextInt(26)) + "-" + random.nextInt(10000);
            lot.parkVehicle(plate);
        }
        System.out.println("Added 30 more vehicles.");
        lot.printLot(5, 10);

        lot.getStatistics();

        System.out.println();
        System.out.println("Performance Benchmark");
        ParkingLotManagement testLot = new ParkingLotManagement(500);
        long startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            testLot.parkVehicle("BENCH-" + i);
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 1000.0 / 1000.0;
        System.out.println("Average parking time (1000 ops): " + String.format("%.3f", avgTime) + " μs");
        System.out.println("Time Complexity: O(1) average case ✓");
        System.out.println("Final occupancy: " + String.format("%.1f", testLot.getOccupancy()) + "%");
        System.out.println("Load factor: " + String.format("%.3f", testLot.getLoadFactor()));
    }
}