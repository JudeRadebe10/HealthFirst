# HealthFirst Pharmacy Management System

A comprehensive desktop Java application built using Swing, JDBC, and MySQL. It facilitates pharmacy inventory control, point-of-sale functionality for cashiers, and administrative reporting features.

## 🚀 Getting Started

### Prerequisites
1. **Java Development Kit (JDK) 11** or higher.
2. **Maven 3.x** for building the project and managing dependencies (JDBC, BCrypt, FlatLaf).
3. **MySQL Server** running locally on port `3306`.

### Features
- Data Access Objects (DAO pattern) binding directly to a secure MySQL database.
- Completely integrated POS system with cart logic, medicine stock reduction, and receipt generation.
- JTable Models and robust popup Modal forms allowing for isolated Database writes mapped firmly with foreign keys.

### 1. Database Setup
Ensure your local MySQL instance is running. You must execute the provided SQL script to build the schema and populate the dummy data.

Run the following inside your MySQL workbench, terminal, or IDE Database window:
1. Open the file `database/schema.sql`
2. Execute the entire script. It will create a database named `HealthFirst` and pre-load it.

> Note: If your MySQL server uses a different root password than `"password"`, please open `src/main/java/com/healthfirst/dao/DatabaseConnection.java` and adjust `PASS` appropriately.

### 2. Compilation and Execution
Open a terminal in the root directory (where the `pom.xml` is located) and run:

```bash
# Compile the project and download all Maven dependencies:
mvn clean compile

# Run the standalone App:
mvn exec:java -Dexec.mainClass="com.healthfirst.main.HealthFirstApp"
```

*Alternatively, open this project in IntelliJ IDEA, Eclipse, or VSCode, refresh Maven dependencies, and run `HealthFirstApp.java`.*

---

## 🔑 Dummy Login Credentials

The `schema.sql` script initializes the database with two ready-to-use accounts strictly utilizing secure `jBCrypt` stored hash algorithms:

### 🛠️ Administrator Login
- **Username**: `admin`
- **Password**: `admin123`
*(Gain access to the full Admin Dashboard to manipulate Medicines, Suppliers, Users, and generate Reports)*

### 💵 Cashier Login
- **Username**: `cashier`
- **Password**: `cashier123`
*(Routes directly to the locked POS System)*
