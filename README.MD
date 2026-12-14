# 🏨 Hostel Management System

A web-based application designed to simplify hostel management. It helps administrators manage student details, room allocations, fee payments, and hostel records in one place.

## 🚀 Features

- Add, view, update and delete student records.
- Manage hostel room allocations.
- Track total fees, paid fees and pending fees.
- Search students by name, ID or room number.
- View room-wise student reports.
- Generate pending fee and admission reports.
- Responsive and user-friendly dashboard.

## 🛠️ Technologies Used

- **Backend:** Java 21, Spring Boot 3.5.16
- **Frontend:** HTML, CSS, JavaScript, Bootstrap 5
- **Database:** MySQL
- **ORM:** Spring Data JPA, Hibernate
- **Build Tool:** Maven
- **Deployment:** Railway

## 📂 Project Structure

```text
HOSTEL_MANAGEMENT_SYSTEM/
│
├── database/
│   └── schema.sql
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/hostel/management/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       └── exception/
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           ├── css/
│   │           └── js/
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

## 💻 Run Locally

**Prerequisites:**
- Java JDK 21
- Maven
- MySQL 8+

**Step 1: Clone the repository**

```bash
git clone https://github.com/NIREEKSHITNAYAK/HOSTEL_MANAGEMENT_SYSTEM.git
```

**Step 2: Open the project**

```bash
cd HOSTEL_MANAGEMENT_SYSTEM
```

**Step 3: Create the database**

Execute `database/schema.sql` in MySQL Workbench.

**Step 4: Configure database credentials**

Set these environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/hostel_management
DB_USERNAME=root
DB_PASSWORD=your_password
```

**Step 5: Run the application**

```bash
mvn spring-boot:run
```

**Step 6: Open in your browser**

```text
http://localhost:8080
```

## ☁️ Deployment – Railway

This project can be deployed using Railway.

1. Upload the project to GitHub.
2. Create a new project in Railway.
3. Connect your GitHub repository.
4. Add a MySQL database service.
5. Configure `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` using Railway MySQL variables.
6. Deploy the application.
7. Generate a public domain and access your application.

## 🗄️ Database

**Database Name:** `hostel_management`

**Main Table:** `HostelStudents`

Stores:
- Student ID
- Student Name
- Room Number
- Admission Date
- Total Fees
- Fees Paid
- Pending Fees

🌐 Live Demo

Deployed Application: https://hostelmanagementsystem-production-bd49821a.up.railway.app/

---------------------------------------------------------------------------------------------

Screenshot

---------------------------------------------------------------------------------------------

Dashboard :

https://github.com/NIREEKSHITHNAYAK/HOSTEL_MANAGEMENT_SYSTEM/blob/main/Dashboard.png?raw=true
----------------------------------------------------------------------------------------------

Add Secton :

https://github.com/NIREEKSHITHNAYAK/HOSTEL_MANAGEMENT_SYSTEM/blob/main/Add%20Secton.png

---------------------------------------------------------------------------------------------

Reports :

https://github.com/NIREEKSHITHNAYAK/HOSTEL_MANAGEMENT_SYSTEM/blob/main/Reports.png

---------------------------------------------------------------------------------------------

Edit :

https://github.com/NIREEKSHITHNAYAK/HOSTEL_MANAGEMENT_SYSTEM/blob/main/Edit.png

---------------------------------------------------------------------------------------------

Delete :

https://github.com/NIREEKSHITHNAYAK/HOSTEL_MANAGEMENT_SYSTEM/blob/main/Delete.png


---------------------------------------------------------------------------------------------

