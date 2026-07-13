package com.wsedit.ui;

import com.wsedit.model.PatchModel;
import com.wsedit.model.PatchModel.EnvelopeModel;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * The Patch tab content: Wave selector, Pitch, Filter, AmpEnv,
 * LFO 1/2, Env 1, Amp Mod, Bus Assignment.
 *
 * Layout: top wave-tab bar → 2-column grid of sections → bottom bus strip.
 */
public class PatchEditorPanel extends JPanel {

    private final PatchModel model;

    // Wave A/B/C/D selector (top)
    private int currentWave = 0; // 0=All, 1=A, 2=B, 3=C, 4=D

    public PatchEditorPanel(PatchModel model) {
        this.model = model;
        setLayout(new BorderLayout(0, 0));
        setBackground(UiKit.BG_PRIMARY);

        add(buildPatchHeader(), BorderLayout.NORTH);
        add(buildScrollableBody(), BorderLayout.CENTER);
    }

    // ── Patch header: bank/name badge + wave tabs ─────────────────────────────
    private JPanel buildPatchHeader() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UiKit.BG_SECONDARY);
        outer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiKit.BORDER));

        // Info strip
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        info.setOpaque(false);

        JLabel badge = new JLabel("Bank " + model.bank + " · #" + model.number);
        badge.setFont(UiKit.FONT_SMALL);
        badge.setForeground(UiKit.ACCENT);
        badge.setBackground(UiKit.ACCENT_LIGHT);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x1A73E8, false), 0),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)));

        JLabel name = new JLabel(model.name);
        name.setFont(UiKit.FONT_TITLE);
        name.setForeground(UiKit.TEXT_PRIMARY);

        JLabel struct = pill(model.structure + " osc");
        JLabel sync   = pill("Hard Sync: " + (model.hardSync ? "on" : "off"));

        // nav + action buttons
        JButton prev  = iconButton("‹");
        JButton next  = iconButton("›");
        JButton copy  = smallButton("Copier");
        JButton init  = smallButton("Init patch");

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4));
        nav.setOpaque(false);
        nav.add(prev); nav.add(next);
        nav.add(Box.createHorizontalStrut(6));
        nav.add(copy); nav.add(init);

        info.add(badge); info.add(name); info.add(struct); info.add(sync);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(info, BorderLayout.WEST);
        topRow.add(nav,  BorderLayout.EAST);
        outer.add(topRow, BorderLayout.NORTH);

        // Wave tabs
        outer.add(buildWaveTabs(), BorderLayout.SOUTH);
        return outer;
    }

    private JPanel buildWaveTabs() {
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabs.setBackground(UiKit.BG_PRIMARY);
        tabs.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiKit.BORDER));

        String[] labels = {"Toutes", "A", "B", "C", "D"};
        ButtonGroup bg = new ButtonGroup();
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            JToggleButton btn = new JToggleButton(labels[i]);
            btn.setFont(UiKit.FONT_BOLD);
            btn.setSelected(i == 1);
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setBorderPainted(false);
            btn.setPreferredSize(new Dimension(64, 28));
            btn.setForeground(i == 1 ? UiKit.ACCENT : UiKit.TEXT_SECONDARY);
            btn.addActionListener(e -> {
                currentWave = idx;
                btn.setForeground(UiKit.ACCENT);
            });
            bg.add(btn);
            tabs.add(btn);
        }
        return tabs;
    }

    // ── Scrollable 2-column body ───────────────────────────────────────────────
    private JScrollPane buildScrollableBody() {
        JPanel body = new JPanel();
        body.setBackground(UiKit.BG_PRIMARY);
        buildTwoColumnLayout(body);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    /** Lay out sections in two columns using BoxLayout rows. */
    private void buildTwoColumnLayout(JPanel body) {
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // We use a series of split rows (each row = left section | right section)
        JPanel[][] pairs = {
            { buildWaveSection(),   buildPitchSection()  },
            { buildFilterSection(), buildAmpEnvSection() },
            { buildLfo1Section(),   buildLfo2Section()   },
            { buildEnv1Section(),   buildAmpModSection() },
        };

        for (JPanel[] pair : pairs) {
            JPanel row = new JPanel(new GridLayout(1, 2, 0, 0));
            row.setBackground(UiKit.BG_PRIMARY);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            row.add(pair[0]);
            row.add(pair[1]);
            body.add(row);
        }
        body.add(buildBusSection());
    }

    // ── Section builders ───────────────────────────────────────────────────────

    /** Common section wrapper with title label. */
    private JPanel section(String title) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UiKit.BG_PRIMARY);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 1, UiKit.BORDER),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        p.add(UiKit.sectionLabel(title));
        p.add(Box.createVerticalStrut(8));
        return p;
    }

    private JPanel buildWaveSection() {
        PatchModel.WaveModel wm = model.waves[0];
        JPanel p = section("Wave A — sélection PCM");

        UiKit.addComboRow(p, "Wave PCM",
            "*GussDru (WSeq #14)", "Piano 1", "Strings", "Choir Aah",
            "Brass 1", "Organ 1", "EP 1");
        UiKit.addParamRow(p, "Level",      0,  99,  wm.level,      "", false);
        UiKit.addParamRow(p, "Semi",     -24,  24,  wm.semi,      " st", true);
        UiKit.addParamRow(p, "Fine",     -99,  99,  wm.fine,      " ct", true);

        // Tune slope: stored as float 0.00..2.00, slider int 0..200
        JPanel tsRow = new JPanel();
        tsRow.setLayout(new BoxLayout(tsRow, BoxLayout.X_AXIS));
        tsRow.setOpaque(false);
        tsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel lbl = UiKit.paramLabel("Tune slope", 100);
        JSlider slider = new JSlider(0, 200, (int)(wm.tuneSlope * 100));
        slider.setOpaque(false);
        slider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JLabel val = UiKit.valueLabel(String.format("%.2f", wm.tuneSlope));
        slider.addChangeListener(e ->
            val.setText(String.format("%.2f", slider.getValue() / 100.0)));
        tsRow.add(lbl); tsRow.add(Box.createHorizontalStrut(8));
        tsRow.add(slider); tsRow.add(Box.createHorizontalStrut(6)); tsRow.add(val);
        p.add(tsRow);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildPitchSection() {
        JPanel p = section("Pitch");
        UiKit.addComboRow(p, "Bend range",
            "Global","Off","1","2","3","5","7","12");
        UiKit.addParamRow(p, "Ramp amount", -127, 127, model.rampAmount, "", true);
        UiKit.addParamRow(p, "Ramp time",      0,  99, model.rampTime,   "", false);
        UiKit.addParamRow(p, "Velocity amt", -127,127, model.rampVelocity,"", true);

        p.add(UiKit.hsep()); p.add(Box.createVerticalStrut(6));
        p.add(UiKit.sectionLabel("Modulation pitch")); p.add(Box.createVerticalStrut(6));

        String[] mSrcs = modSources();
        UiKit.addModRow(p, model.pitchSrc1, model.pitchAmt1, mSrcs);
        UiKit.addModRow(p, model.pitchSrc2, model.pitchAmt2, mSrcs);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildFilterSection() {
        JPanel p = section("Filter");
        UiKit.addParamRow(p, "Cutoff",      0,  99, model.filterCutoff,    "", false);
        UiKit.addParamRow(p, "Exciter",     0,  99, model.filterExciter,   "", false);
        UiKit.addParamRow(p, "Kbd track", -127, 127, model.filterKbdTrack, "", true);

        p.add(UiKit.hsep()); p.add(Box.createVerticalStrut(6));
        p.add(UiKit.sectionLabel("Modulation filtre")); p.add(Box.createVerticalStrut(6));

        String[] mSrcs = modSources();
        UiKit.addModRow(p, model.filterSrc1, model.filterAmt1, mSrcs);
        UiKit.addModRow(p, model.filterSrc2, model.filterAmt2, mSrcs);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildAmpEnvSection() {
        JPanel p = section("Amp Env");
        EnvelopeModel m = model.ampEnv;

        EnvelopePanel envPanel = new EnvelopePanel(UiKit.ENV_BLUE, m);
        envPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        envPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        p.add(envPanel); p.add(Box.createVerticalStrut(8));

        // 2-column grid for T/L pairs
        JPanel grid = new JPanel(new GridLayout(4, 4, 4, 3));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        addEnvCell(grid, envPanel, "T1 Atk", 0, 99, m.t1, 0);
        addEnvCell(grid, envPanel, "L0 init", 0, 99, m.l0, 1);
        addEnvCell(grid, envPanel, "T2 Dec", 0, 99, m.t2, 2);
        addEnvCell(grid, envPanel, "L1 peak", 0, 99, m.l1, 3);
        addEnvCell(grid, envPanel, "T3 Slp", 0, 99, m.t3, 4);
        addEnvCell(grid, envPanel, "L2 dec",  0, 99, m.l2, 5);
        addEnvCell(grid, envPanel, "T4 Rel", 0, 99, m.t4, 6);
        addEnvCell(grid, envPanel, "L3 sus",  0, 99, m.l3, 7);

        p.add(grid); p.add(Box.createVerticalStrut(8));
        UiKit.addParamRow(p, "Vel env amt", -127, 127, model.velEnvAmt,   "", true);
        UiKit.addParamRow(p, "Kbd track",   -127, 127, model.ampKbdTrack, "", true);
        p.add(Box.createVerticalGlue());
        return p;
    }

    /** Adds a tiny label+slider cell to the envelope grid. */
    private void addEnvCell(JPanel grid, EnvelopePanel env,
                             String lbl, int min, int max, int val, int field) {
        JLabel label = new JLabel(lbl);
        label.setFont(UiKit.FONT_SMALL);
        label.setForeground(UiKit.TEXT_SECONDARY);

        JSlider s = new JSlider(min, max, val);
        s.setOpaque(false);

        JLabel vl = new JLabel(String.valueOf(val));
        vl.setFont(UiKit.FONT_MONO.deriveFont(11f));
        vl.setForeground(UiKit.TEXT_PRIMARY);
        vl.setPreferredSize(new Dimension(28, 16));
        vl.setHorizontalAlignment(SwingConstants.RIGHT);

        s.addChangeListener(e -> {
            int v = s.getValue(); vl.setText(String.valueOf(v));
            switch(field){
                case 0->env.setT1(v); case 1->env.setL0(v);
                case 2->env.setT2(v); case 3->env.setL1(v);
                case 4->env.setT3(v); case 5->env.setL2(v);
                case 6->env.setT4(v); case 7->env.setL3(v);
            }
        });

        JPanel cell = new JPanel();
        cell.setLayout(new BoxLayout(cell, BoxLayout.X_AXIS));
        cell.setOpaque(false);
        cell.add(label); cell.add(Box.createHorizontalStrut(3));
        cell.add(s);     cell.add(Box.createHorizontalStrut(2));
        cell.add(vl);

        grid.add(cell);
    }

    private JPanel buildLfo1Section() { return buildLfoSection("LFO 1",
        model.lfo1Shape, model.lfo1Rate, model.lfo1Amt, model.lfo1Delay,
        model.lfo1FadeIn, model.lfo1Sync, model.lfo1DepthSrc, model.lfo1DepthAmt,
        model.lfo1RateSrc, model.lfo1RateAmt); }

    private JPanel buildLfo2Section() { return buildLfoSection("LFO 2",
        model.lfo2Shape, model.lfo2Rate, model.lfo2Amt, model.lfo2Delay,
        model.lfo2FadeIn, model.lfo2Sync, model.lfo2DepthSrc, model.lfo2DepthAmt,
        model.lfo2RateSrc, model.lfo2RateAmt); }

    private JPanel buildLfoSection(String title, String shape,
            int rate, int amt, int delay, int fadeIn, boolean sync,
            String depthSrc, int depthAmt, String rateSrc, int rateAmt) {

        JPanel p = section(title);

        // Shape buttons
        JPanel shapeRow = new JPanel();
        shapeRow.setLayout(new BoxLayout(shapeRow, BoxLayout.X_AXIS));
        shapeRow.setOpaque(false);
        shapeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel shapeLbl = UiKit.paramLabel("Shape", 100);
        LfoShapeSelector shapes = new LfoShapeSelector(
            LfoShapeSelector.Shape.valueOf(shape.toUpperCase().replace(" ","_")));
        shapeRow.add(shapeLbl);
        shapeRow.add(Box.createHorizontalStrut(8));
        shapeRow.add(shapes);
        shapeRow.add(Box.createHorizontalGlue());
        p.add(shapeRow); p.add(Box.createVerticalStrut(4));

        UiKit.addParamRow(p, "Rate",      0,  99, rate,    "", false);
        UiKit.addParamRow(p, "Initial amt", 0, 127, amt,   "", false);
        UiKit.addParamRow(p, "Delay",     0,  99, delay,   "", false);
        UiKit.addParamRow(p, "Fade-in",   0,  99, fadeIn,  "", false);
        UiKit.addComboRow(p, "Sync", "Off", "On");

        p.add(UiKit.hsep()); p.add(Box.createVerticalStrut(6));
        p.add(UiKit.sectionLabel("Depth mod")); p.add(Box.createVerticalStrut(4));
        UiKit.addModRow(p, depthSrc, depthAmt, modSources());

        p.add(Box.createVerticalStrut(4));
        p.add(UiKit.sectionLabel("Rate mod")); p.add(Box.createVerticalStrut(4));
        UiKit.addModRow(p, rateSrc, rateAmt, modSources());

        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildEnv1Section() {
        JPanel p = section("Env 1 — modulateur libre");
        EnvelopeModel m = model.env1;

        EnvelopePanel envPanel = new EnvelopePanel(UiKit.ENV_GREEN, m);
        envPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        envPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        p.add(envPanel); p.add(Box.createVerticalStrut(8));

        JPanel grid = new JPanel(new GridLayout(4, 4, 4, 3));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        addEnvCell(grid, envPanel, "T1 Atk", 0,99, m.t1, 0);
        addEnvCell(grid, envPanel, "L0",     0,99, m.l0, 1);
        addEnvCell(grid, envPanel, "T2 Dec", 0,99, m.t2, 2);
        addEnvCell(grid, envPanel, "L1",     0,99, m.l1, 3);
        addEnvCell(grid, envPanel, "T3",     0,99, m.t3, 4);
        addEnvCell(grid, envPanel, "L2",     0,99, m.l2, 5);
        addEnvCell(grid, envPanel, "T4 Rel", 0,99, m.t4, 6);
        addEnvCell(grid, envPanel, "L3 sus", 0,99, m.l3, 7);

        p.add(grid);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildAmpModSection() {
        JPanel p = section("Amp Mod");
        String[] srcs = modSources();
        UiKit.addModRow(p, model.ampModSrc1, model.ampModAmt1, srcs);
        UiKit.addModRow(p, model.ampModSrc2, model.ampModAmt2, srcs);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildBusSection() {
        JPanel p = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        p.setBackground(UiKit.SECTION_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UiKit.BORDER),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        p.add(UiKit.sectionLabel("Bus FX (Wave A)"));
        p.add(labeledCombo("FX Bus",
            new String[]{"BUS-A","BUS-B","1/99…99/1","BUS-C","BUS-D","C+D","Patch","All"},
            "BUS-A"));
        p.add(labeledCheck("Bus A", true));
        p.add(labeledCheck("Bus B", false));
        p.add(labeledCheck("Bus C", false));
        p.add(labeledCheck("Bus D", false));

        JPanel panRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panRow.setOpaque(false);
        panRow.add(new JLabel("A-B Pan mod") {{ setFont(UiKit.FONT_SMALL); setForeground(UiKit.TEXT_HINT); }});
        panRow.add(UiKit.combo("Velocity","CTRKB","Off","Wheel"));
        JComponent[] sw = UiKit.labeledSlider(-127,127,model.abPanAmt,"",true);
        ((JSlider)sw[0]).setPreferredSize(new Dimension(80,22));
        panRow.add(sw[0]); panRow.add(sw[1]);
        p.add(panRow);
        return p;
    }

    // ── Bottom action bar (called from MainFrame) ──────────────────────────────
    public static JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(UiKit.BG_SECONDARY);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiKit.BORDER));

        bar.add(actionButton("↓  Lire depuis HW",  false));
        bar.add(actionButton("↑  Envoyer vers HW", true));
        bar.add(actionButton("Comparer",            false));

        // MIDI status (right-aligned)
        bar.add(Box.createHorizontalGlue());
        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        status.setOpaque(false);
        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0x0F9D58));
                g.fillOval(0, 2, 8, 8);
            }
        };
        dot.setPreferredSize(new Dimension(10,14));
        dot.setOpaque(false);
        JLabel midi = new JLabel("Wavestation SR — ch.1 · Bank 1 · Patch #26");
        midi.setFont(UiKit.FONT_SMALL);
        midi.setForeground(UiKit.TEXT_HINT);
        status.add(dot); status.add(midi);
        bar.add(status);
        return bar;
    }

    // ── Small helpers ──────────────────────────────────────────────────────────
    private static JButton actionButton(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(UiKit.FONT_LABEL);
        if (primary) {
            b.setBackground(UiKit.ACCENT);
            b.setForeground(Color.WHITE);
            b.setOpaque(true);
        }
        return b;
    }

    private JLabel pill(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiKit.FONT_SMALL);
        l.setForeground(UiKit.TEXT_SECONDARY);
        l.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiKit.BORDER_STRONG, 1),
            BorderFactory.createEmptyBorder(1, 6, 1, 6)));
        return l;
    }

    private JButton iconButton(String label) {
        JButton b = new JButton(label);
        b.setFont(UiKit.FONT_TITLE);
        b.setPreferredSize(new Dimension(28, 26));
        return b;
    }

    private JButton smallButton(String label) {
        JButton b = new JButton(label);
        b.setFont(UiKit.FONT_LABEL);
        return b;
    }

    private JPanel labeledCombo(String label, String[] items, String selected) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UiKit.FONT_SMALL); l.setForeground(UiKit.TEXT_SECONDARY);
        JComboBox<String> c = new JComboBox<>(items);
        c.setSelectedItem(selected);
        c.setFont(UiKit.FONT_LABEL);
        row.add(l); row.add(c);
        return row;
    }

    private JPanel labeledCheck(String label, boolean checked) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row.setOpaque(false);
        JCheckBox cb = new JCheckBox(label, checked);
        cb.setFont(UiKit.FONT_LABEL);
        cb.setOpaque(false);
        row.add(cb);
        return row;
    }

    private static String[] modSources() {
        return new String[]{
            "Off","KEYBD","CTRKB","VEL","EXVEL",
            "LFO 1","LFO 2","ENV 1","AT","AT+WH",
            "WHEEL","MIDI 1","MIDI 2","PEDAL"
        };
    }

    /**
     * FlowLayout variant that wraps to next line when the container is too narrow.
     * Standard FlowLayout doesn't do this correctly in all cases.
     */
    private static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }
        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0) targetWidth = Integer.MAX_VALUE;
                int hgap = getHgap(), vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - insets.left - insets.right - hgap * 2;
                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0, rowHeight = 0;
                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component m = target.getComponent(i);
                    if (!m.isVisible()) continue;
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowWidth + d.width > maxWidth) {
                        dim.width = Math.max(dim.width, rowWidth);
                        dim.height += rowHeight + vgap;
                        rowWidth = 0; rowHeight = 0;
                    }
                    rowWidth += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                dim.width = Math.max(dim.width, rowWidth);
                dim.height += rowHeight + insets.top + insets.bottom + vgap * 2;
                return dim;
            }
        }
    }
}
