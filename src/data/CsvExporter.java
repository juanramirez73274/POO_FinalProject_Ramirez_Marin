package data;

import domain.Inventory;
import domain.InventoryMovement;
import domain.Medication;
import domain.Receipt;
import domain.SalesRegister;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.LinkedList;

/**
 * Exports reports to .csv files (header row + one row per record).
 * It is independent from the serialized persistence: it only reads data, never changes it.
 */
public class CsvExporter {

    public void exportSales(SalesRegister register, LocalDate from, LocalDate to, String filePath) throws IOException {
        String[] header = {"receiptId", "date", "status", "customerId", "customer",
                "employeeId", "employee", "lines", "total"};
        LinkedList<String[]> rows = new LinkedList<>();
        for (Receipt r : register.findBetween(from, to)) {
            rows.add(new String[]{
                    String.valueOf(r.getId()),
                    r.getDate().toString(),
                    r.getStatus().name(),
                    String.valueOf(r.getCustomer().getId()),
                    r.getCustomer().getName(),
                    String.valueOf(r.getEmployee().getId()),
                    r.getEmployee().getName(),
                    String.valueOf(r.getLines().size()),
                    String.valueOf(r.calculateTotal())});
        }
        write(filePath, header, rows);
    }

    public void exportMedications(Inventory inventory, String filePath) throws IOException {
        write(filePath, medicationHeader(), medicationRows(inventory.getMedications()));
    }

    public void exportLowStock(Inventory inventory, String filePath) throws IOException {
        write(filePath, medicationHeader(), medicationRows(inventory.getLowStock()));
    }

    public void exportMovements(Inventory inventory, int medicationId, String filePath) throws IOException {
        String[] header = {"date", "type", "medicationId", "medication", "quantity", "reason"};
        LinkedList<String[]> rows = new LinkedList<>();
        for (InventoryMovement m : inventory.getMovements(medicationId)) {
            rows.add(new String[]{
                    m.getDate().toString(),
                    m.getType().name(),
                    String.valueOf(m.getMedication().getId()),
                    m.getMedication().getName(),
                    String.valueOf(m.getQuantity()),
                    m.getReason()});
        }
        write(filePath, header, rows);
    }

    private String[] medicationHeader() {
        return new String[]{"id", "name", "price", "stock", "minStock", "active", "supplier", "lowStock"};
    }

    private LinkedList<String[]> medicationRows(LinkedList<Medication> medications) {
        LinkedList<String[]> rows = new LinkedList<>();
        for (Medication m : medications) {
            rows.add(new String[]{
                    String.valueOf(m.getId()),
                    m.getName(),
                    String.valueOf(m.getPrice()),
                    String.valueOf(m.getStock()),
                    String.valueOf(m.getMinStock()),
                    String.valueOf(m.isActive()),
                    m.getSupplier().getName(),
                    String.valueOf(m.isLowStock())});
        }
        return rows;
    }

    private void write(String filePath, String[] header, LinkedList<String[]> rows) throws IOException {
        Path path = Paths.get(filePath);
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter out = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            out.write('﻿'); // BOM: so Excel shows accents and ñ correctly
            out.write(line(header));
            for (String[] row : rows) {
                out.write(line(row));
            }
        }
    }

    private String line(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(fields[i]));
        }
        return sb.append('\n').toString();
    }

    // a field with a comma, quote or line break goes between quotes (inner quotes are doubled)
    private String escape(String field) {
        if (field == null) {
            return "";
        }
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}
