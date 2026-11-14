import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import nz.sodium.Cell;
import nz.sodium.Stream;
import swidgets.SLabel;

public class TrackerDistanceDisplay {
  private static final int ROWS = 4;
  private static final int COLUMNS = 2;
  private static final int GAP = 8;
  private static final int PADDING = 10;
  private static final String NO_DATA = "";

  private final JPanel panel = new JPanel(new GridLayout(ROWS, COLUMNS, GAP, GAP));
  public final Cell<String> trackerNumberText;
  public final Cell<String> latitudeText;
  public final Cell<String> longitudeText;
  public final Cell<String> altitudeText;

  TrackerDistanceDisplay(Stream<TimedEvent> timedEvents, Cell<String> distance) {
    trackerNumberText =
        timedEvents
            .map(te -> te.event)
            .map(e -> SimpleGpsEvent.from(e))
            .map(i -> String.valueOf(i.trackerNumber))
            .hold(NO_DATA);
    latitudeText =
        timedEvents.map(te -> te.event).map(e -> String.valueOf(e.latitude)).hold(NO_DATA);
    longitudeText =
        timedEvents.map(te -> te.event).map(e -> String.valueOf(e.longitude)).hold(NO_DATA);
    altitudeText =
        timedEvents.map(te -> te.event).map(e -> String.valueOf(e.altitude)).hold(NO_DATA);

    panel.add(new JLabel("Tracker Number: "));
    panel.add(new SLabel(trackerNumberText));
    panel.add(new JLabel("Latitude: "));
    panel.add(new SLabel(latitudeText));
    panel.add(new JLabel("Longitude: "));
    panel.add(new SLabel(longitudeText));
    panel.add(new JLabel("Altitude: "));
    panel.add(new SLabel(altitudeText));
    panel.add(new JLabel("Total Distance"));
    panel.add(new SLabel(distance));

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
