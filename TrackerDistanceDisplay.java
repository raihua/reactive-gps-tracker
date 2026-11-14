import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import nz.sodium.Cell;
import nz.sodium.Stream;
import swidgets.SLabel;

/** A display that shows tracker data and total distance travelled in the last 5 minutes. */
public class TrackerDistanceDisplay {
  private static final int ROWS = 6;
  private static final int COLUMNS = 2;
  private static final int GAP = 8;
  private static final int PADDING = 10;
  private static final String NO_DATA = "";

  private final JPanel panel = new JPanel(new GridLayout(ROWS, COLUMNS, GAP, GAP));
  public final Cell<String> trackerNumberText;
  public final Cell<String> latitudeText;
  public final Cell<String> longitudeText;
  public final Cell<String> altitudeText;

  /**
   * Creates a display for one tracker's in-range events and distance travelled.
   *
   * @param timedEvents in-range events from one tracker, each with its arrival time
   * @param distance distance travelled in the last 5 minutes, in metres, as text
   */
  TrackerDistanceDisplay(Stream<TimedEvent> timedEvents, Cell<String> distance) {
    Stream<GpsEvent> events = timedEvents.map(te -> te.event);

    trackerNumberText =
        events.map(e -> String.valueOf(SimpleGpsEvent.trackerNumberFrom(e.name))).hold(NO_DATA);
    latitudeText = events.map(e -> String.valueOf(e.latitude)).hold(NO_DATA);
    longitudeText = events.map(e -> String.valueOf(e.longitude)).hold(NO_DATA);
    altitudeText = events.map(e -> String.format("%.1f", e.altitude)).hold(NO_DATA);

    // Tracker information
    panel.add(PanelHelper.labelled("Tracker Number:", new SLabel(trackerNumberText)));
    panel.add(PanelHelper.labelled("Lat:", new SLabel(latitudeText)));
    panel.add(PanelHelper.labelled("Long:", new SLabel(longitudeText)));
    panel.add(PanelHelper.labelled("Alt (m):", new SLabel(altitudeText)));
    panel.add(new JSeparator());

    // Tracker total distance
    SLabel distanceLabel = new SLabel(distance.map(d -> d + " m"));
    panel.add(PanelHelper.labelled("Distance:", distanceLabel));

    // Styling
    panel.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(NO_DATA),
            BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
  }

  /**
   * Returns the Swing panel containing this tracker's labels, ready to add to a parent container.
   *
   * @return the panel for this tracker display.
   */
  public JPanel getPanel() {
    return panel;
  }
}
