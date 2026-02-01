import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * my custom Graph implementation.
 * using an Adjacency List because a Matrix would be too big for 9000 nodes.
 */
public class WindGraph {

    // max distance for connection is 20km as per task
    private static final double MAX_DISTANCE_KM = 20.0;

    // mapping each turbine to a list of its neighbors.
    // this is my adjacency list. Key = the turbine, Value = list of all connected turbines.
    private Map<WindTurbine, List<WindTurbine>> adjList;

    /**
     * just initializing the map.
     */
    public WindGraph() {
        this.adjList = new HashMap<>();
    }

    /**
     * adding a node to the graph.
     * @param t The turbine to add
     * @precondition t is not null
     * @postcondition t is in the map
     */
    public void addNode(WindTurbine t) {
        if (!adjList.containsKey(t)) {
            adjList.put(t, new ArrayList<>());
        }
    }

    /**
     * adding an edge between two turbines.
     * graph is undirected so i add it both ways.
     * @param t1 First turbine
     * @param t2 Second turbine
     * @postcondition connection is made
     */
    public void addEdge(WindTurbine t1, WindTurbine t2) {
        adjList.get(t1).add(t2);
        adjList.get(t2).add(t1);
    }

    /**
     * building the network.
     * checking every node against every other node.
     * this is O(n^2) which is slow but necessary.
     *
     * @param turbines List of all turbines
     * @precondition turbines list is not null
     * @postcondition Graph is built
     */
    public void buildNetwork(List<WindTurbine> turbines) {
        System.out.println("   Baue Graph auf...");
        long start = System.currentTimeMillis();

        // first add all nodes
        for (WindTurbine t : turbines) {
            addNode(t);
        }

        // double loop to check distances
        for (int i = 0; i < turbines.size(); i++) {
            WindTurbine t1 = turbines.get(i);

            // starting j at i+1 to avoid duplicates and self-check
            for (int j = i + 1; j < turbines.size(); j++) {
                WindTurbine t2 = turbines.get(j);

                double dist = WindMath.calculateDistance(
                        t1.getLatitude(), t1.getLongitude(),
                        t2.getLatitude(), t2.getLongitude()
                );

                if (dist <= MAX_DISTANCE_KM) {
                    addEdge(t1, t2);
                }
            }
        }

        long end = System.currentTimeMillis();
        System.out.println("   -> Graph erstellt in " + (end - start) + " ms.");
    }

    /**
     * Task 5: fixing missing power data.
     * taking the average of neighbors if power is 0.
     * @precondition Graph contains data
     * @postcondition some 0 values are conceptually fixed
     */
    public void fillMissingData() {
        int fixedCount = 0;

        for (WindTurbine t : adjList.keySet()) {
            if (t.getPower() == 0.0) {
                List<WindTurbine> neighbors = adjList.get(t);

                if (neighbors != null && !neighbors.isEmpty()) {
                    double sum = 0;
                    int count = 0;

                    for (WindTurbine n : neighbors) {
                        if (n.getPower() > 0) {
                            sum += n.getPower();
                            count++;
                        }
                    }

                    if (count > 0) {
                        // calculating average from neighbors
                        double avg = sum / count;
                        // actually saving it now
                        t.setPower(avg);
                        fixedCount++;
                    }
                }
            }
        }
        System.out.println("   Graph Analyse: Daten für " + fixedCount + " Anlagen konnten ergänzt werden.");
    }

    /**
     * debugging helper to see if connections exist.
     * @precondition graph must be built
     * @postcondition prints sample connections to console
     */
    public void printSampleGraph() {
        System.out.println("\n   --- Stichproben Verbindungen ---");
        int count = 0;
        for (WindTurbine t : adjList.keySet()) {
            List<WindTurbine> neighbors = adjList.get(t);

            if (neighbors != null && !neighbors.isEmpty()) {
                System.out.print("   Anlage [" + t.getName() + "] ist verbunden mit: ");
                for (WindTurbine n : neighbors) {
                    System.out.print(n.getName() + ", ");
                }
                System.out.println();
                count++;
            }

            if (count >= 5) break;
        }
    }

    /**
     * getting neighbors for the maintance logic.
     * @param t The turbine
     * @return List of neighbors
     */
    public List<WindTurbine> getNeighbors(WindTurbine t) {
        return adjList.get(t);
    }
}
