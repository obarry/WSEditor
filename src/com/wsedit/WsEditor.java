package com.wsedit;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import com.wsedit.ui.MainFrame;

import javax.swing.*;
import java.awt.*;

/**
 * Korg Wavestation SR — Editor GUI prototype.
 * Requires FlatLaf on classpath: https://github.com/JFormDesigner/FlatLaf
 * Run: java -cp "lib/flatlaf.jar:out" com.wsedit.WsEditor
 */
public class WsEditor {

    public static void main(String[] args) {
        // Apply FlatLaf before any Swing component is created
        FlatLightLaf.setup();

        // Fine-tune global UI defaults to match a clean Windows 11 feel
        UIManager.put("defaultFont",            new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Button.arc",             8);
        UIManager.put("Component.arc",          6);
        UIManager.put("TextComponent.arc",      6);
        UIManager.put("TabbedPane.tabHeight",   32);
        UIManager.put("TabbedPane.selectedBackground", new Color(0xFFFFFF));
        UIManager.put("TabbedPane.underlineColor",     new Color(0x1A73E8));
        UIManager.put("ScrollBar.thumbArc",     999);
        UIManager.put("ScrollBar.trackArc",     999);
        UIManager.put("ScrollBar.width",        8);
        UIManager.put("Panel.arc",              0);
        UIManager.put("SplitPane.dividerSize",  5);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
