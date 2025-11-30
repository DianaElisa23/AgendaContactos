package managers;

import model.Contact;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ContactManager {
    private final Path filePath;
    private final List<Contact> contactos = new ArrayList<>();

    public ContactManager() {
        this("data/contacts.csv");
    }

    public ContactManager(String path) {
        this.filePath = Paths.get(path);
        ensureDirectory();
        cargarCSV();
    }

    private void ensureDirectory() {
        try {
            Path dir = filePath.getParent();
            if (dir != null && !Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (IOException e) {
            System.err.println("No se pudo crear directorio de datos: " + e.getMessage());
            e.printStackTrace(); 
        }
    }

    public synchronized List<Contact> listar() {
        return new ArrayList<>(contactos);
    }

    public synchronized void agregar(Contact c) {
        contactos.add(c);
        guardarCSV();
    }

    public synchronized void actualizar(int index, Contact nuevo) {
        if (index >= 0 && index < contactos.size()) {
            contactos.set(index, nuevo);
            guardarCSV();
        }
    }

    public synchronized void eliminar(int index) {
        if (index >= 0 && index < contactos.size()) {
            contactos.remove(index);
            guardarCSV();
        }
    }

    private synchronized void cargarCSV() {
        contactos.clear();
        if (!Files.exists(filePath)) return;

        try (BufferedReader br = Files.newBufferedReader(filePath)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                List<String> campos = parseCsvLine(linea);
                if (campos.size() >= 3) {
                    contactos.add(new Contact(campos.get(0), campos.get(1), campos.get(2)));
                } else {
                    // línea inválida: se ignora y loguea el detalle en consola
                    System.err.println("Línea CSV inválida (ignorando): " + linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private synchronized void guardarCSV() {
        Path tmp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
        try (BufferedWriter bw = Files.newBufferedWriter(tmp, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Contact c : contactos) {
                bw.write(c.toCsvLine());
                bw.newLine();
            }
            bw.flush();
    
            Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException amnse) {
            try {
                Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.err.println("Error moviendo archivo temporal: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (IOException e) {
            System.err.println("Error guardando CSV: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if (Files.exists(tmp)) Files.delete(tmp); } catch (IOException ignored) {}
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> campos = new ArrayList<>();
        if (line == null || line.isEmpty()) return campos;
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++; 
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    campos.add(cur.toString());
                    cur.setLength(0);
                } else {
                    cur.append(ch);
                }
            }
        }
        campos.add(cur.toString());
        return campos;
    }
}