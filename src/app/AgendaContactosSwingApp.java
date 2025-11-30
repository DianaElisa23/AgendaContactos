package app;

import managers.ContactManager;
import model.Contact;
import ui.ContactFormDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class AgendaContactosSwingApp {

    private final JFrame frame = new JFrame("Agenda de Contactos");
    private final ContactManager manager = new ContactManager();
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Nombre", "Correo", "Teléfono"}, 0);
    private final JTable table = new JTable(tableModel);

    public AgendaContactosSwingApp() {
        initUI();
        refreshTable();
    }

    private void initUI() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 400);
        frame.setLocationRelativeTo(null);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);

        JButton addBtn = new JButton("Agregar");
        addBtn.addActionListener(e -> onAdd());

        JButton editBtn = new JButton("Editar");
        editBtn.addActionListener(e -> onEdit());

        JButton deleteBtn = new JButton("Eliminar");
        deleteBtn.addActionListener(e -> onDelete());

        JButton refreshBtn = new JButton("Refrescar");
        refreshBtn.addActionListener(e -> refreshTable());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(addBtn);
        top.add(editBtn);
        top.add(deleteBtn);
        top.add(refreshBtn);

        frame.getContentPane().setLayout(new BorderLayout());
        frame.getContentPane().add(top, BorderLayout.NORTH);
        frame.getContentPane().add(scroll, BorderLayout.CENTER);
    }

    private void onAdd() {
        Contact c = ContactFormDialog.showDialog(frame, "Nuevo contacto", null);
        if (c != null) {
            try {
                manager.agregar(c);
                refreshTable();
                JOptionPane.showMessageDialog(frame, "Contacto agregado.");
            } catch (Exception ex) {
                // Mensaje al usuario
                JOptionPane.showMessageDialog(frame, "Error al guardar el contacto.", "Error", JOptionPane.ERROR_MESSAGE);
                System.err.println("Error agregando contacto: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void onEdit() {
        int sel = table.getSelectedRow();
        if (sel < 0) {
            JOptionPane.showMessageDialog(frame, "Seleccione un contacto para editar.");
            return;
        }
        int modelIndex = table.convertRowIndexToModel(sel);
        List<Contact> list = manager.listar();
        Contact existente = list.get(modelIndex);
        Contact actualizado = ContactFormDialog.showDialog(frame, "Editar contacto", existente);
        if (actualizado != null) {
            try {
                manager.actualizar(modelIndex, actualizado);
                refreshTable();
                JOptionPane.showMessageDialog(frame, "Contacto actualizado.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error al actualizar el contacto.", "Error", JOptionPane.ERROR_MESSAGE);
                System.err.println("Error actualizando contacto: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void onDelete() {
        int sel = table.getSelectedRow();
        if (sel < 0) {
            JOptionPane.showMessageDialog(frame, "Seleccione un contacto para eliminar.");
            return;
        }
        int modelIndex = table.convertRowIndexToModel(sel);
        String nombre = (String) tableModel.getValueAt(modelIndex, 0);
        int confirm = JOptionPane.showConfirmDialog(frame,
                "¿Eliminar contacto \"" + nombre + "\"?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                manager.eliminar(modelIndex);
                refreshTable();
                JOptionPane.showMessageDialog(frame, "Contacto eliminado.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error al eliminar el contacto.", "Error", JOptionPane.ERROR_MESSAGE);
                System.err.println("Error eliminando contacto: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void refreshTable() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            try {
                for (Contact c : manager.listar()) {
                    tableModel.addRow(new Object[]{c.getNombre(), c.getCorreo(), c.getTelefono()});
                }
            } catch (Exception e) {
                System.err.println("Error refrescando tabla: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error al cargar contactos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void show() {
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // Ejecutar UI 
        SwingUtilities.invokeLater(() -> {
            AgendaContactosSwingApp app = new AgendaContactosSwingApp();
            app.show();
        });
    }
}
