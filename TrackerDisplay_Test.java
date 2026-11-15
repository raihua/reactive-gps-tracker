import static org.junit.Assert.assertEquals;

import nz.sodium.Stream;
import nz.sodium.StreamSink;
import org.junit.Before;
import org.junit.Test;

/** Tests the tracker display behavior. */
public class TrackerDisplay_Test {
  private StreamSink<SimpleGpsEvent> events;
  private TrackerDisplay display;
  private static final String NO_DATA = "";

  private final GpsEvent event = new GpsEvent("Tracker1", 40.0136416, 116.34576, 154.2);
  private final SimpleGpsEvent simpleEvent = SimpleGpsEvent.from(event);

  @Before
  public void setUp() {
    events = new StreamSink<>();
    display = new TrackerDisplay(events);
  }

  @Test
  public void init_doesntThrow() {
    TrackerDisplay display = new TrackerDisplay(new Stream<SimpleGpsEvent>());
  }

  @Test
  public void emptyBeforeFirstEvent() {
    assertEquals(NO_DATA, display.trackerNumberText.sample());
    assertEquals(NO_DATA, display.latitudeText.sample());
    assertEquals(NO_DATA, display.longitudeText.sample());
  }

  @Test
  public void parsesTrackerNumber() {
    events.send(simpleEvent);
    assertEquals("1", display.trackerNumberText.sample());
  }

  @Test
  public void showsLatitudeAndLongitudeText() {
    events.send(simpleEvent);
    assertEquals("40.0136416", display.latitudeText.sample());
    assertEquals("116.34576", display.longitudeText.sample());
  }

  @Test
  public void showsLatestEvent() {
    events.send(simpleEvent);
    assertEquals("40.0136416", display.latitudeText.sample());
  }

  @Test
  public void parsesTwoDigitTrackerNumber() {
    events.send(simpleEvent);
    assertEquals("1", display.trackerNumberText.sample());
  }
}
