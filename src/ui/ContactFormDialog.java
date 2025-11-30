package ui;

import model.Contact;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.regex.Pattern;


public class ContactFormDialog extends JDialog {
    private final JTextField nombreField = new JTextField(30);
    private final JTextField correoField = new JTextField(30);
    private final JTextField telefonoField = new JTextField(20);

    private Contact result = null;

    private static final Pattern NOMBRE_PATTERN = Pattern.compile("^[\\p{L} ]+$"); // letras + espacios (acentos incluidos)
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^[+\\d ][\\d ]*$"); // empieza por + o dígito o espacio, contiene dígitos y espacios

    public ContactFormDialog(Window owner, String title, Contact initial) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        initComponents(initial);
        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents(Contact initial) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Nombre *"), gbc);
        gbc.gridx = 1;
        panel.add(nombreField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Correo *"), gbc);
        gbc.gridx = 1;
        panel.add(correoField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Teléfono *"), gbc);
        gbc.gridx = 1;
        panel.add(telefonoField, gbc);

        if (initial != null) {
            nombreField.setText(initial.getNombre());
            correoField.setText(initial.getCorreo());
            telefonoField.setText(initial.getTelefono());
        }

        JButton ok = new JButton("Guardar");
        ok.addActionListener(this::onSave);
        JButton cancel = new JButton("Cancelar");
        cancel.addActionListener(e -> { result = null; setVisible(false); });

        JPanel btns = new JPanel();
        btns.add(ok);
        btns.add(cancel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(btns, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
    }

    private void onSave(ActionEvent ignored) {
        String nombre = nombreField.getText().trim();
        String correo = correoField.getText().trim();
        String telefono = telefonoField.getText().trim();

        String err = validate(nombre, correo, telefono);
        if (err != null) {
            // Mensajes breves y comprensibles
            JOptionPane.showMessageDialog(this, err, "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        result = new Contact(nombre, correo, telefono);
        setVisible(false);
    }

    private String validate(String nombre, String correo, String telefono) {
        if (nombre == null || nombre.isEmpty()) return "Nombre es obligatorio.";
        if (nombre.length() > 80) return "Nombre debe tener como máximo 80 caracteres.";
        if (!NOMBRE_PATTERN.matcher(nombre).matches()) return "Nombre solo puede contener letras y espacios.";

        if (correo == null || correo.isEmpty()) return "Correo es obligatorio.";
        if (correo.length() > 120) return "Correo debe tener como máximo 120 caracteres.";
        if (!EMAIL_PATTERN.matcher(correo).matches()) return "Correo no tiene formato válido.";

        if (telefono == null || telefono.isEmpty()) return "Teléfono es obligatorio.";
        if (!TELEFONO_PATTERN.matcher(telefono).matches()) return "Teléfono solo puede contener dígitos, espacios y '+' al inicio.";
        int digitCount = 0;
        for (char ch : telefono.toCharArray()) if (Character.isDigit(ch)) digitCount++;
        if (digitCount < 7 || digitCount > 15) return "Teléfono debe contener entre 7 y 15 dígitos.";

        return null;
    }

    public static Contact showDialog(Component parent, String title, Contact initial) {
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        ContactFormDialog dlg = new ContactFormDialog(w, title, initial);
        dlg.setVisible(true);
        return dlg.result;
    }
}