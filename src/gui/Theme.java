package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Team palette + shared UI components.
 * Every frame in the project must take its colors / fonts / buttons from here
 * so that the whole application keeps one identity.
 */
public final class Theme {

    private Theme() {
    }

    // ===== Primary colors =====
    public static final Color NAVY = Color.decode("#19263C");
    public static final Color PRIMARY = Color.decode("#3769B4");
    public static final Color BACKGROUND = Color.decode("#F4F7FC");
    public static final Color WHITE = Color.decode("#FFFFFF");

    // ===== Secondary colors =====
    public static final Color SIDEBAR_BTN = Color.decode("#2B3B52");
    public static final Color HOVER = Color.decode("#28559B");
    public static final Color TEXT = Color.decode("#232F44");
    public static final Color TEXT_SECONDARY = Color.decode("#788291");
    public static final Color BORDER = Color.decode("#E1E6EE");
    public static final Color DANGER = Color.decode("#AA414B");
    public static final Color DANGER_HOVER = Color.decode("#8A3039");

    // ===== Optional accents (section identification only) =====
    public static final Color ACCENT_BLUE = Color.decode("#417DD2");
    public static final Color ACCENT_GREEN = Color.decode("#23A07D");
    public static final Color ACCENT_PURPLE = Color.decode("#9169CD");
    public static final Color ACCENT_GOLD = Color.decode("#DC9B37");

    // Light tint used for hover on white cards / selected rows
    public static final Color TINT = Color.decode("#EEF3FB");

    // ===== Fonts (Arial everywhere) =====
    public static final Font FONT = new Font("Arial", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Arial", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("Arial", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Arial", Font.BOLD, 12);
    public static final Font FONT_HEADING = new Font("Arial", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("Arial", Font.BOLD, 28);

    public static final int RADIUS = 12;

    /** Call once at startup (LoginFrame does it) to make stock Swing widgets match. */
    public static void install() {
        UIManager.put("ComboBox.font", FONT);
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", PRIMARY);
        UIManager.put("ComboBox.selectionForeground", WHITE);
        UIManager.put("ScrollBar.thumb", BORDER);
        UIManager.put("ScrollBar.track", BACKGROUND);
        UIManager.put("ToolTip.font", FONT_SMALL);
    }

    // ===================================================================
    //  Buttons
    // ===================================================================

    public enum Kind {PRIMARY, SECONDARY, DANGER, SIDEBAR}

    public static RoundedButton button(String text, Kind kind) {
        return new RoundedButton(text, kind);
    }

    public static RoundedButton primary(String text) {
        return new RoundedButton(text, Kind.PRIMARY);
    }

    public static RoundedButton secondary(String text) {
        return new RoundedButton(text, Kind.SECONDARY);
    }

    public static RoundedButton danger(String text) {
        return new RoundedButton(text, Kind.DANGER);
    }

    public static RoundedButton sidebar(String text) {
        RoundedButton b = new RoundedButton(text, Kind.SIDEBAR);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(11, 18, 11, 18));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return b;
    }

    /** Rounded button with the team hover effect. */
    public static class RoundedButton extends JButton {

        private final Color base;
        private final Color hoverColor;
        private final Color borderColor;
        private boolean hovering = false;
        private boolean selectedLook = false;
        private final Color idleText;

