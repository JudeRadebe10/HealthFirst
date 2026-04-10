package com.healthfirst.main;

import com.formdev.flatlaf.FlatLightLaf;
import com.healthfirst.view.LoginFrame;
import javax.swing.SwingUtilities;

public class HealthFirstApp {
    public static void main(String[] args) {
        // Optional: setup look and feel for modern UI
        try {
            javax.swing.UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLightLaf. Using default System LaF.");
            try {
                javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
