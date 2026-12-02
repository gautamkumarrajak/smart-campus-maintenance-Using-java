# Smart Campus Complaint & Maintenance Management System

A console-based campus maintenance management system developed using
Core Java, JDBC and MySQL. The application enables students to report
campus maintenance issues, maintenance staff to manage complaints,
and administrators to manage users and departments.

## Features

### Student
- User registration and login
- Submit campus maintenance complaints
- Automatic department assignment based on complaint category
- Select complaint priority
- View submitted complaints
- Track complaint status and statistics

### Maintenance Staff
- View department-specific complaints
- Update complaint status
- View complaint statistics
- Submit department change requests
- Track department request status

### Administrator
- View registered users
- Promote student accounts to maintenance staff
- Assign and modify staff departments
- Monitor all campus complaints
- View overall complaint statistics
- Approve or reject department change requests

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Application development |
| JDBC | Database connectivity |
| MySQL 8 | Database management |
| Maven | Build and dependency management |
| PBKDF2-HMAC-SHA256 | Password hashing |

## Complaint Categories

| Category | Assigned Department |
|----------|---------------------|
| Electrical | Electrical Maintenance |
| Computer & IT | IT Support |
| Network & Internet | Network Support |
| Plumbing | Plumbing Maintenance |
| Furniture | General Maintenance |
| Classroom Equipment | Technical Support |
| Other | General Maintenance |

## Complaint Workflow

1. A student registers and logs into the system.
2. The student submits a maintenance complaint.
3. The system automatically assigns the appropriate department.
4. Maintenance staff view complaints assigned to their department.
5. Staff update the complaint status.
6. The student tracks the complaint until resolution.

### Complaint Status

OPEN → IN_PROGRESS → RESOLVED

### Priority Levels

- LOW
- MEDIUM
- HIGH
- CRITICAL

## System Architecture

The application separates user interaction, business logic,
database operations and database connectivity.

```text
Main
  |
ConsoleUI
  |
CampusService
  |
Store (DAO)
  |
Database
  |
MySQL
```

| Component | Responsibility |
|-----------|----------------|
| Main | Application entry point |
| ConsoleUI | Console-based user interaction |
| CampusService | Business logic and role validation |
| Store | Database query execution |
| User | User data representation |
| Database | JDBC connection management |
| Passwords | Password hashing and verification |

## Database Design

The application uses three relational database tables.

| Table | Description |
|-------|-------------|
| users | Stores user accounts and roles |
| tickets | Stores maintenance complaints |
| department_requests | Stores staff department change requests |

### Relationships

- One user can submit multiple complaints.
- One staff member can submit multiple department change requests.
- Foreign keys maintain referential integrity.

## Security Features

- Salted PBKDF2-HMAC-SHA256 password hashing
- Role-based access control
- Parameterized SQL queries using PreparedStatement
- Input validation
- Department-specific complaint access
- Environment variables for database credentials
- Transaction-based department request approval
- Automatic resource management using try-with-resources

## Prerequisites

- JDK 17 or later
- Apache Maven
- MySQL Server 8
- MySQL Workbench (optional)
- VS Code or another Java IDE

## Installation and Setup

### 1. Verify Java and Maven

```powershell
java -version
mvn -version
```

### 2. Configure the Database

Open `schema.sql` in MySQL Workbench and execute the complete script.

The following database will be created:

```text
smart_campus_java
```

### 3. Configure Environment Variables

Open PowerShell in the project root directory.

```powershell
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = 'your_mysql_password'
```

The default database URL is:

```text
jdbc:mysql://localhost:3306/smart_campus_java
```

The database URL can optionally be overridden:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/smart_campus_java'
```

Never commit actual database credentials to GitHub.

### 4. Compile the Application

```powershell
mvn clean compile
```

Maven requires internet access during the first build to
download the required dependencies.

### 5. Initialize the Administrator

```powershell
mvn exec:java '-Dexec.args=--init-admin'
```

Create the initial administrator account interactively.
This operation should be performed only once.

### 6. Run the Application

```powershell
mvn exec:java
```

## Running from an IDE

1. Open the project folder.
2. Import the Maven configuration from `pom.xml`.
3. Configure the required database environment variables.
4. Run `campus.Main` with `--init-admin` once.
5. Run `campus.Main` without arguments for normal execution.

Password input may be visible when a Java console is unavailable.

## Manual Testing Checklist

### Authentication
- [ ] Initial administrator creation
- [ ] Prevention of repeated administrator initialization
- [ ] Student registration
- [ ] Duplicate email validation
- [ ] Password length validation
- [ ] Invalid credential rejection
- [ ] Successful login

### Complaint Management
- [ ] Complaint registration
- [ ] Automatic department assignment
- [ ] Default OPEN status
- [ ] Complaint priority selection
- [ ] Student-specific complaint visibility
- [ ] Department-specific staff access
- [ ] Unauthorized complaint update rejection
- [ ] Complaint status updates
- [ ] Complaint statistics

### Administration
- [ ] Student-to-staff promotion
- [ ] Staff department assignment
- [ ] Department change request submission
- [ ] Department request approval
- [ ] Department request rejection
- [ ] Direct staff department modification

### Database
- [ ] Data persistence after application restart
- [ ] Updated department visibility
- [ ] Updated complaint statistics

## Current Limitations

- Console-based educational application.
- Designed for local execution.
- No individual staff assignment for complaints.
- No email or SMS notifications.
- No automated complaint escalation.
- No IoT integration or audit logging.
- Department mapping is predefined in Java.
- Concurrent administrative operations are not fully hardened.
- Statistics display existing complaint statuses; absent statuses
  represent zero complaints.
- Users with direct database access can bypass application-level
  permissions.

Administrator initialization is a trusted local setup operation
and should not be executed concurrently.

## Future Enhancements

- Graphical user interface
- Individual staff assignment
- Email notifications
- Complaint escalation mechanism
- Maintenance history and audit logging
- Configurable maintenance departments

## Project Status

Core Java console implementation.

Java compilation and standalone password and category-routing
smoke tests were reported during initial development.
Full MySQL integration and Maven execution require local verification.

## Project Scope

This repository contains the Core Java console edition of the
Smart Campus Complaint & Maintenance Management System.
It is separate from the Spring Boot web-based implementation.
