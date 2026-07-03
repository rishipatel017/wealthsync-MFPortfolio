# Mutual Fund Portfolio Platform

A production-ready Mutual Fund Portfolio Management Platform built with Spring Boot (backend) and React + TypeScript (frontend).

## 🚀 Features

- **Authentication & Authorization**: JWT-based authentication with role-based access control
- **Portfolio Management**: Track mutual fund holdings, calculate P&L in real-time
- **Fund Search**: Search and filter mutual funds by category, risk level, and returns
- **Transaction Management**: Record purchases, redemptions, SIP transactions
- **SIP Management**: Create, pause, resume, and cancel Systematic Investment Plans
- **Goal Planning**: Set financial goals and track progress
- **Watchlist**: Add funds to watchlist for monitoring
- **Offline Support**: PWA with offline capabilities (Service Workers, IndexedDB)
- **Real-time Updates**: Scheduled NAV updates and SIP processing
- **Caching**: Redis caching for improved performance
- **Responsive Design**: Works on desktop, tablet, and mobile devices

## 🛠 Tech Stack

### Backend
- **Java 21** with Spring Boot 3.2.0
- **Spring Security** with JWT authentication
- **Spring Data JPA** with Hibernate
- **MySQL 8.0** as database
- **Redis** for caching
- **Quartz Scheduler** for background jobs
- **OpenAPI/Swagger** for API documentation
- **Maven** for dependency management
- **Testcontainers** for integration testing

### Frontend
- **React 18** with TypeScript
- **Vite** as build tool
- **TailwindCSS** for styling
- **React Router** for navigation
- **TanStack Query** for data fetching
- **Zustand** for state management
- **Axios** for HTTP requests
- **Lucide React** for icons
- **Recharts** for data visualization
- **PWA** with Workbox for offline support

### DevOps
- **Docker** for containerization
- **Docker Compose** for orchestration
- **Nginx** as reverse proxy

## 📋 Prerequisites

- Java 21 or higher
- Node.js 20 or higher
- Maven 3.9 or higher
- MySQL 8.0 or higher
- Redis 7 or higher
- Docker and Docker Compose (optional)

## 🏗 Project Structure

```
Fintech Project/
├── mf-portfolio/                 # Backend Spring Boot Application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/rishi/mfportfolio/
│   │   │   │       ├── config/     # Configuration classes
│   │   │   │       ├── controller/ # REST API controllers
│   │   │   │       ├── dto/        # Data Transfer Objects
│   │   │   │       ├── entity/     # JPA Entities
│   │   │   │       ├── job/        # Quartz Jobs
│   │   │   │       ├── repository/ # JPA Repositories
│   │   │   │       ├── security/   # Security configuration
│   │   │   │       └── service/    # Business logic
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── mf-portfolio-frontend/         # Frontend React Application
│   ├── src/
│   │   ├── components/            # React components
│   │   ├── lib/                   # Utilities and API client
│   │   ├── pages/                 # Page components
│   │   ├── store/                 # State management
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── package.json
│   ├── vite.config.ts
│   └── tailwind.config.js
├── docker-compose.yml
└── README.md
```

## 🚀 Quick Start

### Using Docker Compose (Recommended)

1. Clone the repository:
```bash
git clone <repository-url>
cd Fintech Project
```

2. Start all services:
```bash
docker-compose up -d
```

3. Access the application:
- Frontend: http://localhost:5173
- Backend API: http://localhost:8080
- API Documentation: http://localhost:8080/swagger-ui.html

### Manual Setup

#### Backend Setup

1. Navigate to backend directory:
```bash
cd mf-portfolio
```

2. Configure MySQL database in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mf_portfolio
spring.datasource.username=root
spring.datasource.password=your_password
```

3. Start Redis server:
```bash
redis-server
```

4. Build and run the application:
```bash
mvn clean install
mvn spring-boot:run
```

#### Frontend Setup

1. Navigate to frontend directory:
```bash
cd mf-portfolio-frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start development server:
```bash
npm run dev
```

4. Access the application at http://localhost:5173

## 📚 API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "1234567890"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

Response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "jwt_token_here",
    "refreshToken": "refresh_token_here",
    "tokenType": "Bearer",
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "USER"
  }
}
```

### Portfolio Endpoints

#### Get User Portfolio
```http
GET /api/portfolio
Authorization: Bearer {token}
```

#### Add to Portfolio
```http
POST /api/portfolio/add
Authorization: Bearer {token}
Content-Type: application/x-www-form-urlencoded

fundId=1&units=100&nav=15.50
```

#### Redeem from Portfolio
```http
POST /api/portfolio/redeem
Authorization: Bearer {token}
Content-Type: application/x-www-form-urlencoded

