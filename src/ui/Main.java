package ui;

import data.PharmacyRepository;
import domain.Pharmacy;

import java.io.IOException;

/**
 * Entry point. It only loads the saved data and starts the menu:
 * everything else lives in ConsoleMenu.
 */
public class Main {

    // relative path: run the program always from the project folder
    private static final String DATA_FILE = "data/pharmacy.dat";

    public static void main(String[] args) {
        PharmacyRepository repository = new PharmacyRepository(DATA_FILE);

        Pharmacy pharmacy;
        try {
            pharmacy = repository.load();
        } catch (IOException e) {
            // Stop here: if we continued with an empty pharmacy, the next save
            // would overwrite the real (but unreadable) data file.
            System.out.println("Could not load the data file '" + DATA_FILE + "': " + e.getMessage());
            System.out.println("Fix or move that file and run the program again.");
            return;
        }

        new ConsoleMenu(pharmacy, repository).run();
    }
}
