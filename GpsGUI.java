import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import nz.sodium.Stream;
import nz.sodium.Transaction;

public class GpsGUI {
  public static void main(String[] args) {
    JFrame frame = new JFrame("GpsGUI");
    frame.setLayout(new GridLayout(2, 1));
    frame.getContentPane().setBackground(Color.white);

    JPanel trackersFrame = new JPanel(new GridLayout(2, 5));
    trackersFrame.setBackground(Color.white);
    trackersFrame.setBorder(BorderFactory.createTitledBorder("All Trackers"));
    frame.add(trackersFrame);

    Transaction.runVoid(() -> {
      // Example code
      // Initialise the GPS Service
      GpsService serv = new GpsService();
      // Retrieve Event Streams
      Stream<GpsEvent>[] streams = serv.getEventStreams();

      // Attach a handler method to each stream
      for (Stream<GpsEvent> s : streams) {
        trackersFrame.add(new TrackerDisplay(s).getPanel());
      }

      // Merge streams for latest tracker display
      Stream<GpsEvent> combinedEventStreams = Stream.orElse(List.of(streams));
      JPanel latestTrackerPanel = new LatestTrackerDisplay(combinedEventStreams).getPanel();
      frame.add(latestTrackerPanel);
    });

    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.pack();
    frame.setVisible(true);
  }
}
