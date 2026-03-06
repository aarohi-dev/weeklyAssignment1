import java.util.*;

class ParkingSpot {
    String plate;
    long entry;
    int status;
}

class ParkingLot {
    private ParkingSpot[] table;
    private int size;
    private int occupied = 0;
    private int totalProbes = 0;
    private int operations = 0;
    private int[] hourCount = new int[24];

    ParkingLot(int n) {
        size = n;
        table = new ParkingSpot[n];
        for (int i = 0; i < n; i++) table[i] = new ParkingSpot();
    }

    private int hash(String plate) {
        return Math.abs(plate.hashCode()) % size;
    }

    public String parkVehicle(String plate) {
        int idx = hash(plate);
        int probes = 0;
        while (table[idx].status == 1) {
            idx = (idx + 1) % size;
            probes++;
        }
        table[idx].plate = plate;
        table[idx].entry = System.currentTimeMillis();
        table[idx].status = 1;
        occupied++;
        totalProbes += probes;
        operations++;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        hourCount[hour]++;
        return "Assigned spot #" + idx + " (" + probes + " probes)";
    }

    public String exitVehicle(String plate) {
        int idx = hash(plate);
        while (table[idx].status != 0) {
            if (table[idx].status == 1 && table[idx].plate.equals(plate)) {
                long duration = System.currentTimeMillis() - table[idx].entry;
                table[idx].status = 2;
                occupied--;
                double hours = duration / 3600000.0;
                double fee = hours * 5.5;
                return "Spot #" + idx + " freed, Duration: " + String.format("%.2f", hours) + "h, Fee: $" + String.format("%.2f", fee);
            }
            idx = (idx + 1) % size;
        }
        return "Vehicle not found";
    }

    public String getStatistics() {
        double occ = (occupied * 100.0) / size;
        double avgProbes = operations == 0 ? 0 : (double) totalProbes / operations;
        int peak = 0;
        for (int i = 1; i < 24; i++) if (hourCount[i] > hourCount[peak]) peak = i;
        return "Occupancy: " + String.format("%.0f", occ) + "%, Avg Probes: " + String.format("%.2f", avgProbes) + ", Peak Hour: " + peak + "-" + (peak + 1);
    }

    public static void main(String[] args) throws Exception {
        ParkingLot lot = new ParkingLot(500);

        System.out.println(lot.parkVehicle("ABC-1234"));
        System.out.println(lot.parkVehicle("ABC-1235"));
        System.out.println(lot.parkVehicle("XYZ-9999"));

        Thread.sleep(2000);

        System.out.println(lot.exitVehicle("ABC-1234"));
        System.out.println(lot.getStatistics());
    }
}