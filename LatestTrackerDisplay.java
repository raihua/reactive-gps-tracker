import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import nz.sodium.Cell;
import nz.sodium.Stream;
import nz.sodium.Transaction;
import nz.sodium.time.MillisecondsTimerSystem;
import nz.sodium.time.TimerSystem;
import swidgets.SLabel;

/** Displays the latest GPS tracker event and clears it after a period of inactivity. */
public class LatestTrackerDisplay {
  JPanel panel = new JPanel(new GridLayout(1, 2));
  TimerSystem<Long> sys = new MillisecondsTimerSystem();
  String idleText = "";
  long delayMs = 3000;
  Cell<String> message = new Cell<String>("");

  LatestTrackerDisplay(Stream<GpsEvent>[] streams) {
    Stream<GpsEvent> combinedEventStreams = Stream.orElse(List.of(streams));

    message =
        Transaction.run(() -> {
          return withTimeout(combinedEventStreams, sys, delayMs, idleText);
        });

    // Panel components
    panel.add(new JLabel("CSV text:"));
    panel.add(new SLabel(message));

    // Panel properties
    panel.setBackground(Color.white);
    panel.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Latest Tracker Event"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
  }

  /**
   * Adds a timeout delay to the GpsEvent stream, which clears the last value upon timeout.
   *
   * @param events GpsEvent stream
   * @param sys Sodium MillisecondTimer
   * @param delayMs delay until idleText shown
   * @param idleText text to show after delayMs
   * @return the csv string for the gps event
   */
  static Cell<String> withTimeout(
      Stream<GpsEvent> events, TimerSystem<Long> sys, long delayMs, String idleText) {

    Cell<Optional<Long>> alarm =
        events.snapshot(sys.time, (m, t) -> Optional.of(t + delayMs)).hold(Optional.empty());

    Stream<String> wentIdle = sys.at(alarm).map(t -> idleText);

    return events.map(e -> toCsv(e)).orElse(wentIdle).hold(idleText);
  }

  /**
   * Converts a GPS event to its CSV representation.
   *
   * @param event GpsEvent from Stream<GpsEvent>
   * @return a comma delimited csv string
   */
  public static String toCsv(GpsEvent event) {
    return event.name + "," + event.latitude + "," + event.longitude + "," + event.altitude;
  }

  /** Returns the Latest Tracker Display's panel. */
  public JPanel getPanel() {
    return panel;
  }
}
