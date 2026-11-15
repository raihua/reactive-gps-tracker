import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class SimpleGpsEvent_Test {
  private final int trackerNumber = 1;
  private final double latitude = 40.0136416;
  private final double longitude = 116.34576;
  private final double altitude = 154.2;

  private final GpsEvent event = new GpsEvent("Tracker1", latitude, longitude, altitude);

  @Test
  public void init_doesntThrow() {
    SimpleGpsEvent event = new SimpleGpsEvent(trackerNumber, latitude, longitude);
  }

  @Test
  public void fromGpsEventToSimpleGpsEventWorks() {
    SimpleGpsEvent simpleEvent = SimpleGpsEvent.from(event);

    assertEquals(trackerNumber, simpleEvent.trackerNumber);
    assertEquals(latitude, simpleEvent.latitude, 1e-9);
    assertEquals(longitude, simpleEvent.longitude, 1e-9);
    assertThrows(
        NoSuchFieldException.class, () -> SimpleGpsEvent.class.getDeclaredField("altitude"));
  }

  @Test
  public void toStringSuccess() {
    SimpleGpsEvent simpleEvent = SimpleGpsEvent.from(event);

    assertEquals("Tracker: 1 | lat: " + latitude + " lon: " + longitude, simpleEvent.toString());
  }

  @Test
  public void trackerNumberFromTest() {
    assertEquals(trackerNumber, SimpleGpsEvent.trackerNumberFrom(event.name));
  }
}
