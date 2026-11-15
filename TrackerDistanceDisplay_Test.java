import nz.sodium.Cell;
import nz.sodium.Stream;
import org.junit.Test;

public class TrackerDistanceDisplay_Test {
  @Test
  public void init_doesntThrow() {
    TrackerDistanceDisplay display1 =
        new TrackerDistanceDisplay(new Stream<TimedEvent>(), new Cell<String>("Test"));
  }
}
