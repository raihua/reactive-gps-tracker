import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Optional;
import org.junit.Test;

public class Range_Test {
  @Test
  public void isValid_validRange_true() {
    double minLat = -90;
    double maxLat = 90;
    double minLong = -180;
    double maxLong = 180;

    assertTrue(Range.isValid(minLat, maxLat, minLong, maxLong));
  }

  @Test
  public void isValid_invalidRange_false() {
    double minLat = -900; // Invalid value
    double maxLat = 90;
    double minLong = -180;
    double maxLong = 180;

    assertFalse(Range.isValid(minLat, maxLat, minLong, maxLong));
  }

  @Test
  public void contains_validValues_true() {
    Range world = Range.WORLD;
    assertTrue(world.contains(-90, 180));
  }

  @Test
  public void contains_invalidValues_false() {
    Range world = Range.WORLD;
    assertFalse(world.contains(200, 180));
  }

  @Test
  public void makeRange_success() {
    double minLat = -90;
    double maxLat = 90;
    double minLong = -180;
    double maxLong = 180;
    Optional<Range> range = Range.makeRange(minLat, maxLat, minLong, maxLong);
    assertEquals(
        "Min Latitude: "
            + minLat
            + " Max Latitude: "
            + maxLat
            + " Min Longitude: "
            + minLong
            + " Max Longitude: "
            + maxLong,
        range.get().toString());
  }
}
