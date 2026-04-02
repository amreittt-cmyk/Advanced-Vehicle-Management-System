# Vehicle Management System

Java-based dealership and showroom management system built with Spring Boot, Spring Security, JPA/Hibernate, Thymeleaf, and MySQL.

## Features

- Vehicle listing and showroom catalog management
- Manual vehicle entry with rich specs, pricing, mileage, and feature data
- Garage repair workflow with inspection results and expected return date/time
- Customer creation and sales/dispatch workflow
- Printable dispatch slips with a company stamp area
- Showroom monitor display page for office screens
- BI-style reports and print-ready PDF-style report pages
- QR-assisted phone photo upload for vehicle galleries
- Role-based authentication with sample admin, manager, and staff users

## Tech Stack

- Java 17+
- Spring Boot 3
- Spring Security
- Spring Data JPA / Hibernate
- MySQL 8
- Thymeleaf
- Maven

## Database Setup

1. Install MySQL 8+.
2. Create the database:

```sql
CREATE DATABASE vehicle_management_system;
```

3. Configure credentials in [application.properties](C:/Users/amrit/OneDrive/Documents/New%20project/Vehicle%20Management%20System/src/main/resources/application.properties) or by environment variables:

```properties
DB_URL=jdbc:mysql://localhost:3306/vehicle_management_system
DB_USERNAME=root
DB_PASSWORD=your_password
```

## Running the Application

```powershell
cd "C:\Users\amrit\OneDrive\Documents\New project\Vehicle Management System"
$env:JAVA_HOME="C:\Program Files\Java\jdk-17"
$env:Path+=";C:\Maven\apache-maven-3.9.14\bin"
$env:DB_PASSWORD="root"
mvn spring-boot:run
```

Then open [http://localhost:8080/login](http://localhost:8080/login).

## Default Accounts

- `admin / Admin@123`
- `manager / Manager@123`
- `staff / Staff@123`

## Main Pages

- `/dashboard`
- `/vehicles`
- `/garage-repairs`
- `/vehicle-sales`
- `/reports`
- `/showroom-display`

## Notes

- The app is standalone and uses the `vehicle_management_system` database.
- Vehicle image uploads are stored through the upload services and can be fetched from the vehicle listing workstation.
- Dispatch slips are print-ready and include a seal/stamp area for dealership handover paperwork.
