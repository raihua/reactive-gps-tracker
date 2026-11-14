import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Helper methods for building consistently styled, reusable Swing panels. */
public class PanelHelper {
  // Space between a sections border and its contents in px.
  private static final int PADDING = 10;
  // Space between a component and its label.
  private static final int GAP = 8;

  // Prevent instatiation, use static methods instead.
  private PanelHelper() {}

  /**
   * Puts a label on the left of a component, with the component filling the remaining width.
   *
   * @param text label text
   * @param component the field or value shown beside the label
   * @return a panel holding the label and component on one row
   */
  public static JPanel labelled(String text, JComponent component) {
    JPanel row = new JPanel(new BorderLayout(GAP, 0));
    row.add(new JLabel(text), BorderLayout.WEST);
    row.add(component, BorderLayout.CENTER);
    return row;
  }

  /**
   * Gives a panel a titled, padded border and stops it stretching vertically in the parent's
   * BoxLayout.
   *
   * @param title section title shown in the border
   * @param content the section's contents
   * @return the same panel, ready to add to the main panel
   */
  public static JPanel section(String title, JPanel content) {
    content.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(title),
            BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
    content.setAlignmentX(Component.LEFT_ALIGNMENT);
    content.setMaximumSize(new Dimension(Integer.MAX_VALUE, content.getPreferredSize().height));
    return content;
  }
}