        public RoundedButton(String text, Kind kind) {
            super(text);

            Color fg = WHITE;
            switch (kind) {
                case DANGER:
                    base = DANGER;
                    hoverColor = DANGER_HOVER;
                    borderColor = null;
                    break;
                case SECONDARY:
                    base = WHITE;
                    hoverColor = TINT;
                    borderColor = BORDER;
                    fg = TEXT;
                    break;
                case SIDEBAR:
                    base = SIDEBAR_BTN;
                    hoverColor = HOVER;
                    borderColor = null;
                    break;
                default:
                    base = PRIMARY;
                    hoverColor = HOVER;
                    borderColor = null;
            }

            idleText = fg;
            setFont(FONT_BOLD);
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        /** Used by tab bars: paints the button as the active (primary blue) tab. */
        public void setSelectedLook(boolean on) {
            selectedLook = on;
            setForeground(on ? WHITE : idleText);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = !isEnabled() ? BORDER
                    : selectedLook ? (hovering ? HOVER : PRIMARY)
                    : (hovering ? hoverColor : base);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);

            if (borderColor != null && !selectedLook) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ===================================================================
    //  Panels
    // ===================================================================

    /** White rounded panel with a light border (used for cards). */
    public static class RoundedPanel extends JPanel {

        private final int radius;
        private Color fill;
        private final boolean bordered;

        public RoundedPanel(int radius, Color fill) {
            this(radius, fill, true);
        }

        public RoundedPanel(int radius, Color fill, boolean bordered) {
            this.radius = radius;
            this.fill = fill;
            this.bordered = bordered;
            setOpaque(false);
        }

        @Override
        public void setBackground(Color bg) {
            super.setBackground(bg);
            this.fill = bg;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            if (bordered) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** White card with padding (rounded corners + border). */
    public static JPanel card(LayoutManager layout) {
        RoundedPanel p = new RoundedPanel(16, WHITE);
        p.setLayout(layout);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        return p;
    }

    /** Navy sidebar with brand text at the top. */
    public static JPanel sidebar(String brand, int width) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setBorder(new EmptyBorder(25, 15, 25, 15));
        sidebar.setPreferredSize(new Dimension(width, 0));

        JLabel logo = new JLabel("<html>" + brand.replace("\n", "<br>") + "</html>");
        logo.setFont(new Font("Arial", Font.BOLD, 18));
        logo.setForeground(WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(30));
        return sidebar;
    }

    /** Navy branding bar used at the top of the tool windows. */
    public static JPanel headerBar(String title, String subtitle) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(NAVY);
        bar.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Arial", Font.BOLD, 18));
        t.setForeground(WHITE);
        bar.add(t, BorderLayout.WEST);

        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(FONT_SMALL);
            s.setForeground(new Color(190, 205, 225));
            bar.add(s, BorderLayout.EAST);
        }
        return bar;
    }

    /** Light-background body panel with standard padding, used under a header bar. */
    public static JPanel body(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(BACKGROUND);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        return p;
    }

    /** Page heading (title + subtitle) on the light background. */
    public static JPanel heading(String title, String subtitle) {
        JLabel t = new JLabel(title);
        t.setFont(FONT_HEADING);
        t.setForeground(TEXT);

        JLabel s = new JLabel(subtitle);
        s.setFont(FONT);
        s.setForeground(TEXT_SECONDARY);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    /** Small colored pill, e.g. the role badge. */
    public static JLabel badge(String text, Color color) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(),
                        color.getBlue(), 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setForeground(color);
        l.setFont(FONT_SMALL_BOLD);
        l.setBorder(new EmptyBorder(7, 14, 7, 14));
        return l;
    }

