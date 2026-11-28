import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class Receipt {

    private final int id;
    private final LocalDate date;
    private ReceiptStatus status;
    private final Customer customer;
    private final Employee employee;
    private final LinkedList<ReceiptLine> lines;

    public Customer getCustomer(){
        return customer;
    }
    
    public Employee getEmployee(){
        return employee;
    }


    public Receipt(int id, Customer customer, Employee employee, LinkedList<ReceiptLine> lines) {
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
            throw new IllegalStateException("The receipt" + id + " has already been cancelled.");
        }
        status = ReceiptStatus.CANCELLED;
    }

    public List<ReceiptLine> getLines() {
        return Collections.unmodifiableList(lines);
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
}
