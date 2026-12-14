# POS System

A Java-based Command Line Point of Sale (POS) application built with Java 25 and Maven. The application provides product management, shopping cart operations, checkout and payment processing, and sales history, using CSV files for local data persistence.

The project demonstrates object-oriented programming, domain modeling, layered architecture, business rule enforcement, file-based persistence, and automated testing. It was primarily implemented through hand-written code as part of my continued practice in strengthening Java fundamentals and applying software design principles.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Development Approach](#development-approach)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [Project Structure](#project-structure)
- [Architecture](#architecture)
- [Domain Model](#domain-model)
- [Persistence](#persistence)
- [Core Services](#core-services)
- [Validation](#validation)
- [Testing](#testing)
- [Known Limitations](#known-limitations)

---

## Features

### Product Management

- Create, retrieve, update, and delete products.
- Generate product SKUs automatically from product names.
- Search products by name.
- Filter products by price range, stock availability, low-stock threshold, and active status.
- Sort products by creation date, name, price, and stock quantity.
- Adjust inventory through stock-in, stock reduction, and direct stock updates.

### Shopping Cart

- Add products to the latest open cart.
- Update item quantities and remove cart items.
- Automatically update existing cart items when adding duplicate products.
- Validate requested quantities against available stock.
- Calculate cart subtotals and line-item totals.

### Checkout and Payment Processing

- Create sales from the latest open cart.
- Generate sale records and individual sale-item snapshots.
- Calculate sale subtotals and total amounts using `BigDecimal`.
- Support cash payments and change calculation.
- Maintain pending and completed sale and payment statuses.
- Retrieve and process previously created pending sales.

### Sales Management

- View sales history.
- Filter sales by status.
- Sort sales by completion date and total amount.
- Retrieve detailed sale information, including purchased items and payment details.

### Input Handling

- Validate user input and re-prompt when invalid values are provided.
- Handle domain-specific and validation exceptions.
- Support clean application exit when the input stream reaches its end.

> **Current scope:** Discount functionality is implemented at the domain, repository, validation, and service levels, but is not yet integrated into the CLI checkout workflow. Discounts are not currently applied to sale calculations.

---

## Tech Stack

| Technology    | Version / Usage                                 |
| ------------- | ----------------------------------------------- |
| Java          | 25                                              |
| Maven         | Build and dependency management                 |
| Lombok        | Boilerplate reduction and annotation processing |
| JUnit Jupiter | 6.1.3 – Unit testing                            |
| Mockito       | 5.25.0 – Mocking and dependency isolation       |
| CSV           | Local file-based persistence                    |

---

## Development Approach

**Primarily Hand-Written Implementation (Learning Project)**

Most of the application was implemented manually as part of my hands-on Java practice.

The development process focused on understanding and applying programming fundamentals, designing application layers, implementing business rules, handling persistence, and writing automated tests.

The project prioritizes understanding the underlying implementation and design decisions rather than relying on frameworks to abstract away the core concepts.

---

## Requirements

- JDK 25 or newer.
- Apache Maven installed and available on `PATH`.
- No external database or third-party services required.

---

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd pos-system
```

### 2. Compile the application

```bash
mvn compile
```

### 3. Run the application

```bash
java -cp target/classes com.doj0.Main
```

### 4. Run automated tests

```bash
mvn test
```

### 5. Build the project

```bash
mvn clean package
```

> The project does not currently define a `Main-Class` manifest entry. Run the application using the classpath command rather than `java -jar`.

---

## Usage

Upon starting the application, the main menu is displayed:

```text
========== POS SYSTEM ==========
1) Products
2) Cart
3) Checkout
4) Sales
0) Exit
```

### Typical Workflow

1. **Manage Products** – Create products with their names, prices, and initial stock quantities.
2. **Manage Cart** – Add products to the shopping cart using their UUIDs and specify quantities.
3. **Review Cart** – View cart items, quantities, line totals, and subtotal.
4. **Checkout** – Create a sale from the current cart.
5. **Process Payment** – Enter the cash amount tendered and calculate the customer's change.
6. **Review Sales** – Browse completed and pending sales and inspect their details.

### Input Notes

- Select the appropriate menu option to navigate or return to previous menus.
- Entity identifiers are represented using UUIDs.
- Monetary values should be entered as decimal numbers (e.g., `12.50`).
- Boolean values accept `y` / `yes` and `n` / `no`.

---

## Project Structure

```text
pos-system/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/doj0/
    │   ├── Main.java
    │   ├── application/
    │   │   └── POSApplication.java
    │   ├── domain/
    │   │   ├── model/
    │   │   │   ├── Cart.java
    │   │   │   ├── CartItem.java
    │   │   │   ├── Discount.java
    │   │   │   ├── Payment.java
    │   │   │   ├── Product.java
    │   │   │   ├── Sale.java
    │   │   │   └── SaleItem.java
    │   │   └── enums/
    │   │       ├── DiscountType.java
    │   │       ├── PaymentMethod.java
    │   │       ├── PaymentStatus.java
    │   │       ├── SaleStatus.java
    │   │       └── sort/
    │   ├── dto/
    │   │   ├── discount/
    │   │   ├── payment/
    │   │   ├── product/
    │   │   └── sale/
    │   ├── exception/
    │   ├── mapper/file/
    │   ├── repository/
    │   │   └── file/
    │   ├── service/
    │   ├── sorting/
    │   ├── specification/
    │   ├── validation/
    │   └── ui/
    │       ├── InputReader.java
    │       ├── PosMenu.java
    │       ├── ProductMenu.java
    │       ├── CartMenu.java
    │       ├── CheckoutMenu.java
    │       └── SalesMenu.java
    └── test/java/com/doj0/service/
        ├── ProductServiceTest.java
        ├── CartServiceTest.java
        ├── CheckoutServiceTest.java
        ├── SaleServiceTest.java
        ├── PaymentServiceTest.java
        └── DiscountServiceTest.java
```

---

## Architecture

The application follows a layered architecture with manual dependency injection.

`POSApplication` serves as the composition root, responsible for instantiating and wiring repositories, file mappers, specifications, services, and UI components.

### Application Flow

```text
          CLI / UI
              |
              v
           Services
              |
       +------+------+
       |      |      |
       v      v      v
  Validation  DTO  Domain Models
              |
              v
         Repositories
              |
              v
      File Repositories
              |
       +------+------+
       |      |      |
       v      v      v
     Mappers Specs  Sorting
              |
              v
          CSV Files
```

### Layer Responsibilities

| Layer             | Responsibility                                                     |
| ----------------- | ------------------------------------------------------------------ |
| `application`     | Application initialization and dependency wiring.                  |
| `ui`              | Terminal menus, user input, output formatting, and error handling. |
| `service`         | Business workflows, orchestration, and business rule enforcement.  |
| `domain.model`    | Core application entities and their data.                          |
| `domain.enums`    | Statuses, payment methods, discount types, and sorting options.    |
| `dto`             | Data transfer objects for create, update, and filter operations.   |
| `validation`      | Input and business-related validation.                             |
| `repository`      | Persistence contracts and data access abstractions.                |
| `repository.file` | CSV-based repository implementations.                              |
| `mapper.file`     | Conversion between CSV records and domain objects.                 |
| `specification`   | Reusable filtering conditions implemented through predicates.      |
| `sorting`         | Reusable sorting logic and comparators.                            |
| `exception`       | Application-specific exceptions.                                   |

---

## Domain Model

### Product

Represents an item available for sale.

- UUID identifier and automatically generated SKU.
- Product name and description.
- Unit price using `BigDecimal`.
- Available stock quantity.
- Active/inactive status.
- Creation and update timestamps.

SKUs are generated from product names by trimming whitespace, converting characters to uppercase, replacing non-alphanumeric sequences with hyphens, and removing surrounding hyphens.

Example:

```text
Wireless Mouse -> WIRELESS-MOUSE
```

### Cart and CartItem

- `Cart` represents the current shopping basket.
- Maintains creation and update timestamps and checkout status.
- Contains cart items indexed by product UUID.
- `CartItem` associates a product with its requested quantity.

The application supports one active cart at a time.

### Sale and SaleItem

- `Sale` represents a checkout transaction.
- Maintains subtotal, discount amount, total amount, payment information, and sale status.
- `SaleItem` captures a snapshot of the purchased product's identifier, SKU, name, unit price, quantity, and line total.

Sale-item snapshots preserve the product information at the time of the transaction rather than relying on the product's current details.

### Payment

Represents the payment associated with a sale.

- Payment method (currently cash).
- Payment status.
- Amount tendered.
- Amount due.
- Change amount.
- Payment timestamp.

Payment status transitions are validated:

```text
PENDING -> COMPLETED
PENDING -> FAILED
FAILED  -> COMPLETED

COMPLETED -> Terminal state
```

### Discount

Represents a discount that can be applied to a sale.

- Discount name.
- Discount type (`FIXED_AMOUNT` or `PERCENTAGE`).
- Discount value.
- Minimum purchase requirement.
- Active/inactive status.

Discount management is implemented in the service layer but is not yet integrated into the CLI or checkout calculations.

---

## Persistence

The application uses CSV files for local data persistence.

Data is stored in a `data/` directory relative to the application's working directory. Required directories and files are created automatically when needed.

| File            | Contents              |
| --------------- | --------------------- |
| `products.csv`  | Product records       |
| `carts.csv`     | Shopping cart records |
| `cartItems.csv` | Cart item records     |
| `sales.csv`     | Sale records          |
| `saleItems.csv` | Sale item records     |
| `payments.csv`  | Payment records       |
| `discounts.csv` | Discount records      |

### File Handling

- Dedicated file mappers convert between CSV records and domain objects.
- Repositories handle reading, writing, and retrieving persisted records.
- CSV headers are used to identify stored data columns.
- File updates use temporary files before replacing the original files.
- Atomic file moves are used when supported by the filesystem.
- The `data/` directory is excluded from Git tracking.

> **Persistence limitation:** The application uses file-based read/modify/write operations. It does not provide database-style transactions or safe concurrent access across multiple processes. It is intended for learning and demonstration purposes rather than production use.

---

## Core Services

| Service           | Responsibility                                                                                 |
| ----------------- | ---------------------------------------------------------------------------------------------- |
| `ProductService`  | Product CRUD operations, SKU generation, duplicate checks, and stock management.               |
| `CartService`     | Cart creation, retrieval, item management, quantity validation, and cart checkout status.      |
| `CheckoutService` | Cart validation, sale creation, total calculations, stock handling, and payment orchestration. |
| `SaleService`     | Sale persistence, retrieval, filtering, sorting, and sale-item management.                     |
| `PaymentService`  | Payment creation, retrieval, persistence, and status-transition validation.                    |
| `DiscountService` | Discount creation, retrieval, updates, deletion, and validation.                               |

Services depend on repository abstractions rather than directly handling file operations.

A shared `Clock` dependency is used where timestamps are required, allowing deterministic time-based testing.

---

## Validation

Dedicated validator classes and service-level checks enforce application rules.

Validation includes:

- Required fields and string length restrictions.
- Numeric ranges and non-negative values.
- Create and update operation requirements.
- Product stock quantity constraints.
- Positive cart item quantities.
- Cart quantity limits based on available stock.
- Non-empty cart requirements during checkout.
- Positive payment amounts covering the sale total.
- Valid payment status transitions.
- Duplicate product and discount name checks.

Invalid inputs and business rule violations are handled through application-specific exceptions and `IllegalArgumentException`.

---

## Testing

The service layer is tested using JUnit Jupiter and Mockito.

Tests use mocked repositories to isolate business logic, actual validators where appropriate, and fixed `Clock` instances to ensure deterministic timestamp-related behavior.

### Test Coverage

| Test Class            | Focus                                                                                                                  |
| --------------------- | ---------------------------------------------------------------------------------------------------------------------- |
| `ProductServiceTest`  | Product creation, SKU generation, timestamps, duplicate checks, validation, and stock operations.                      |
| `CartServiceTest`     | Adding new and existing items, quantity updates, stock limits, invalid quantities, and cart creation.                  |
| `CheckoutServiceTest` | Empty cart handling, sale totals, stock validation, persistence, payment processing, and duplicate payment prevention. |
| `SaleServiceTest`     | Sale retrieval, missing sale handling, and sale-item association.                                                      |
| `PaymentServiceTest`  | Payment creation, persistence, and valid or invalid status transitions.                                                |
| `DiscountServiceTest` | Discount creation, duplicate checks, validation, and partial updates.                                                  |

**Current test status: 26 passing tests.**

Run the test suite using:

```bash
mvn test
```

---

## Known Limitations

- Supports only one active shopping cart at a time.
- No customer account or customer management functionality.
- Discounts are implemented but not yet integrated into checkout.
- No sale cancellation, refunds, or product returns.
- Receipt number generation is not yet implemented.
- CSV persistence does not support concurrent operations or database-level transaction management.
- Entity identification relies on UUIDs rather than human-friendly identifiers.
- CLI-based interface without a graphical or web interface.
- Cash is the only currently supported payment method.

---

## License

No license file is currently included in this repository. Add a license if you intend to distribute or permit reuse of the project.
