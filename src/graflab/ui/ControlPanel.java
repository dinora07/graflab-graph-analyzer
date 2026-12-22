package graflab.ui;

import graflab.model.Edge;
import graflab.model.Graph;
import graflab.model.GraphParser;
import graflab.model.Layouts;
import graflab.model.Samples;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Chap panel: tugunlar soni, qirralar, matn orqali kiritish, namunaviy graflar va holat xabari.
 */
public class ControlPanel extends JPanel {

    private final AppContext app;
    private final JSpinner nodeCount = new JSpinner(new SpinnerNumberModel(6, 0, Graph.MAX_NODES, 1));
    private final JComboBox<String> uBox = new JComboBox<>(), vBox = new JComboBox<>();
    private final JSpinner wSpin = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 100000.0, 1.0));
    private final JCheckBox directed = new JCheckBox("Yo'naltirilgan");
    private final JCheckBox weighted = new JCheckBox("Og'irlikli");
    private final DefaultListModel<String> edgeModel = new DefaultListModel<>();
    private final JList<String> edgeList = new JList<>(edgeModel);
    private final JLabel edgeCount = Theme.label("0 ta", Font.BOLD, 12.5f, Theme.MUTED);
    private final JTextArea text = new JTextArea(6, 18);
    private final JComboBox<String> samples;
    private final JLabel status = Theme.wrap("Tayyor.", 12.5f, Theme.darker(Theme.GREEN));
    private final RoundedPanel statusBox = new RoundedPanel(new BorderLayout());
    private boolean syncing;

    public ControlPanel(AppContext app) {
        this.app = app;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(Theme.pad(0, 0, 0, 0));

        // 1. Tugunlar soni
        SectionCard c1 = new SectionCard("1", "Tugunlar soni (V)", Theme.RED);
        c1.body().setLayout(new BorderLayout(8, 8));
        Theme.styleField(nodeCount);
        ((JSpinner.DefaultEditor) nodeCount.getEditor()).getTextField().setFont(Theme.font(Font.BOLD, 14));
        ModernButton apply = new ModernButton("Qo'llash", Theme.GREEN);
        apply.addActionListener(e -> {
            app.graph().setNodeCount((Integer) nodeCount.getValue());
            app.graphPanel().resetAll();
            app.graphChanged("Tugunlar soni: " + app.graph().n());
        });
        c1.body().add(nodeCount, BorderLayout.CENTER);
        c1.body().add(apply, BorderLayout.EAST);
        c1.body().add(Theme.wrap("Tugunlar A, B, C… deb nomlanadi (maks. " + Graph.MAX_NODES + ")", 11.5f, Theme.MUTED), BorderLayout.SOUTH);
        addCard(c1);

        // 2. Qirralar
        SectionCard c2 = new SectionCard("2", "Qirralar (E)", Theme.YELLOW);
        c2.setRight(edgeCount);
        JPanel b2 = c2.body();
        b2.setLayout(new BoxLayout(b2, BoxLayout.Y_AXIS));
        JPanel flags = Theme.row(6, styleCheck(directed), styleCheck(weighted));
        directed.addActionListener(e -> {
            if (syncing) return;
            app.graph().setDirected(directed.isSelected());
            app.graphChanged(directed.isSelected() ? "Graf yo'naltirilgan" : "Graf yo'naltirilmagan");
        });
        weighted.addActionListener(e -> {
            if (syncing) return;
            app.graph().setWeighted(weighted.isSelected());
            wSpin.setEnabled(weighted.isSelected());
            app.graphChanged(weighted.isSelected() ? "Og'irliklar hisobga olinadi" : "Og'irliklar hisobga olinmaydi");
        });
        b2.add(left(flags));
        b2.add(Box.createVerticalStrut(8));
        JPanel uvw = Theme.transparent(new GridLayout(2, 3, 6, 2));
        uvw.add(Theme.label("u", Font.BOLD, 12, Theme.MUTED));
        uvw.add(Theme.label("v", Font.BOLD, 12, Theme.MUTED));
        uvw.add(Theme.label("og'irlik", Font.BOLD, 12, Theme.MUTED));
        styleCombo(uBox);
        styleCombo(vBox);
        Theme.styleField(wSpin);
        uvw.add(uBox);
        uvw.add(vBox);
        uvw.add(wSpin);
        b2.add(left(uvw));
        b2.add(Box.createVerticalStrut(8));
        ModernButton add = new ModernButton("+ Qo'shish", Theme.GREEN);
        ModernButton del = new ModernButton("− O'chirish", Theme.RED);
        add.addActionListener(e -> addEdge());
        del.addActionListener(e -> removeEdge());
        JPanel btns = Theme.transparent(new GridLayout(1, 2, 8, 0));
        btns.add(add);
        btns.add(del);
        b2.add(left(btns));
        b2.add(Box.createVerticalStrut(8));
        edgeList.setFont(Theme.mono(Font.PLAIN, 13));
        edgeList.setFixedCellHeight(24);
        edgeList.setSelectionBackground(Theme.tint(Theme.YELLOW));
        edgeList.setSelectionForeground(Theme.TEXT);
        edgeList.addListSelectionListener(e -> {
            int i = edgeList.getSelectedIndex();
            if (i < 0 || i >= app.graph().m()) return;
            Edge ed = app.graph().edges().get(i);
            uBox.setSelectedIndex(ed.u());
            vBox.setSelectedIndex(ed.v());
            wSpin.setValue(ed.w());
        });
        JScrollPane sp = new JScrollPane(edgeList);
        sp.setBorder(new RoundBorder(Theme.BORDER, 10));
        sp.setPreferredSize(new Dimension(220, 120));
        b2.add(left(sp));
        addCard(c2);

        // 3. Matn orqali kiritish
        SectionCard c3 = new SectionCard("3", "Matn orqali kiritish", Theme.GREEN);
        JPanel b3 = c3.body();
        b3.setLayout(new BorderLayout(0, 8));
        b3.add(Theme.wrap("Har qatorda: <b>u v [og'irlik]</b>.<br>Masalan: <i>Toshkent Samarqand 300</i>", 11.5f, Theme.MUTED), BorderLayout.NORTH);
        text.setFont(Theme.mono(Font.PLAIN, 13));
        text.setForeground(Theme.TEXT);
        text.setBorder(Theme.pad(6, 8, 6, 8));
        JScrollPane ts = new JScrollPane(text);
        ts.setBorder(new RoundBorder(Theme.BORDER, 10));
        b3.add(ts, BorderLayout.CENTER);
        ModernButton load = new ModernButton("Matndan yuklash", Theme.YELLOW);
        load.addActionListener(e -> {
            try {
                Graph g = GraphParser.parse(text.getText(), directed.isSelected());
                app.setGraph(g, "Matndan yuklandi: " + g.n() + " tugun, " + g.m() + " qirra");
            } catch (IllegalArgumentException ex) {
                app.status(ex.getMessage(), true);
            }
        });
        b3.add(load, BorderLayout.SOUTH);
        addCard(c3);

        // 4. Namunaviy graflar
        SectionCard c4 = new SectionCard("4", "Namunaviy graflar", Theme.PINK);
        JPanel b4 = c4.body();
        b4.setLayout(new BoxLayout(b4, BoxLayout.Y_AXIS));
        Map<String, String> cat = Samples.catalog();
        samples = new JComboBox<>(cat.keySet().toArray(new String[0]));
        styleCombo(samples);
        b4.add(left(samples));
        b4.add(Box.createVerticalStrut(8));
        ModernButton ld = new ModernButton("Yuklash", Theme.PINK);
        ld.addActionListener(e -> {
            String name = (String) samples.getSelectedItem();
            app.setGraph(Samples.build(cat.get(name)), "Yuklandi: " + name);
        });
        ModernButton rnd = new ModernButton("Tasodifiy", Theme.YELLOW);
        rnd.addActionListener(e -> {
            int n = 6 + new java.util.Random().nextInt(5);
            app.setGraph(Samples.random(n, 0.22, weighted.isSelected(), directed.isSelected()), "Tasodifiy graf: " + n + " tugun");
        });
        JPanel r1 = Theme.transparent(new GridLayout(1, 2, 8, 0));
        r1.add(ld);
        r1.add(rnd);
        b4.add(left(r1));
        b4.add(Box.createVerticalStrut(8));
        ModernButton lay = ModernButton.ghost("Avto joylash");
        lay.addActionListener(e -> {
            Layouts.force(app.graph(), 350);
            app.graphPanel().repaint();
            app.status("Tugunlar avtomatik joylashtirildi", false);
        });
        ModernButton clr = new ModernButton("Grafni tozalash", Theme.RED);
        clr.addActionListener(e -> {
            Graph g = new Graph();
            g.setDirected(directed.isSelected());
            g.setWeighted(weighted.isSelected());
            app.setGraph(g, "Graf tozalandi");
        });
        JPanel r2 = Theme.transparent(new GridLayout(1, 2, 8, 0));
        r2.add(lay);
        r2.add(clr);
        b4.add(left(r2));
        addCard(c4);

        // holat
        statusBox.fill(Theme.tint(Theme.GREEN)).stroke(Theme.mix(Theme.GREEN, Color.WHITE, .55)).shadow(false);
        statusBox.setBorder(Theme.pad(10, 12, 10, 12));
        statusBox.add(status);
        statusBox.setAlignmentX(LEFT_ALIGNMENT);
        statusBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        add(statusBox);
    }

    private void addCard(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height + 400));
        add(c);
        add(Box.createVerticalStrut(12));
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private static JCheckBox styleCheck(JCheckBox c) {
        c.setOpaque(false);
        c.setFont(Theme.font(Font.BOLD, 12.5f));
        c.setForeground(Theme.TEXT);
        c.setFocusPainted(false);
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return c;
    }

    private static void styleCombo(JComboBox<String> c) {
        c.setFont(Theme.font(Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
        c.setForeground(Theme.TEXT);
    }

    private void addEdge() {
        Graph g = app.graph();
        int u = uBox.getSelectedIndex(), v = vBox.getSelectedIndex();
        if (u < 0 || v < 0) {
            app.status("Avval tugunlar sonini kiriting", true);
            return;
        }
        try {
            double w = ((Number) wSpin.getValue()).doubleValue();
            boolean fresh = g.addEdge(u, v, w);
            app.graphChanged(fresh ? "Qirra qo'shildi: " + g.label(u) + " — " + g.label(v)
                    : "Qirra mavjud — og'irlik yangilandi: " + g.label(u) + " — " + g.label(v));
        } catch (IllegalArgumentException ex) {
            app.status(ex.getMessage(), true);
        }
    }

    private void removeEdge() {
        Graph g = app.graph();
        int sel = edgeList.getSelectedIndex();
        if (sel >= 0 && sel < g.m()) {
            Edge e = g.edges().get(sel);
            g.removeEdgeAt(sel);
            app.graphChanged("Qirra o'chirildi: " + g.label(e.u()) + " — " + g.label(e.v()));
            return;
        }
        int u = uBox.getSelectedIndex(), v = vBox.getSelectedIndex();
        if (u >= 0 && v >= 0 && g.removeEdge(u, v)) app.graphChanged("Qirra o'chirildi: " + g.label(u) + " — " + g.label(v));
        else app.status("Bunday qirra topilmadi", true);
    }

    /** Graf o'zgarganda boshqaruv elementlarini moslaydi. */
    public void sync() {
        syncing = true;
        Graph g = app.graph();
        nodeCount.setValue(g.n());
        directed.setSelected(g.isDirected());
        weighted.setSelected(g.isWeighted());
        wSpin.setEnabled(g.isWeighted());
        int su = uBox.getSelectedIndex(), sv = vBox.getSelectedIndex();
        uBox.removeAllItems();
        vBox.removeAllItems();
        for (int i = 0; i < g.n(); i++) {
            uBox.addItem(g.label(i));
            vBox.addItem(g.label(i));
        }
        if (g.n() > 0) {
            uBox.setSelectedIndex(su >= 0 && su < g.n() ? su : 0);
            vBox.setSelectedIndex(sv >= 0 && sv < g.n() ? sv : Math.min(1, g.n() - 1));
        }
        edgeModel.clear();
        int k = 1;
        for (Edge e : g.edges()) {
            String arrow = g.isDirected() ? " → " : " — ";
            edgeModel.addElement(String.format("%2d.  %s%s%s%s", k++, g.label(e.u()), arrow, g.label(e.v()),
                    g.isWeighted() ? "   (" + Graph.fmtWeight(e.w()) + ")" : ""));
        }
        edgeCount.setText(g.m() + " ta");
        text.setText(g.toText());
        syncing = false;
    }

    public void setStatus(String msg, boolean error) {
        Color c = error ? Theme.RED : Theme.GREEN;
        status.setText("<html>" + msg + "</html>");
        status.setForeground(Theme.darker(c));
        statusBox.fill(Theme.tint(c)).stroke(Theme.mix(c, Color.WHITE, .55));
    }
}
