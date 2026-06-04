# TrafficEye - Complete Multi-Page Dashboard System

## Project Overview

**TrafficEye** is a comprehensive traffic and crime management system built with Spring Boot 3.4.0 and Java 21. The application provides a complete multi-page dashboard for managing officers, vehicles, traffic violations, and crime reports.

---

## 🎯 Key Features

### 1. **Authentication System**
- Secure login/registration for officers
- JWT-based authentication with HS512 algorithm
- Role-based access control (Officer, Admin)
- Session persistence using localStorage

### 2. **Multi-Page Dashboard with Sidebar Navigation**
- Clean, modern responsive UI with sidebar navigation
- 6 main pages accessible via sidebar menu:
  - **Dashboard** - Overview with statistics
  - **Officers** - Manage police officers
  - **Vehicles** - Track registered vehicles
  - **Violations** - Record traffic violations
  - **Crimes** - Report and track crimes
  - **Reports** - Analytics and statistics

### 3. **Complete CRUD Operations**
- View all records in data tables
- Add new records via modal dialogs
- Edit and delete functionality
- Real-time search and filtering
- Data validation and error handling

### 4. **Dashboard Analytics**
- Real-time statistics cards showing:
  - Total officers count
  - Total vehicles count
  - Total violations count
  - Total crimes count
- Recent violations and crimes preview
- Detailed reports with summary statistics

---

## 🏗️ Technology Stack

| Layer | Technology |
|-------|-----------|
| **Runtime** | Java 21.0.8 LTS (Microsoft Build) |
| **Framework** | Spring Boot 3.4.0 |
| **Security** | Spring Security + JWT (HS512) |
| **Database** | PostgreSQL 17.5 |
| **ORM** | Hibernate 6.6.2 |
| **Server** | Apache Tomcat 10.1.33 (Embedded) |
| **Frontend** | HTML5 + CSS3 + Vanilla JavaScript (ES6+) |
| **Build Tool** | Apache Maven 3.9.11 |
| **Port** | 8081 |

---

## 📁 Project Structure

```
TrafficEye/
├── src/main/java/com/trafficeye/
│   ├── TrafficEyeApplication.java          # Main Spring Boot application
│   ├── config/
│   │   └── SecurityConfig.java             # Spring Security configuration
│   ├── controller/
│   │   ├── AuthController.java             # Login/Register endpoints
│   │   ├── OfficerController.java          # Officer management
│   │   ├── VehicleController.java          # Vehicle management
│   │   ├── ViolationController.java        # Violation management
│   │   ├── CrimeController.java            # Crime management
│   │   └── ReportsController.java          # Reports endpoints
│   ├── model/
│   │   ├── Officer.java                    # Officer entity
│   │   ├── Vehicle.java                    # Vehicle entity
│   │   ├── Violation.java                  # Violation entity
│   │   └── Criminal.java                   # Criminal entity
│   ├── repository/
│   │   ├── OfficerRepository.java          # Officer data access
│   │   ├── VehicleRepository.java          # Vehicle data access
│   │   ├── ViolationRepository.java        # Violation data access
│   │   └── CriminalRepository.java         # Criminal data access
│   ├── security/
│   │   ├── JwtUtils.java                   # JWT token generation/validation
│   │   ├── AuthEntryPointJwt.java          # Unauthorized entry point
│   │   ├── AuthTokenFilter.java            # JWT filter
│   │   ├── UserDetailsImpl.java             # User details implementation
│   │   └── UserDetailsServiceImpl.java      # User details service
│   ├── service/
│   │   ├── FileStorageService.java         # File management
│   │   └── ReportService.java              # Report generation
│   └── payload/
│       ├── request/
│       │   ├── LoginRequest.java
│       │   └── SignupRequest.java
│       └── response/
│           ├── JwtResponse.java
│           └── MessageResponse.java
│
├── src/main/resources/
│   ├── application.properties               # Application configuration
│   └── static/
│       ├── index.html                       # Main multi-page HTML
│       ├── styles.css                       # Responsive styles
│       └── script.js                        # Frontend logic
│
├── pom.xml                                  # Maven configuration
└── README.md
```

