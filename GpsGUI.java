import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JFrame;
import nz.sodium.Cell;
import nz.sodium.Stream;
import nz.sodium.Transaction;
import nz.sodium.Unit;
import swidgets.SButton;
import swidgets.STextField;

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
    STextField minLatitudeField = new STextField("");
    Cell<String> minLatitudeText = minLatitudeField.text;
    STextField maxLatitudeField = new STextField("");
    Cell<String> maxLatitudeText = maxLatitudeField.text;

    STextField minLongitudeField = new STextField("");
    Cell<String> minLongitudeText = minLongitudeField.text;
    STextField maxLongitudeField = new STextField("");
    Cell<String> maxLongitudeText = maxLongitudeField.text;

    SButton setButton = new SButton("Set");
    Stream<Unit> setClicks = setButton.sClicked;

    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.pack();
    frame.setVisible(true);
  }
}
