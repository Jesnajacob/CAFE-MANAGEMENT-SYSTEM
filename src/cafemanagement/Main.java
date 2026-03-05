package cafemanagement;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception e){}
        System.out.println("[APP] Starting Golden Brew Café Management System...");
        boolean dbOk = DatabaseHelper.testConnection();
        if (!dbOk) {
            int choice = JOptionPane.showConfirmDialog(null,
                "Could not connect to Oracle Database.\n\nCheck:\n  1. Oracle XE is running\n  2. DBConnection.java credentials\n  3. ojdbc8.jar in Libraries\n\nContinue in OFFLINE mode?",
                "Database Unavailable", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) System.exit(0);
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
