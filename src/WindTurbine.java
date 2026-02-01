public class WindTurbine {
    private int id;
    private String name;
    private String powerRaw;
    private int amount;       
    private String year;      
    private String type;
    private double latitude;
    private double longitude;

    public WindTurbine(int id, String name, String powerRaw, int amount, String year,
                       String type, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.powerRaw = powerRaw;
        this.amount = amount;
        this.year = year;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAmount() { return amount; }
    public String getYear() { return year; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    // used for fixing the data
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    // helper to update power (task 5)
    public void setPower(double val) {
        this.powerRaw = String.valueOf(val);
    }

    /**
     * converst the power string like "1,5" to a double 1.5.
     * returns 0.0 if it fails.
     */
    public double getPower() {
        if (powerRaw == null || powerRaw.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(powerRaw.replace(",", "."));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    @Override
    public String toString() {
        return "ID: " + id + " | " + name + " | Power: " + getPower() + " | Rotors: " + amount;
    }

    public String getType() {
        return type;
    }
}