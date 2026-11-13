import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import nz.sodium.Stream;
import nz.sodium.Transaction;

/** Tracker Panel with Tracker Displays for Gps Service Event Streams */
public class TrackerPanel {
  JPanel panel = new JPanel(new GridLayout(2, 5));

  /**
   * Builds Tracker Displays for all streams
   *
   * @param streams the GpsService's event streams from GpsService.getEventStreams()
   */
  TrackerPanel(Stream<GpsEvent>[] streams) {
    // Panel properties
    panel.setBackground(Color.white);
    panel.setBorder(BorderFactory.createTitledBorder("All Trackers"));

    Transaction.runVoid(() -> {
      // Create tracker displays for each stream
      for (Stream<GpsEvent> s : streams) {
        // Add tracker display to panel
        panel.add(new TrackerDisplay(s).getPanel());
      }
    });
  }

  /** {@return the Tracker JPanel} */
  public JPanel getPanel() {
    return panel;
  }
}
