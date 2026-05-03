package com.todoapp;

import com.todoapp.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default Swing look and feel silently
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
