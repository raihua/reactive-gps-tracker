/** Represents a single set of GpsCoordinates. Copied and modified from provided GpsEvent class. */
public class SimpleGpsEvent {

  public final int trackerNumber; // The number of the GPS Tracker
  public final double latitude; // The Latitude of the GPS event as a value from -90.0 to +90.0
  public final double longitude; // The Longitude of the GPS event as a value from -180.0 to +180.0

  /** Creates a SimpleGpsEvent. */
  public SimpleGpsEvent(int trackerNumber, double latitude, double longitude) {
    this.trackerNumber = trackerNumber;
    this.latitude = latitude;
    this.longitude = longitude;
  }

  /**
   * Returns a SimpleGpsEvent from a GpsEvent.
   *
   * @param event the GpsEvent
   * @return its SimpleGpsEvent
   * @throws IllegalArgumentException if the event's name is not "Tracker" followed by a number
   */
  public static SimpleGpsEvent from(GpsEvent event) {
    int trackerNumber = trackerNumberFrom(event.name);
    return new SimpleGpsEvent(trackerNumber, event.latitude, event.longitude);
  }

  /**
   * Returns the tracker's number from its name.
   *
   * @param name name prefixed with "Tracker", e.g. "Tracker3"
   * @return the tracker number
   * @throws IllegalArgumentException if the name is not "Tracker" followed by a number
   */
  public static int trackerNumberFrom(String name) {
    String prefix = "Tracker";
    if (!name.startsWith(prefix)) {
      throw new IllegalArgumentException("Not a tracker name: " + name);
    }

    try {
      return Integer.parseInt(name.substring(prefix.length()).trim());
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Not a tracker name: " + name, e);
    }
  }

  /**
   * Returns a String object representing this SimpleGpsEvent's value.
   *
   * @return a string representation of the value of this object.
   */
  @Override
  public String toString() {
    return "Tracker: " + trackerNumber + " | lat: " + latitude + " lon: " + longitude;
  }
}
