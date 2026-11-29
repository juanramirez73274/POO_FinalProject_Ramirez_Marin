# POO_FinalProject_Ramirez_Marin
```mermaid
classDiagram
    class Customer {
        #int id
        #String name
        +setId(int id) void
        +setName(String name) void
        +getId() int
        +getName() String
        +getInfo() String
    }
    class Employee {
        +getInfo() String
    }
    class Supplier {
        -String phone
        -boolean active
        +getPhone() String
        +isActive() boolean
        +deactivate() void
        +setName(String name) void
        +setPhone(String phone) void
        +getInfo() String
    }
    class Medication {
        -int id
        -String name
        -double price
        -int stock
        -int minStock
        -boolean active
        -Supplier supplier
        +getId() int
        +getName() String
        +getPrice() double
        +getStock() int
        +getMinStock() int
        +isActive() boolean
        +getSupplier() Supplier
        +setId(int id) void
        +setName(String name) void
        +setPrice(double price) void
        +setMinStock(int minStock) void
        +setSupplier(Supplier supplier) void
        +deactivate() void
        +isLowStock() boolean
        +increaseStock(int quantity) void
        +decreaseStock(int quantity) void
    }
    class MovementType {
        <<enumeration>>
        ENTRY
        EXIT
        ADJUSTMENT_IN
        ADJUSTMENT_OUT
    }
    class InventoryMovement {
        -MovementType type
        -Medication medication
        -int quantity
        -LocalDateTime date
        -String reason
        +getType() MovementType
        +getMedication() Medication
        +getQuantity() int
        +getDate() LocalDateTime
        +getReason() String
    }
    class Inventory {
        -LinkedList~Medication~ medications
        -LinkedList~Supplier~ suppliers
        -LinkedList~InventoryMovement~ movements
        +registerMedication(int id, String name, double price, int stock, int minStock, int supplierId) void
        +updateMedication(int findId, String newName, double newPrice, int newSupplierId) void
        +findMedicationById(int medicationId) Medication
        +searchMedicationsByName(String txt) LinkedList~Medication~
        +getMedicationsBySupplier(int supplierId) LinkedList~Medication~
        +deleteMedication(int medicationId) void
        +registerSupplier(int id, String name, String phone) void
        +updateSupplier(int supplierId, String newName, String newPhone) void
        +findSupplierById(int supplierId) Supplier
        +findSupplierByName(String supplierName) Supplier
        +deleteSupplier(int supplierId) void
        +registerEntry(int medicationId, int quantity, String reason) void
        +registerExit(int medicationId, int quantity, String reason) void
        +registerAdjustmentIn(int medicationId, int quantity, String reason) void
        +registerAdjustmentOut(int medicationId, int quantity, String reason) void
        +getStock(int medicationId) int
        +hasEnoughStock(int medicationId, int quantity) boolean
        +getMovements(int medicationId) LinkedList~InventoryMovement~
        +getLowStock() LinkedList~Medication~
        +hasMovements(Medication medication) boolean
        +getMedications() LinkedList~Medication~
        +getSuppliers() LinkedList~Supplier~
        +getAllMovements() LinkedList~InventoryMovement~
    }
    class ReceiptStatus {
        <<enumeration>>
        COMPLETED
        CANCELLED
    }
    class ReceiptLine {
        -Medication medication
        -int quantity
        -double unitPrice
        +getAmount() double
        +getQuantity() int
        +getMedication() Medication
    }
    class Receipt {
        -int id
        -LocalDate date
        -ReceiptStatus status
        -Customer customer
        -Employee employee
        -LinkedList~ReceiptLine~ lines
        +calculateTotal() double
        +cancel() void
        +getLines() LinkedList~ReceiptLine~
        +getStatus() ReceiptStatus
        +getId() int
        +getDate() LocalDate
        +getCustomer() Customer
        +getEmployee() Employee
    }
    class SalesRegister {
        -LinkedList~Receipt~ receipts
        +add(Receipt receipt) void
        +findById(int id) Receipt
        +findBetween(LocalDate from, LocalDate to) LinkedList~Receipt~
        +calculateTotalBetween(LocalDate from, LocalDate to) double
        +getReceipts() LinkedList~Receipt~
    }
    class Pharmacy {
        -Inventory inventory
        -SalesRegister salesRegister
        -LinkedList~Customer~ customers
        -LinkedList~Employee~ employees
        -int nextReceiptId
        +registerCustomer(int id, String name) void
        +registerEmployee(int id, String name) void
        +findCustomerById(int id) Customer
        +findEmployeeById(int id) Employee
        +listPeopleInfo() LinkedList~String~
        +registerSale(int customerId, int employeeId, LinkedList~ReceiptLine~ lines) Receipt
        +cancelSale(int receiptId) void
        -validateLines(LinkedList~ReceiptLine~ lines) void
        +getInventory() Inventory
        +getSalesRegister() SalesRegister
        +getCustomers() LinkedList~Customer~
        +getEmployees() LinkedList~Employee~
    }

    note for Pharmacy "Todas las clases del dominio (excepto los enums) implementan Serializable"

    Customer <|-- Employee
    Customer <|-- Supplier

    Pharmacy "1" *-- "1" Inventory : inventory
    Pharmacy "1" *-- "1" SalesRegister : salesRegister
    Pharmacy "1" *-- "0..*" Customer : customers
    Pharmacy "1" *-- "0..*" Employee : employees

    Inventory "1" *-- "0..*" Medication : medications
    Inventory "1" *-- "0..*" Supplier : suppliers
    Inventory "1" *-- "0..*" InventoryMovement : movements

    Medication "0..*" --> "1" Supplier : supplier
    InventoryMovement "0..*" --> "1" Medication : medication
    InventoryMovement --> MovementType : type

    SalesRegister "1" *-- "0..*" Receipt : receipts
    Receipt "1" *-- "1..*" ReceiptLine : lines
    ReceiptLine "0..*" --> "1" Medication : medication
    Receipt "0..*" --> "1" Customer : customer
    Receipt "0..*" --> "1" Employee : employee
    Receipt --> ReceiptStatus : status
```
