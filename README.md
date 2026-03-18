# 📦 Employee Bulk Upload Service

A Spring Boot application that enables bulk uploading of employee data using CSV and Excel files, with validation, error handling, and reporting.

---

## 🚀 Overview

This project allows users to upload employee records in bulk instead of creating them manually. The system processes the uploaded file, validates each record, stores valid data in the database, and logs invalid records separately with detailed error messages.

---

## ⚙️ Features

* 📄 Upload employee data via **CSV / Excel (.xlsx)**
* ✅ Field-level validations (email, salary, required fields)
* 🚫 Duplicate email prevention
* ⚡ Asynchronous processing using `@Async`
* 📊 Error tracking with row-level details
* 📥 Download failed records as CSV
* 🪵 Logging for success and failure scenarios
* 🌐 REST API-based architecture

---

## 🏗️ Approach & Flow

### 1️⃣ File Upload

* User uploads a file via REST API (`/upload`)
* File type is validated (`.csv` or `.xlsx`)
* Invalid file types are rejected immediately

---

### 2️⃣ File Parsing

* CSV → Parsed using Apache Commons CSV
* Excel → Parsed using Apache POI

Each row is converted into a DTO (`ParsedEmployeeRecord`)

---

### 3️⃣ Validation Layer

Each record is validated for:

* Email format
* Required fields (name, email, department)
* Salary > 0
* Duplicate email check (DB level + logic)

---

### 4️⃣ Processing Logic

* ✅ Valid records → Saved in `employees` table
* ❌ Invalid records → Saved in `failed_employees` table

Each failed record includes:

* Row number
* Error message
* Original data

---

### 5️⃣ Asynchronous Execution

* File processing runs in background using `@Async`
* Improves performance for large files

---

### 6️⃣ Error Reporting

* Users can download failed records via API
* File generated dynamically as CSV

---

## 🗂️ Project Structure

```
controller → Handles API requests  
service → Business logic  
repository → Database operations  
entity → DB models  
dto → Data transfer objects  
util → File parsing & CSV generation  
exception → Custom exception handling  
config → Async configuration  
```

---

## 🛢️ Database Design

### employees

Stores valid employee records

### failed_employees

Stores invalid records with:

* row_number
* error_message
* input data

---

## 🔄 API Endpoints

### Upload File

```
POST /api/employees/upload
```

### Download Failed Records

```
GET /api/employees/failed/download
```

---

## ⚠️ Error Handling

* Global exception handler used
* Custom exceptions:

  * `InvalidFileException`
  * `FileProcessingException`

All errors return structured API responses

---

## 🧪 Sample Use Case

1. Upload CSV with 100 records
2. 80 valid → stored in DB
3. 20 invalid → stored in failed table
4. Download failed CSV to review errors

---

## 🔧 Tech Stack

* Java 21
* Spring Boot
* Spring Data JPA
* MySQL
* Apache Commons CSV
* Apache POI
* Lombok

---

## 🎯 Key Highlights

* Scalable bulk processing design
* Clean separation of concerns
* Production-style error handling
* Real-world backend use case

---

## 📌 Future Enhancements

* File size validation
* Retry mechanism for failed records
* UI dashboard for uploads
* Kafka-based event processing

---

## 👨‍💻 Author

Developed as part of backend microservices practice.