    // ===================================================================
    //  Inputs, labels, tables
    // ===================================================================

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL_BOLD);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT);
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    public static void styleField(JTextField field) {
        field.setFont(FONT);
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(TEXT);
        field.setBorder(new javax.swing.border.CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10)));
    }

    public static JTextField textField(int columns) {
        JTextField f = new JTextField(columns);
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        styleField(f);
        return f;
    }

    public static <T> JComboBox<T> comboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        styleCombo(box);
        return box;
    }

    public static <T> void styleCombo(JComboBox<T> box) {
        box.setFont(FONT);
        box.setForeground(TEXT);
        box.setBackground(WHITE);
        box.setBorder(new LineBorder(BORDER, 1, true));
        box.setPreferredSize(new Dimension(box.getPreferredSize().width, 36));
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT);
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setRowHeight(32);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(WHITE);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBorder(new EmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, cell);
        table.setDefaultRenderer(Integer.class, cell);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean selected, boolean focus,
                                                           int row, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        t, value, false, false, row, col);
                label.setOpaque(true);
                label.setBackground(NAVY);
                label.setForeground(WHITE);
                label.setFont(FONT_SMALL_BOLD);
                label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setBorder(new EmptyBorder(0, 10, 0, 10));
                return label;
            }
        });

        // keep the columns wide enough for their content whenever the data changes
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getModel().addTableModelListener(e ->
                SwingUtilities.invokeLater(() -> fitColumns(table)));
        SwingUtilities.invokeLater(() -> fitColumns(table));
    }

    /** Sets every column's preferred width from its header and cell contents. */
    public static void fitColumns(JTable table) {
        for (int col = 0; col < table.getColumnCount(); col++) {
            javax.swing.table.TableColumn column = table.getColumnModel().getColumn(col);

            Component header = table.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(table, column.getHeaderValue(),
                            false, false, -1, col);
            int width = header.getPreferredSize().width;

            int rows = Math.min(table.getRowCount(), 200);
            for (int row = 0; row < rows; row++) {
                Component cell = table.prepareRenderer(table.getCellRenderer(row, col), row, col);
                width = Math.max(width, cell.getPreferredSize().width);
            }
            column.setPreferredWidth(Math.max(70, width + 16));
        }
    }

    /** Horizontal row of buttons with an even gap and no outer padding. */
    public static JPanel row(boolean alignRight, Component... items) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);
        if (alignRight) {
            p.add(Box.createHorizontalGlue());
        }
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                p.add(Box.createHorizontalStrut(8));
            }
            if (items[i] instanceof JComponent) {
                JComponent jc = (JComponent) items[i];
                jc.setAlignmentY(Component.CENTER_ALIGNMENT);
                if (jc instanceof JTextField || jc instanceof JComboBox) {
                    jc.setMaximumSize(jc.getPreferredSize());
                }
            }
            p.add(items[i]);
        }
        if (!alignRight) {
            p.add(Box.createHorizontalGlue());
        }
        return p;
    }

    /** Keeps a component at its natural size, vertically centered (e.g. badges). */
    public static JPanel centered(JComponent c) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    /** Non-editable wrapping text (descriptions inside cards). */
    public static JTextArea wrapText(String text, Color color) {
        JTextArea a = new JTextArea(text);
        a.setFont(FONT);
        a.setForeground(color);
        a.setOpaque(false);
        a.setEditable(false);
        a.setFocusable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(null);
        return a;
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(WHITE);
        return sp;
    }

    /** Segmented tab bar + CardLayout (replaces the stock JTabbedPane look). */
    public static class Tabs extends JPanel {

        private final CardLayout cards = new CardLayout();
        private final JPanel body = new JPanel(cards);
        private final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        private final java.util.List<RoundedButton> buttons = new java.util.ArrayList<>();
        private final java.util.List<String> names = new java.util.ArrayList<>();

        public Tabs() {
            super(new BorderLayout(0, 12));
            setOpaque(false);
            bar.setOpaque(false);
            body.setOpaque(false);
            add(bar, BorderLayout.NORTH);
            add(body, BorderLayout.CENTER);
        }

        public void addTab(String name, JComponent content) {
            RoundedButton b = new RoundedButton(name, Kind.SECONDARY);
            b.addActionListener(e -> select(name));
            buttons.add(b);
            names.add(name);
            bar.add(b);
            body.add(content, name);
            if (buttons.size() == 1) {
                select(name);
            }
        }

        public void select(String name) {
            cards.show(body, name);
            for (int i = 0; i < buttons.size(); i++) {
                boolean on = names.get(i).equals(name);
                buttons.get(i).setSelectedLook(on);
            }
        }

        public void selectIndex(int i) {
            select(names.get(i));
        }

        /** Hide the tab bar when another control (e.g. a sidebar) switches the tabs. */
        public void setBarVisible(boolean visible) {
            bar.setVisible(visible);
        }
    }

    // ===================================================================
    //  Window helpers
    // ===================================================================

    /** Runs {@code onShow} every time the window becomes active (keeps data in sync). */
    public static void refreshOnFocus(Window window, Runnable onShow) {
        window.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowActivated(java.awt.event.WindowEvent e) {
                onShow.run();
            }
        });
    }
}
