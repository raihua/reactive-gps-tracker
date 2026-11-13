import java.util.List;
import java.util.Optional;
import nz.sodium.Cell;
import nz.sodium.Stream;
import nz.sodium.Unit;
import swidgets.SButton;
import swidgets.STextField;

public class FilterRangeTrackerDisplay {
  FilterRangeTrackerDisplay(Stream<GpsEvent>[] events) {
    // Combine GpsEvent input streams
    Stream<GpsEvent> combinedEvents = Stream.orElse(List.of(events));

    STextField minLatitudeField = new STextField("");
    Cell<String> minLatitudeText = minLatitudeField.text;
    STextField maxLatitudeField = new STextField("");
    Cell<String> maxLatitudeText = maxLatitudeField.text;

    STextField minLongitudeField = new STextField("");
    Cell<String> minLongitudeText = minLongitudeField.text;
    STextField maxLongitudeField = new STextField("");
    Cell<String> maxLongitudeText = maxLongitudeField.text;

    SButton setButton = new SButton("Set");
    Stream<Unit> setClicks = setButton.sClicked;
  }

  /**
   * Parses a numeric text value and returns a double.
   *
   * @param value numeric text to parse
   * @return the parsed double value, or Optional.empty() if the text is not numeric
   */
  public static Optional<Double> parseText(String value) {
    try {
      Double result = Double.parseDouble(value);
      return Double.isFinite(result) ? Optional.of(result) : Optional.empty();
    } catch (NumberFormatException ex) {
      return Optional.empty();
    }
  }
}
