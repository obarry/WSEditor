package com.wsedit;

import com.formdev.flatlaf.FlatDarkLaf;
import com.wsedit.ui.MainFrame;

import javax.swing.*;
import java.awt.*;

public class WsEditor {

    public static void main(String[] args) {

        // ── 1. Respect des paramètres DPI Windows ────────────────────────────
        // Indique à la JVM d'utiliser le facteur de mise à l'échelle Windows
        // (Paramètres → Affichage → Mise à l'échelle) plutôt que de tout
        // réduire à 100%. Doit être fait AVANT tout code Swing/AWT.
        System.setProperty("sun.java2d.uiScale.enabled", "true");

        // ── 2. Look & Feel sombre ─────────────────────────────────────────────
        FlatDarkLaf.setup();

        // ── 3. Tokens globaux (par-dessus FlatDarkLaf) ───────────────────────
        // On laisse FlatLaf gérer les couleurs — on n'écrase que
        // les réglages de forme et de taille.
        UIManager.put("defaultFont",         resolveFont());
        UIManager.put("Button.arc",          8);
        UIManager.put("Component.arc",       6);
        UIManager.put("TextComponent.arc",   6);
        UIManager.put("TabbedPane.tabHeight", 34);
        UIManager.put("TabbedPane.underlineColor", new Color(0x60A0FF));
        UIManager.put("ScrollBar.thumbArc",  999);
        UIManager.put("ScrollBar.trackArc",  999);
        UIManager.put("ScrollBar.width",     8);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    /**
     * Résout la police à utiliser en lisant la taille système Windows.
     *
     * Windows expose la taille de police via la propriété système
     * "win.messagebox.font" ou à travers le Toolkit DPI.
     * On cible "Segoe UI" (police système Win 11) à la taille
     * qu'aurait une appli native pour ce DPI.
     *
     * Résultat typique :
     *   96 dpi  (100%) → 13 px
     *   120 dpi (125%) → 13 px  (Windows gère l'agrandissement)
     *   144 dpi (150%) → 13 px  (idem)
     */
    private static Font resolveFont() {
        // FlatLaf lit lui-même le DPI Windows et adapte son rendu.
        // On fournit juste la taille logique — FlatLaf + Java2D font le reste.
        Font sysFont = (Font) UIManager.get("defaultFont");
        if (sysFont != null) return sysFont;           // FlatLaf a déjà réglé ça
        return new Font("Segoe UI", Font.PLAIN, 13);   // fallback
    }
}