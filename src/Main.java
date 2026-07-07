import db.DatabaseInitializer;
import ui.MainFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        DatabaseInitializer.initializeDatabase();

        SwingUtilities.invokeLater(() -> {

            new MainFrame();

        });

    }

}