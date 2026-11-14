import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import nz.sodium.Cell;
import nz.sodium.CellLoop;
import nz.sodium.Stream;
import nz.sodium.Transaction;
import nz.sodium.Unit;
import nz.sodium.time.TimerSystem;
import swidgets.SButton;
import swidgets.SLabel;
import swidgets.STextField;

/** A display showing the filter range controls, its current setting and filtered trackers. */
public class FilterRangeTrackerDisplay {
  private static final long WINDOW_MS = 300_000L; // 5 minutes
  private static final long TICK_MS = 1000L; // 1 second
  private static final double FEET_TO_METRES = 0.3048;
  private static final double METRES_PER_DEGREE = 111_320;
  private static final int GAP = 10;
  private static final String NO_DATA = "";

  private final JPanel panel = new JPanel();

  /**
   * Creates the range filter controls and a distance display for each tracker.
   *
   * @param events one event stream per tracker
   * @param timerSystem timer used for timestamps and the sliding window
   */
  FilterRangeTrackerDisplay(List<Stream<GpsEvent>> events, TimerSystem<Long> timerSystem) {
    // Sections are stacked top to bottom
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    // Filter controls set up
    STextField minLatitudeField = new STextField("-90.0");
    STextField maxLatitudeField = new STextField("90.0");
    STextField minLongitudeField = new STextField("-180.0");
    STextField maxLongitudeField = new STextField("180.0");

    Cell<Double> minLatitude = minLatitudeField.text.map(s -> parseText(s).orElse(-90.0));
    Cell<Double> maxLatitude = maxLatitudeField.text.map(s -> parseText(s).orElse(90.0));
    Cell<Double> minLongitude = minLongitudeField.text.map(s -> parseText(s).orElse(-180.0));
    Cell<Double> maxLongitude = maxLongitudeField.text.map(s -> parseText(s).orElse(180.0));

    SButton setButton = new SButton("Set");
    Stream<Unit> setClicks = setButton.sClicked;

    // Range filter component set up
    JPanel fields = new JPanel(new GridLayout(2, 2, GAP, GAP));
    fields.add(PanelHelper.labelled("Min Lat:", minLatitudeField));
    fields.add(PanelHelper.labelled("Max Lat:", maxLatitudeField));
    fields.add(PanelHelper.labelled("Min Long:", minLongitudeField));
    fields.add(PanelHelper.labelled("Max Long:", maxLongitudeField));

    JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    buttonRow.add(setButton);

    // Range filter parent container
    JPanel rangeFilter = new JPanel(new BorderLayout(GAP, GAP));
    rangeFilter.add(fields, BorderLayout.CENTER);
    rangeFilter.add(buttonRow, BorderLayout.SOUTH);

    panel.add(PanelHelper.section("Range Filter (leave blank for no limit)", rangeFilter));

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

    // Shared timer so every tracker's window can drop old entries while it is quiet
    Stream<Long> ticks = Transaction.run(() -> periodic(timerSystem, TICK_MS));

    // Build a distance display for each tracker
    JPanel trackerGrid = new JPanel(new GridLayout(0, 5, GAP, GAP));
    for (Stream<GpsEvent> s : events) {
      // Convert altitude from feet to metres
      Stream<GpsEvent> convertedEvents =
          s.map(e -> new GpsEvent(e.name, e.latitude, e.longitude, e.altitude * FEET_TO_METRES));

      // Keep only events inside the current range
      Stream<GpsEvent> inRangeEvents =
          Stream.filterOptional(
              convertedEvents.snapshot(
                  range,
                  (e, r) ->
                      r.contains(e.latitude, e.longitude) ? Optional.of(e) : Optional.empty()));

      // Add arrival time to in-range events
      Stream<TimedEvent> timedEvents =
          inRangeEvents.snapshot(timerSystem.time, (e, t) -> new TimedEvent(e, t));

      // Events add an entry and prune; ticks only prune
      Stream<WindowUpdate> fromEvents =
          timedEvents.map(te -> new WindowUpdate(te.time, Optional.of(te)));
      Stream<WindowUpdate> fromTicks = ticks.map(t -> new WindowUpdate(t, Optional.empty()));

      // Sliding window of the last 5 minutes of in-range events
      Cell<List<TimedEvent>> timedWindow =
          fromEvents
              .orElse(fromTicks)
              .accum(
                  List.of(),
                  (u, oldList) -> {
                    List<TimedEvent> next = new ArrayList<>(oldList);
                    u.added.ifPresent(next::add);

                    long cutOff = u.now - WINDOW_MS;

                    // Remove from front while older than the cut off
                    while (!next.isEmpty() && next.get(0).time < cutOff) {
                      next.remove(0);
                    }

                    return List.copyOf(next);
                  });

      // Calculate distance
      Cell<String> totalDistance =
          timedWindow.map(FilterRangeTrackerDisplay::totalDistance).map(String::valueOf);

      // Show display with distance
      TrackerDistanceDisplay trackerDisplay =
          new TrackerDistanceDisplay(timedEvents, totalDistance);
      trackerGrid.add(trackerDisplay.getPanel());
    }
    panel.add(PanelHelper.section("Distance Travelled (last 5 min, in range)", trackerGrid));
  }

  /**
   * Creates a stream that fires repeatedly, once every period.
   *
   * <p>Must be called inside a Sodium transaction, as it uses a {@link CellLoop}.
   *
   * @param timerSystem timer used to schedule each tick
   * @param periodMs time between ticks, in milliseconds
   * @return a stream of tick times, in milliseconds
   */
  static Stream<Long> periodic(TimerSystem<Long> timerSystem, long periodMs) {
    CellLoop<Optional<Long>> nextAlarm = new CellLoop<>();
    Stream<Long> tick = timerSystem.at(nextAlarm);

    nextAlarm.loop(
        tick.map(t -> Optional.of(t + periodMs))
            .hold(Optional.of(timerSystem.time.sample() + periodMs)));
    return tick;
  }

  /**
   * Calculates the distance between two GPS events, including altitude.
   *
   * <p>Uses a flat-earth approximation, ignoring the curvature of the Earth. The order of a and b
   * doesn't matter.
   *
   * @param a first GPS event, altitude in metres
   * @param b second GPS event, altitude in metres
   * @return the distance between a and b, in metres
   */
  static double distanceMetres(GpsEvent a, GpsEvent b) {
    double meanLat = Math.toRadians((a.latitude + b.latitude) / 2.0);
    double dy = (b.latitude - a.latitude) * METRES_PER_DEGREE;
    double dx = (b.longitude - a.longitude) * METRES_PER_DEGREE * Math.cos(meanLat);
    double dz = b.altitude - a.altitude;

    return Math.sqrt(dx * dx + dy * dy + dz * dz);
  }

  /**
   * Calculates the total distance between consecutive events in a {@code TimedEvent} window.
   *
   * @param window timed events in arrival order
   * @return the total distance in metres, rounded up to the nearest integer
   */
  static int totalDistance(List<TimedEvent> window) {
    double distance = 0;

    for (int i = 1; i < window.size(); i++) {
      GpsEvent a = window.get(i - 1).event;
      GpsEvent b = window.get(i).event;

      distance += distanceMetres(a, b);
    }

    return (int) Math.ceil(distance);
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
}
