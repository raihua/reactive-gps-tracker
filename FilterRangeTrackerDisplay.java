import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import nz.sodium.Cell;
import nz.sodium.Stream;
import nz.sodium.Unit;
import nz.sodium.time.MillisecondsTimerSystem;
import nz.sodium.time.TimerSystem;
import swidgets.SButton;
import swidgets.SLabel;
import swidgets.STextField;

public class FilterRangeTrackerDisplay {
  private static final long WINDOW_MS = 300_000L; // 5 minutes
  private static final int GAP = 8;
  private static final String NO_DATA = "";

  private final JPanel panel = new JPanel();
  private final TimerSystem<Long> sys = new MillisecondsTimerSystem();

  FilterRangeTrackerDisplay(List<Stream<GpsEvent>> events) {
    // Sections are stacked top to bottom
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    STextField minLatitudeField = new STextField(NO_DATA);
    STextField maxLatitudeField = new STextField(NO_DATA);
    STextField minLongitudeField = new STextField(NO_DATA);
    STextField maxLongitudeField = new STextField(NO_DATA);

    Cell<Double> minLatitude = minLatitudeField.text.map(s -> parseText(s).orElse(-90.0));
    Cell<Double> maxLatitude = maxLatitudeField.text.map(s -> parseText(s).orElse(90.0));
    Cell<Double> minLongitude = minLongitudeField.text.map(s -> parseText(s).orElse(-180.0));
    Cell<Double> maxLongitude = maxLongitudeField.text.map(s -> parseText(s).orElse(180.0));

    SButton setButton = new SButton("Set");
    Stream<Unit> setClicks = setButton.sClicked;

    // Range filter section
    JPanel fields = new JPanel(new GridLayout(2, 2, GAP, GAP));
    fields.add(PanelHelper.labelled("Min Lat:", minLatitudeField));
    fields.add(PanelHelper.labelled("Max Lat:", maxLatitudeField));
    fields.add(PanelHelper.labelled("Min Long:", minLongitudeField));
    fields.add(PanelHelper.labelled("Max Long:", maxLongitudeField));

    JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    buttonRow.add(setButton);

    JPanel rangeFilter = new JPanel(new BorderLayout(GAP, GAP));
    rangeFilter.add(fields, BorderLayout.CENTER);
    rangeFilter.add(buttonRow, BorderLayout.SOUTH);
    panel.add(PanelHelper.section("Range Filter (leave blank for no limit)", rangeFilter));

    // Range setter section
    // 'Set' button click -> requested range -> current range
    Stream<Optional<Range>> requestedRange =
        setClicks.snapshot(
            minLatitude,
            maxLatitude,
            minLongitude,
            maxLongitude,
            (u, minLat, maxLat, minLong, maxLong) ->
                Range.makeRange(minLat, maxLat, minLong, maxLong));

    Cell<Range> range = Stream.filterOptional(requestedRange).hold(Range.WORLD);
    Cell<String> rangeText = range.map(Range::toString);
    Cell<String> rangeStatus =
        requestedRange.map(o -> o.isPresent() ? "Accepted" : "Rejected").hold(NO_DATA);

    // Range status section
    JPanel status = new JPanel(new GridLayout(0, 1, GAP, GAP));
    status.add(PanelHelper.labelled("Current range:", new SLabel(rangeText)));
    status.add(PanelHelper.labelled("Last attempt:", new SLabel(rangeStatus)));
    panel.add(PanelHelper.section("Range Status", status));

    // Combine GpsEvent input streams
    Stream<GpsEvent> combinedEvents = Stream.orElse(events);

    Stream<GpsEvent> inRangeEvents =
        Stream.filterOptional(
            combinedEvents.snapshot(
                range,
                (e, r) -> r.contains(e.latitude, e.longitude) ? Optional.of(e) : Optional.empty()));

    // TODO: sliding window, distance and trackers
  }

  /**
   * Parses a numeric text value and returns a double.
   *
   * @param value numeric text to parse
   * @return the parsed double value, or Optional.empty() if the text is not numeric
   */
  public static Optional<Double> parseText(String value) {
    try {
      double result = Double.parseDouble(value.trim());
      return Double.isFinite(result) ? Optional.of(result) : Optional.empty();
    } catch (NumberFormatException ex) {
      return Optional.empty();
    }
  }

  /**
   * Returns the panel containing this display.
   *
   * @return the filtered range display panel
   */
  public JPanel getPanel() {
    return panel;
  }

  static class TimedEvent {
    GpsEvent event;
    Long time;
    boolean isEvent;

    TimedEvent(GpsEvent event, Long time, boolean isEvent) {
      this.event = event;
      this.time = time;
      this.isEvent = isEvent;
    }
  }
}
