import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class WindParkApp {
    private static final String FILE_NAME = "Windkraftanlagen_DE.csv";
    
    // constants for csv parsing
    private static final int CSV_IDX_ID = 0;
    private static final int CSV_IDX_NAME = 1;
    private static final int CSV_IDX_YEAR = 2;
    private static final int CSV_IDX_POWER = 3;
    private static final int CSV_IDX_AMOUNT = 4;
    private static final int CSV_IDX_TYPE = 5;
    private static final int CSV_IDX_LAT = 8;
    private static final int CSV_IDX_LON = 9;
    
    // constants for maintenance
    private static final String TARGET_MANUFACTURER = "Vestas";

    public static void main(String[] args) {

        System.out.println("### Entwicklungsarbeit - Windpark Analyse ###");
        System.out.println("-------------------------------------------");

        // starting task 1: reading the big csv file
        System.out.println("\n1. Teilaufgabe: Daten einlesen");
        long startLoad = System.currentTimeMillis();
        List<WindTurbine> turbines = loadTurbines();
        long endLoad = System.currentTimeMillis();
        System.out.println("   -> " + turbines.size() + " Datensätze geladen.");
        System.out.println("   -> Bearbeitungszeit Einlesen: " + (endLoad - startLoad) + " ms");

        // Task 2: checking for bad data points
        System.out.println("\n2. Teilaufgabe: Datenbereinigung");
        long startFix = System.currentTimeMillis();
        fixCoordinates(turbines);
        long endFix = System.currentTimeMillis();
        System.out.println("   -> Geodaten überprüft und korrigiert.");
        System.out.println("   -> Bearbeitungszeit Korrektur: " + (endFix - startFix) + " ms");

        // T 3
        System.out.println("\n3. Teilaufgabe: Sortierung");
        WindAnalytics.sortByPower(turbines);
        WindAnalytics.sortByLocation(turbines);

        // T 4
        System.out.println("\n4. Teilaufgabe: Analyse & Statistik");
        WindAnalytics.findSouthernmost(turbines);
        WindAnalytics.findHighestPower(turbines);
        WindAnalytics.findMostRotors(turbines);
        WindAnalytics.calculateTotalPower(turbines);

        // T 5
        System.out.println("\n5. Teilaufgabe: Graph & Wegenetz");

        // init the graph structure
        WindGraph graph = new WindGraph();

        // connecting the nodes if they are close enough
        graph.buildNetwork(turbines);

        // fixing empty power data by looking at neighbors
        graph.fillMissingData();

        // graph.printSampleGraph();
        
        // Re-running Stats to show the effect of data correction
        System.out.println("\n--- Nach Datenkorrektur (Graph) ---");
        System.out.println("   (Wiederholung von T3 & T4 mit korrigierten Werten)");
        
        WindAnalytics.sortByPower(turbines);
        WindAnalytics.calculateTotalPower(turbines);

        // Task 6: the maintenance schedule logic
        System.out.println("\n6. Teilaufgabe: Wartungsplan");
        
        // checking if we can use user input (scanner)
        // the task says "Teamleitung wählt aus".
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        String manufacturer = "Vestas"; // default
        WindTurbine startNode = null;

        // checking if console is available (sometimes in IDE was returning null)
        boolean interactive = System.console() != null;
        
        if (interactive) {
             System.out.print("   > Bitte Hersteller eingeben (Default: Vestas): ");
             String input = scanner.nextLine();
             if (!input.trim().isEmpty()) {
                 manufacturer = input.trim();
             }
        } else {
            System.out.println("   (Keine Konsole erkannt, nutze Default: " + manufacturer + ")");
        }

        System.out.println("   -> Gewählter Hersteller: " + manufacturer);

        // filtering the list for the chosen manufacturer
        List<WindTurbine> targetTurbines = new ArrayList<>();
        for (WindTurbine t : turbines) {
            // checking if type contains the string (case insensitive is better)
            if (t.getType() != null && t.getType().toLowerCase().contains(manufacturer.toLowerCase())) {
                 targetTurbines.add(t);
            }
        }
        System.out.println("   -> " + targetTurbines.size() + " Anlagen gefunden.");

        if (!targetTurbines.isEmpty()) {
            // showing some options so the user knows what ID to type
            System.out.println("   -> Mögliche Startpunkte (Auszug):");
            for(int i=0; i<5 && i<targetTurbines.size(); i++) {
                System.out.println("      ID: " + targetTurbines.get(i).getId() + " | " + targetTurbines.get(i).getName());
            }

            startNode = targetTurbines.get(0); // fallback default

            if (interactive) {
                System.out.print("   > Bitte ID der Start-Anlage eingeben: ");
                try {
                    String idInput = scanner.nextLine();
                    if (!idInput.trim().isEmpty()) {
                        int id = Integer.parseInt(idInput.trim());
                        // looking for the turbine with this ID
                        for(WindTurbine t : targetTurbines) {
                            if (t.getId() == id) {
                                startNode = t;
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println("   (Ungültige Eingabe, nutze erste Anlage)");
                }
            }
            
            System.out.println("   -> Startpunkt: " + startNode.getName() + " (ID: " + startNode.getId() + ")");

            // building the graph just for these turbines
            WindGraph targetGraph = new WindGraph();
            targetGraph.buildNetwork(targetTurbines);
            
            // running the calculation
            WindMaintenance.createSchedule(startNode, targetTurbines, targetGraph);
        } else {
            System.out.println("   Keine Anlagen für '" + manufacturer + "' gefunden.");
        }
    }

    /**
     * Reads the file line by line using streams.
     * using again UTF_8, ISO_8859_1 does not work properly for me.
     * @precondition file "Windkraftanlagen_DE.csv".
     * @postcondition returns a list of turbine objects (can be empty if file fails)
     */
    private static List<WindTurbine> loadTurbines() {
        List<WindTurbine> list = new ArrayList<>();

        try (Stream<String> stream = Files.lines(Paths.get(FILE_NAME), StandardCharsets.UTF_8)) {

            // simple stream pipeline to parse each line
            stream.skip(1) 
                    .forEach(line -> {
                        try {
                            WindTurbine t = parseLine(line);
                            if (t != null) {
                                list.add(t);
                            }
                        } catch (Exception e) {
                            // catching errors so one bad line doesnt crash everything
                        }
                    });

        } catch (IOException e) {
            System.err.println("CRITICAL ERROR: Could not read file!");
            System.err.println("Make sure '" + FILE_NAME + "' is in the folder printed above.");
            System.err.println("Error details: " + e.getMessage());
        }

        return list;
    }

    /**
     * parsing a single CSV line into my object.
     * handling the comma separation here.
     */
    private static WindTurbine parseLine(String line) {
        try {
            String[] parts = line.split(",");
            if (parts.length < 10) return null;

            int id = Integer.parseInt(parts[CSV_IDX_ID]);
            String name = parts[CSV_IDX_NAME];
            String year = parts[CSV_IDX_YEAR]; 
            String power = parts[CSV_IDX_POWER];

            // default amount is 1 if missing
            int amount = 1;
            try {
                if (!parts[CSV_IDX_AMOUNT].isEmpty()) amount = (int) Double.parseDouble(parts[CSV_IDX_AMOUNT]);
            } catch (Exception e) { amount = 1; }

            String type = parts[CSV_IDX_TYPE];
            double lat = parseCoordinate(parts[CSV_IDX_LAT]);
            double lon = parseCoordinate(parts[CSV_IDX_LON]);

            return new WindTurbine(id, name, power, amount, year, type, lat, lon);

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * helper to parse the GPS numbers safely.
     */
    private static double parseCoordinate(String input) {
        try {
            // cleaning up quotes
            String clean = input.replace("\"", "");
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            return 0.0; 
        }
    }

    /**
     * checking for swapped coordinates and removing bad data.
     * if lat is small (< 20) and lon is large (> 40), they are likely swapped.
     * also kicking out data that is not in germany (Lat 47-56, Lon 5-16) to ensure clean data for subsequent tasks.
     */
    private static void fixCoordinates(List<WindTurbine> list) {
        int fixedCount = 0;
        int removedCount = 0;
        
        // using iterator so i can remove items while looping
        java.util.Iterator<WindTurbine> it = list.iterator();

        while (it.hasNext()) {
            WindTurbine t = it.next();
            double lat = t.getLatitude();
            double lon = t.getLongitude();

            // logic: lat in germany can't be like 9.0
            // if lat is < 20 and lon is huge (> 40), they are definitely swapped.
            if (lat < 20 && lon > 40) {
                t.setLatitude(lon);
                t.setLongitude(lat);
                // update local vars for the next check
                lat = t.getLatitude();
                lon = t.getLongitude();
                fixedCount++;
            }
            
            // validating germany bounds (roughly 47-56 lat, 5-16 lon)
            // if its outside, i cant use it for distance calc
            if (lat < 47 || lat > 56 || lon < 5 || lon > 16) {
                it.remove();
                removedCount++;
            }
        }
        System.out.println("   -> " + fixedCount + " Koordinaten repariert.");
        System.out.println("   -> " + removedCount + " Datensätze wegen fehlerhafter Position entfernt.");
    }
}
