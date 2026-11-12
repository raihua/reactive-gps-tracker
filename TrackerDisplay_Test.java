import static org.junit.Assert.assertEquals;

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
    assertEquals("-", display.trackerIdText.sample());
    assertEquals("-", display.latitudeText.sample());
    assertEquals("-", display.longitudeText.sample());
  }

  @Test
  public void parsesTrackerNumber() {
    events.send(tracker1);
    assertEquals("1", display.trackerIdText.sample());
  }

  @Test
  public void showsLatitudeAndLongitudeText() {
    events.send(tracker1);
    assertEquals("40.0136416", display.latitudeText.sample());
    assertEquals("116.34576", display.longitudeText.sample());
  }

  @Test
  public void showsLatestEvent() {
    events.send(tracker1);
    events.send(new GpsEvent("Tracker1", 31.0, 117.0, 150.0));
    assertEquals("31.0", display.latitudeText.sample());
  }

  @Test
  public void parsesTwoDigitTrackerNumber() {
    events.send(new GpsEvent("Tracker19", 0.6, 0.5, 0.0));
    assertEquals("19", display.trackerIdText.sample());
  }
}
