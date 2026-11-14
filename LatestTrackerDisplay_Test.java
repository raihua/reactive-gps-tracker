import static org.junit.Assert.assertEquals;

import nz.sodium.Cell;
import nz.sodium.StreamSink;
import nz.sodium.Transaction;
import nz.sodium.time.MillisecondsTimerSystem;
import nz.sodium.time.TimerSystem;
import org.junit.Before;
import org.junit.Test;

/** Tests the tracker display behavior. */
public class LatestTrackerDisplay_Test {
  private TimerSystem<Long> sys = new MillisecondsTimerSystem();
  private StreamSink<GpsEvent> events;

  private final GpsEvent tracker1 = new GpsEvent("Tracker1", 40.0136416, 116.34576, 154.2);

  @Before
  public void setUp() {
    events = new StreamSink<>();
  }

  @Test
  public void showsIdleTextBeforeAnyEvent() {
    Cell<String> message =
        Transaction.run(() -> LatestTrackerDisplay.withTimeout(events, sys, 3000, ""));

    assertEquals("", message.sample());
  }

  @Test
  public void showsTextAfterEvent() throws InterruptedException {
    Cell<String> message =
        Transaction.run(() -> LatestTrackerDisplay.withTimeout(events, sys, 3000, ""));

    events.send(tracker1);
    assertEquals(LatestTrackerDisplay.toCsv(tracker1), message.sample());
  }

  @Test
  public void clearsAfterThreeSeconds() throws InterruptedException {
    Cell<String> message =
        Transaction.run(() -> LatestTrackerDisplay.withTimeout(events, sys, 3000, ""));

    events.send(tracker1);
    assertEquals(LatestTrackerDisplay.toCsv(tracker1), message.sample());

    // Message should be cleared after 3s
    Thread.sleep(3000);
    assertEquals("", message.sample());
  }

  @Test
  public void keepsBeforeThreeSeconds() throws InterruptedException {
    Cell<String> message =
        Transaction.run(() -> LatestTrackerDisplay.withTimeout(events, sys, 3000, ""));

    events.send(tracker1);
    assertEquals(LatestTrackerDisplay.toCsv(tracker1), message.sample());

    // Before 3 seconds, should still show message
    Thread.sleep(2500);
    assertEquals(LatestTrackerDisplay.toCsv(tracker1), message.sample());
  }

  @Test
  public void toCsvSuccess() {
    String result = LatestTrackerDisplay.toCsv(tracker1);

    assertEquals("Tracker1,40.0136416,116.34576,154.2", result);
  }

  @Test
  public void newEventReplacesPrevious() {
    GpsEvent tracker2 = new GpsEvent("Tracker2", 39.98, 116.33, 46.0);
    Cell<String> message =
        Transaction.run(() -> LatestTrackerDisplay.withTimeout(events, sys, 3000, ""));

    events.send(tracker1);
    events.send(tracker2);

    assertEquals(LatestTrackerDisplay.toCsv(tracker2), message.sample());
  }

  @Test
  public void newEventResetsTimer() throws InterruptedException {
    GpsEvent tracker2 = new GpsEvent("Tracker2", 39.98, 116.33, 46.0);
    Cell<String> message =
        Transaction.run(() -> LatestTrackerDisplay.withTimeout(events, sys, 3000, ""));

    events.send(tracker1);
    Thread.sleep(2000);
    events.send(tracker2);

    // 4 s after the first event, but only 2 s after the second
    Thread.sleep(2000);
    assertEquals(LatestTrackerDisplay.toCsv(tracker2), message.sample());
  }
}
