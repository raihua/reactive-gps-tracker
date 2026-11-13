import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import nz.sodium.Stream;

/** Shows a display for each GPS tracker. */
class TrackerTable {
  private static final int ROWS = 2;
  private static final int COLUMNS = 5;
  private static final String BORDER_TITLE = "All Trackers";
  private List<Stream<SimpleGpsEvent>> trackers = new ArrayList<>();
  private final JPanel panel = new JPanel(new GridLayout(ROWS, COLUMNS));

  /**
   * Builds tracker displays for all streams.
   *
   * <p>Must be called inside a Sodium transaction
   *
   * @param trackerEvents list of GpsService's event streams
   */
  TrackerTable(List<Stream<GpsEvent>> trackerEvents) {
    panel.setBorder(BorderFactory.createTitledBorder(BORDER_TITLE));

    for (Stream<GpsEvent> events : trackerEvents) {
      Stream<SimpleGpsEvent> simpleTrackerEvents = events.map(SimpleGpsEvent::from);
      trackers.add(simpleTrackerEvents);
      panel.add(new TrackerDisplay(simpleTrackerEvents).getPanel());
    }
  }

  /**
   * Returns the panel containing a display for each tracker.
   *
   * @return the tracker table panel
   */
  JPanel getPanel() {
    return panel;
  }
}
