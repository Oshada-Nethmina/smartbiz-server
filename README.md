# SmartBiz Backend

SmartBiz Backend is the REST API service for the **SmartBiz: AI-Powered Business Management Suite for SMEs**.
It provides secure APIs for managing businesses, users, products, sales, expenses, AI requests, and subscriptions.

---

## 🚀 Tech Stack

* Java 17
* Spring Boot
* Spring Data JPA
* MySQL
* Spring Security
* JWT Authentication
* Lombok
* OpenAI API Integration
* Maven

---

## 🏗️ Architecture

The backend follows a layered architecture:

Controller → Service → Repository → Entity → Database

It ensures:

* Separation of concerns
* Maintainability
* Scalability
* Clean code structure

---

## 📁 Project Structure

```
com.smartbiz.smartbiz_backend
│
├── config          # Security, CORS and startup data
├── constants       # Shared constants
├── controller      # REST API controllers
├── dto
│   ├── request     # Request bodies with validation rules
│   └── response    # Response bodies
├── entity          # Database entities
├── enums           # Roles, payment methods, statuses, periods
├── exception       # Custom exceptions and the global handler
├── mapper          # Entity ↔ DTO conversion
├── repository      # JPA repositories
├── security        # JWT filter, token helper, access checks
├── service         # Service interfaces
│   └── impl        # Service implementations
├── util            # Helper classes
└── SmartbizBackendApplication.java
```

---

## 🔐 Authentication

The system uses **JWT-based authentication**.

### Flow:

1. User registers or logs in
2. Server generates JWT token
3. Client sends token in Authorization header
4. Backend validates token for protected APIs

Authorization Header Format:

```
Authorization: Bearer <your_token>
```

---

## 🗄️ Database Design

The backend supports a multi-tenant architecture.

Main Entities:

* Business
* User
* Product
* Customer
* Supplier
* Sales
* InvoiceItem
* Finance (expenses)
* AIRequest
* Subscription
* SubscriptionPlan
* Admin

Each Business has its own users, products, sales, and AI usage data.

---

## 🤖 AI Integration

The system integrates with OpenAI API to provide:

* Business performance insights
* Email generation
* Marketing post generation
* Invoice explanations

Every AI interaction is logged in the `AIRequest` table for:

* Usage tracking
* Billing
* Analytics

---

## 🛠️ Setup Instructions

### 1️⃣ Clone Repository

```
git clone https://github.com/Oshada-Nethmina/smartbiz-server.git
cd smartbiz-server
```

---

### 2️⃣ Configure the Application

Copy the template and fill in your own values:

```
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

| Setting | Purpose |
|---|---|
| `spring.datasource.*` | MySQL connection. The `smartbiz_db` database is created if it does not exist. |
| `app.jwt.secret` | Long random text used to sign login tokens |
| `app.openai.api-key` | OpenAI key for the AI features |
| `app.cors.allowed-origins` | Frontend addresses allowed to call the API, separated by commas |
| `app.admin.email`, `app.admin.password` | Creates the first admin at startup when no admin exists |

`application.properties` is ignored by git because it holds secrets. Never commit it.

Public sign-up only creates business owners.

---

### 3️⃣ Run Application

Using Maven:

```
./mvnw spring-boot:run
```

Or run `SmartbizBackendApplication.java` from IDE.

Server will start at:

```
http://localhost:8080
```

---

## 📡 API Base URL

```
http://localhost:8080/api/v1
```

Example endpoints:

* POST /api/v1/auth/login
* POST /api/v1/product/save
* GET /api/v1/product/getAll
* POST /api/v1/sales/save
* POST /api/v1/ai/insight

Successful responses with a body use this format:

```
{ "success": true, "message": null, "data": { } }
```

---

## 🧪 Testing APIs

Use:

* Postman
* Thunder Client
* Swagger (if enabled)

---

## 🌍 Deployment

The backend is designed to be deployed on:

* AWS EC2
* Docker containers
* Any cloud VM

---

## 👨‍💻 Authors

SmartBiz Development Team
AFSD Intake – Final Project

---

## 📄 License

This project is developed for academic purposes.
