package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Modal form used by the Add / Update dialogs.
 * The validator returns an error message (stay open) or null (accept).
 * The data files use '|' as a separator, so it is rejected in every text field.
 */
public class FormDialog extends JDialog {

    private final JPanel form = new JPanel(new GridBagLayout());
    private final JLabel errorLabel = new JLabel(" ");
    private final List<JTextComponent> textInputs = new ArrayList<>();
    private final Theme.RoundedButton okButton;
    private final GridBagConstraints c = new GridBagConstraints();
    private int row = 0;

    private boolean accepted = false;
    private Supplier<String> validator = () -> null;

    public FormDialog(Component parent, String title, String okText) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent),
                title, Dialog.ModalityType.APPLICATION_MODAL);

        form.setOpaque(false);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.FONT_HEADING.deriveFont(18f));
        heading.setForeground(Theme.TEXT);

        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);

        okButton = Theme.primary(okText);
        Theme.RoundedButton cancel = Theme.secondary("Cancel");
        okButton.addActionListener(e -> onOk());
        cancel.addActionListener(e -> dispose());

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(errorLabel, BorderLayout.NORTH);
        south.add(Dialogs.buttons(okButton, cancel), BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.WHITE);
        body.setBorder(new EmptyBorder(22, 26, 18, 26));
        body.add(heading, BorderLayout.NORTH);
        body.add(form, BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);

        setContentPane(body);
        getRootPane().setDefaultButton(okButton);
    }

    public JTextField addText(String label, String value) {
        JTextField f = Theme.textField(24);
        f.setText(value == null ? "" : value);
        textInputs.add(f);
        addRow(label, f);
        return f;
    }

    public JPasswordField addPassword(String label, String value) {
        JPasswordField f = Theme.passwordField(24);
        f.setText(value == null ? "" : value);
        textInputs.add(f);
        addRow(label, f);
        return f;
    }

    public <T> JComboBox<T> addCombo(String label, T[] items, T selected) {
        JComboBox<T> box = Theme.comboBox(items);
        if (selected != null) {
            box.setSelectedItem(selected);
        }
        addRow(label, box);
        return box;
    }

    public void setValidator(Supplier<String> validator) {
        this.validator = validator;
    }

    /** Shows the dialog; returns true if the user pressed OK and validation passed. */
    public boolean showDialog() {
        pack();
        setMinimumSize(new Dimension(420, 0));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return accepted;
    }

    private void addRow(String label, JComponent input) {
        JLabel l = Theme.label(label);
        c.gridy = row++;
        c.insets = new Insets(row == 1 ? 0 : 10, 0, 4, 0);
        form.add(l, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(input, c);
    }

    private void onOk() {
        for (JTextComponent t : textInputs) {
            String value = t instanceof JPasswordField
                    ? new String(((JPasswordField) t).getPassword())
                    : t.getText();
            if (value.contains("|")) {
                errorLabel.setText("The character | is not allowed.");
                return;
            }
        }

        String error = validator.get();
        if (error != null) {
            errorLabel.setText(error);
            pack();
            return;
        }

        accepted = true;
        dispose();
    }
}
