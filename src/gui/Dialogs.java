package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Message / confirm / input dialogs that follow the team palette. */
public final class Dialogs {

    private Dialogs() {
    }

    public static void info(Component parent, String message) {
        show(parent, "Info", message, Theme.PRIMARY, false);
    }

    public static void success(Component parent, String message) {
        show(parent, "Success", message, Theme.ACCENT_GREEN, false);
    }

    public static void error(Component parent, String message) {
        show(parent, "Error", message, Theme.DANGER, false);
    }

    public static boolean confirm(Component parent, String title, String message) {
        return show(parent, title, message, Theme.DANGER, true);
    }

    /** Returns the typed text, or null if cancelled. */
    public static String input(Component parent, String title, String prompt) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        final String[] result = {null};

        JTextField field = Theme.textField(20);

        Theme.RoundedButton ok = Theme.primary("OK");
        Theme.RoundedButton cancel = Theme.secondary("Cancel");
        ok.addActionListener(e -> {
            result[0] = field.getText().trim();
            dialog.dispose();
        });
        cancel.addActionListener(e -> dialog.dispose());

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(Theme.WHITE);
        body.setBorder(new EmptyBorder(22, 24, 18, 24));
        JLabel l = new JLabel(prompt);
        l.setFont(Theme.FONT);
        l.setForeground(Theme.TEXT);
        body.add(l, BorderLayout.NORTH);
        body.add(field, BorderLayout.CENTER);
        body.add(buttons(ok, cancel), BorderLayout.SOUTH);

        dialog.setContentPane(body);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }

    // -------------------------------------------------------------------

    private static boolean show(Component parent, String title, String message,
                                Color accent, boolean askConfirm) {

        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (owner == null && parent instanceof Window) {
            owner = (Window) parent;
        }

        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        final boolean[] result = {false};

        JPanel stripe = new JPanel();
        stripe.setBackground(accent);
        stripe.setPreferredSize(new Dimension(6, 0));

        JLabel text = new JLabel("<html><body style='width:300px'>"
                + escape(message) + "</body></html>");
        text.setFont(Theme.FONT);
        text.setForeground(Theme.TEXT);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 16));
        heading.setForeground(Theme.TEXT);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(heading, BorderLayout.NORTH);
        center.add(text, BorderLayout.CENTER);

        Theme.RoundedButton ok = askConfirm ? Theme.danger("Yes") : Theme.primary("OK");
        ok.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        JPanel buttons;
        if (askConfirm) {
            Theme.RoundedButton no = Theme.secondary("No");
            no.addActionListener(e -> dialog.dispose());
            buttons = buttons(ok, no);
        } else {
            buttons = buttons(ok);
        }

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(Theme.WHITE);
        body.setBorder(new EmptyBorder(22, 22, 16, 22));
        body.add(center, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.WHITE);
        root.add(stripe, BorderLayout.WEST);
        root.add(body, BorderLayout.CENTER);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }

    static JPanel buttons(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);
        for (JButton b : buttons) {
            p.add(b);
        }
        return p;
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\n", "<br>");
    }
}
