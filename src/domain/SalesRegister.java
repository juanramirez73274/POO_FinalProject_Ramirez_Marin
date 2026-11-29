package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Objects;

public class SalesRegister implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LinkedList<Receipt> receipts;

    public SalesRegister() {
        this.receipts = new LinkedList<>();
    }

    public void add(Receipt receipt) {
        Objects.requireNonNull(receipt, "The receipt cannot be null.");

        if (findById(receipt.getId()) != null) {
            throw new IllegalArgumentException("A receipt with ID:" + receipt.getId() + " already exists");
        }
        receipts.add(receipt);
    }

    // returns all the receipts (cancelled ones included) between both dates, both inclusive
    public LinkedList<Receipt> findBetween(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "The initial date cannot be null.");
        Objects.requireNonNull(to, "The end date cannot be null.");
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date cannot be later than the end date.");
        }

        LinkedList<Receipt> result = new LinkedList<>();
        for (Receipt receipt : receipts) {
            LocalDate date = receipt.getDate();
            if (!date.isBefore(from) && !date.isAfter(to)) {
                result.add(receipt);
            }
        }
        return result;
    }

    // cancelled receipts are not money collected, so they are not added
    public double calculateTotalBetween(LocalDate from, LocalDate to) {
        double total = 0;
        for (Receipt receipt : findBetween(from, to)) {
            if (receipt.getStatus() == ReceiptStatus.COMPLETED) {
                total += receipt.calculateTotal();
            }
        }
        return total;
    }

    public LinkedList<Receipt> getReceipts() {
        return new LinkedList<>(receipts);
    }

    public Receipt findById(int id) {
        for (Receipt receipt : receipts) {
            if (receipt.getId() == id) {
                return receipt;
            }
        }
        return null;
    }
}
