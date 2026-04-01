# LedgerLens - Smart Bank Reconciliation Engine

A full-stack web application for reconciling bank statements against internal financial records.

## Tech Stack
- **Frontend**: React JS (plain CSS, no UI libraries)
- **Backend**: Spring Boot 3 (Java 17)
- **Database**: MySQL 8
- **Communication**: REST APIs

---

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+ and npm
- MySQL 8.0+

---

## Setup Instructions

### 1. MySQL Database Setup

```sql
CREATE DATABASE ledgerlens;
CREATE USER 'ledgerlens_user'@'localhost' IDENTIFIED BY 'yourpassword';
GRANT ALL PRIVILEGES ON ledgerlens.* TO 'ledgerlens_user'@'localhost';
FLUSH PRIVILEGES;
```

Or simply use your existing root user and update `application.properties`.

The tables are auto-created on first run (`spring.jpa.hibernate.ddl-auto=update`).

---

### 2. Backend Setup

```bash
cd backend
```

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ledgerlens
spring.datasource.username=root
spring.datasource.password=yourpassword
```

Run the backend:
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

### 3. Frontend Setup

```bash
cd frontend
npm install
npm start
```

The UI will open at `http://localhost:3000`.

---

## CSV Format

Both CSV files must use the following format:

```
date,description,amount,type
2024-01-15,Vendor Payment,5000.00,DEBIT
2024-01-16,Customer Receipt,12000.00,CREDIT
```

| Column      | Format              | Required |
|-------------|---------------------|----------|
| date        | YYYY-MM-DD          | Yes      |
| description | Free text           | Yes      |
| amount      | Decimal (e.g. 5000.00) | Yes   |
| type        | CREDIT or DEBIT     | Yes      |

---

## Sample Data

Sample CSV files are in the `sample-data/` directory:
- `bank_statement.csv` — 10 bank transactions
- `internal_records.csv` — 10 internal records (some matching, some not)

Upload these via the UI to test reconciliation.

---

## REST API Reference

### POST /api/reconcile
Upload two CSV files and run reconciliation.

**Request**: `multipart/form-data`
- `bankFile` — Bank statement CSV
- `internalFile` — Internal records CSV

**Response**: `ReconciliationResult` JSON
```json
{
  "sessionId": "uuid-string",
  "healthScore": 75.0,
  "totalBank": 10,
  "totalInternal": 10,
  "totalMatched": 7,
  "matchedTransactions": [...],
  "unmatchedBank": [...],
  "unmatchedInternal": [...]
}
```

### GET /api/reconcile/results/{sessionId}
Fetch saved results for a session.

### GET /api/reconcile/export/{sessionId}
Download mismatched transactions as CSV.

---

## Health Score Color Coding

| Score | Color  | Meaning            |
|-------|--------|--------------------|
| >90%  | Green  | Excellent match    |
| 60-90%| Yellow | Needs attention    |
| <60%  | Red    | Poor reconciliation|

---

## Reconciliation Algorithm

Transactions are matched when:
1. **Amount** is exactly equal
2. **Date** difference is within ±2 days
3. Not already matched to another transaction

The health score = `(matched / max(bankCount, internalCount)) × 100`
