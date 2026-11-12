import java.awt.Color;
import java.awt.GridLayout;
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

public class LatestTrackerDisplay {
  JPanel panel = new JPanel(new GridLayout(1, 2));
  TimerSystem<Long> sys = new MillisecondsTimerSystem();
  String idleText = "";
  long delayMs = 3000;
  Cell<String> message = new Cell<String>("");

  LatestTrackerDisplay(Stream<GpsEvent> events) {
    message =
        Transaction.run(() -> {
          return withTimeout(events, sys, delayMs, idleText);
        });

    panel.add(new JLabel("CSV text:"));
    panel.add(new SLabel(message));
    panel.setBackground(Color.white);
    panel.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Latest Tracker Event"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
  }

  static Cell<String> withTimeout(
      Stream<GpsEvent> events, TimerSystem<Long> sys, long delayMs, String idleText) {
    Cell<Optional<Long>> alarm =
        events.snapshot(sys.time, (m, t) -> Optional.of(t + delayMs)).hold(Optional.empty());

    Stream<String> wentIdle = sys.at(alarm).map(t -> idleText);

    return events.map(e -> toCsv(e)).orElse(wentIdle).hold(idleText);
  }

  public static String toCsv(GpsEvent event) {
    return event.name + "," + event.latitude + "," + event.longitude + "," + event.altitude;
  }

  public JPanel getPanel() {
    return panel;
  }
}
