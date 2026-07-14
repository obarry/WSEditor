package com.wsedit.ui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Design tokens et factories partagés.
 *
 * En mode sombre, les couleurs ne sont PLUS codées en dur :
 * elles sont lues depuis UIManager (FlatDarkLaf les a peuplées).
 * Cela garantit que tout changement de thème se propage partout.
 */
public final class UiKit {

    private UiKit() {}

    // ── Couleurs : toujours lues depuis le L&F courant ────────────────────────
    // On n'utilise JAMAIS new Color(0x...) pour les surfaces et textes.
    // FlatDarkLaf expose ces clés UIManager standard.

    public static Color bg()          { return UIManager.getColor("Panel.background"); }
    public static Color bgSecondary() { return UIManager.getColor("TabbedPane.background"); }
    public static Color border()      { return UIManager.getColor("Separator.foreground"); }
    public static Color textPrimary() { return UIManager.getColor("Label.foreground"); }
    public static Color textMuted()   { return UIManager.getColor("Label.disabledForeground"); }
    public static Color accent()      { return UIManager.getColor("Component.focusColor") != null
                                            ? UIManager.getColor("Component.focusColor")
                                            : new Color(0x60A0FF); }
    public static Color accentBg()    {
        Color a = accent();
        return new Color(a.getRed(), a.getGreen(), a.getBlue(), 30);
    }

    // ── Couleurs fixes (enveloppes — volontairement saturées pour le dark) ────
    public static final Color ENV_BLUE  = new Color(0x4D9EFF);
    public static final Color ENV_GREEN = new Color(0x2DB87A);

    // ── Typographie ───────────────────────────────────────────────────────────
    // On résout depuis UIManager pour respecter les réglages Windows.

    public static Font fontBase()    { return resolve("defaultFont", Font.PLAIN, 13); }
    public static Font fontSmall()   { return resolve("defaultFont", Font.PLAIN, 11); }
    public static Font fontLabel()   { return resolve("defaultFont", Font.PLAIN, 12); }
    public static Font fontBold()    { return resolve("defaultFont", Font.BOLD,  12); }
    public static Font fontMono()    { return monoFont(12); }
    public static Font fontTitle()   { return resolve("defaultFont", Font.PLAIN, 14); }
    public static Font fontSection() { return resolve("defaultFont", Font.BOLD,  11); }

    private static Font resolve(String key, int style, int size) {
        Font f = UIManager.getFont(key);
        if (f != null) return f.deriveFont(style, size);
        return new Font("Segoe UI", style, size);
    }
    private static Font monoFont(int size) {
        // Préfère Consolas (Win), sinon JetBrains Mono, sinon Monospaced
        for (String name : new String[]{"Consolas","JetBrains Mono","Monospaced"}) {
            Font f = new Font(name, Font.PLAIN, size);
            if (!f.getFamily().equals("Dialog")) return f;
        }
        return new Font(Font.MONOSPACED, Font.PLAIN, size);
    }

    // ── Borders ───────────────────────────────────────────────────────────────
    public static Border lineBorder()  { return BorderFactory.createLineBorder(border(), 1); }
    public static Border panelPad()    { return BorderFactory.createEmptyBorder(10, 12, 10, 12); }
    public static Border sectionPad()  { return BorderFactory.createEmptyBorder(8, 10, 8, 10); }
    public static Border noBorder()    { return BorderFactory.createEmptyBorder(); }

    // ── Factories ─────────────────────────────────────────────────────────────

    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(fontSection());
        l.setForeground(textMuted());
        return l;
    }

    public static JLabel paramLabel(String text, int width) {
        JLabel l = new JLabel(text);
        l.setFont(fontLabel());
        l.setForeground(textMuted());
        l.setPreferredSize(new Dimension(width, 20));
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    public static JLabel valueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(fontMono());
        l.setForeground(textPrimary());
        l.setPreferredSize(new Dimension(38, 20));
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    public static JComponent[] labeledSlider(int min, int max, int value,
                                              String suffix, boolean signed) {
        JSlider slider = new JSlider(min, max, value);
        slider.setOpaque(false);
        String initial = fmt(value, signed) + suffix;
        JLabel val = valueLabel(initial);
        slider.addChangeListener(e -> val.setText(fmt(slider.getValue(), signed) + suffix));
        return new JComponent[]{slider, val};
    }

    private static String fmt(int v, boolean signed) {
        return signed && v > 0 ? "+" + v : String.valueOf(v);
    }

    public static JSeparator hsep() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    public static JComboBox<String> combo(String... items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(fontLabel());
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        return c;
    }

    // ── Helpers de construction de lignes ─────────────────────────────────────

    public static void addParamRow(JPanel parent, String labelText,
                                   int min, int max, int value,
                                   String suffix, boolean signed) {
        JPanel row = hrow();
        JLabel lbl = paramLabel(labelText, 100);
        JComponent[] sw = labeledSlider(min, max, value, suffix, signed);
        JSlider slider = (JSlider) sw[0];
        JLabel  val    = (JLabel)  sw[1];
        slider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        row.add(lbl);
        row.add(Box.createHorizontalStrut(8));
        row.add(slider);
        row.add(Box.createHorizontalStrut(6));
        row.add(val);
        parent.add(row);
        parent.add(Box.createVerticalStrut(4));
    }

    public static void addComboRow(JPanel parent, String labelText, String... items) {
        JPanel row = hrow();
        JLabel lbl = paramLabel(labelText, 100);
        JComboBox<String> cb = combo(items);
        row.add(lbl);
        row.add(Box.createHorizontalStrut(8));
        row.add(cb);
        parent.add(row);
        parent.add(Box.createVerticalStrut(4));
    }

    public static void addModRow(JPanel parent, String defaultSrc,
                                 int amount, String[] sources) {
        JPanel row = hrow();
        JComboBox<String> src = new JComboBox<>(sources);
        src.setSelectedItem(defaultSrc);
        src.setFont(fontLabel());
        src.setMaximumSize(new Dimension(130, 26));
        src.setPreferredSize(new Dimension(130, 26));
        JComponent[] sw = labeledSlider(-127, 127, amount, "", true);
        JSlider slider = (JSlider) sw[0];
        JLabel  val    = (JLabel)  sw[1];
        slider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        row.add(src);
        row.add(Box.createHorizontalStrut(8));
        row.add(slider);
        row.add(Box.createHorizontalStrut(6));
        row.add(val);
        parent.add(row);
        parent.add(Box.createVerticalStrut(4));
    }

    /** Ligne horizontale générique. */
    private static JPanel hrow() {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        return row;
    }
}