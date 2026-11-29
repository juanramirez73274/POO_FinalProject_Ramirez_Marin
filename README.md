# Pharmacy Inventory System 
## Colaboradores:
- **Nombre:** Juan Manuel Ramirez Cardona **Codigo:** 73274
- **Nombre:** Rafael Marín Quintero **Codigo:** 75403
- ## Descripción general

Este proyecto es un sistema de consola para administrar el día a día de una farmacia pequeña. Ayuda a llevar el control de los medicamentos que hay en bodega, de los proveedores que los surten y de las ventas que se hacen a los clientes, todo desde un menú sencillo que se usa escribiendo números y datos en la pantalla.

### ¿Qué se puede hacer con el sistema?

- **Manejar proveedores:** registrarlos, actualizar su nombre o teléfono, buscarlos y listarlos.
- **Manejar medicamentos:** registrarlos con su precio, su cantidad disponible y la cantidad mínima que se desea tener. También se pueden modificar y buscar por código, por nombre, por proveedor o para ver cuáles se están agotando.
- **Controlar el inventario:** registrar cuando llega mercancía nueva o cuando hay que corregir el conteo (por ejemplo, por un producto dañado o vencido). Cada movimiento queda guardado con su fecha y su motivo, así que se puede consultar el historial completo de cualquier medicamento.
- **Saber qué reponer:** el sistema avisa qué medicamentos están por agotarse.
- **Registrar ventas:** se elige un cliente y un empleado, se agregan los medicamentos que se llevan y el sistema genera un recibo con el total. Si algún medicamento no tiene suficientes unidades, la venta no se realiza y no se modifica nada.
- **Cancelar ventas:** si una venta se cancela, las unidades vuelven al inventario automáticamente. Un mismo recibo no se puede cancelar dos veces.
- **Consultar ventas por fechas:** se puede ver cuánto se vendió entre dos fechas. Los recibos cancelados se muestran, pero no se suman al total.
- **Registrar personas:** clientes y empleados, que luego se usan al hacer las ventas.

### Cuidado con la información

- **No se pierde el historial:** si se intenta eliminar un proveedor que ya tiene medicamentos, o un medicamento que ya tiene movimientos, el sistema no lo borra: lo marca como inactivo. Así el historial sigue completo y los datos antiguos no quedan incoherentes.
- **El precio queda fijo en cada venta:** si el precio de un medicamento cambia después, los recibos anteriores conservan el precio al que se vendió.
- **Datos válidos:** el sistema revisa lo que se escribe (nombres, teléfonos, cantidades, precios, fechas). Si algo no es correcto, muestra un mensaje claro y vuelve al menú sin cerrarse.

### Guardado automático y reportes

Los datos se guardan automáticamente después de cada operación, por lo que al cerrar el programa y volver a abrirlo todo sigue ahí. El guardado está pensado para que, si algo falla justo en ese momento, no se dañe la información que ya estaba almacenada.

### ¿Cómo está organizado?

El programa se divide en tres partes para mantenerlo ordenado: una que se encarga de **mostrar el menú y leer lo que escribe el usuario**, otra que contiene las **reglas de la farmacia** (qué se puede hacer y qué no), y otra que se encarga de **guardar los datos y exportar los reportes**. Esto facilita entender el proyecto y modificarlo en el futuro.

## Instrucciones para ejecutar

### Requisitos

- **Java 25 (OpenJDK 25)** instalado. Puedes comprobarlo con `java -version`.
- **Git** (incluye Git Bash) y **Visual Studio Code**.
- La extensión **Extension Pack for Java** de VS Code (se instala desde la pestaña de extensiones).

### 1. Clonar el repositorio

Abre **Git Bash** en la carpeta donde quieras guardar el proyecto y escribe:

```bash
git clone https://github.com/TU_USUARIO/POO_FinalProject_Ramirez_Marin.git
cd POO_FinalProject_Ramirez_Marin
```

### 2. Abrir el proyecto en VS Code

Desde el mismo Git Bash, ejecuta:

```bash
code .
```

Esto abre la carpeta principal del proyecto en VS Code. Es importante abrir **esa carpeta** (la que contiene `src`) y no una subcarpeta, porque los datos se guardan en una ruta relativa (`data/pharmacy.dat`).

### 3. Compilar y ejecutar

1. En el explorador de VS Code, abre el archivo `src/ui/Main.java`.
2. Haz clic en el botón **▶ Run** que aparece en la esquina superior derecha, o en **Run** justo encima del método `main`.
3. VS Code compila el proyecto y muestra el menú en la terminal integrada. Escribe el número de la opción que quieras y presiona Enter.

## Ejemplo de entrada/salida

El siguiente ejemplo registra un proveedor y un medicamento, recibe mercancía, hace una venta y comprueba que el sistema rechaza una venta que supera las existencias. Lo que escribe el usuario aparece después de cada pregunta.

```
========== PHARMACY INVENTORY SYSTEM ==========

(aquí aparece el menú completo de opciones)

-- Suppliers --
 1. Register supplier
 2. Update supplier
 3. Delete supplier (deactivated if it has medications)
 4. Search supplier by id
 5. List suppliers
-- Medications --
 6. Register medication
 7. Update medication
 8. Delete medication (deactivated if it has movements)
 9. Search medications (code, name, supplier, low stock)
10. List medications
-- Inventory --
11. Register stock entry
12. Register inventory adjustment
13. Show stock of a medication
14. Show movements of a medication
15. Low stock report (reorder suggestion)
-- People --
16. Register customer
17. Register employee
18. List people
-- Sales --
19. Register sale
20. Cancel sale
21. Sales between two dates
-- Reports --
22. Export report to CSV
 0. Save and exit

(Aquí inicia el ejemplo)

Option: 1
Supplier id: 1
Name: Genfar
Phone (7-15 digits): 3001234567
Supplier registered.

Option: 6
Medication id (code): 101
Name: Acetaminophen 500mg
Price: 2500
Initial stock: 0
Minimum stock: 10
Supplier id: 1
Medication registered.

Option: 11
Medication id: 101
Quantity received: 50
Reason (for example the supplier or invoice): Invoice 1001
Entry registered.

Option: 16
Customer id: 1
Name: Maria Lopez
Customer registered.

Option: 17
Employee id: 1
Name: Carlos Ruiz
Employee registered.

Option: 19
Customer id: 1
Employee id: 1
Medication id: 101
id: 101 | Acetaminophen 500mg | price: 2500.00 | stock: 50 (min 10) | active | supplier: Genfar
Quantity: 20
Add another line? (y/n): n
Sale registered. Receipt #1 | 2026-11-29 | COMPLETED | customer: Maria Lopez | employee: Carlos Ruiz | total: 50000.00

Option: 13
Medication id: 101
Acetaminophen 500mg has 30 units in stock.

Option: 19
Customer id: 1
Employee id: 1
Medication id: 101
id: 101 | Acetaminophen 500mg | price: 2500.00 | stock: 30 (min 10) | active | supplier: Genfar
Quantity: 100
Add another line? (y/n): n
Error: not enough stock of Acetaminophen 500mg: requested 100, available 30
```

**¿Qué demuestra este ejemplo?**

- La mercancía recibida (50 unidades) queda registrada en el inventario.
- Al vender 20 unidades, el sistema calcula el total del recibo y descuenta el stock, que queda en 30.
- Al intentar vender 100 unidades, la venta se rechaza con un mensaje claro y el stock no cambia.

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

