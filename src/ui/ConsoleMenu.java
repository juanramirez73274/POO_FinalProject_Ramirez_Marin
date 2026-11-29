package ui;

import data.CsvExporter;
import data.PharmacyRepository;
import domain.Inventory;
import domain.InventoryMovement;
import domain.Medication;
import domain.Pharmacy;
import domain.Receipt;
import domain.ReceiptLine;
import domain.Supplier;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Console user interface. It only reads data and shows results:
 * every business rule is checked by the domain classes, which throw
 * exceptions that this class shows as messages.
 */
public class ConsoleMenu {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Pharmacy pharmacy;
    private final PharmacyRepository repository;
    private final CsvExporter csvExporter;
    private final Scanner scanner;

    public ConsoleMenu(Pharmacy pharmacy, PharmacyRepository repository) {
        this.pharmacy = pharmacy;
        this.repository = repository;
        this.csvExporter = new CsvExporter();
        this.scanner = new Scanner(System.in);
    }

    // ===================== main loop =====================

    public void run() {
        boolean running = true;
        try {
            while (running) {
                showMenu();
                int option = readInt("Option: ");
                // the try is INSIDE the loop: an error shows its message and the user returns to the menu
                try {
                    switch (option) {
                        case 1 -> registerSupplier();
                        case 2 -> updateSupplier();
                        case 3 -> deleteSupplier();
                        case 4 -> searchSupplier();
                        case 5 -> listSuppliers();
                        case 6 -> registerMedication();
                        case 7 -> updateMedication();
                        case 8 -> deleteMedication();
                        case 9 -> searchMedications();
                        case 10 -> listMedications();
                        case 11 -> registerEntry();
                        case 12 -> registerAdjustment();
                        case 13 -> showStock();
                        case 14 -> showMovements();
                        case 15 -> showLowStock();
                        case 16 -> registerCustomer();
                        case 17 -> registerEmployee();
                        case 18 -> listPeople();
                        case 19 -> registerSale();
                        case 20 -> cancelSale();
                        case 21 -> salesBetween();
                        case 22 -> exportCsv();
                        case 0 -> running = false;
                        default -> System.out.println("Invalid option.");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            // the input stream was closed (for example Ctrl+D): leave in an orderly way
            System.out.println("\nInput closed.");
        }
        save();
        scanner.close();
        System.out.println("Data saved. Goodbye.");
    }

    private void showMenu() {
        System.out.println();
        System.out.println("========== PHARMACY INVENTORY SYSTEM ==========");
        System.out.println("-- Suppliers --");
        System.out.println(" 1. Register supplier");
        System.out.println(" 2. Update supplier");
        System.out.println(" 3. Delete supplier (deactivated if it has medications)");
        System.out.println(" 4. Search supplier by name");
        System.out.println(" 5. List suppliers");
        System.out.println("-- Medications --");
        System.out.println(" 6. Register medication");
        System.out.println(" 7. Update medication");
        System.out.println(" 8. Delete medication (deactivated if it has movements)");
        System.out.println(" 9. Search medications (code, name, supplier, low stock)");
        System.out.println("10. List medications");
        System.out.println("-- Inventory --");
        System.out.println("11. Register stock entry");
        System.out.println("12. Register inventory adjustment");
        System.out.println("13. Show stock of a medication");
        System.out.println("14. Show movements of a medication");
        System.out.println("15. Low stock report (reorder suggestion)");
        System.out.println("-- People --");
        System.out.println("16. Register customer");
        System.out.println("17. Register employee");
        System.out.println("18. List people");
        System.out.println("-- Sales --");
        System.out.println("19. Register sale");
        System.out.println("20. Cancel sale");
        System.out.println("21. Sales between two dates");
        System.out.println("-- Reports --");
        System.out.println("22. Export report to CSV");
        System.out.println(" 0. Save and exit");
    }

    // ===================== reading data =====================

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readText(prompt));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date, use the format yyyy-MM-dd (for example 2026-11-28).");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        String answer = readText(prompt + " (y/n): ").toLowerCase();
        return answer.equals("y") || answer.equals("yes") || answer.equals("s") || answer.equals("si");
    }

    // ===================== showing data =====================

    private String describe(Medication m) {
        return String.format("id: %d | %s | price: %.2f | stock: %d (min %d) | %s | supplier: %s",
                m.getId(), m.getName(), m.getPrice(), m.getStock(), m.getMinStock(),
                m.isActive() ? "active" : "inactive", m.getSupplier().getName());
    }

    private void printMedications(LinkedList<Medication> medications) {
        if (medications.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        for (Medication m : medications) {
            System.out.println(describe(m));
        }
    }

    private String describe(Receipt r) {
        return String.format("Receipt #%d | %s | %s | customer: %s | employee: %s | total: %.2f",
                r.getId(), r.getDate(), r.getStatus(), r.getCustomer().getName(),
                r.getEmployee().getName(), r.calculateTotal());
    }

    // ===================== suppliers =====================

    private void registerSupplier() {
        int id = readInt("Supplier id: ");
        String name = readText("Name: ");
        String phone = readText("Phone (7-15 digits): ");
        pharmacy.getInventory().registerSupplier(id, name, phone);
        System.out.println("Supplier registered.");
        save();
    }

    private void updateSupplier() {
        String currentName = readText("Name of the supplier to update: ");
        int newId = readInt("New id: ");
        String newName = readText("New name: ");
        String newPhone = readText("New phone: ");
        pharmacy.getInventory().updateSupplier(newId, newName, newPhone, currentName);
        System.out.println("Supplier updated.");
        save();
    }

    private void deleteSupplier() {
        String name = readText("Name of the supplier to delete: ");
        Inventory inventory = pharmacy.getInventory();
        inventory.deleteSupplier(name);
        if (inventory.findSupplierByName(name) == null) {
            System.out.println("Supplier deleted.");
        } else {
            System.out.println("The supplier has medications, so it was deactivated (history kept).");
        }
        save();
    }

    private void searchSupplier() {
        Supplier s = pharmacy.getInventory().findSupplierByName(readText("Supplier name: "));
        if (s == null) {
            System.out.println("No results found.");
        } else {
            System.out.println(s.getInfo());
        }
    }

    private void listSuppliers() {
        LinkedList<Supplier> suppliers = pharmacy.getInventory().getSuppliers();
        if (suppliers.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        for (Supplier s : suppliers) {
            System.out.println(s.getInfo());
        }
    }

    // ===================== medications =====================

    private void registerMedication() {
        int id = readInt("Medication id (code): ");
        String name = readText("Name: ");
        double price = readDouble("Price: ");
        int stock = readInt("Initial stock: ");
        int minStock = readInt("Minimum stock: ");
        String supplierName = readText("Supplier name: ");
        pharmacy.getInventory().registerMedication(id, name, price, stock, minStock, supplierName);
        System.out.println("Medication registered.");
        save();
    }

    private void updateMedication() {
        int id = readInt("Id of the medication to update: ");
        String newName = readText("New name: ");
        double newPrice = readDouble("New price: ");
        String newSupplierName = readText("New supplier name: ");
        pharmacy.getInventory().updateMedication(id, newName, newPrice, newSupplierName);
        System.out.println("Medication updated.");
        save();
    }

    private void deleteMedication() {
        int id = readInt("Id of the medication to delete: ");
        Inventory inventory = pharmacy.getInventory();
        inventory.deleteMedication(id);
        if (inventory.findMedicationById(id) == null) {
            System.out.println("Medication deleted.");
        } else {
            System.out.println("The medication has movements, so it was deactivated (history kept).");
        }
        save();
    }

    private void searchMedications() {
        int mode = readInt("Search by (1 = code, 2 = name, 3 = supplier, 4 = low stock): ");
        Inventory inventory = pharmacy.getInventory();
        switch (mode) {
            case 1 -> {
                Medication m = inventory.findMedicationById(readInt("Code (id): "));
                if (m == null) {
                    System.out.println("No results found.");
                } else {
                    System.out.println(describe(m));
                }
            }
            case 2 -> printMedications(inventory.searchMedicationsByName(readText("Part of the name: ")));
            case 3 -> printMedications(inventory.getMedicationsBySupplier(readText("Supplier name: ")));
            case 4 -> showLowStock();
            default -> System.out.println("Invalid search mode.");
        }
    }

    private void listMedications() {
        printMedications(pharmacy.getInventory().getMedications());
    }

    // ===================== inventory =====================

    private void registerEntry() {
        int id = readInt("Medication id: ");
        int quantity = readInt("Quantity received: ");
        String reason = readText("Reason (for example the supplier or invoice): ");
        pharmacy.getInventory().registerEntry(id, quantity, reason);
        System.out.println("Entry registered.");
        save();
    }

    private void registerAdjustment() {
        int type = readInt("Adjustment type (1 = increase, 2 = decrease): ");
        if (type != 1 && type != 2) {
            System.out.println("Invalid adjustment type.");
            return;
        }
        int id = readInt("Medication id: ");
        int quantity = readInt("Quantity: ");
        String reason = readText("Reason: ");
        Inventory inventory = pharmacy.getInventory();
        if (type == 1) {
            inventory.registerAdjustmentIn(id, quantity, reason);
        } else {
            inventory.registerAdjustmentOut(id, quantity, reason);
        }
        System.out.println("Adjustment registered.");
        save();
    }

    private void showStock() {
        int id = readInt("Medication id: ");
        Inventory inventory = pharmacy.getInventory();
        int stock = inventory.getStock(id);
        System.out.println(inventory.findMedicationById(id).getName() + " has " + stock + " units in stock.");
    }

    private void showMovements() {
        int id = readInt("Medication id: ");
        LinkedList<InventoryMovement> movements = pharmacy.getInventory().getMovements(id);
        if (movements.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        for (InventoryMovement m : movements) {
            System.out.println(m.getDate().format(DATE_TIME) + " | " + m.getType()
                    + " | quantity: " + m.getQuantity() + " | " + m.getReason());
        }
    }

    // Decision support: medications at or below their minimum stock, with a suggested order.
    private void showLowStock() {
        LinkedList<Medication> lowStock = pharmacy.getInventory().getLowStock();
        if (lowStock.isEmpty()) {
            System.out.println("No results found: every active medication has enough stock.");
            return;
        }
        System.out.println("Medications to reorder:");
        for (Medication m : lowStock) {
            System.out.println(describe(m) + " | suggested order: " + suggestedOrder(m));
        }
    }

    // rule used: order enough units to reach twice the minimum stock
    private int suggestedOrder(Medication m) {
        return m.getMinStock() * 2 - m.getStock();
    }

    // ===================== people =====================

    private void registerCustomer() {
        int id = readInt("Customer id: ");
        String name = readText("Name: ");
        pharmacy.registerCustomer(id, name);
        System.out.println("Customer registered.");
        save();
    }

    private void registerEmployee() {
        int id = readInt("Employee id: ");
        String name = readText("Name: ");
        pharmacy.registerEmployee(id, name);
        System.out.println("Employee registered.");
        save();
    }

    private void listPeople() {
        LinkedList<String> people = pharmacy.listPeopleInfo();
        if (people.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        for (String info : people) {
            System.out.println(info);
        }
    }

    // ===================== sales =====================

    private void registerSale() {
        int customerId = readInt("Customer id: ");
        if (pharmacy.findCustomerById(customerId) == null) {
            System.out.println("Customer not found. Register the customer first.");
            return;
        }
        int employeeId = readInt("Employee id: ");
        if (pharmacy.findEmployeeById(employeeId) == null) {
            System.out.println("Employee not found. Register the employee first.");
            return;
        }

        Inventory inventory = pharmacy.getInventory();
        LinkedList<ReceiptLine> lines = new LinkedList<>();
        boolean another = true;
        while (another) {
            Medication m = inventory.findMedicationById(readInt("Medication id: "));
            if (m == null) {
                System.out.println("Medication not found.");
            } else {
                System.out.println(describe(m));
                int quantity = readInt("Quantity: ");
                try {
                    // the unit price is frozen here: it stays the same even if the price changes later
                    lines.add(new ReceiptLine(m, quantity, m.getPrice()));
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
            another = readYesNo("Add another line?");
        }

        Receipt receipt = pharmacy.registerSale(customerId, employeeId, lines);
        System.out.println("Sale registered. " + describe(receipt));
        save();
    }

    private void cancelSale() {
        int id = readInt("Receipt id to cancel: ");
        pharmacy.cancelSale(id);
        System.out.println("Sale cancelled and the stock was returned to the inventory.");
        save();
    }

    private void salesBetween() {
        LocalDate from = readDate("From (yyyy-MM-dd): ");
        LocalDate to = readDate("To (yyyy-MM-dd): ");
        LinkedList<Receipt> receipts = pharmacy.getSalesRegister().findBetween(from, to);
        if (receipts.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        for (Receipt r : receipts) {
            System.out.println(describe(r));
        }
        System.out.printf("Total sold (cancelled receipts not included): %.2f%n",
                pharmacy.getSalesRegister().calculateTotalBetween(from, to));
    }

    // ===================== csv export =====================

    private void exportCsv() {
        int report = readInt("Report (1 = sales between dates, 2 = medications, 3 = low stock, 4 = movements of a medication): ");
        if (report < 1 || report > 4) {
            System.out.println("Invalid report.");
            return;
        }
        LocalDate from = null;
        LocalDate to = null;
        int medicationId = 0;
        if (report == 1) {
            from = readDate("From (yyyy-MM-dd): ");
            to = readDate("To (yyyy-MM-dd): ");
        }
        if (report == 4) {
            medicationId = readInt("Medication id: ");
        }

        String path = readText("File path (for example reports/report.csv): ");
        if (path.isEmpty()) {
            throw new IllegalArgumentException("the file path can't be empty");
        }
        if (!path.toLowerCase().endsWith(".csv")) {
            path += ".csv";
        }

        Inventory inventory = pharmacy.getInventory();
        try {
            switch (report) {
                case 1 -> csvExporter.exportSales(pharmacy.getSalesRegister(), from, to, path);
                case 2 -> csvExporter.exportMedications(inventory, path);
                case 3 -> csvExporter.exportLowStock(inventory, path);
                case 4 -> csvExporter.exportMovements(inventory, medicationId, path);
                default -> { }
            }
            System.out.println("Report exported to " + path);
        } catch (IOException e) {
            System.out.println("Could not export the report: " + e.getMessage());
        }
    }

    // ===================== persistence =====================

    private void save() {
        try {
            repository.save(pharmacy);
        } catch (IOException e) {
            System.out.println("Warning: could not save the data: " + e.getMessage());
        }
    }
}
