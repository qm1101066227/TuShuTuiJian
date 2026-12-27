package bookrec;

import javax.swing.*;

import bookrec.ui.Yonghudenlu;

public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new Yonghudenlu().setVisible(true));
    }
}