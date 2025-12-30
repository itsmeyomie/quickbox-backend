# QuickBox Backend API

Production-ready Java Spring Boot backend for QuickBox delivery service.

## Features

- ✅ RESTful API endpoints
- ✅ Contact form submissions
- ✅ Quote request management
- ✅ Package tracking system
- ✅ CORS configuration for Angular frontend
- ✅ Input validation
- ✅ Error handling
- ✅ Database integration (H2 for dev, MySQL for production)

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (Development)
- **MySQL** (Production)
- **Maven**

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL (for production)

## Setup Instructions

### 1. Clone/Navigate to the project
```bash
cd quickbox-backend
```

### 2. Build the project
```bash
mvn clean install
```

### 3. Run the application
```bash
mvn spring-boot:run
```

Or use your IDE to run `QuickBoxApplication.java`

The API will be available at: `http://localhost:8080`

## API Endpoints

### Contact API
- `POST /api/contacts` - Submit contact form
- `GET /api/contacts` - Get all contacts
- `GET /api/contacts/unread` - Get unread contacts
- `GET /api/contacts/{id}` - Get contact by ID
- `PUT /api/contacts/{id}/read` - Mark contact as read
- `DELETE /api/contacts/{id}` - Delete contact

### Quote Request API
- `POST /api/quotes` - Submit quote request
- `GET /api/quotes` - Get all quote requests
- `GET /api/quotes/status/{status}` - Get quotes by status (PENDING, PROCESSING, QUOTED, ACCEPTED, REJECTED)
- `GET /api/quotes/{id}` - Get quote by ID
- `PUT /api/quotes/{id}/status?status={status}` - Update quote status
- `DELETE /api/quotes/{id}` - Delete quote request

### Package Tracking API
- `POST /api/packages` - Create package
- `GET /api/packages/track/{trackingId}` - Track package by tracking ID
- `GET /api/packages` - Get all packages
- `GET /api/packages/{id}` - Get package by ID
- `PUT /api/packages/{id}/status?status={status}` - Update package status (PENDING, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, RETURNED)
- `DELETE /api/packages/{id}` - Delete package

## Database

### Development (H2)
- H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:quickboxdb`
- Username: `sa`
- Password: (empty)

### Production (MySQL)
1. Create database:
```sql
CREATE DATABASE quickboxdb;
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/quickboxdb?useSSL=false&serverTimezone=UTC
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

## Example API Requests

### Submit Contact Form
```bash
curl -X POST http://localhost:8080/api/contacts \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "phone": "+1234567890",
    "subject": "Inquiry",
    "message": "I need help with my package"
  }'
```

### Submit Quote Request
```bash
curl -X POST http://localhost:8080/api/quotes \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "email": "jane@example.com",
    "contactNumber": "+1234567890",
    "serviceType": "Express Delivery",
    "pickupLocation": "New York",
    "deliveryDestination": "Los Angeles",
    "packageWeight": "5kg"
  }'
```

### Track Package
```bash
curl http://localhost:8080/api/packages/track/QB1234567890
```

## Integration with Angular Frontend

Update your Angular service to point to the backend:

```typescript
// In your Angular service
private apiUrl = 'http://localhost:8080/api';

submitContact(contact: ContactDTO) {
  return this.http.post(`${this.apiUrl}/contacts`, contact);
}

submitQuote(quote: QuoteRequestDTO) {
  return this.http.post(`${this.apiUrl}/quotes`, quote);
}

trackPackage(trackingId: string) {
  return this.http.get(`${this.apiUrl}/packages/track/${trackingId}`);
}
```

## Production Deployment

1. **Update database configuration** in `application.properties`
2. **Configure email settings** for notifications
3. **Set CORS origins** to your production domain in `CorsConfig.java`
4. **Build JAR file**:
   ```bash
   mvn clean package
   ```
5. **Run JAR**:
   ```bash
   java -jar target/quickbox-backend-1.0.0.jar
   ```

## Project Structure

```
quickbox-backend/
├── src/
│   ├── main/
│   │   ├── java/com/quickbox/
│   │   │   ├── QuickBoxApplication.java
│   │   │   ├── controller/     # REST Controllers
│   │   │   ├── service/        # Business Logic
│   │   │   ├── repository/     # Data Access
│   │   │   ├── model/          # Entity Models
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   └── config/         # Configuration
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```

## License

Copyright © 2024 QuickBox. All rights reserved.



