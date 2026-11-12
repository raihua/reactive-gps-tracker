import javax.swing.JFrame;
import nz.sodium.Transaction;

public class GpsGUI {
  public static void main(String[] args) {
    JFrame frame = new JFrame("GpsGUI");

    Transaction.runVoid(() -> {});
  }
}
