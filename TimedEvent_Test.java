import org.junit.Test;

public class TimedEvent_Test {
  @Test
  public void init_doesntThrow() {
    TimedEvent update = new TimedEvent(new GpsEvent("null", 0.0, 0.0, 0.0), 1000);
  }
}
