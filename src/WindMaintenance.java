import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Logic for the maintenance schedule (Task 6).
 * calculating how long it takes to visit everyone.
 */
public class WindMaintenance {

    // 8 hour work day and 2 hours per rotor
    private static final int WORK_DAY_HOURS = 8;     
    private static final int HOURS_PER_ROTOR = 2;    
    
    // assuming truck drives 60kmh on average
    private static final double TRUCK_SPEED = 60.0;
    // driver only works 2 hours (16-18)
    private static final double DRIVE_WINDOW = 2.0;

    /**
     * calculating the schedule.
     * using a Nearest Neighbor algo.
     * if the graph ends (dead end), i jump to the next closest turbine in the list.
     *
     * @param startNode    Where we start
     * @param allTurbines  The full list of turbines to visit
     * @param graph        The graph for short connections
     * @precondition inputs are valid
     * @postcondition prints the plan
     */
    public static void createSchedule(WindTurbine startNode, List<WindTurbine> allTurbines, WindGraph graph) {
        System.out.println("\n   --- Wartungsplan ---");
        System.out.println("   Anzahl zu wartende Anlagen: " + allTurbines.size());
        System.out.println("   Startpunkt: " + startNode.getName());

        long startTime = System.currentTimeMillis();

        // using a Set for visited nodes so lookup is fast (O(1)) and we dont get stuck in loops
        Set<WindTurbine> visited = new HashSet<>();
        List<WindTurbine> route = new ArrayList<>();

        WindTurbine current = startNode;
        int totalDays = 0;

        // looping until i cant find a next target
        while (current != null) {
            visited.add(current);
            route.add(current);

            // calc work time
            int rotors = current.getAmount();
            if (rotors == 0) rotors = 1; // assume 1 if data is bad

            int totalHoursNeeded = rotors * HOURS_PER_ROTOR;

            // ceiling division to get full days.
            // e.g. if work is 10 hours: 10/8 = 1.25 -> ceil is 2.0 -> cast to 2 days.
            int daysForSite = (int) Math.ceil((double) totalHoursNeeded / WORK_DAY_HOURS);
            totalDays += daysForSite;

            // find next stop
            // first check the graph neighbors (short travel)
            WindTurbine next = findNearestNeighbor(current, graph, visited, allTurbines);

            // if graph returns null (dead end), check the whole list (long travel)
            if (next == null) {
                next = findNearestGlobal(current, allTurbines, visited);
            }

            // calculating travel penalty
            if (next != null) {
                double dist = WindMath.calculateDistance(
                        current.getLatitude(), current.getLongitude(),
                        next.getLatitude(), next.getLongitude());
                
                double hoursNeeded = dist / TRUCK_SPEED;
                
                // if we need more than the 2h window, we lose days
                if (hoursNeeded > DRIVE_WINDOW) {
                    // e.g. 5 hours drive. window is 2h.
                    // day 1: 2h drive. day 2: 2h drive. day 3: 1h drive.
                    // so we need ceil(5/2) = 3 driving slots.
                    // the first slot happens on the same day we finished work (evening).
                    // so we add (slots - 1) extra days.
                    int travelSlots = (int) Math.ceil(hoursNeeded / DRIVE_WINDOW);
                    totalDays += (travelSlots - 1);
                }
            }

            current = next;
        }

        long endTime = System.currentTimeMillis();

        System.out.println("   Route berechnet!");
        System.out.println("   Anzahl Stationen: " + route.size() + " / " + allTurbines.size());
        System.out.println("   Benötigte Zeit: " + totalDays + " Tage");
        System.out.println("   Berechnungsdauer: " + (endTime - startTime) + " ms");

        System.out.print("   Route: ");
        for (int i = 0; i < Math.min(1, route.size()); i++) {
            System.out.print(route.get(i).getName() + " -> ");
        }
        System.out.println("ENDE");
    }

    /**
     * finding nearest unvisited neighbor in the graph.
     */
    private static WindTurbine findNearestNeighbor(WindTurbine current, WindGraph graph,
                                                   Set<WindTurbine> visited, List<WindTurbine> targets) {
        List<WindTurbine> neighbors = graph.getNeighbors(current);
        if (neighbors == null) return null;

        WindTurbine nearest = null;
        double minDist = Double.MAX_VALUE;

        for (WindTurbine n : neighbors) {
            // only pick it if its in our target list and not visited
            if (!visited.contains(n) && targets.contains(n)) {
                double dist = WindMath.calculateDistance(
                        current.getLatitude(), current.getLongitude(),
                        n.getLatitude(), n.getLongitude()
                );

                if (dist < minDist) {
                    minDist = dist;
                    nearest = n;
                }
            }
        }
        return nearest;
    }

    /**
     * finding nearest unvisited turbine from the global list.
     * this is the fallback when the graph path ends.
     */
    private static WindTurbine findNearestGlobal(WindTurbine current, List<WindTurbine> allTurbines,
                                                 Set<WindTurbine> visited) {
        WindTurbine nearest = null;
        double minDist = Double.MAX_VALUE;

        for (WindTurbine t : allTurbines) {
            if (!visited.contains(t)) {
                double dist = WindMath.calculateDistance(
                        current.getLatitude(), current.getLongitude(),
                        t.getLatitude(), t.getLongitude()
                );

                if (dist < minDist) {
                    minDist = dist;
                    nearest = t;
                }
            }
        }
        return nearest;
    }
}
