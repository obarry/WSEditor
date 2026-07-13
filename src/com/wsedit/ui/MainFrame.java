package com.wsedit.ui;

import com.wsedit.model.PatchModel;

import javax.swing.*;
import java.awt.*;

/**
 * Application main window.
 * Contains the top-level tab strip (Bank / Performance / Patch / Wave Seq / Global)
 * and embeds the PatchEditorPanel in the Patch tab.
 * The other tabs are placeholders for future work.
 */
public class MainFrame extends JFrame {

    private final PatchModel patchModel = new PatchModel();

    public MainFrame() {
        super("Korg Wavestation SR — Editor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 860);
        setMinimumSize(new Dimension(780, 600));
        setLocationRelativeTo(null);

        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UiKit.BG_PRIMARY);

        // ── Title bar (simulated Windows 11 chrome) ───────────────────────────
        root.add(buildTitleBar(), BorderLayout.NORTH);

        // ── App-level tab pane ────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(UiKit.FONT_BOLD);

        // Patch tab — fully implemented
        PatchEditorPanel patchPanel = new PatchEditorPanel(patchModel);
        JPanel patchWrapper = new JPanel(new BorderLayout());
        patchWrapper.add(patchPanel,                         BorderLayout.CENTER);
        patchWrapper.add(PatchEditorPanel.buildBottomBar(),  BorderLayout.SOUTH);
        tabs.addTab("Patch", patchWrapper);

        // Placeholder tabs
        tabs.addTab("Bank",        buildPlaceholder("Bank",
            "Vue de la banque : liste de toutes les Performances et Patches,\nnombre de slots utilisés / disponibles."));
        tabs.addTab("Performance", buildPlaceholder("Performance",
            "8 Parts · assignation Patch par Part · FX routing · MIDI map.\n" +
            "Vector joystick A-B-C-D."));
        tabs.addTab("Wave Seq",    buildPlaceholder("Wave Seq",
            "Éditeur de Wave Sequence : liste des steps, durées,\ncrossfades, mode loop."));
        tabs.addTab("Global",      buildPlaceholder("Global",
            "Configuration système : MIDI channel, Pitch Bend Range,\n" +
            "Multiset, Micro-Tune Scales, Utility."));

        // Put Patch first in display order
        tabs.setSelectedIndex(0);

        // ── MIDI device selector bar ───────────────────────────────────────────
        root.add(buildMidiBar(), BorderLayout.SOUTH);
        root.add(tabs,           BorderLayout.CENTER);
        return root;
    }

    // ── Title bar ─────────────────────────────────────────────────────────────
    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiKit.BG_SECONDARY);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiKit.BORDER));
        bar.setPreferredSize(new Dimension(0, 36));

        // Left: window controls (decorative, native frame handles them)
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 9));
        left.setOpaque(false);
        for (Color c : new Color[]{UiKit.BORDER_STRONG, UiKit.BORDER_STRONG, UiKit.BORDER_STRONG}) {
            JPanel dot = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(UiKit.BORDER_STRONG);
                    g.fillOval(0, 0, 11, 11);
                }
            };
            dot.setPreferredSize(new Dimension(13, 13));
            dot.setOpaque(false);
            left.add(dot);
        }

        // Center: app title
        JLabel title = new JLabel("Korg Wavestation SR — Editor");
        title.setFont(UiKit.FONT_BASE);
        title.setForeground(UiKit.TEXT_SECONDARY);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        // Right: save indicator
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        right.setOpaque(false);
        JLabel saved = new JLabel("● Unsaved changes");
        saved.setFont(UiKit.FONT_SMALL);
        saved.setForeground(new Color(0xF4B400));
        right.add(saved);

        bar.add(left,  BorderLayout.WEST);
        bar.add(title, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Bottom MIDI device bar ────────────────────────────────────────────────
    private JPanel buildMidiBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bar.setBackground(UiKit.BG_SECONDARY);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiKit.BORDER));

        // MIDI IN
        JLabel inLbl = new JLabel("MIDI IN");
        inLbl.setFont(UiKit.FONT_SMALL); inLbl.setForeground(UiKit.TEXT_HINT);
        JComboBox<String> midiIn = new JComboBox<>(new String[]{
            "— Aucun —", "Wavestation MIDI OUT", "USB MIDI 1"});
        midiIn.setFont(UiKit.FONT_LABEL);
        midiIn.setPreferredSize(new Dimension(200, 26));

        // MIDI OUT
        JLabel outLbl = new JLabel("MIDI OUT");
        outLbl.setFont(UiKit.FONT_SMALL); outLbl.setForeground(UiKit.TEXT_HINT);
        JComboBox<String> midiOut = new JComboBox<>(new String[]{
            "— Aucun —", "Wavestation MIDI IN", "USB MIDI 1"});
        midiOut.setFont(UiKit.FONT_LABEL);
        midiOut.setPreferredSize(new Dimension(200, 26));

        // Channel
        JLabel chLbl = new JLabel("Canal");
        chLbl.setFont(UiKit.FONT_SMALL); chLbl.setForeground(UiKit.TEXT_HINT);
        JComboBox<String> ch = new JComboBox<>(
            new String[]{"1","2","3","4","5","6","7","8","9","10","11","12","13","14","15","16"});
        ch.setFont(UiKit.FONT_LABEL);
        ch.setPreferredSize(new Dimension(52, 26));

        // Connection indicator
        JPanel indicator = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0xBBBBBB));
                g.fillOval(0, 3, 8, 8);
            }
        };
        indicator.setPreferredSize(new Dimension(10, 14));
        indicator.setOpaque(false);
        JLabel connStatus = new JLabel("Non connecté");
        connStatus.setFont(UiKit.FONT_SMALL);
        connStatus.setForeground(UiKit.TEXT_HINT);

        JButton connect = new JButton("Connecter");
        connect.setFont(UiKit.FONT_LABEL);
        connect.addActionListener(e -> {
            // Stub: in real code, open MIDI device here
            JOptionPane.showMessageDialog(this,
                "Connexion MIDI — non implémenté dans ce prototype.\n" +
                "Ce bouton ouvrira la connexion javax.sound.midi.",
                "Prototype", JOptionPane.INFORMATION_MESSAGE);
        });

        bar.add(inLbl); bar.add(midiIn);
        bar.add(outLbl); bar.add(midiOut);
        bar.add(chLbl); bar.add(ch);
        bar.add(Box.createHorizontalStrut(6));
        bar.add(indicator); bar.add(connStatus);
        bar.add(Box.createHorizontalStrut(4));
        bar.add(connect);
        return bar;
    }

    // ── Placeholder panel for unimplemented tabs ──────────────────────────────
    private JPanel buildPlaceholder(String name, String description) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UiKit.BG_PRIMARY);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UiKit.BG_SECONDARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiKit.BORDER, 1),
            BorderFactory.createEmptyBorder(28, 36, 28, 36)));

        JLabel title = new JLabel(name);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        title.setForeground(UiKit.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("<html><center>" +
            description.replace("\n", "<br>") + "</center></html>");
        sub.setFont(UiKit.FONT_BASE);
        sub.setForeground(UiKit.TEXT_SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tag = new JLabel("— à implémenter —");
        tag.setFont(UiKit.FONT_SMALL);
        tag.setForeground(UiKit.TEXT_HINT);
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(sub);
        card.add(Box.createVerticalStrut(16));
        card.add(tag);

        p.add(card);
        return p;
    }
}