---

## 🎨 Frontend Architecture

### HTML Structure (index.html)
The single HTML file contains:
1. **Sidebar Navigation** - Fixed sidebar with menu items
2. **Top Header** - Page title and user info
3. **Auth Section** - Login/Register forms
4. **6 Page Containers** - Hidden by default, shown on navigation:
   - Dashboard Page with stat cards
   - Officers Management page
   - Vehicles Management page
   - Violations Management page
   - Crimes Management page
   - Reports & Analytics page
5. **4 Modal Dialogs** - For adding new records:
   - Add Officer Modal
   - Add Vehicle Modal
   - Add Violation Modal
   - Add Crime Modal

### CSS Features (styles.css)
- **Responsive Design**:
  - Desktop (1024px+): Full sidebar and multi-column layouts
  - Tablet (768px): Narrower sidebar, responsive tables
  - Mobile (480px): Collapsed sidebar, single-column layout
- **Modern UI**:
  - CSS Variables for theming
  - Flexbox and Grid layouts
  - Smooth animations and transitions
  - Color-coded status indicators
  - Hover effects and loading states
- **Components**:
  - Sidebar with gradient background
  - Data tables with striped rows
  - Modal dialogs with animations
  - Form inputs with focus states
  - Action buttons with color coding

### JavaScript Functions (script.js)
**Navigation & Authentication:**
- `navigateTo(page)` - Navigate to different pages
- `switchTab(tabName)` - Switch between login/register
- `handleLogin(event)` - Process login
- `handleRegister(event)` - Process registration
- `handleLogout()` - Logout user

**Dashboard:**
- `loadDashboardData()` - Load all statistics
- `displayRecentViolations(violations)` - Show recent violations
- `displayRecentCrimes(crimes)` - Show recent crimes

**Officers Management:**
- `loadOfficers()` - Fetch all officers
- `filterOfficers()` - Search officers
- `openAddOfficerModal()` - Show add officer dialog
- `handleAddOfficer(event)` - Add new officer

**Vehicles Management:**
- `loadVehicles()` - Fetch all vehicles
- `filterVehicles()` - Search vehicles
- `openAddVehicleModal()` - Show add vehicle dialog
- `handleAddVehicle(event)` - Add new vehicle

**Violations Management:**
- `loadViolations()` - Fetch all violations
- `filterViolations()` - Search violations
- `openAddViolationModal()` - Show add violation dialog
- `handleAddViolation(event)` - Add new violation

**Crimes Management:**
- `loadCrimes()` - Fetch all crimes
- `filterCrimes()` - Filter by status
- `openAddCrimeModal()` - Show add crime dialog
- `handleAddCrime(event)` - Add new crime

**Reports:**
- `loadReports()` - Load analytics and statistics

**Utilities:**
- `fetchWithAuth(url, options)` - API calls with JWT token
- `closeModal(modalId)` - Close modal dialogs

---

## 🔐 Security Configuration

