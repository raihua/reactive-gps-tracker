public class Range {
  public static final Range WORLD = new Range(-90, 90, -180, 180);

  private final double minLatitude;
  private final double maxLatitude;
  private final double minLongitude;
  private final double maxLongitude;

  Range(double minLat, double maxLat, double minLong, double maxLong) {
    minLatitude = minLat;
    maxLatitude = maxLat;
    minLongitude = minLong;
    maxLongitude = maxLong;
  }

  public boolean contains(double latitude, double longitude) {
    return minLatitude <= latitude
        && latitude <= maxLatitude
        && minLongitude <= longitude
        && longitude <= maxLongitude;
  }
}
