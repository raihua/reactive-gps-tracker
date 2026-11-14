import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import nz.sodium.Stream;
import nz.sodium.Transaction;
import nz.sodium.time.MillisecondsTimerSystem;
import nz.sodium.time.TimerSystem;

public class GpsGUI {
  private static final int VGAP = 3;
  private static final int HGAP = 3;
  private static final String WINDOW_TITLE = "GpsGUI";

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame(WINDOW_TITLE);
      frame.setLayout(new BorderLayout(HGAP, VGAP));

      TimerSystem<Long> timerSystem = new MillisecondsTimerSystem();

      Transaction.runVoid(() -> {
        GpsService gpsService = new GpsService();
        List<Stream<GpsEvent>> trackerEvents = List.of(gpsService.getEventStreams());

        // Simplified Trackers Table
        TrackerTable trackerTable = new TrackerTable(trackerEvents);
        frame.add(trackerTable.getPanel(), BorderLayout.NORTH);

        // Latest Tracker Section
        LatestTrackerDisplay latestTrackerDisplay =
            new LatestTrackerDisplay(trackerEvents, timerSystem);
        frame.add(latestTrackerDisplay.getPanel(), BorderLayout.CENTER);

        // Filtered Trackers Section
        FilterRangeTrackerDisplay filterDisplay =
            new FilterRangeTrackerDisplay(trackerEvents, timerSystem);
        frame.add(filterDisplay.getPanel(), BorderLayout.SOUTH);
      });

      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.pack();
      frame.setVisible(true);
    });
  }
}