### Spring Security Setup (SecurityConfig.java)
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .exceptionHandling(exception -> 
                exception.authenticationEntryPoint(unauthorizedHandler))
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/static/**").permitAll()
                .anyRequest().authenticated());
        
        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authenticationJwtTokenFilter(), 
            UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

### JWT Configuration
- **Algorithm**: HS512
- **Secret Key**: 512+ bit secure key
- **Token Validation**: On every protected API request
- **Password Encoding**: BCrypt with automatic salt generation

---

## 🔗 API Endpoints

### Authentication
- `POST /auth/login` - Officer login
- `POST /auth/register` - Register new officer

### Officers
- `GET /officers` - List all officers
- `GET /officers/{id}` - Get officer details
- `POST /officers` - Create officer
- `PUT /officers/{id}` - Update officer
- `DELETE /officers/{id}` - Delete officer

### Vehicles
- `GET /vehicles` - List all vehicles
- `GET /vehicles/{id}` - Get vehicle details
- `POST /vehicles` - Create vehicle
- `PUT /vehicles/{id}` - Update vehicle
- `DELETE /vehicles/{id}` - Delete vehicle

### Violations
- `GET /violations` - List all violations
- `GET /violations/{id}` - Get violation details
- `POST /violations` - Create violation
- `PUT /violations/{id}` - Update violation
- `DELETE /violations/{id}` - Delete violation

### Crimes
- `GET /crimes` - List all crimes
- `GET /crimes/{id}` - Get crime details
- `POST /crimes` - Create crime
- `PUT /crimes/{id}` - Update crime
- `DELETE /crimes/{id}` - Delete crime

### Reports
- `GET /reports` - Get summary reports

---

## 📊 Data Models

### Officer
```
{
  id: number,
  badgeNumber: string,
  username: string,
  rank: string,
  roles: string[],
  password: string (encrypted)
}
```

### Vehicle
```
{
  id: number,
  licensePlate: string,
  make: string,
  model: string,
  year: number,
  owner: string
}
```

### Violation
```
{
  id: number,
  vehicle: string,
  violationType: string,
  violationDate: date,
  location: string,
  officer: string,
  fineAmount: number
}
```

### Crime
```
{
  id: number,
  crimeType: string,
  crimeDate: date,
  location: string,
  suspect: string,
  status: "PENDING" | "INVESTIGATING" | "RESOLVED"
}
```

---

## 🚀 How to Run

### Prerequisites
- Java 21 JDK installed
- Maven 3.9.11 installed
- PostgreSQL 17.5 running on `localhost:5432`

### Database Setup
```sql
CREATE DATABASE trafficeye;
-- Tables are created automatically by Hibernate
```

### Configuration (application.properties)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/trafficeye
spring.datasource.username=postgres
spring.datasource.password=vishal
spring.jpa.hibernate.ddl-auto=update
server.port=8081
app.jwtSecret=TrafficEyeSecretKeyForJwtTokenGenerationShouldBeLongEnoughAndSecureForHS512AlgorithmCompliance2024SuperSecretKey
```

### Build & Run
```bash
# Build project
mvn clean package -DskipTests

# Run application
mvn spring-boot:run

# Access at http://localhost:8081
```

---

## 👤 Test Account

**After registration, use these credentials:**
- **Badge Number**: Your registered badge
- **Password**: Your registered password
- **Role**: Officer or Admin

---

## 🎓 Learning Outcomes

This project demonstrates:
1. **Spring Boot 3.4.0** - Latest Spring Boot framework
2. **Java 21** - Latest Java features (records, sealed classes, virtual threads)
3. **REST API Design** - RESTful endpoints with proper HTTP methods
4. **JWT Authentication** - Stateless security with tokens
5. **Database Design** - Entity relationships and JPA mappings
6. **Frontend SPA** - Single-page application without frameworks
7. **Responsive Design** - Mobile-first CSS approach
8. **Modern JavaScript** - ES6+ features (async/await, arrow functions, etc.)
9. **Component Architecture** - Modular frontend code

---

## 📝 Notes

- All static files are cached by browser once loaded
- JWT tokens are stored in localStorage for session persistence
- The dashboard auto-loads data when navigating to each page
- Search and filter functions work on already-loaded data
- Modal forms reset after successful submission
- Status indicators use color coding: Yellow (Pending), Blue (Investigating), Green (Resolved)

---

## 🔄 Next Steps

To enhance the system further, you can add:
1. Edit and delete API integration
2. Advanced search with date range filters
3. Export data to CSV/PDF
4. User profile management
5. Activity logging and audit trails
6. Email notifications
7. Dashboard charts and graphs
8. File uploads for documents
9. Two-factor authentication
10. API rate limiting and CORS policies

---

**Created:** December 8, 2025
**Platform:** Windows 10/11
**Java Version:** 21.0.8 LTS
**Spring Boot Version:** 3.4.0
