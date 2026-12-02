package com.mycompany.simuladoremergencias;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Principal {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.out.println("Se utilizara la apariencia predeterminada.");
            }
            new Interfaz().setVisible(true);
        });
    }
}