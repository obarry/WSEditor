package com.wsedit.ui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/** Design tokens and small factory methods shared across all panels. */
public final class UiKit {

    // ── Palette (Windows 11 / FlatLaf inspired) ───────────────────────────────
    public static final Color BG_PRIMARY    = new Color(0xFFFFFF);
    public static final Color BG_SECONDARY  = new Color(0xF3F3F3);
    public static final Color BG_TERTIARY   = new Color(0xEBEBEB);
    public static final Color ACCENT        = new Color(0x1A73E8);
    public static final Color ACCENT_LIGHT  = new Color(0xE8F0FE);
    public static final Color TEXT_PRIMARY  = new Color(0x1C1C1C);
    public static final Color TEXT_SECONDARY= new Color(0x5F6368);
    public static final Color TEXT_HINT     = new Color(0x9AA0A6);
    public static final Color BORDER        = new Color(0xDDDDDD);
    public static final Color BORDER_STRONG = new Color(0xBBBBBB);
    public static final Color ENV_BLUE      = new Color(0x1A73E8);
    public static final Color ENV_GREEN     = new Color(0x0F9D58);
    public static final Color SECTION_BG    = new Color(0xFAFAFA);

    // ── Typography ─────────────────────────────────────────────────────────────
    public static final Font FONT_BASE  = new Font("Segoe UI", Font.PLAIN,  13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN,  11);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN,  12);
    public static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD,   12);
    public static final Font FONT_MONO  = new Font("Consolas", Font.PLAIN,  12);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.PLAIN,  14);
    public static final Font FONT_SECTION_HDR = new Font("Segoe UI", Font.BOLD, 11);

    // ── Borders ────────────────────────────────────────────────────────────────
    public static Border lineBorder()  { return BorderFactory.createLineBorder(BORDER, 1); }
    public static Border panelPad()    { return BorderFactory.createEmptyBorder(10, 12, 10, 12); }
    public static Border sectionPad()  { return BorderFactory.createEmptyBorder(8, 10, 8, 10); }
    public static Border noBorder()    { return BorderFactory.createEmptyBorder(); }

    private UiKit() {}

    // ── Factory: section header label ─────────────────────────────────────────
    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(FONT_SECTION_HDR);
        l.setForeground(TEXT_HINT);
        return l;
    }

    // ── Factory: regular param label (right-aligned, fixed width) ─────────────
    public static JLabel paramLabel(String text, int width) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_SECONDARY);
        l.setPreferredSize(new Dimension(width, 20));
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    // ── Factory: mono value display label ─────────────────────────────────────
    public static JLabel valueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_MONO);
        l.setForeground(TEXT_PRIMARY);
        l.setPreferredSize(new Dimension(38, 20));
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    // ── Factory: slider + live value label linked together ────────────────────
    /** Returns a [slider, valueLabel] pair wired so the label tracks the slider. */
    public static JComponent[] labeledSlider(int min, int max, int value,
                                             String suffix, boolean signed) {
        JSlider slider = new JSlider(min, max, value);
        slider.setOpaque(false);

        String initial = formatValue(value, signed) + suffix;
        JLabel val = valueLabel(initial);
        slider.addChangeListener(e ->
            val.setText(formatValue(slider.getValue(), signed) + suffix));

        return new JComponent[]{slider, val};
    }

    private static String formatValue(int v, boolean signed) {
        return signed && v > 0 ? "+" + v : String.valueOf(v);
    }

    // ── Factory: thin horizontal separator ────────────────────────────────────
    public static JSeparator hsep() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ── Factory: small combo box ──────────────────────────────────────────────
    public static JComboBox<String> combo(String... items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT_LABEL);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        return c;
    }

    // ── Helper: add a labeled slider row to a panel (BoxLayout Y) ─────────────
    public static void addParamRow(JPanel parent, String labelText,
                                   int min, int max, int value,
                                   String suffix, boolean signed) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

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

    // ── Helper: add a labeled combo row ───────────────────────────────────────
    public static void addComboRow(JPanel parent, String labelText,
                                   String... items) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel lbl = paramLabel(labelText, 100);
        JComboBox<String> cb = combo(items);

        row.add(lbl);
        row.add(Box.createHorizontalStrut(8));
        row.add(cb);
        parent.add(row);
        parent.add(Box.createVerticalStrut(4));
    }

    // ── Helper: modulation source + amount row ────────────────────────────────
    public static void addModRow(JPanel parent, String defaultSrc,
                                 int amount, String[] sources) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JComboBox<String> src = new JComboBox<>(sources);
        src.setSelectedItem(defaultSrc);
        src.setFont(FONT_LABEL);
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
}
