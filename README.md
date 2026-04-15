# Health Insurance Claim Tracker

A complete database-driven Java application utilizing JDBC to manage and track health insurance claims. 
Built using core DBMS concepts including 3NF database normalization, strict constraint mapping, Transaction Control (Commit/Rollback), and secure interaction via PreparedStatements.

## 📁 Directory Structure
```
Health-Insurance-Claim-Tracker/
├── src/
│   ├── Main.java              # Console UI entrypoint
│   ├── db/
│   │   └── DBConnection.java  # JDBC connection setup
│   ├── model/
│   │   ├── User.java          # User POJO
│   │   ├── Policy.java        # Policy POJO
│   │   └── Claim.java         # Claim POJO
│   ├── dao/
│   │   ├── UserDAO.java       # User DB operations
│   │   ├── PolicyDAO.java     # Policy DB operations
│   │   └── ClaimDAO.java      # Claim DB operations
│   └── service/
│       └── ClaimService.java  # Transactions handling logic
├── database/
│   ├── schema.sql             # SQL Schema up to 3NF
│   └── data.sql               # Seed data configuration
├── lib/                     
│   └── mysql-connector.jar    # (Download and place MySQL JDBC Driver here)
├── README.md                  # Setup guidelines
└── project_report.md          # Document containing report/DBMS concepts
```

## ⚙️ Setup Instructions

### 1. Database Setup
1. Launch your MySQL Server (via XAMPP, Workbench, or command line).
2. Open the file `database/schema.sql` and run its contents in your SQL environment to generate the `insurance_db` database and structure.
3. Open the file `database/data.sql` and run its contents to insert initial demo data.

### 2. Configure Credentials
Open `src/db/DBConnection.java` and modify `USER` and `PASSWORD` to match your local MySQL credentials:
```java
private static final String USER = "root";
private static final String PASSWORD = "yourpassword";
```

### 3. Add MySQL Connector
1. Download the `mysql-connector-j` jar from the official MySQL website.
2. Place the downloaded `.jar` file directly inside the `lib/` directory.

### 4. Compile and Run
Ensure you have the JDK installed. Navigate to the root directory `Health-Insurance-Claim-Tracker/` inside your command line.

**Compile on Windows:**
```bash
javac -d bin -sourcepath src -cp "lib/*" src/Main.java
```

**Run on Windows:**
```bash
java -cp "bin;lib/*" Main
```

*(If on Linux/Mac, use `:` instead of `;` in the classpath)*

## 🚀 Features Highlights
- Submit, View, and Track Insurance Claims manually over command line.
- Robust exception handling blocking faulty claims natively.
- Object Relational Mapping (ORM) design pattern abstraction without standard frameworks (Hand-built DAO pattern).
- Guaranteed Atomic processing through JDBC transaction handling.
