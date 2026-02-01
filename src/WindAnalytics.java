import java.util.Collections;
import java.util.List;

/**
 * this class handles all the stats stuff.
 * Covers Task 3 and Task 4.
 */
public class WindAnalytics {

    // --- TASK 3: SORTING ---

    /**
     * Helper to print top 5 and bottom 5.
     */
    private static void printTopAndBottom(List<WindTurbine> list, String type) {
        int n = list.size();
        System.out.println("   -> Top 5 (Anfang der Liste):");
        for (int i = 0; i < 5 && i < n; i++) {
            printEntry(list.get(i), type);
        }

        System.out.println("   -> Letzte 5 (Ende der Liste):");
        for (int i = Math.max(0, n - 5); i < n; i++) {
            printEntry(list.get(i), type);
        }
    }

    private static void printEntry(WindTurbine t, String type) {
        if ("POWER".equals(type)) {
            System.out.println("      Name: " + t.getName() + " | Power: " + t.getPower() + " MW");
        } else {
            System.out.println("      Name: " + t.getName() + " | Lat: " + t.getLatitude());
        }
    }

    /**
     * sorting by Power (low -> high).
     * im using the standard Collections.sort here because its optimised.
     * @param list The list of turbines
     * @precondition list is not null
     * @postcondition list is sorted by power
     */
    public static void sortByPower(List<WindTurbine> list) {
        System.out.println("   Sortiere nach Leistung...");
        long start = System.currentTimeMillis();

        // simple comparesion using lambda. comparing doubles is tricky so using Double.compare
        Collections.sort(list, (t1, t2) -> Double.compare(t1.getPower(), t2.getPower()));

        long end = System.currentTimeMillis();
        System.out.println("   -> Dauer: " + (end - start) + " ms.");
        printTopAndBottom(list, "POWER");
    }

    /**
     * Sorting by Latitude.
     * @param list The list of turbines
     * @precondition list is not null
     * @postcondition list is sorted by latitude
     */
    public static void sortByLocation(List<WindTurbine> list) {
        System.out.println("   Sortiere nach Breitengrad (Lage)...");
        long start = System.currentTimeMillis();

        Collections.sort(list, (t1, t2) -> Double.compare(t1.getLatitude(), t2.getLatitude()));

        long end = System.currentTimeMillis();
        System.out.println("   -> Dauer: " + (end - start) + " ms.");
        printTopAndBottom(list, "LAT");
    }

    // --- TASK 4: SEARCH & MATH ---

    /**
     * finding the most southern point.
     * i just loop through everything and keep the smallest lat.
     * @param list List of turbines
     * @precondition list is not null
     * @postcondition Prints result
     */
    public static void findSouthernmost(List<WindTurbine> list) {
        WindTurbine south = null;
        // starting with 90 because thats the north pole (max possible lat). 
        // anything real will be smaller than this.
        double minLat = 90.0; 

        long start = System.currentTimeMillis();
        for (WindTurbine t : list) {
            // ignoring invalid 0.0 data, cause thats not a real location
            if (t.getLatitude() > 0 && t.getLatitude() < minLat) {
                minLat = t.getLatitude();
                south = t;
            }
        }
        long end = System.currentTimeMillis();

        System.out.println("   Südlichste Anlage: " + (south != null ? south.getName() : "Keine"));
        System.out.println("   -> Gefunden in " + (end - start) + " ms.");

    }

    /**
     * finding the one with max power.
     * standard max search algo.
     * @param list List of turbines
     * @precondition list is not null
     * @postcondition Prints result
     */
    public static void findHighestPower(List<WindTurbine> list) {
        WindTurbine highest = null;
        // starting with -1 so any real positive power will overwrite it.
        double maxPower = -1.0;

        long start = System.currentTimeMillis();
        for (WindTurbine t : list) {
            if (t.getPower() > maxPower) {
                maxPower = t.getPower();
                highest = t;
            }
        }
        long end = System.currentTimeMillis();

        System.out.println("   Höchste Gesamtleistung: " + (highest != null ? "(" + maxPower + " MW) " + highest.getName() : "Keine"));
        System.out.println("   -> Gefunden in " + (end - start) + " ms.");
    }

    /**
     * finding the one with the most rotors.
     * @param list List of turbines
     * @precondition list is not null
     * @postcondition Prints result
     */
    public static void findMostRotors(List<WindTurbine> list) {
        WindTurbine most = null;
        int maxRotors = -1;

        long start = System.currentTimeMillis();
        for (WindTurbine t : list) {
            if (t.getAmount() > maxRotors) {
                maxRotors = t.getAmount();
                most = t;
            }
        }
        long end = System.currentTimeMillis();

        System.out.println("   Meiste Windräder: " + (most != null ? "(" + maxRotors + ") " + most.getName(): "Keine"));
        System.out.println("   -> Gefunden in " + (end - start) + " ms.");
    }

    /**
     * sum of all power in the list.
     * @param list List of turbines
     * @precondition list is not null
     * @postcondition Prints sum
     */
    public static void calculateTotalPower(List<WindTurbine> list) {
        double sum = 0;
        long start = System.currentTimeMillis();

        for (WindTurbine t : list) {
            sum += t.getPower();
        }

        long end = System.currentTimeMillis();
        System.out.printf("   Gesamtleistung aller Anlagen: (%.2f MW)\n", sum);
        System.out.println("   -> Berechnet in " + (end - start) + " ms.");
    }
}
