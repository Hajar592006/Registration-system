
package gui;

import manager.SectionManager;
import manager.CourseManager;
import model.Section;
import model.Course;
import model.Lecturer;
import service.UserFileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class SectionFrame extends JFrame {

    private SectionManager sectionManager;
    private CourseManager courseManager;
    private List<Lecturer> lecturers;

    private JTextField txtId, txtCourse, txtLecturer;
    private JTextField txtCapacity, txtStart, txtEnd;
    private JComboBox<DayOfWeek> cmbDay;

    private JTable table;
    private DefaultTableModel tableModel;
    private String selectedId;

    private final Color NAVY = Color.decode("#19263C");
    private final Color BLUE = Color.decode("#3769B4");
    private final Color BG = Color.decode("#F4F7FC");

    public SectionFrame(CourseManager courseManager,
                        List<Lecturer> lecturers) {

        this.courseManager = courseManager;
        this.lecturers = lecturers;
        sectionManager = new SectionManager(courseManager, lecturers);

        setTitle("Section Management");
        setSize(850, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        JLabel title = new JLabel("Section Management");
        title.setOpaque(true);
        title.setBackground(NAVY);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 4, 10, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        txtId = addField(form, "Section ID:");
        txtCourse = addField(form, "Course Code:");
        txtLecturer = addField(form, "Lecturer ID:");
        txtCapacity = addField(form, "Capacity:");

        form.add(new JLabel("Day:"));
        cmbDay = new JComboBox<>(DayOfWeek.values());
        form.add(cmbDay);

        txtStart = addField(form, "Start Time:");
        txtEnd = addField(form, "End Time:");

        String[] columns = {
                "Section ID", "Course", "Lecturer",
                "Capacity", "Day", "Start", "End"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.add(form, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        addButton(buttons, "Add", e -> addSection());
        addButton(buttons, "Update", e -> updateSection());
        addButton(buttons, "Delete", e -> deleteSection());
        addButton(buttons, "Find ID", e -> findSection());
        addButton(buttons, "Show All",
                e -> refreshTable(sectionManager.getAllSections()));
        addButton(buttons, "Clear", e -> clearFields());

        add(buttons, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                selectedId = tableModel.getValueAt(row, 0).toString();
                fillFields(sectionManager.findSectionById(selectedId));
            }
        });

        refreshTable(sectionManager.getAllSections());
    }

    private JTextField addField(JPanel panel, String label) {
        panel.add(new JLabel(label));
        JTextField field = new JTextField();
        panel.add(field);
        return field;
    }

    private void addButton(JPanel panel, String name,
                           java.awt.event.ActionListener action) {
        JButton button = new JButton(name);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.addActionListener(action);
        panel.add(button);
    }

    private Section getSectionFromFields() {
        try {
            String id = txtId.getText().trim();
            String code = txtCourse.getText().trim();
            String lecturerId = txtLecturer.getText().trim();

            if (id.isEmpty() || code.isEmpty() || lecturerId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields.");
                return null;
            }

            int capacity = Integer.parseInt(txtCapacity.getText().trim());

            if (capacity <= 0) {
                JOptionPane.showMessageDialog(this, "Invalid capacity.");
                return null;
            }

            Course course = courseManager.findByCode(code);
            Lecturer lecturer = null;

            for (Lecturer l : lecturers) {
                if (l.getUserId().equals(lecturerId)) {
                    lecturer = l;
                    break;
                }
            }

            if (course == null || lecturer == null) {
                JOptionPane.showMessageDialog(
                        this, "Course or Lecturer not found.");
                return null;
            }

            LocalTime start = LocalTime.parse(txtStart.getText().trim());
            LocalTime end = LocalTime.parse(txtEnd.getText().trim());

            if (!end.isAfter(start)) {
                JOptionPane.showMessageDialog(this, "Invalid time range.");
                return null;
            }

            return new Section(
                    id, course, lecturer, capacity,
                    (DayOfWeek) cmbDay.getSelectedItem(), start, end
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacity must be an integer.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Check the entered data and time format HH:mm.");
        }

        return null;
    }

    private void addSection() {
        Section section = getSectionFromFields();
        if (section == null) return;

        if (sectionManager.addSection(section)) {
            refreshTable(sectionManager.getAllSections());
            clearFields();
            JOptionPane.showMessageDialog(this, "Section added.");
        } else {
            JOptionPane.showMessageDialog(this, "Section ID already exists.");
        }
    }

    private void updateSection() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Select a section first.");
            return;
        }

        Section section = getSectionFromFields();
        if (section == null) return;

        if (sectionManager.updateSection(selectedId, section)) {
            refreshTable(sectionManager.getAllSections());
            clearFields();
            JOptionPane.showMessageDialog(this, "Section updated.");
        } else {
            JOptionPane.showMessageDialog(this, "Update failed.");
        }
    }

    private void deleteSection() {
        String id = selectedId != null
                ? selectedId : txtId.getText().trim();

        if (sectionManager.deleteSection(id)) {
            refreshTable(sectionManager.getAllSections());
            clearFields();
            JOptionPane.showMessageDialog(this, "Section deleted.");
        } else {
            JOptionPane.showMessageDialog(this, "Section not found.");
        }
    }

    private void findSection() {
        Section section = sectionManager.findSectionById(
                txtId.getText().trim());

        if (section == null) {
            JOptionPane.showMessageDialog(this, "Section not found.");
            return;
        }

        selectedId = section.getSectionId();
        fillFields(section);
        refreshTable(List.of(section));
    }

    private void fillFields(Section s) {
        if (s == null) return;

        txtId.setText(s.getSectionId());
        txtCourse.setText(s.getCourse().getCode());
        txtLecturer.setText(s.getLecturer().getUserId());
        txtCapacity.setText(String.valueOf(s.getCapacity()));
        cmbDay.setSelectedItem(s.getDay());
        txtStart.setText(s.getStartTime().toString());
        txtEnd.setText(s.getEndTime().toString());
    }

    private void refreshTable(List<Section> sections) {
        tableModel.setRowCount(0);

        for (Section s : sections) {
            tableModel.addRow(new Object[]{
                    s.getSectionId(),
                    s.getCourse().getCode(),
                    s.getLecturer().getUserId(),
                    s.getCapacity(),
                    s.getDay(),
                    s.getStartTime(),
                    s.getEndTime()
            });
        }
    }

    private void clearFields() {
        selectedId = null;
        txtId.setText("");
        txtCourse.setText("");
        txtLecturer.setText("");
        txtCapacity.setText("");
        txtStart.setText("");
        txtEnd.setText("");
        cmbDay.setSelectedIndex(0);
        table.clearSelection();
        refreshTable(sectionManager.getAllSections());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            CourseManager cm = new CourseManager();

            UserFileManager userFileManager = new UserFileManager();

            List<Lecturer> lecturers = userFileManager.loadLecturers();

            SectionFrame frame = new SectionFrame(cm, lecturers);
            frame.setVisible(true);
        });
    }
}
