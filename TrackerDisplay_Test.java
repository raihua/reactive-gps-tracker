import static org.junit.Assert.assertEquals;

import java.util.Optional;
import nz.sodium.StreamSink;
import org.junit.Before;
import org.junit.Test;

/** Tests the tracker display behavior. */
public class TrackerDisplay_Test {
  private StreamSink<GpsEvent> events;
  private TrackerDisplay display;

  private final GpsEvent tracker1 = new GpsEvent("Tracker1", 40.0136416, 116.34576, 154.2);

  @Before
  public void setUp() {
    events = new StreamSink<>();
    display = new TrackerDisplay(events);
  }

  @Test
  public void emptyBeforeFirstEvent() {
    assertEquals(Optional.empty(), display.trackerNumber.sample());
    assertEquals(Optional.empty(), display.latitude.sample());
    assertEquals(Optional.empty(), display.longitude.sample());
  }

  @Test
  public void parsesTrackerNumber() {
    events.send(tracker1);
    assertEquals(Optional.of(1), display.trackerNumber.sample());
  }

  @Test
  public void showsLatitudeAndLongitude() {
    events.send(tracker1);
    assertEquals(Optional.of(40.0136416), display.latitude.sample());
    assertEquals(Optional.of(116.34576), display.longitude.sample());
  }

  @Test
  public void showsLatestEvent() {
    events.send(tracker1);
    events.send(new GpsEvent("Tracker1", 31.0, 117.0, 150.0));
    assertEquals(Optional.of(31.0), display.latitude.sample());
  }

  @Test
  public void parsesTwoDigitTrackerNumber() {
    events.send(new GpsEvent("Tracker19", 0.6, 0.5, 0.0));
    assertEquals(Optional.of(19), display.trackerNumber.sample());
  }
}
