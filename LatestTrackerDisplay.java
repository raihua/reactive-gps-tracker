import java.awt.BorderLayout;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import nz.sodium.Cell;
import nz.sodium.Stream;
import nz.sodium.time.TimerSystem;
import swidgets.SLabel;

/** Displays the latest GPS tracker event and clears it after a period of inactivity. */
public class LatestTrackerDisplay {
  private static final int PADDING = 10;
  private static final long DELAY_MS = 3000;
  private static final String IDLE_TEXT = "";

  private final JPanel panel = new JPanel(new BorderLayout());
  private final Cell<String> message;

  /**
   * Creates a display showing the most recent event from any of the given trackers.
   *
   * @param streams event streams from all trackers
   * @param timerSystem timer used to clear the display after {@value #DELAY_MS} ms of inactivity
   */
  LatestTrackerDisplay(List<Stream<GpsEvent>> streams, TimerSystem<Long> timerSystem) {
    Stream<GpsEvent> combinedEventStreams = Stream.orElse(streams);
    message = withTimeout(combinedEventStreams, timerSystem, DELAY_MS, IDLE_TEXT);

    JPanel csvDisplay = new JPanel(new BorderLayout());
    csvDisplay.add(new JLabel("CSV text: "), BorderLayout.WEST);
    csvDisplay.add(new SLabel(message), BorderLayout.CENTER);
    panel.add(csvDisplay, BorderLayout.CENTER);

    panel.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Latest Tracker Event"),
            BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
  }

  /**
   * Shows each event as CSV text, replacing it with {@code idleText} if no new event arrives within
   * {@code delayMs}. Each new event restarts the timeout.
   *
   * @param events stream of GPS events to display
   * @param sys timer system used to schedule the timeout
   * @param delayMs milliseconds of inactivity before the display is cleared
   * @param idleText text shown before the first event and after a timeout
   * @return a cell holding the latest event as CSV, or {@code idleText}
   */
  static Cell<String> withTimeout(
      Stream<GpsEvent> events, TimerSystem<Long> sys, long delayMs, String idleText) {

    Cell<Optional<Long>> alarm =
        events.snapshot(sys.time, (e, t) -> Optional.of(t + delayMs)).hold(Optional.empty());

    Stream<String> wentIdle = sys.at(alarm).map(t -> idleText);

    return events.map(LatestTrackerDisplay::toCsv).orElse(wentIdle).hold(idleText);
  }

  /**
   * Converts a GPS event to a comma-delimited string of name, latitude, longitude and altitude.
   *
   * @param event the GPS event to convert
   * @return the event as {@code name,latitude,longitude,altitude}
   */
  public static String toCsv(GpsEvent event) {
    return event.name + "," + event.latitude + "," + event.longitude + "," + event.altitude;
  }

  /**
   * Returns the panel containing this display.
   *
   * @return the latest tracker event panel
   */
  public JPanel getPanel() {
    return panel;
  }
}
