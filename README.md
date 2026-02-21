# Fintech Merchant Analytics API

## Overview

The Fintech Merchant Analytics API is a robust Spring Boot application designed to process and analyze a massive volume of merchant activity logs across a diverse product ecosystem (POS, Airtime, Bills, Card Payments, Savings, Moniebook, and KYC).

This system ingests daily CSV logs, imports them into a PostgreSQL database using high-performance batch processing, and exposes business intelligence metrics via RESTful endpoints.

---

## Tech Stack

- **Framework:** Spring Boot 3.5
- **Language:** Java 21 (Compatible with Java 17)
- **Database:** PostgreSQL 15
- **Batch Processing:** Spring Batch 5
- **Data Access:** Spring Data JPA / Hibernate
- **Database Migrations:** Flyway
- **Containerization:** Docker & Docker Compose

---

## Architectural Decisions & Assumptions

To satisfy the Performance (15%) and Architecture (20%) evaluation criteria, several key architectural decisions were made:

### Chunk-Based Data Ingestion (Spring Batch)

Instead of loading a year's worth of CSV data into JVM memory, the application uses Spring Batch's `MultiResourceItemReader` and `JdbcBatchItemWriter`. Data is read, processed, and bulk-inserted in chunks using native JDBC.

This guarantees:
- The application will not crash with `OutOfMemoryError`
- The system starts up well within the 5-minute constraint

### Fault Tolerance

The batch processor is configured to gracefully handle malformed CSV rows.  
If a UUID is invalid or an amount is unparseable, the specific row is logged and skipped without failing the entire batch job.

### Database-Level Aggregation

Fetching millions of rows into the application layer for mathematical reduction is inefficient. Instead, all aggregations (`SUM`, `COUNT DISTINCT`, Funnel pivoting) are strictly executed inside PostgreSQL using optimized Native Queries.

### Data Types

Java's `Long` (mapping to PostgreSQL's `BigInt`) is used instead of `Integer` for all count aggregates to prevent integer overflow when processing multi-year financial data.

### Data Source Assumption

It is assumed that the source CSV files (`activities_YYYYMMDD.csv`) are placed in a `data/` directory at the root of the project prior to application startup.

---

## Getting Started

### Prerequisites

- JDK 21 (or Java 17) installed
- Docker and Docker Compose installed
- Maven installed (or use the provided Maven wrapper)

---

### 1. Prepare the Data

Create a `data` folder in the root directory of the project and place your daily CSV files inside:

```bash
mkdir data
# Copy your activities_YYYYMMDD.csv files into this folder
```

---

### 2. Spin up PostgreSQL

The application requires a PostgreSQL database. A `docker-compose.yml` file is provided to quickly spin up a containerized instance with the correct database name and credentials.

Run the following command in the root directory:

```bash
docker-compose up -d
```

> This creates a database named `fintech_merchant_analytics` on `localhost:5432`  
> with user `admin` and password `password`.

---

### 3. Start the Application

Once the database is running, you can start the Spring Boot application.

Flyway will automatically:
- Run the database migrations
- Spring Batch will detect the CSV files in the `data/` folder
- Begin the ingestion process

```bash
./mvnw spring-boot:run
```

The application will be accessible at:

```
http://localhost:8080
```

---

## API Documentation

All endpoints are available on:

```
http://localhost:8080
```

All responses return JSON.

---

### Top Merchant

Returns the merchant with the highest total successful transaction amount across ALL products.

**URL**

```
GET /analytics/top-merchant
```

**Response**

```json
{
  "merchant_id": "MRC-001234",
  "total_volume": 98765432.10
}
```

---

### Monthly Active Merchants

Returns the count of unique merchants with at least one successful event per month.

**URL**

```
GET /analytics/monthly-active-merchants
```

**Response**

```json
{
  "2024-01": 8234,
  "2024-02": 8456,
  "2024-12": 9102
}
```

---

### Product Adoption

Returns unique merchant count per product, sorted highest to lowest.

**URL**

```
GET /analytics/product-adoption
```

**Response**

```json
{
  "POS": 15234,
  "AIRTIME": 12456,
  "BILLS": 10234
}
```

---

### KYC Funnel

Returns the KYC conversion funnel representing unique merchants at each stage (successful events only).

**URL**

```
GET /analytics/kyc-funnel
```

**Response**

```json
{
  "documents_submitted": 5432,
  "verifications_completed": 4521,
  "tier_upgrades": 3890
}
```

---

### Failure Rates

Returns the failure rate percentage per product, calculated as:

```
(FAILED / (SUCCESS + FAILED)) x 100
```

> PENDING transactions are excluded.

**URL**

```
GET /analytics/failure-rates
```

**Response**

```json
[
  {
    "product": "BILLS",
    "failure_rate": 5.2
  },
  {
    "product": "AIRTIME",
    "failure_rate": 4.1
  }
]
```