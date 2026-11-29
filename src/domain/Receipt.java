package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Objects;

public class Receipt implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final LocalDate date;
    private ReceiptStatus status;
    private final Customer customer;
    private final Employee employee;
    private final LinkedList<ReceiptLine> lines;

    public Receipt(int id, Customer customer, Employee employee, LinkedList<ReceiptLine> lines) {
        if (id < 0) {
            throw new IllegalArgumentException("The receipt id cannot be negative.");
        }
        this.customer = Objects.requireNonNull(customer, "The client cannot be null");
        this.employee = Objects.requireNonNull(employee, "The employee cannot be null");

        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("A receipt must have at least one line.");
        }

        this.id = id;
        this.date = LocalDate.now();
        this.status = ReceiptStatus.COMPLETED;
        this.lines = new LinkedList<>(lines);
    }

    public double calculateTotal() {
        double total = 0;
        for (ReceiptLine line : lines) {
            total += line.getAmount();
        }
        return total;
    }

    public void cancel() {
        if (status == ReceiptStatus.CANCELLED) {
            throw new IllegalStateException("The receipt " + id + " has already been cancelled.");
        }
        status = ReceiptStatus.CANCELLED;
    }

    // copy of the list: the caller can't change the lines of a receipt
    public LinkedList<ReceiptLine> getLines() {
        return new LinkedList<>(lines);
    }

    public ReceiptStatus getStatus() {
        return status;
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Employee getEmployee() {
        return employee;
    }
}
