import java.util.Optional;

/**
 * Range is an immutable latitude and longitude range with inclusive bounds and is used to filter
 * GPS events.
 */
public class Range {
  // The only valid values for latitude and longitude.
  public static final Range WORLD = new Range(-90, 90, -180, 180);

  private final double minLatitude;
  private final double maxLatitude;
  private final double minLongitude;
  private final double maxLongitude;

  /** Use {@code makeRange} instead to intantiate. */
  private Range(double minLat, double maxLat, double minLong, double maxLong) {
    minLatitude = minLat;
    maxLatitude = maxLat;
    minLongitude = minLong;
    maxLongitude = maxLong;
  }

  /**
   * Returns whether a position is inside this range, including the boundaries.
   *
   * @param latitude latitude to check
   * @param longitude longitude to check
   * @return true if the position is inside the range
   */
  public boolean contains(double latitude, double longitude) {
    return minLatitude <= latitude
        && latitude <= maxLatitude
        && minLongitude <= longitude
        && longitude <= maxLongitude;
  }

  /**
   * Creates a range if the bounds are valid.
   *
   * @param minLat minimum latitude
   * @param maxLat maximum latitude
   * @param minLong minimum longitude
   * @param maxLong maximum longitude
   * @return the range, or empty if the bounds are invalid
   */
  public static Optional<Range> makeRange(
      double minLat, double maxLat, double minLong, double maxLong) {
    boolean isValid = isValid(minLat, maxLat, minLong, maxLong);

    return isValid ? Optional.of(new Range(minLat, maxLat, minLong, maxLong)) : Optional.empty();
  }

  /**
   * Checks if the bounds are valid and within the world limits.
   *
   * @param minLat minimum latitude
   * @param maxLat maximum latitude
   * @param minLong minimum longitude
   * @param maxLong maximum longitude
   * @return true if bounds are valid and min is not greater than max
   */
  public static boolean isValid(double minLat, double maxLat, double minLong, double maxLong) {
    boolean valid =
        minLat <= maxLat
            && minLong <= maxLong
            && Range.WORLD.contains(minLat, minLong)
            && Range.WORLD.contains(maxLat, maxLong);

    return valid;
  }

  /** Returns the ranges bounds as readable text. */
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
