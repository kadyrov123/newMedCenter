# Medical Center Application

A comprehensive medical center management system built with Spring Boot, Thymeleaf, and PostgreSQL.

## Features

### Admin Features
- View and manage list of doctors
- Create and edit doctor accounts
- Enable/disable doctor accounts
- View paginated patient list with search functionality (by name or PIN)
- View patient disease records
- Change own password

### Doctor Features
- View list of all patients
- Create new patient records
- View patient details and disease history
- Add new disease records
- Edit existing disease records

## Technology Stack

- **Backend**: Spring Boot 3.5.7
- **Frontend**: Thymeleaf + Bootstrap 5
- **Database**: PostgreSQL
- **Security**: Spring Security with role-based access control
- **ORM**: Spring Data JPA with Hibernate
- **Build Tool**: Maven
- **Java Version**: 21

## Prerequisites

- Java 21 or higher
- PostgreSQL 12 or higher
- Maven 3.6 or higher (or use included Maven wrapper)

## Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE newmedcenter;
```

### 2. Configure Database Connection

Update the database credentials in `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/newmedcenter
spring.datasource.username=postgres
spring.datasource.password=pass
```

### 3. Build and Run

Using Maven wrapper (recommended):

```bash
./mvnw clean install
./mvnw spring-boot:run
```

Or using system Maven:

```bash
mvn clean install
mvn spring-boot:run
```

### 4. Access the Application

Open your browser and navigate to:

```
http://localhost:8080
```

### Default Credentials

**Admin Account:**
- Username: `admin`
- Password: `admin`

**Important:** Change the default admin password after first login!

## Project Structure

```
src/main/java/kg/demo/newmedcenter/
├── config/              # Security and application configuration
│   ├── SecurityConfig.java
│   └── DataLoader.java
├── controller/          # MVC controllers
│   ├── AuthController.java
│   ├── AdminController.java
│   └── DoctorController.java
├── dto/                 # Data Transfer Objects
│   ├── UserDto.java
│   ├── PatientDto.java
│   ├── DiseaseRecordDto.java
│   └── PasswordChangeDto.java
├── entity/              # JPA entities
│   ├── User.java
│   ├── Patient.java
│   └── DiseaseRecord.java
├── repository/          # Spring Data repositories
│   ├── UserRepository.java
│   ├── PatientRepository.java
│   └── DiseaseRecordRepository.java
└── service/             # Business logic layer
    ├── UserService.java
    ├── PatientService.java
    ├── DiseaseRecordService.java
    └── CustomUserDetailsService.java

src/main/resources/
├── templates/           # Thymeleaf templates
│   ├── fragments/      # Reusable fragments
│   ├── admin/          # Admin views
│   └── doctor/         # Doctor views
└── application.properties
```

## Database Schema

### Users Table
- Stores admin and doctor accounts
- Supports role-based authentication
- Password encryption using BCrypt

### Patients Table
- Patient personal information
- Unique PIN (Personal Identification Number)
- Demographics and contact information

### Disease Records Table
- Medical visit records
- Links patients to doctors
- Stores diagnosis, symptoms, treatment, and notes
- Timestamps for audit trail

## Security Features

- BCrypt password encryption
- Role-based access control (ADMIN, DOCTOR)
- Session management
- CSRF protection
- Secure authentication with Spring Security

## API Endpoints

### Public Endpoints
- `GET /login` - Login page

### Admin Endpoints
- `GET /admin/doctors` - List all doctors
- `GET /admin/doctors/new` - Create doctor form
- `POST /admin/doctors/new` - Create doctor
- `GET /admin/doctors/edit/{id}` - Edit doctor form
- `POST /admin/doctors/edit/{id}` - Update doctor
- `POST /admin/doctors/toggle/{id}` - Enable/disable doctor
- `GET /admin/patients` - List patients (paginated, searchable)
- `GET /admin/patients/{id}/records` - View patient records
- `GET /admin/change-password` - Change password form
- `POST /admin/change-password` - Update password

### Doctor Endpoints
- `GET /doctor/patients` - List all patients
- `GET /doctor/patients/new` - Create patient form
- `POST /doctor/patients/new` - Create patient
- `GET /doctor/patients/{id}/records` - View patient records
- `GET /doctor/patients/{patientId}/records/new` - Add record form
- `POST /doctor/patients/{patientId}/records/new` - Create record
- `GET /doctor/records/{id}/edit` - Edit record form
- `POST /doctor/records/{id}/edit` - Update record

## Best Practices Implemented

- **Clean Architecture**: Separation of concerns with layers (Controller → Service → Repository)
- **DTO Pattern**: Using DTOs for form handling and validation
- **Transaction Management**: Proper use of @Transactional annotations
- **Input Validation**: Bean Validation annotations on DTOs
- **Exception Handling**: Centralized error handling
- **Security**: Password encryption and role-based access
- **Responsive Design**: Bootstrap 5 for mobile-friendly UI

## Development

### Running in Development Mode

The application includes Spring Boot DevTools for hot reloading. Simply run the application and make changes - they will be automatically reloaded.

### Building for Production

```bash
./mvnw clean package -DskipTests
java -jar target/newMedCenter-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

### Database Connection Issues
- Verify PostgreSQL is running: `sudo systemctl status postgresql`
- Check database exists: `psql -U postgres -l`
- Verify credentials in application.properties

### Port Already in Use
Change the server port in application.properties:
```properties
server.port=8081
```

### Build Errors
Clean and rebuild:
```bash
./mvnw clean install -U
```

## License

This project is for educational purposes.

## Author

Medical Center Application - 2024
