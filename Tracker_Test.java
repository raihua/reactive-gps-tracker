import static org.junit.Assert.assertEquals;

import nz.sodium.Cell;
import nz.sodium.CellSink;
import nz.sodium.StreamSink;
import nz.sodium.time.MillisecondsTimerSystem;
import org.junit.Before;
import org.junit.Test;

public class Tracker_Test {
  CellSink<GpsEvent> ev;

  @Before
  public void setUp() {
    GpsEvent tracker1 = new GpsEvent("Tracker1", 40.0136416, 116.34576, 154.2);
    ev = new CellSink<>(tracker1);
  }

  @Test
  public void TestTrackerNameImplementation() {
    Cell<Integer> trackerNumber = ev.map((e -> Integer.parseInt(e.name.replace("Tracker", ""))));

    assertEquals(1, (int) (trackerNumber.sample()));
  }

  @Test
  public void TestAltitudeRemovedAndThreeSeparateCellsWorks() {
    Cell<String> name = ev.map((e -> e.name));
    Cell<Double> latitude = ev.map(e -> e.latitude);
    Cell<Double> longitude = ev.map(e -> e.longitude);
    assertEquals("Tracker1", name.sample());
    assertEquals((Double) 40.0136416, (Double) latitude.sample());
    assertEquals((Double) 116.34576, (Double) longitude.sample());
  }

  @Test
  public void TestThreeSecondClear() {
    // Get event
    // Set alarm for now and delay on sys.time, map and hold
    // Feed to sys.at
    // OrElse to add event stream to alarm stream
    MillisecondsTimerSystem timer = new MillisecondsTimerSystem();
    long startTime = timer.time.sample();

    StreamSink<String> streamTime = new StreamSink<>();
    streamTime.snapshot(timer.time, (s, t) -> t - startTime).listen(t -> System.out.println(t));
  }
}
