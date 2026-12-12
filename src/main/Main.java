package main;

import javax.swing.SwingUtilities;
import ui.PriceCheckerGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PriceCheckerGUI());
    }
}
