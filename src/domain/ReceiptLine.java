package domain;

import java.io.Serializable;
import java.util.Objects;

public class ReceiptLine implements Serializable {
    private static final long serialVersionUID = 1L;


    private final Medication medication;
    private final int quantity;
    private final double unitPrice;

    public ReceiptLine(Medication medication, int quantity, double unitPrice) {
        this.medication = Objects.requireNonNull(medication, "The medication cannot be null.");

        if (quantity <= 0) {
            throw new IllegalArgumentException("The quantity must be greater than zero.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("The unit price cannot be negative.");
        }

        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public double getAmount() {
        return quantity * unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public Medication getMedication() {
        return medication;
    }
}