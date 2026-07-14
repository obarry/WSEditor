package com.wsedit.ui;

import com.wsedit.model.PatchModel.EnvelopeModel;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * Canvas component drawing a 4-segment WS envelope.
 * Repaints whenever slider values change via the setTx/setLx methods.
 */
public class EnvelopePanel extends JPanel {

    private final Color stroke;
    private final Color fill;

    private int t1, l0, t2, l1, t3, l2, t4, l3;

    public EnvelopePanel(Color strokeColor, EnvelopeModel m) {
        this.stroke = strokeColor;
        this.fill   = new Color(strokeColor.getRed(),
                                strokeColor.getGreen(),
                                strokeColor.getBlue(), 30);
        loadFrom(m);
        setPreferredSize(new Dimension(200, 72));
        setMinimumSize(new Dimension(80, 60));
        setBackground(UiKit.bgSecondary());
        setBorder(BorderFactory.createLineBorder(UiKit.border(), 1));    }

    public void setT1(int v){ t1=v; repaint(); }
    public void setL0(int v){ l0=v; repaint(); }
    public void setT2(int v){ t2=v; repaint(); }
    public void setL1(int v){ l1=v; repaint(); }
    public void setT3(int v){ t3=v; repaint(); }
    public void setL2(int v){ l2=v; repaint(); }
    public void setT4(int v){ t4=v; repaint(); }
    public void setL3(int v){ l3=v; repaint(); }

    public final void loadFrom(EnvelopeModel m) {
        t1=m.t1; l0=m.l0; t2=m.t2; l1=m.l1;
        t3=m.t3; l2=m.l2; t4=m.t4; l3=m.l3;
        repaint();
    }

    private double tx(int t, int total, int pl, int w) {
        return pl + (double) t / total * w;
    }
    private double ty(int level, int pt, int h) {
        return pt + h - (double) level / 99 * h;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int W = getWidth(), H = getHeight();
        int pl=8, pr=8, pt=8, pb=14;
        int w = W - pl - pr, h = H - pt - pb;

        // Grid
        g2.setColor(new Color(0, 0, 0, 18));
        g2.setStroke(new BasicStroke(0.5f));
        for (int i = 1; i < 4; i++) {
            int gy = pt + h * i / 4;
            g2.drawLine(pl, gy, pl + w, gy);
        }

        int sustainBlock = 40, tail = 20;
        int total = t1 + t2 + t3 + sustainBlock + t4 + tail;

        double x0 = pl;
        double x1 = tx(t1,                              total, pl, w);
        double x2 = tx(t1+t2,                           total, pl, w);
        double x3 = tx(t1+t2+t3,                        total, pl, w);
        double x4 = tx(t1+t2+t3+sustainBlock,           total, pl, w);
        double x5 = tx(t1+t2+t3+sustainBlock+t4,        total, pl, w);

        double y0   = ty(l0, pt, h);
        double y1   = ty(l1, pt, h);
        double y2   = ty(l2, pt, h);
        double y3   = ty(l3, pt, h);
        double yBot = pt + h;

        // Fill
        Path2D path = new Path2D.Double();
        path.moveTo(x0, yBot); path.lineTo(x0, y0);
        path.lineTo(x1, y1);   path.lineTo(x2, y2);
        path.lineTo(x3, y3);   path.lineTo(x4, y3);
        path.lineTo(x5, yBot); path.closePath();
        g2.setColor(fill);
        g2.fill(path);

        // Sustain dashed
        float[] dash = {4f, 3f};
        g2.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_BEVEL, 1, dash, 0));
        g2.setColor(new Color(0,0,0,50));
        g2.drawLine((int)x3, (int)y3, (int)x4, (int)y3);

        // Curve
        Path2D curve = new Path2D.Double();
        curve.moveTo(x0, yBot); curve.lineTo(x0, y0);
        curve.lineTo(x1, y1);   curve.lineTo(x2, y2);
        curve.lineTo(x3, y3);   curve.lineTo(x4, y3);
        curve.lineTo(x5, yBot);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(stroke);
        g2.draw(curve);

        // Labels
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        g2.setColor(UiKit.textMuted());
        String[] lbl = {"T1","T2","T3","Sus","T4"};
        double[] xs  = { x1,  x2,  x3,  x4,  x5 };
        for (int i = 0; i < lbl.length; i++) {
            int lx = (int)xs[i] - 6;
            if (lx > pl && lx < pl + w - 8)
                g2.drawString(lbl[i], lx, H - 2);
        }
        g2.dispose();
    }
}
