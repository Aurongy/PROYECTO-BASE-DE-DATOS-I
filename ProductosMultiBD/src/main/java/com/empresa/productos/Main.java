package com.empresa.productos;

import com.empresa.productos.ui.MainFrame;

import javax.swing.*;

/**
 * Punto de entrada de la aplicación de escritorio.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si el look and feel del sistema no está disponible, se usa el predeterminado de Swing.
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
