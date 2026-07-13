package com.wsedit.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Row of five toggle buttons showing LFO waveform shapes.
 * Clicking one selects it exclusively (radio-button behaviour).
 */
public class LfoShapeSelector extends JPanel {

    public enum Shape { TRIANGLE, SQUARE, SAWTOOTH, RAMP, RANDOM }

    private final List<ShapeButton> buttons = new ArrayList<>();
    private Shape selected;

    public LfoShapeSelector(Shape initial) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        this.selected = initial;

        for (Shape s : Shape.values()) {
            ShapeButton b = new ShapeButton(s, s == initial);
            b.addActionListener(e -> select(s));
            buttons.add(b);
            add(b);
            add(Box.createHorizontalStrut(4));
        }
    }

    private void select(Shape s) {
        selected = s;
        buttons.forEach(b -> b.setSelected(b.shape == s));
    }

    public Shape getSelected() { return selected; }
    public String getSelectedName() { return selected.name(); }

    // ── Inner button ──────────────────────────────────────────────────────────
    private static class ShapeButton extends JToggleButton {

        final Shape shape;

        ShapeButton(Shape shape, boolean sel) {
            this.shape = shape;
            setSelected(sel);
            setPreferredSize(new Dimension(30, 24));
            setMaximumSize(new Dimension(30, 24));
            setOpaque(false);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(true);
            setBorder(BorderFactory.createLineBorder(UiKit.BORDER_STRONG, 1));
            setToolTipText(shape.name().charAt(0) + shape.name().substring(1).toLowerCase());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int W = getWidth(), H = getHeight();
            if (isSelected()) {
                g2.setColor(UiKit.ACCENT_LIGHT);
                g2.fillRoundRect(0, 0, W, H, 6, 6);
                g2.setColor(UiKit.ACCENT);
                g2.drawRoundRect(0, 0, W-1, H-1, 6, 6);
            }

            g2.setColor(isSelected() ? UiKit.ACCENT : UiKit.TEXT_SECONDARY);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int px = 4, py = 5, pw = W - 8, ph = H - 10;
            drawShape(g2, shape, px, py, pw, ph);
            g2.dispose();
        }

        private static void drawShape(Graphics2D g2, Shape s, int x, int y, int w, int h) {
            Path2D p = new Path2D.Double();
            int mx = x + w / 2, bot = y + h, mid = y + h / 2;
            switch (s) {
                case TRIANGLE  -> { p.moveTo(x,mx); p.lineTo(mx,y); p.lineTo(x+w,bot); }
                case SQUARE    -> { p.moveTo(x,bot); p.lineTo(x,y); p.lineTo(mx,y);
                                    p.lineTo(mx,bot); p.lineTo(x+w,bot); p.lineTo(x+w,y); }
                case SAWTOOTH  -> { p.moveTo(x,bot); p.lineTo(mx,y); p.lineTo(mx,bot); p.lineTo(x+w,y); }
                case RAMP      -> { p.moveTo(x,y); p.lineTo(mx,bot); p.lineTo(mx,y); p.lineTo(x+w,bot); }
                case RANDOM    -> { p.moveTo(x,mid);
                                    int step = w/4;
                                    int[] ys = {y, bot, mid, y, bot};
                                    for (int i=0;i<5;i++) p.lineTo(x+step*i, ys[i]);
                                  }
            }
            g2.draw(p);
        }
    }
}
