import java.util.Optional;

public class Range {
  public static final Range WORLD = new Range(-90, 90, -180, 180);

  private final double minLatitude;
  private final double maxLatitude;
  private final double minLongitude;
  private final double maxLongitude;

  /** Use {@code makeRange} instead to intantiate */
  private Range(double minLat, double maxLat, double minLong, double maxLong) {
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

  public static Optional<Range> makeRange(
      double minLat, double maxLat, double minLong, double maxLong) {
    boolean isValid = isValid(minLat, maxLat, minLong, maxLong);

    return isValid ? Optional.of(new Range(minLat, maxLat, minLong, maxLong)) : Optional.empty();
  }

  public static boolean isValid(double minLat, double maxLat, double minLong, double maxLong) {
    boolean valid =
        minLat <= maxLat
            && minLong <= maxLong
            && Range.WORLD.contains(minLat, minLong)
            && Range.WORLD.contains(maxLat, maxLong);

    return valid;
  }

  @Override
  public String toString() {
    return "Min Latitude: "
        + minLatitude
        + " Max Latitude: "
        + maxLatitude
        + " Min Longitude: "
        + minLongitude
        + " Max Longitude: "
        + maxLongitude;
  }
}
