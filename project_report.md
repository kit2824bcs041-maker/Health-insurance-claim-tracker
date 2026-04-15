# Project Report: Health Insurance Claim Tracker

## 1. Introduction
The Health Insurance Claim Tracker is a database-driven Java application utilizing core JDBC connectivity. The application solves the problem of organizing, authenticating, and tracking the lifecycle of an insurance claim linking between a specific user and their specific policy.

## 2. JDBC Architecture
Java Database Connectivity (JDBC) is used as an API connecting the core Java application layer directly to the MySQL background. 
This project utilizes a **Two-Tier Architecture**:
1. **Java Client Application:** The models, DAO files, and the user interface (`Main.java`). It leverages JDBC drivers to invoke routines directly connecting to...
2. **Database System:** The MySQL server instance acting as the persistent storage engine.

The core interface implementation is localized primarily in `src/db/DBConnection.java`, using `DriverManager.getConnection()`.

## 3. PreparedStatement vs Statement
In creating `UserDAO`, `PolicyDAO`, and `ClaimDAO`, the project exclusively leverages the `PreparedStatement` interface rather than `Statement`. 
* **Security:** `PreparedStatement` prevents **SQL Injection** by parameterizing string and number inputs natively (using `?` in strings), bypassing malicious SQL execution risks inherent with raw `Statement` usage.
* **Performance:** When queries run repetitively (e.g., checking status, getting batches), `PreparedStatement` is precompiled by the database engine ensuring efficient resource processing compared to compiling regular statements repetitively.

## 4. Normalization (Up to 3NF)
The schema has been rigorously modeled to prevent standard Insert, Update, and Delete database anomalies.
- **1NF (First Normal Form):** Every table configuration string (`users`, `policies`, `claims`) requires atomic column values and primary keys (`user_id`, `policy_id`, `claim_id`). 
- **2NF (Second Normal Form):** Following 1NF, every non-prime attribute (like `policy_name`) is wholly dependent on its primary key (`policy_id`). There are no composite keys requiring partial dependency extraction.
- **3NF (Third Normal Form):** Following 2NF, no transitive dependencies exist within the structure. For instance, in `claims`, the `amount` is dependent directly on the specific `claim_id`, independent of the policy parameters it ties onto. We actively avoid placing `premium_amount` internally inside `claims` since that is conceptually dependent on `policies`, abstracting it out properly.

## 5. Transactions (Commit / Rollback) and Atomicity
The application handles multi-step database processes via standard JDBC explicit transactions, explicitly disabling `Auto Commit` via `conn.setAutoCommit(false);` localized inside `ClaimService.java`. 

When `processNewClaim` executes:
1. It inserts the claim natively.
2. If successful logically (e.g., adequate rows manipulated seamlessly), `conn.commit()` manually saves the process dynamically to permanent memory.
3. If an `SQLException` is intrinsically raised, the exception handler gracefully runs `conn.rollback()`.
   
This ensures the foundational strict adherence to the **ACID** properties (specifically Atomicity), absolutely guaranteeing no partial databases records exist simultaneously if software fails contextually.

## 6. Indexing
To improve operational performance regarding large sets of users attempting concurrent tracking, implicit and explicit B-Tree indices dynamically register within `schema.sql`:
```sql
CREATE INDEX idx_user_id ON claims(user_id);
CREATE INDEX idx_policy_id ON claims(policy_id);
```
Enhancing standard search algorithms filtering heavily requested status lookups across millions of hypothetical claim records efficiently.
