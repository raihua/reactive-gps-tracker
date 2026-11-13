import java.awt.Color;
import java.awt.GridLayout;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import nz.sodium.Cell;
import nz.sodium.Stream;
import swidgets.SLabel;

/** Represents a user profile within the application. */
public class TrackerDisplay {
  JPanel panel = new JPanel(new GridLayout(3, 1));
  Cell<Optional<GpsEvent>> latest;
  Cell<String> trackerIdText;
  Cell<String> latitudeText;
  Cell<String> longitudeText;

  /**
   * Creates a display for the supplied GPS event stream.
   *
   * @param events stream of GPS events to display
   */
  TrackerDisplay(Stream<GpsEvent> events) {
    latest = events.map(Optional::of).hold(Optional.empty());
    trackerIdText = latest.map(o -> o.map(l -> l.name.replace("Tracker", "")).orElse("-"));
    latitudeText = latest.map(o -> o.map(l -> String.valueOf(l.latitude)).orElse("-"));
    longitudeText = latest.map(o -> o.map(l -> String.valueOf(l.longitude)).orElse("-"));

    // Panel components
    panel.add(new JLabel("Tracker ID: "));
    panel.add(new SLabel(trackerIdText));
    panel.add(new JLabel("Latitude: "));
    panel.add(new SLabel(latitudeText));
    panel.add(new JLabel("Longitude: "));
    panel.add(new SLabel(longitudeText));

    // Panel properties
    panel.setBackground(Color.white);
    panel.setLayout(new GridLayout(3, 2, 8, 8));
    panel.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(""), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
  }

  /** Returns Tracker Display JPanel */
  public JPanel getPanel() {
    return panel;
  }
}