fundId=1&units=50
```

### Fund Endpoints

#### Search Funds
```http
GET /api/funds/search?keyword=hdfc&page=0&size=20
```

#### Get Fund by ID
```http
GET /api/funds/{id}
```

#### Get Funds by Category
```http
GET /api/funds/category/{category}?page=0&size=20
```

### Transaction Endpoints

#### Get User Transactions
```http
GET /api/transactions
Authorization: Bearer {token}
```

#### Create Transaction
```http
POST /api/transactions
Authorization: Bearer {token}
Content-Type: application/x-www-form-urlencoded

fundId=1&transactionType=PURCHASE&transactionDate=2024-01-01&units=100&nav=15.50
```

### SIP Endpoints

#### Get User SIPs
```http
GET /api/sips
Authorization: Bearer {token}
```

#### Create SIP
```http
POST /api/sips
Authorization: Bearer {token}
Content-Type: application/x-www-form-urlencoded

fundId=1&name=My SIP&amount=5000&frequency=MONTHLY&startDate=2024-01-01
```

#### Pause SIP
```http
POST /api/sips/{id}/pause
Authorization: Bearer {token}
```

### Goal Endpoints

#### Get User Goals
```http
GET /api/goals
Authorization: Bearer {token}
```

#### Create Goal
```http
POST /api/goals
Authorization: Bearer {token}
Content-Type: application/x-www-form-urlencoded

name=Retirement&targetAmount=10000000&targetDate=2040-01-01&goalType=RETIREMENT
```

## 🔐 Security Features

- **JWT Authentication**: Stateless authentication with access and refresh tokens
- **Password Hashing**: BCrypt encryption for password storage
- **Role-Based Access Control**: Admin and user roles
- **CORS Configuration**: Configured for frontend-backend communication
- **Input Validation**: Request validation using Jakarta Validation
- **SQL Injection Prevention**: Parameterized queries with JPA
- **XSS Protection**: Output encoding in frontend

## 📊 Database Schema

### Tables
- **users**: User accounts and authentication
- **funds**: Mutual fund information
- **portfolios**: User portfolio holdings
- **transactions**: Transaction history
- **sips**: Systematic Investment Plans
- **goals**: Financial goals
- **nav_history**: Historical NAV data

### Key Relationships
- User → Portfolio (One-to-Many)
- User → Transaction (One-to-Many)
- User → SIP (One-to-Many)
- User → Goal (One-to-Many)
- Fund → Portfolio (One-to-Many)
- Fund → Transaction (One-to-Many)
- Fund → SIP (One-to-Many)
- Fund → NavHistory (One-to-Many)

## 🧪 Testing

### Backend Tests
```bash
cd mf-portfolio
mvn test
```

### Frontend Tests
```bash
cd mf-portfolio-frontend
npm test
```

## 📦 Build for Production

### Backend
```bash
cd mf-portfolio
mvn clean package -DskipTests
java -jar target/mf-portfolio-0.0.1-SNAPSHOT.jar
```

### Frontend
```bash
cd mf-portfolio-frontend
npm run build
```

## 🔄 Scheduled Jobs

### NAV Update Job
- **Schedule**: Daily at 6:00 PM
- **Purpose**: Update NAV values from MFAPI
- **Stores**: Historical NAV data

### SIP Processing Job
- **Schedule**: Daily at 9:00 AM
- **Purpose**: Process pending SIP installments
- **Creates**: Transactions and updates portfolio

## 🌐 PWA Features

- **Offline Access**: View cached data without internet
- **Background Sync**: Queue transactions when offline
- **Installable**: Add to home screen on mobile devices
- **Push Notifications**: (Future enhancement)

## 📝 Environment Variables

### Backend
- `SPRING_DATASOURCE_URL`: Database connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password
- `SPRING_DATA_REDIS_HOST`: Redis server host
- `SPRING_DATA_REDIS_PORT`: Redis server port
- `JWT_SECRET`: Secret key for JWT token generation

### Frontend
- `VITE_API_BASE_URL`: Backend API base URL

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

Copyright © 2026 Rishi. All Rights Reserved.

This project and its source code are proprietary and confidential.

No part of this repository may be copied, modified, distributed, published, sublicensed, or used in any form without the prior written permission of the author.

Unauthorized use, reproduction, or distribution of this software is strictly prohibited.

## 👥 Authors

- Rishi Patel - Initial development

## 🙏 Acknowledgments

- MFAPI for mutual fund data
- Spring Boot team for the excellent framework
- React team for the UI library
