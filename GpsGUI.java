import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JFrame;
import nz.sodium.Stream;
import nz.sodium.Transaction;

public class GpsGUI {
  public static void main(String[] args) {
    // Window Settings
    JFrame frame = new JFrame("GpsGUI");
    frame.setLayout(new GridLayout(2, 1));
    frame.getContentPane().setBackground(Color.white);

    Transaction.runVoid(() -> {
      // Provided Example code
      // Initialise the GPS Service
      GpsService serv = new GpsService();

      // Retrieve Event Streams
      Stream<GpsEvent>[] streams = serv.getEventStreams();

      // Create and add TrackerPanel
      frame.add(new TrackerPanel(streams).getPanel());

      // Create and add Latest Display Panel
      frame.add(new LatestTrackerDisplay(streams).getPanel());
    });

    // Part 2

    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.pack();
    frame.setVisible(true);
  }
}
