import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import nz.sodium.Cell;
import nz.sodium.Stream;
import swidgets.SLabel;

/** A Swing panel that shows the most recent position reported by a single GPS tracker. */
public class TrackerDisplay {
  private static final int ROWS = 3;
  private static final int COLUMNS = 2;
  private static final int GAP = 8;
  private static final int PADDING = 10;
  private static final String NO_DATA = "";

  private final JPanel panel = new JPanel(new GridLayout(ROWS, COLUMNS, GAP, GAP));
  private final Cell<String> trackerNumberText;
  private final Cell<String> latitudeText;
  private final Cell<String> longitudeText;

  /**
   * Creates a display that shows the latest values from the given tracker's event stream.
   *
   * <p>Must be called inside a Sodium transaction
   *
   * @param events stream of GPS events from a single tracker
   */
  TrackerDisplay(Stream<SimpleGpsEvent> events) {
    trackerNumberText = events.map(e -> String.valueOf(e.trackerNumber)).hold(NO_DATA);
    latitudeText = events.map(e -> String.valueOf(e.latitude)).hold(NO_DATA);
    longitudeText = events.map(e -> String.valueOf(e.longitude)).hold(NO_DATA);

    panel.add(new JLabel("Tracker ID: "));
    panel.add(new SLabel(trackerNumberText));
    panel.add(new JLabel("Latitude: "));
    panel.add(new SLabel(latitudeText));
    panel.add(new JLabel("Longitude: "));
    panel.add(new SLabel(longitudeText));

    panel.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(NO_DATA),
            BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
  }

  /**
   * Returns the Swing panel containing this tracker's labels, ready to add to a parent container.
   *
   * @return the panel for this tracker display
   */
  public JPanel getPanel() {
    return panel;
  }
}
