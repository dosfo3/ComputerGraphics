package com.computergraphics.app;

import javax.swing.SwingUtilities;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Computer Graphics");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);

            JLabel label = new JLabel(
                    "Computer Graphics Application",
                    SwingConstants.CENTER
            );

            frame.add(label);
            frame.setVisible(true);
        });
    }
}
