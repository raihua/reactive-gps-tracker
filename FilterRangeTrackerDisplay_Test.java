import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Test;

public class FilterRangeTrackerDisplay_Test {
  @Test
  public void parseTextNormalDoubleSucceeds() {
    String text = "40.0";
    Optional<Double> result = FilterRangeTrackerDisplay.parseText(text);

    assertTrue(result.isPresent());
    assertEquals(40.0, result.get(), 1e-9);
  }

  @Test
  public void parseTextRejectsInvalidInput() {
    for (String s : List.of("", "   ", "abc", "1,5", "40.0.1", "NaN", "Infinity", "-Infinity")) {
      assertTrue(s, FilterRangeTrackerDisplay.parseText(s).isEmpty());
    }
  }

  @Test
  public void parseTextNegativeSucceeds() {
    assertEquals(-34.9285, FilterRangeTrackerDisplay.parseText("-34.9285").get(), 1e-9);
  }

  @Test
  public void parseTextTrimsWhitespace() {
    assertEquals(40.0, FilterRangeTrackerDisplay.parseText("  40.0  ").get(), 1e-9);
  }

  @Test
  public void parseTextEmptyStringIsEmpty() {
    assertTrue(FilterRangeTrackerDisplay.parseText("").isEmpty());
  }

  @Test
  public void parseTextNonNumericIsEmpty() {
    assertTrue(FilterRangeTrackerDisplay.parseText("abc").isEmpty());
  }

  @Test
  public void parseTextNaNIsEmpty() {
    assertTrue(FilterRangeTrackerDisplay.parseText("NaN").isEmpty());
  }

  @Test
  public void parseTextInfinityIsEmpty() {
    assertTrue(FilterRangeTrackerDisplay.parseText("Infinity").isEmpty());
  }

  @Test
  public void distanceMetres_success() {
    // Altitude in metres
    GpsEvent a = new GpsEvent("Tracker1", -34.9285, 138.6007, 50);
    GpsEvent b = new GpsEvent("Tracker2", -34.9275, 138.6017, 60);

    assertEquals(144.30, FilterRangeTrackerDisplay.distanceMetres(a, b), 1e-1);
  }

  @Test
  public void totalDistance_success() {
    GpsEvent a = new GpsEvent("Tracker1", -34.9285, 138.6007, 50);
    GpsEvent b = new GpsEvent("Tracker2", -34.9275, 138.6017, 60);
    GpsEvent c = new GpsEvent("Tracker3", -34.9275, 138.6017, 70);
    GpsEvent d = new GpsEvent("Tracker4", -34.9275, 138.6017, 80);
    FilterRangeTrackerDisplay.TimedEvent aT = new FilterRangeTrackerDisplay.TimedEvent(a, 0L);
    FilterRangeTrackerDisplay.TimedEvent bT = new FilterRangeTrackerDisplay.TimedEvent(b, 0L);
    FilterRangeTrackerDisplay.TimedEvent cT = new FilterRangeTrackerDisplay.TimedEvent(c, 0L);
    FilterRangeTrackerDisplay.TimedEvent dT = new FilterRangeTrackerDisplay.TimedEvent(d, 0L);
    List<FilterRangeTrackerDisplay.TimedEvent> eventWindow = new ArrayList<>();
    eventWindow.add(aT);
    eventWindow.add(bT);
    eventWindow.add(cT);
    eventWindow.add(dT);

    assertEquals(164.3, FilterRangeTrackerDisplay.totalDistance(eventWindow), 1e-1);
  }
}
