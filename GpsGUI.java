import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import nz.sodium.Stream;
import nz.sodium.Transaction;
import nz.sodium.time.MillisecondsTimerSystem;
import nz.sodium.time.TimerSystem;

public class GpsGUI {
  private static final int COLUMNS = 2;
  private static final int ROWS = 2;
  private static final String WINDOW_TITLE = "GpsGUI";

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame(WINDOW_TITLE);
      frame.setLayout(new BorderLayout(ROWS, COLUMNS));

      TimerSystem<Long> timerSystem = new MillisecondsTimerSystem();

      Transaction.runVoid(() -> {
        GpsService gpsService = new GpsService();
        List<Stream<GpsEvent>> trackerEvents = List.of(gpsService.getEventStreams());

        TrackerTable trackerTable = new TrackerTable(trackerEvents);
        frame.add(trackerTable.getPanel());

        // LatestTrackerDisplay latestTrackerDisplay = new LatestTrackerDisplay(trackerEvents);
        // frame.add(latestTrackerDisplay.getPanel());

        // Part 2
      });

      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.pack();
      frame.setVisible(true);
    });
  }
}
