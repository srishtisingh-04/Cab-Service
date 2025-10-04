# 🚗 Cab Booking System

A comprehensive Spring Boot application for managing cab bookings with real-time driver tracking, payment processing, and user management.

## 🌟 Features

- **User Management**: Registration, authentication, and profile management
- **Driver Management**: Driver registration, availability tracking, and location updates
- **Ride Booking**: Real-time ride requests, driver assignment, and ride tracking
- **Payment Processing**: Multiple payment methods (Cash, Card, UPI, Wallet)
- **Security**: JWT-based authentication and authorization
- **Database**: H2 in-memory database with automatic schema creation
- **API Documentation**: RESTful APIs with comprehensive endpoints

## 🛠️ Technology Stack

- **Backend**: Spring Boot 3.1.1
- **Database**: H2 Database (In-Memory)
- **Security**: Spring Security with JWT
- **ORM**: Spring Data JPA with Hibernate
- **Build Tool**: Maven
- **Java Version**: 17+

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- IntelliJ IDEA (recommended) or any Java IDE
- Git

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/cab-booking-system.git
cd cab-booking-system
```

### 2. Run the Application

#### Option A: Using Maven
```bash
mvn clean compile
mvn spring-boot:run
```

#### Option B: Using IntelliJ IDEA
1. Open the project in IntelliJ IDEA
2. Wait for Maven dependencies to download
3. Run `CabBookingApplication.java` as a Java application

#### Option C: Using Environment Variables (Recommended)
```bash
# Windows PowerShell
$env:SERVER_PORT="8081"
$env:DB_URL="jdbc:h2:mem:cabbooking;DB_CLOSE_ON_EXIT=FALSE"
$env:DB_USERNAME="admin"
$env:DB_PASSWORD="secret123"
$env:JWT_SECRET="myCustomSecretKey123456789012345678901234567890"
mvn spring-boot:run

# Linux/Mac
export SERVER_PORT=8081
export DB_URL="jdbc:h2:mem:cabbooking;DB_CLOSE_ON_EXIT=FALSE"
export DB_USERNAME="admin"
export DB_PASSWORD="secret123"
export JWT_SECRET="myCustomSecretKey123456789012345678901234567890"
mvn spring-boot:run
```

### 3. Access the Application
- **Application**: http://localhost:8081/api
- **H2 Console**: http://localhost:8081/api/h2-console
  - JDBC URL: `jdbc:h2:mem:cabbooking`
  - Username: `admin`
  - Password: `secret123`

## 🔧 Configuration

The application uses environment variables for dynamic configuration. All settings can be customized without modifying code:

### Server Configuration
```bash
SERVER_PORT=8081                    # Server port (default: 8080)
CONTEXT_PATH=/api                   # Context path (default: /api)
```

### Database Configuration
```bash
DB_URL=jdbc:h2:mem:cabbooking      # Database URL
DB_DRIVER=org.h2.Driver             # Database driver
DB_USERNAME=admin                   # Database username
DB_PASSWORD=secret123               # Database password
DB_NAME=cabbooking                  # Database name
```

### H2 Console Configuration
```bash
H2_CONSOLE_ENABLED=true             # Enable H2 console
H2_CONSOLE_PATH=/h2-console         # H2 console path
```

### JWT Configuration
```bash
JWT_SECRET=myCustomSecretKey...     # JWT secret key
JWT_EXPIRATION=86400000             # JWT expiration (24 hours)
```

### CORS Configuration
```bash
CORS_ORIGINS=*                      # Allowed origins
CORS_METHODS=GET,POST,PUT,DELETE    # Allowed methods
CORS_HEADERS=*                      # Allowed headers
```

## 📚 API Endpoints

### User Management
- `POST /api/users/register` - Register new user
- `POST /api/users/login` - User login
- `GET /api/users/profile` - Get user profile
- `PUT /api/users/profile` - Update user profile

### Driver Management
- `POST /api/drivers/register` - Register new driver
- `GET /api/drivers/available` - Get available drivers
- `PUT /api/drivers/location` - Update driver location
- `PUT /api/drivers/status` - Update driver status

### Ride Management
- `POST /api/rides/request` - Request a ride
- `PUT /api/rides/{id}/accept` - Accept ride (driver)
- `PUT /api/rides/{id}/start` - Start ride
- `PUT /api/rides/{id}/complete` - Complete ride
- `PUT /api/rides/{id}/cancel` - Cancel ride

### Payment Management
- `POST /api/payments/process` - Process payment
- `GET /api/payments/{id}` - Get payment details
- `PUT /api/payments/{id}/refund` - Process refund

## 🧪 Testing

### Using Postman
1. Import the provided Postman collection: `Cab_Booking_API.postman_collection.json`
2. Set up environment variables in Postman
3. Test all endpoints systematically

### Manual Testing
```bash
# Test user registration
curl -X POST http://localhost:8081/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com","password":"password123","phoneNumber":"+1234567890"}'

# Test user login
curl -X POST http://localhost:8081/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@example.com","password":"password123"}'
```

## 🗄️ Database Schema

The application automatically creates the following tables:

- **users**: User information and authentication
- **drivers**: Driver profiles and vehicle information
- **rides**: Ride requests and tracking
- **payments**: Payment processing and history

## 🔒 Security Features

- JWT-based authentication
- Password encryption
- Role-based access control
- CORS protection
- Input validation
- SQL injection prevention

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/cabbooking/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── model/          # Entity models
│   │   ├── repository/     # Data repositories
│   │   ├── security/       # Security configuration
│   │   ├── service/        # Business logic
│   │   └── CabBookingApplication.java
│   └── resources/
│       └── application.properties
├── test/                   # Test files
pom.xml                     # Maven configuration
README.md                   # This file
.gitignore                 # Git ignore rules
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- Email: your.email@example.com

## 🙏 Acknowledgments

- Spring Boot team for the amazing framework
- H2 Database for the lightweight database solution
- All contributors and testers

## 📞 Support

If you have any questions or need help, please:
- Open an issue on GitHub
- Contact: your.email@example.com

---

⭐ **Star this repository if you found it helpful!**