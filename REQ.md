# Hostel Management System — Mini-Project Specification

**Student:** NIREEKSHIT SANTOSH NAYAK  
**USN:** 4AL24CS137  
**Technology Stack:** Java 25+, Spring Boot 3.5, Spring Data JPA, MySQL 8+, HTML5, Bootstrap 5, and Vanilla JavaScript (Fetch API)

## 1. Project Overview

The Hostel Management System is a full-stack web application for managing hostel resident records and fee information. It supports resident CRUD operations, resident and room search, pending-fees reports, room reports, and admission-date reports.

- **API base path:** `/api/v1/hostel-students`
- **Database:** `hostel_management`
- **Database table:** `HostelStudents`
- **Frontend location:** `src/main/resources/static/`
- **Resident fields:** `studentID`, `studentName`, `roomNumber`, `admissionDate`, `totalFees`, `feesPaid`, and `pendingFees`

Pending fees are calculated in the service layer as `totalFees - feesPaid`. Fees paid must not exceed total fees.

## 2. Architecture and Standards

- **Backend flow:** `HostelController` → `HostelService` / `HostelServiceImpl` → `HostelRepository` → MySQL `HostelStudents` table.
- **Frontend:** HTML5, Bootstrap 5, and vanilla JavaScript using the Fetch API.
- **Persistence:** Spring Data JPA backed by MySQL. Resident records must be persisted in the database and must not rely on frontend mock arrays as the final data store.
- **Validation and error handling:** Bean Validation checks request fields. The API returns clear JSON error responses for invalid requests and missing records.
- **Configuration:** Database connection settings can be supplied through environment variables.
- **HTTP conventions:** Use appropriate status codes, including `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, and `404 Not Found`.

## 3. Application Features

| Area | Requirements |
|---|---|
| Resident records | Create, list, retrieve by ID, update, and delete residents. |
| Resident details | Student ID, name, room number, admission date, total fees, fees paid, and pending fees. |
| Fee rules | Fees must be non-negative; fees paid cannot exceed total fees; pending fees are calculated by the backend. |
| Search and quick filters | Search displayed residents by ID, name, or room number; filter by room. |
| Reports | Pending-fees/defaulters report, room-occupants report, and admissions within a date range. |
| Interface | Responsive dashboard, resident form, data table, edit/delete actions, and report controls. |

## 4. Backend Design

### Layer 4: Database Layer

The `database/schema.sql` script creates the `hostel_management` database and the `HostelStudents` table.

| Column | SQL Type | Constraints |
|---|---|---|
| `StudentID` | `INT` | Primary key, auto-increment |
| `StudentName` | `VARCHAR(100)` | Not null |
| `RoomNumber` | `VARCHAR(10)` | Not null |
| `AdmissionDate` | `DATE` | Not null |
| `TotalFees` | `DECIMAL(10,2)` | Not null, non-negative |
| `FeesPaid` | `DECIMAL(10,2)` | Not null, non-negative |
| `PendingFees` | `DECIMAL(10,2)` | Not null, non-negative |

The JPA entity maps to `HostelStudents`. The SQL schema includes check constraints for non-negative fee values. The service layer also enforces fee rules.

### Layer 3: Persistence Layer

- **Entity:** `HostelStudent`, mapped to `HostelStudents`, with an auto-generated `studentID`.
- **Repository:** `HostelRepository extends JpaRepository<HostelStudent, Integer>`.
- **Repository query methods:**
  - `findByPendingFeesGreaterThan(BigDecimal amount)`
  - `findByRoomNumber(String roomNumber)`
  - `findByAdmissionDateBetween(LocalDate start, LocalDate end)`

### Layer 2: Business Logic Layer

`HostelService` and `HostelServiceImpl` provide CRUD operations, reports, data conversion, validation, and fee calculations.

- Student name is required and limited to 100 characters.
- Room number is required, limited to 10 characters, and accepts letters, digits, `/`, and `-`.
- Admission date is required and cannot be in the future.
- Total fees and fees paid are required and must be non-negative.
- Fees paid cannot exceed total fees.
- Room numbers are trimmed and stored in uppercase.
- Pending fees are calculated as `totalFees - feesPaid`.
- Admission-date reports require the start date to be on or before the end date.

### Layer 1: REST API Layer

| Operation | HTTP Method | Path | Input | Response |
|---|---|---|---|---|
| Create resident | `POST` | `/api/v1/hostel-students` | Resident JSON | `201 Created` with resident JSON |
| List residents | `GET` | `/api/v1/hostel-students` | None | `200 OK` with resident list |
| Get resident by ID | `GET` | `/api/v1/hostel-students/{id}` | Path variable `id` | `200 OK` with resident JSON; `404 Not Found` if missing |
| Update resident | `PUT` | `/api/v1/hostel-students/{id}` | Path variable `id`, resident JSON | `200 OK` with resident JSON; `404 Not Found` if missing |
| Delete resident | `DELETE` | `/api/v1/hostel-students/{id}` | Path variable `id` | `204 No Content`; `404 Not Found` if missing |
| Pending-fees report | `GET` | `/api/v1/hostel-students/reports/pending-fees` | None | `200 OK` with residents who have outstanding fees |
| Room report | `GET` | `/api/v1/hostel-students/reports/room?roomNo=A-101` | Query parameter `roomNo` | `200 OK` with residents in the specified room |
| Admissions report | `GET` | `/api/v1/hostel-students/reports/admissions?start=2026-01-01&end=2026-12-31` | ISO dates `start` and `end` | `200 OK` with residents admitted in the specified date range |

Invalid input returns `400 Bad Request` with a JSON error response.

## 5. Frontend Design

Frontend files are located under `src/main/resources/static/`:

- `index.html` — dashboard, resident form, table, and report controls.
- `css/style.css` — responsive application styling.
- `js/app.js` — API requests, form handling, search/filter behavior, and report logic.

The resident form accepts:

- `studentName` — required text.
- `roomNumber` — required room number.
- `admissionDate` — required date.
- `totalFees` and `feesPaid` — required, non-negative decimal amounts.

The resident table displays ID, name, room, admission date, total fees, fees paid, pending fees, and edit/delete actions. Deletion requires confirmation. The report toolbar provides pending-fees, room, and admission-date reports.

## 6. Frontend–Backend Integration

- **JSON keys:** `studentID`, `studentName`, `roomNumber`, `admissionDate`, `totalFees`, `feesPaid`, and `pendingFees`.
- **Create/update:** The form sends `POST` or `PUT` JSON containing `studentName`, `roomNumber`, `admissionDate`, `totalFees`, and `feesPaid`. The database generates the ID, and the service calculates pending fees.
- **Delete:** The frontend handles the `204 No Content` response without attempting to parse an empty response body.
- **Report parameters:** Report URLs use `URLSearchParams`. The room report sends `roomNo`, and the admissions report sends `start` and `end`.
- **Show all:** Reloads the resident list from `GET /api/v1/hostel-students`.

## 7. Setup and Run

### Prerequisites

- Java 25 or newer
- Maven 3.8 or newer
- MySQL 8 or newer

### Database Setup

1. Run `database/schema.sql` in MySQL Workbench or the MySQL command-line client.
2. Configure the database connection. Default values may be set to `root` with an empty password for local development, but update them to match your MySQL credentials.
3. Environment variables can override the connection settings:
   - `DB_URL=jdbc:mysql://localhost:3306/hostel_management?createDatabaseIfNotExist=true`
   - `DB_USERNAME=your_mysql_username`
   - `DB_PASSWORD=your_mysql_password`

### Start the Application

From the project root directory, run:

```bash
mvn spring-boot:run
```

Open the application at [http://localhost:8080](http://localhost:8080). The frontend and REST API are served by the same Spring Boot application.

To build and run the executable JAR:

```bash
mvn clean package
java -jar target/hostel-management-system-1.0.0.jar
```

## 8. Tests

Run the validation and service tests:

```bash
mvn test
```

## 9. Evaluation Notes

- Capture screenshots from a live application and database/report output on the evaluation computer.
- `sample-output/` may contain illustrative report data; it must not be presented as a screenshot of live execution.
- Verify that the API and UI use the same resource paths and JSON property names.
- Test all CRUD operations, validation rules, filters, and reports before evaluation.
