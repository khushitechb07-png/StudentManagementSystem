# Student Management System (SMS)

A complete, responsive, full-stack **Student Management System** built using **Java Servlets, JSP, JSTL, JDBC, MySQL, Bootstrap 5**, and **Apache Tomcat 9**.

Designed with clean **MVC + DAO architecture** and beginner-friendly, well-commented Java code—ideal for a **Second-Year Engineering Advanced Java Practical Examination**.

---

## Key Features

- **Admin Authentication & Security**
  - Admin login page with client-side and server-side validation
  - Salted **SHA-256 password hashing** (`PasswordUtil.java`) with constant-time verification
  - Session management via `HttpSession` (30-minute timeout)
  - `AuthFilter` blocks unauthorized access to all admin pages and prevents browser-back caching after logout
  - `PreparedStatement` used in every JDBC query to prevent SQL Injection
  - JSTL `<c:out>` used across all JSP pages to prevent XSS attacks
- **Live Admin Dashboard**
  - Total Students count, Total Courses count, Gender breakdown, and Current Month registrations (all fetched live from MySQL)
  - Course-wise enrollment distribution progress bars
  - Recently registered students table
  - Quick action buttons for rapid navigation
- **Student Management (Full CRUD + Search)**
  - Add new student with validation & duplicate roll number / email prevention
  - View all students in a clean responsive table
  - Live search by student **Name** or **Roll Number** + optional **Course** filter
  - Edit existing student details
  - Delete student via safe POST request + Bootstrap confirmation modal
  - View & print individual student profile (`student-details.jsp`)
- **Course Management (Full CRUD)**
  - Add, view, edit, and delete academic courses
  - Displays live enrolled student count per course
  - Protects referential integrity by preventing deletion of a course that still has enrolled students

---

## OOP & Advanced Java Concepts Demonstrated

| Concept | Where It Is Used |
| :--- | :--- |
| **Encapsulation** | Private fields with getters/setters in `BaseEntity`, `Person`, `Student`, `Course`, `Admin` |
| **Abstraction** | Abstract classes `BaseEntity`, `Person`, and generic interface `BaseDAO<T>` |
| **Inheritance** | `Student extends Person`, `Admin extends Person`, `Person extends BaseEntity`, `Course extends BaseEntity` |
| **Polymorphism** | `getDisplayLabel()` and `toString()` overridden in subclasses; `BaseDAO<T>` implemented by `StudentDAO` and `CourseDAO` |
| **Exception Handling** | `try-catch` and `try-with-resources` across all DAOs, `DBConnection`, and Servlets |
| **MVC Architecture** | Models (`model/`), Views (`webapp/*.jsp`), Controllers (`controller/`), Data Access (`dao/`) |
| **JDBC Security** | `PreparedStatement` for every query and `db.properties` externalized DB config |
| **Session & Filter** | `HttpSession`, `LoginServlet`, `LogoutServlet`, and `@WebFilter` (`AuthFilter`) |

---

## Project Folder Structure

```text
StudentManagementSystem/
├── pom.xml
├── database/
│   └── studentdb.sql
├── README.md
└── src/
    └── main/
        ├── java/com/sms/
        │   ├── controller/
        │   │   ├── AuthFilter.java
        │   │   ├── CourseServlet.java
        │   │   ├── DashboardServlet.java
        │   │   ├── LoginServlet.java
        │   │   ├── LogoutServlet.java
        │   │   └── StudentServlet.java
        │   ├── dao/
        │   │   ├── AdminDAO.java
        │   │   ├── BaseDAO.java
        │   │   ├── CourseDAO.java
        │   │   └── StudentDAO.java
        │   ├── model/
        │   │   ├── Admin.java
        │   │   ├── BaseEntity.java
        │   │   ├── Course.java
        │   │   ├── Person.java
        │   │   └── Student.java
        │   └── util/
        │       ├── DBConnection.java
        │       ├── PasswordUtil.java
        │       └── ValidationUtil.java
        ├── resources/
        │   └── db.properties
        └── webapp/
            ├── css/style.css
            ├── js/app.js
            ├── images/logo.svg
            ├── WEB-INF/
            │   ├── web.xml
            │   └── includes/
            │       ├── head.jspf
            │       ├── scripts.jspf
            │       ├── sidebar.jspf
            │       └── topbar.jspf
            ├── index.jsp
            ├── login.jsp
            ├── dashboard.jsp
            ├── add-student.jsp
            ├── view-students.jsp
            ├── edit-student.jsp
            ├── student-details.jsp
            ├── courses.jsp
            ├── add-course.jsp
            └── error.jsp
```

