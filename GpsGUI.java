import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import nz.sodium.Stream;
import nz.sodium.Transaction;

public class GpsGUI {
  public static void main(String[] args) {
    JFrame frame = new JFrame("GpsGUI");
    frame.setLayout(new GridLayout(2, 5));

    JPanel trackersFrame = new JPanel();
    trackersFrame.setLayout(new GridLayout(5, 2, 8, 8));
    trackersFrame.setBorder(BorderFactory.createTitledBorder("Trackers"));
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
    });

    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.pack();
    frame.setVisible(true);
  }
}
