import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import nz.sodium.Stream;

/** Shows a display for each GPS tracker. */
class TrackerTable {
  private static final int ROWS = 2;
  private static final int COLUMNS = 5;
  private final JPanel panel = new JPanel(new GridLayout(ROWS, COLUMNS));

  /**
   * Builds tracker displays for all streams. This must be built inside a Sodium transaction.
   *
   * @param trackerEvents list of GpsService's event streams
   */
  TrackerTable(List<Stream<GpsEvent>> trackerEvents) {
    panel.setBorder(BorderFactory.createTitledBorder("All Trackers"));

    for (Stream<GpsEvent> events : trackerEvents) {
      panel.add(new TrackerDisplay(events).getPanel());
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
