import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;


public class SalesRegister {

    private final List<Receipt> receipts;

    public SalesRegister() {
        this.receipts = new ArrayList<>();
    }

    public void add(Receipt receipt) {
        Objects.requireNonNull(receipt, "The receipt cannot be null.");

        if (findById(receipt.getId()) != null) {
            throw new IllegalArgumentException("A receipt with ID:" + receipt.getId()+" already exists");
        }
        receipts.add(receipt);
    }

    public void cancel(int id) {
        Receipt receipt = findById(id);
        if (receipt == null) {
            throw new IllegalArgumentException("There is no receipt with ID: " + id);
        }
        receipt.cancel();
    }
  
    public List<Receipt> findBetween(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "The initial date cannot be null.");
        Objects.requireNonNull(to, "The end date cannot be null.");
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date cannot be later than the end date.");
        }

        List<Receipt> result = new LinkedList<>();
        for (Receipt receipt : receipts) {
            LocalDate date = receipt.getDate();
            if (!date.isBefore(from) && !date.isAfter(to)) {
                result.add(receipt);
            }
        }
        return result;
    }

    public double getTotalBetween(LocalDate from, LocalDate to) {
        double total = 0;
        for (Receipt receipt : findBetween(from, to)) {
            if (receipt.getStatus() == ReceiptStatus.COMPLETED) {
                total += receipt.calculateTotal();
            }
        }
        return total;
    }

    public List<Receipt> getReceipts() {
        return Collections.unmodifiableList(receipts);
    }

    private Receipt findById(int id) {
        for (Receipt receipt : receipts) {
            if (receipt.getId() == id) {
                return receipt;
            }
        }
        return null;
    }
}