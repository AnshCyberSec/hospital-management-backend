# 🏥 Hospital Management Backend API

Production-level backend REST API for a Hospital Management System built using **Spring Boot**.
This project follows **clean layered architecture**, **JWT-based security**, **DTO validation**, **pagination & sorting**, and **global exception handling** — suitable for **real-world applications and interviews**.

---

## 🚀 Features

### 🔐 Authentication & Security
- User Registration & Login
- JWT-based Authentication
- Role-based Authorization (ADMIN, DOCTOR, RECEPTIONIST)
- Stateless Security (No Sessions)
- Password Encryption using BCrypt

### 🧑‍⚕️ Doctor Module
- Create Doctor
- Update Doctor
- Delete Doctor (soft delete)
- Get Doctor by ID
- Get All Doctors (Pagination + Sorting)

### 🧑‍🦱 Patient Module
- Create Patient
- Update Patient
- Delete Patient (soft delete)
- Get Patient by ID
- Get All Patients (Pagination + Sorting)

### 📅 Appointment Module
- Book Appointment
- Prevent duplicate appointment slots
- Get Appointments by Doctor
- Get Appointments by Patient
- Pagination + Sorting
- Cancel Appointment
- Complete Appointment
- Appointment lifecycle using status enum

### ✅ Validation & Error Handling
- DTO-level validation using `@Valid`
- Custom validation messages
- Global exception handling
- Clean API error responses

---

## 🧱 Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Security (JWT)
- Spring Data JPA
- Hibernate
- MySQL
- Lombok
- Maven
- JJWT (JWT library)

---

## 📁 Project Structure
```text
com.hospital.hospital
│
├── controller
│   ├── AuthController.java
│   ├── DoctorController.java
│   ├── PatientController.java
│   └── AppointmentController.java
│
├── service
│   ├── AuthService.java
│   ├── DoctorService.java
│   ├── PatientService.java
│   ├── AppointmentService.java
│   └── impl
│       ├── AuthServiceImpl.java
│       ├── DoctorServiceImpl.java
│       ├── PatientServiceImpl.java
│       └── AppointmentServiceImpl.java
│
├── repository
│   ├── UserRepository.java
│   ├── DoctorRepository.java
│   ├── PatientRepository.java
│   └── AppointmentRepository.java
│
├── model
│   ├── User.java
│   ├── Doctor.java
│   ├── Patient.java
│   └── Appointment.java
│
├── dto
│   ├── request
│   │   ├── auth
│   │   ├── doctor
│   │   ├── patient
│   │   └── appointment
│   └── response
│       ├── auth
│       ├── doctor
│       ├── patient
│       └── appointment
│
├── mapper
│   ├── DoctorMapper.java
│   ├── PatientMapper.java
│   └── AppointmentMapper.java
│
├── exception
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── ApiErrorResponse.java
│
├── common
│   ├── enums
│   │   ├── Role.java
│   │   └── AppointmentStatus.java
│   └── constants
│       └── AppConstants.java
│
└── HospitalManagementBackendApplication.java
```
## 🔗 API Endpoints

### 🔐 Auth APIs
```text
POST /api/auth/register
POST /api/auth/login
```
### 🔐 🧑‍⚕️ Doctor APIs
```text
POST    /api/doctors
GET     /api/doctors
GET     /api/doctors/{id}
PUT     /api/doctors/{id}
DELETE  /api/doctors/{id}
```
### 🔐 🧑‍ Patients APIs
```text
POST    /api/patients
GET     /api/patients
GET     /api/patients/{id}
PUT     /api/patients/{id}
DELETE  /api/patients/{id}
```

### 🔐 📅 Appointment APIs
```text
POST /api/appointments
GET  /api/appointments/doctor/{doctorId}
GET  /api/appointments/patient/{patientId}
PUT  /api/appointments/{id}/cancel
PUT  /api/appointments/{id}/complete

```
### 🔐 🔄 Pagination & Sorting Example
```text
GET /api/doctors?page=0&size=5&sortBy=name&direction=asc
```

### 🔐 Security Usage
All APIs (except auth) require JWT token:
```text
Authorization: Bearer <JWT_TOKEN>
```

### 🛠️ How to Run
```text
git clone https://github.com/<your-username>/hospital-management-backend.git
cd hospital-management-backend
mvn spring-boot:run
```

### Application runs at:
```text
http://localhost:8080
```
🎯 Why This Project?

Real-world backend architecture

Covers most asked Spring Boot interview topics

Clean, scalable, and production-ready code

Ideal for freshers & backend developers

Strong demonstration of JWT Security & Validation
````

👨‍💻 Author Anshuman Dalabehera
