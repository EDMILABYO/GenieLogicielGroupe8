package com.edouard.groupe8;

import javax.swing.*;

public class ExecPersonInterface {
    public static void main(String[] args) {
        // Lancer l'interface graphique au lieu du code console
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            PersonGUI gui = new PersonGUI();
            gui.setVisible(true);
        });
    }
}