package domain;

import java.io.Serializable;
import java.util.LinkedList;

public class Pharmacy implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Inventory inventory;
    private final SalesRegister salesRegister;
    private final LinkedList<Customer> customers;
    private final LinkedList<Employee> employees;
    private int nextReceiptId; // saved with the pharmacy, so ids don't repeat after restarting

    public Pharmacy() {
        this.inventory = new Inventory();
        this.salesRegister = new SalesRegister();
        this.customers = new LinkedList<>();
        this.employees = new LinkedList<>();
        this.nextReceiptId = 1;
    }

    // people
    public void registerCustomer(int id, String name) {
        if (findCustomerById(id) != null) {
            throw new IllegalArgumentException("a customer with this id already exists");
        }
        customers.add(new Customer(id, name));
    }

    public void registerEmployee(int id, String name) {
        if (findEmployeeById(id) != null) {
            throw new IllegalArgumentException("an employee with this id already exists");
        }
        employees.add(new Employee(id, name));
    }

    public Customer findCustomerById(int id) {
        for (Customer c : customers) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public Employee findEmployeeById(int id) {
        for (Employee e : employees) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    // Polymorphism: customers, employees and suppliers are all handled as Customer,
    // and each one answers getInfo() with its own overridden version.
    public LinkedList<String> listPeopleInfo() {
        LinkedList<Customer> people = new LinkedList<>();
        people.addAll(customers);
        people.addAll(employees);
        people.addAll(inventory.getSuppliers());

        LinkedList<String> info = new LinkedList<>();
        for (Customer person : people) {
            info.add(person.getInfo());
        }
        return info;
    }

    // sales
    public Receipt registerSale(int customerId, int employeeId, LinkedList<ReceiptLine> lines) {
        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("this customer doesn't exists");
        }
        Employee employee = findEmployeeById(employeeId);
        if (employee == null) {
            throw new IllegalArgumentException("this employee doesn't exists");
        }

        // everything is checked BEFORE touching the stock, so a failed sale leaves no changes
        validateLines(lines);

        Receipt receipt = new Receipt(nextReceiptId, customer, employee, lines);
        String reason = "Sale receipt " + receipt.getId();
        for (ReceiptLine line : receipt.getLines()) {
            inventory.registerExit(line.getMedication().getId(), line.getQuantity(), reason);
        }
        salesRegister.add(receipt);
        nextReceiptId++;
        return receipt;
    }

    public void cancelSale(int receiptId) {
        Receipt receipt = salesRegister.findById(receiptId);
        if (receipt == null) {
            throw new IllegalArgumentException("this receipt doesn't exists");
        }
        // cancel() goes first: it throws if the receipt was already cancelled,
        // so the stock can never be returned twice
        receipt.cancel();
        String reason = "Cancel receipt " + receipt.getId();
        for (ReceiptLine line : receipt.getLines()) {
            inventory.registerAdjustmentIn(line.getMedication().getId(), line.getQuantity(), reason);
        }
    }

    private void validateLines(LinkedList<ReceiptLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("a sale needs at least one line");
        }
        for (ReceiptLine line : lines) {
            if (line == null) {
                throw new IllegalArgumentException("a line can't be null");
            }
        }
        for (ReceiptLine line : lines) {
            Medication medication = line.getMedication();
            if (inventory.findMedicationById(medication.getId()) != medication) {
                throw new IllegalArgumentException("medication " + medication.getId() + " is not in the inventory");
            }
            if (!medication.isActive()) {
                throw new IllegalArgumentException("medication " + medication.getName() + " is not active");
            }
            // the same medication can appear in two lines, so its quantities are added up
            int requested = 0;
            for (ReceiptLine other : lines) {
                if (other.getMedication() == medication) {
                    requested += other.getQuantity();
                }
            }
            if (!inventory.hasEnoughStock(medication.getId(), requested)) {
                throw new IllegalArgumentException("not enough stock of " + medication.getName()
                        + ": requested " + requested + ", available " + medication.getStock());
            }
        }
    }

    // accessors for the ui and data layers
    public Inventory getInventory() {
        return inventory;
    }

    public SalesRegister getSalesRegister() {
        return salesRegister;
    }

    public LinkedList<Customer> getCustomers() {
        return new LinkedList<>(customers);
    }

    public LinkedList<Employee> getEmployees() {
        return new LinkedList<>(employees);
    }
}
