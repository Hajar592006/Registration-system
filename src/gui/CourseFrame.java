package gui;

import manager.CourseManager;
import model.Course;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CourseFrame extends JFrame {

    // Palette Colors
    private static final Color NAVY = Color.decode("#19263C");
    private static final Color PRIMARY_BLUE = Color.decode("#3769B4");
    private static final Color BG_LIGHT_GRAY = Color.decode("#F4F7FC");
    private static final Color WHITE = Color.decode("#FFFFFF");
    private static final Color SIDEBAR_BTN = Color.decode("#2B3B52");
    private static final Color BUTTON_HOVER = Color.decode("#28559B");
    private static final Color MAIN_TEXT = Color.decode("#232F44");
    private static final Color SECONDARY_TEXT = Color.decode("#788291");
    private static final Color BORDER_COLOR = Color.decode("#E1E6EE");
    private static final Color DANGER_RED = Color.decode("#AA414B");

    private static final Font FONT_TITLE = new Font("Arial", Font.BOLD, 16);
    private static final Font FONT_LABEL = new Font("Arial", Font.BOLD, 12);
    private static final Font FONT_INPUT = new Font("Arial", Font.PLAIN, 13);
    private static final Font FONT_BTN = new Font("Arial", Font.BOLD, 12);

    private CourseManager courseManager;

    private JTextField txtCode;
    private JTextField txtTitle;
    private JTextField txtCreditHours;
    private JTable table;
    private DefaultTableModel tableModel;

    public CourseFrame(CourseManager courseManager) {
        this.courseManager = courseManager;

        setTitle("Course Management");
        setSize(760, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(BG_LIGHT_GRAY);

        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        // Header / Branding Bar (Navy)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVY);
        headerPanel.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel lblHeader = new JLabel("Course Management");
        lblHeader.setFont(FONT_TITLE);
        lblHeader.setForeground(WHITE);
        headerPanel.add(lblHeader, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Content: Form Panel + Table Panel
        JPanel centerContainer = new JPanel(new BorderLayout(10, 10));
        centerContainer.setOpaque(false);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 8));
        formPanel.setBackground(WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        formPanel.add(createLabel("Course Code:"));
        txtCode = createTextField();
        formPanel.add(txtCode);

        formPanel.add(createLabel("Course Title:"));
        txtTitle = createTextField();
        formPanel.add(txtTitle);

        formPanel.add(createLabel("Credit Hours:"));
        txtCreditHours = createTextField();
        formPanel.add(txtCreditHours);

        centerContainer.add(formPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Code", "Title", "Credit Hours"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(FONT_INPUT);
        table.setForeground(MAIN_TEXT);
        table.setBackground(WHITE);
        table.setRowHeight(26);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(PRIMARY_BLUE);
        table.setSelectionForeground(WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(WHITE);
        header.setForeground(SECONDARY_TEXT);
        header.setBorder(new LineBorder(BORDER_COLOR, 1));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setFont(FONT_INPUT);
        cellRenderer.setForeground(MAIN_TEXT);
        table.setDefaultRenderer(Object.class, cellRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(WHITE);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        centerContainer.add(scrollPane, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);

        // Buttons Panel (White Card)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        btnPanel.setBackground(WHITE);
        btnPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        RoundedButton btnAdd = new RoundedButton("Add", PRIMARY_BLUE, BUTTON_HOVER, WHITE);
        RoundedButton btnUpdate = new RoundedButton("Update", PRIMARY_BLUE, BUTTON_HOVER, WHITE);
        RoundedButton btnDelete = new RoundedButton("Delete", DANGER_RED, DANGER_RED.darker(), WHITE);
        RoundedButton btnFindCode = new RoundedButton("Find Code", PRIMARY_BLUE, BUTTON_HOVER, WHITE);
        RoundedButton btnSearchTitle = new RoundedButton("Search Title", PRIMARY_BLUE, BUTTON_HOVER, WHITE);
        RoundedButton btnShowAll = new RoundedButton("Show All", PRIMARY_BLUE, BUTTON_HOVER, WHITE);
        RoundedButton btnClear = new RoundedButton("Clear", SIDEBAR_BTN, NAVY, WHITE);

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnFindCode);
        btnPanel.add(btnSearchTitle);
        btnPanel.add(btnShowAll);
        btnPanel.add(btnClear);

        add(btnPanel, BorderLayout.SOUTH);

        // Actions
        btnAdd.addActionListener(e -> addCourseAction());
        btnUpdate.addActionListener(e -> updateCourseAction());
        btnDelete.addActionListener(e -> deleteCourseAction());
        btnFindCode.addActionListener(e -> findByCodeAction());
        btnSearchTitle.addActionListener(e -> searchByTitleAction());
        btnShowAll.addActionListener(e -> refreshTable(courseManager.getAllCourses()));
        btnClear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtCode.setText(tableModel.getValueAt(row, 0).toString());
                txtTitle.setText(tableModel.getValueAt(row, 1).toString());
                txtCreditHours.setText(tableModel.getValueAt(row, 2).toString());
            }
        });

        refreshTable(courseManager.getAllCourses());
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(MAIN_TEXT);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_INPUT);
        field.setForeground(MAIN_TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(MAIN_TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private void addCourseAction() {
        String code = txtCode.getText().trim();
        String title = txtTitle.getText().trim();
        Integer hours = parseHours();
        if (hours == null) return;

        if (code.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both code and title.");
            return;
        }

        if (courseManager.addCourse(new Course(code, title, hours))) {
            refreshTable(courseManager.getAllCourses());
            clearFields();
            JOptionPane.showMessageDialog(this, "Course added successfully.");
        } else {
            JOptionPane.showMessageDialog(this, "Course code already exists.");
        }
    }

    private void updateCourseAction() {
        String code = txtCode.getText().trim();
        String title = txtTitle.getText().trim();
        Integer hours = parseHours();
        if (hours == null) return;

        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter or select a course code to update.");
            return;
        }

        if (courseManager.updateCourse(code, title, hours)) {
            refreshTable(courseManager.getAllCourses());
            clearFields();
            JOptionPane.showMessageDialog(this, "Course updated successfully.");
        } else {
            JOptionPane.showMessageDialog(this, "Course not found.");
        }
    }

    private void deleteCourseAction() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter or select a course code to delete.");
            return;
        }

        if (courseManager.deleteCourse(code)) {
            refreshTable(courseManager.getAllCourses());
            clearFields();
            JOptionPane.showMessageDialog(this, "Course deleted.");
        } else {
            JOptionPane.showMessageDialog(this, "Course not found.");
        }
    }

    private void findByCodeAction() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a course code.");
            return;
        }

        Course c = courseManager.findByCode(code);
        if (c != null) {
            txtCode.setText(c.getCode());
            txtTitle.setText(c.getTitle());
            txtCreditHours.setText(String.valueOf(c.getCreditHours()));
            refreshTable(List.of(c));
        } else {
            JOptionPane.showMessageDialog(this, "Course not found.");
        }
    }

    private void searchByTitleAction() {
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a title keyword to search.");
            return;
        }

        List<Course> matches = courseManager.searchByTitle(title);
        refreshTable(matches);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matching courses found.");
        }
    }

    private Integer parseHours() {
        try {
            int h = Integer.parseInt(txtCreditHours.getText().trim());
            if (h <= 0) {
                JOptionPane.showMessageDialog(this, "Credit hours must be greater than 0.");
                return null;
            }
            return h;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Credit hours must be a valid integer.");
            return null;
        }
    }

    private void refreshTable(List<Course> list) {
        tableModel.setRowCount(0);
        for (Course c : list) {
            tableModel.addRow(new Object[]{c.getCode(), c.getTitle(), c.getCreditHours()});
        }
    }

    private void clearFields() {
        txtCode.setText("");
        txtTitle.setText("");
        txtCreditHours.setText("");
        table.clearSelection();
        refreshTable(courseManager.getAllCourses());
    }

    private static class RoundedButton extends JButton {
        private final Color normalColor;
        private final Color hoverColor;
        private boolean hovered = false;

        public RoundedButton(String text, Color normalColor, Color hoverColor, Color fgColor) {
            super(text);
            this.normalColor = normalColor;
            this.hoverColor = hoverColor;
            setFont(FONT_BTN);
            setForeground(fgColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(6, 14, 6, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverColor : normalColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CourseManager cm = new CourseManager();
            new CourseFrame(cm).setVisible(true);
        });
    }
}