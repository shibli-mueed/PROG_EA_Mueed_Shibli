/**
 * simple math helper class.
 */
public class WindMath {

    private static final int EARTH_RADIUS_KM = 6371;

    /**
     * calculating distance between two GPS points.
     * using Haversine formula because earth is round.
     * 
     * @param lat1 Latitude of first point
     * @param lon1 Longitude of first point
     * @param lat2 Latitude of second point
     * @param lon2 Longitude of second point
     * @return Distance in km
     * @precondition coords must be valid numbers
     * @postcondition returns a positive distance in km
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // converting to radians first
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}