package data;

import domain.Pharmacy;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Main persistence of the system: saves and loads the whole Pharmacy
 * with serialized objects (ObjectOutputStream / ObjectInputStream).
 * Pharmacy is written as ONE object, so every reference between objects
 * (receipt -> medication -> supplier, etc.) is restored exactly as it was.
 */
public class PharmacyRepository {

    private final Path file;

    public PharmacyRepository(String filePath) {
        this.file = Paths.get(filePath);
    }

    public void save(Pharmacy pharmacy) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        // written to a temporary file first, so a failure in the middle
        // never destroys the previous save
        Path temp = Paths.get(file.toString() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
            out.writeObject(pharmacy);
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    // if there is no file yet (first run), it returns an empty pharmacy
    public Pharmacy load() throws IOException {
        if (!Files.exists(file)) {
            return new Pharmacy();
        }
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            return (Pharmacy) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("The data file is corrupt or belongs to another version: " + file, e);
        }
    }
}