---

## Prerequisites

- **JDK 8** or later (JDK 8, 11, 17, or 21)
- **Apache Tomcat 9** (uses `javax.servlet.*` APIs — do **not** use Tomcat 10/11)
- **MySQL 5.7+** or **MySQL 8.0+**
- **Apache Maven 3.6+** (or built-in Maven in Eclipse IDE for Enterprise Java & Web Developers)

---

## 1. Database Setup

1. Start your **MySQL Server**.
2. Open **MySQL Workbench** or the **MySQL Command Line Client**.
3. Run the provided SQL script: `database/studentdb.sql`.
   - From CLI:
     ```bash
     mysql -u root -p < database/studentdb.sql
     ```
   - Or in **MySQL Workbench**: `File` → `Open SQL Script...` → select `database/studentdb.sql` → click the ⚡ **Execute** button.
4. This automatically creates the `studentdb` database, creates the `admin`, `courses`, and `students` tables with primary/foreign keys, and inserts sample data.
5. Open `src/main/resources/db.properties` and update `db.username` and `db.password` to match your local MySQL credentials:
   ```properties
   db.driver=com.mysql.cj.jdbc.Driver
   db.url=jdbc:mysql://localhost:3306/studentdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
   db.username=root
   db.password=YOUR_MYSQL_PASSWORD
   ```

---

## 2. Default Admin Credentials (Local Testing)

- **Username:** `admin`
- **Password:** `admin123`

> **Tip:** To generate a new salted SHA-256 password hash, run `com.sms.util.PasswordUtil` as a Java Application in Eclipse (`main` method prints a ready-to-use hash for `admin123` or any password passed as a program argument).

---

## 3. How to Run in Eclipse IDE (with Apache Tomcat 9)

1. Open **Eclipse IDE for Enterprise Java and Web Developers**.
2. Click **File → Import... → Maven → Existing Maven Projects → Next**.
3. Browse to the `StudentManagementSystem` folder and click **Finish**.
4. Wait for Eclipse to download the Maven dependencies (`mysql-connector-j` and `jstl`).
5. Configure **Apache Tomcat 9** (if not added yet):
   - Open the **Servers** view (`Window → Show View → Servers`).
   - Click *No servers are available. Click this link to create a new server...*
   - Choose **Apache → Tomcat v9.0 Server → Next**.
   - Browse to your Tomcat 9 installation directory and click **Finish**.
6. Right-click the project **`StudentManagementSystem`** → **Run As → Run on Server**.
7. Select **Tomcat v9.0 Server** → **Finish**.
8. Open your browser at:
   ```text
   http://localhost:8080/StudentManagementSystem/
   ```

---

## 4. Build WAR Using Maven CLI (Optional)

```bash
cd StudentManagementSystem
mvn clean package
```

This generates `target/StudentManagementSystem.war`, which you can drop directly into `<TOMCAT_9_HOME>/webapps/` and start Tomcat.

---

## Database Schema Summary

- **`admin`**: `admin_id (PK)`, `username (UNIQUE)`, `password_hash`, `full_name`, `email (UNIQUE)`, `role`, `created_at`
- **`courses`**: `course_id (PK)`, `course_code (UNIQUE)`, `course_name`, `duration`, `description`, `created_at`
- **`students`**: `student_id (PK)`, `full_name`, `roll_number (UNIQUE)`, `email (UNIQUE)`, `phone`, `gender`, `course_id (FK -> courses.course_id)`, `address`, `registration_date`, `created_at`
