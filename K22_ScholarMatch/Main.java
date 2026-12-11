package scholarmatch.app;

import scholarmatch.ui.ScholarMatchFrame;
import javax.swing.SwingUtilities;

/** Application entry point. */
public final class Main {
    private Main() { }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ScholarMatchFrame().setVisible(true));
    }
}
