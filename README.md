# Unified Notification Routing System
> Production-grade backend notification service implementing dynamic, channel-based routing and preference management for the IndiaGold Backend Engineering Internship.

---

## 📋 Project Overview

The **Unified Notification Routing System** acts as a central communication hub capable of accepting generic outbound notification payloads and intelligently dispatching them across multiple platforms (Email, SMS, Push, and In-App notifications). 

The application verifies the user's specific opt-in preference configurations before executing the dispatch. If a channel is disabled, it is cleanly skipped. If a dispatch fails on an enabled channel, the exception is caught, logged to a historical auditing table in MongoDB, and routing seamlessly continues for the other requested channels.

---

## 🏛️ Architecture & Design Patterns

The service is built following **Clean Architecture** principles and leverages the **Strategy Design Pattern** for decoupled notification dispatching.

```mermaid
classDiagram
    class NotificationController {
        -NotificationService notificationService
        +sendNotification(NotificationRequest) ResponseEntity~NotificationResponse~
    }
    
    class NotificationService {
        <<interface>>
        +sendNotification(NotificationRequest) NotificationResponse
    }
    
    class NotificationServiceImpl {
        -NotificationRouter notificationRouter
        +sendNotification(NotificationRequest) NotificationResponse
    }
    
    class NotificationRouter {
        <<interface>>
        +route(NotificationRequest) NotificationResponse
    }
    
    class NotificationRouterImpl {
        -Map~NotificationChannel, NotificationProvider~ providers
        -UserService userService
        -UserPreferenceService userPreferenceService
        -NotificationHistoryService notificationHistoryService
        +route(NotificationRequest) NotificationResponse
    }
    
    class NotificationProvider {
        <<interface>>
        +send(User, NotificationRequest) void
        +getChannel() NotificationChannel
    }
    
    class EmailNotificationProvider {
        +send(User, NotificationRequest) void
        +getChannel() NotificationChannel
    }
    
    class SmsNotificationProvider {
        +send(User, NotificationRequest) void
        +getChannel() NotificationChannel
    }
    
    class PushNotificationProvider {
        +send(User, NotificationRequest) void
        +getChannel() NotificationChannel
    }
    
    class InAppNotificationProvider {
        +send(User, NotificationRequest) void
        +getChannel() NotificationChannel
    }
    
    NotificationController --> NotificationService
    NotificationService <|.. NotificationServiceImpl
    NotificationServiceImpl --> NotificationRouter
    NotificationRouter <|.. NotificationRouterImpl
    NotificationRouterImpl --> NotificationProvider : "uses strategy"
    
    NotificationProvider <|.. EmailNotificationProvider
    NotificationProvider <|.. SmsNotificationProvider
    NotificationProvider <|.. PushNotificationProvider
    NotificationProvider <|.. InAppNotificationProvider
```

### Request Execution Flow
The system processes outbound notifications along a decoupled logical pipeline:

```mermaid
graph TD
    Client[Client] -->|POST /api/notifications| Controller[NotificationController]
    Controller -->|Validate & Delegate| Service[NotificationService]
    Service -->|Route Request| Router[NotificationRouter]
    Router -->|Fetch User & Preferences| DB[(MongoDB)]
    Router -->|For Each Channel: Check Opt-in| PreferenceValidation{Preference Validation}
    PreferenceValidation -->|Enabled| Provider[Notification Providers Strategy]
    PreferenceValidation -->|Disabled| Skip[Log Skip & Save History]
    Provider -->|Success| Success[Log Success & Save History]
    Provider -->|Failure / Exception| Failure[Log Failure & Save History]
    Success --> HistoryRepo[(Notification History Repository)]
    Failure --> HistoryRepo
    Skip --> HistoryRepo
```

Each component operates with a clean segregation of concerns:
1. **Client**: Initiates a JSON POST payload containing the User ID, title, body, and desired target channels.
2. **Notification Controller**: Intercepts requests, enforces bean validation constraints, and handles validation errors globally.
3. **Notification Service**: Serves as the service layer coordinator, delegating tasks to the router.
4. **Notification Router**: Verifies user existence, queries preference configurations, and iterates through target channels.
5. **Preference Validation**: Evaluates if the recipient has opted into the requested delivery channel.
6. **Notification Providers**: Resolves strategy implementations dynamically to trigger dispatch simulations (Email, SMS, Push, or In-App).
7. **Notification History Repository**: Persists the final outcome status (`SUCCESS`, `FAILED` with failure details, or `SKIPPED`) to MongoDB.

### Strategy Pattern for Providers
Each notification channel (e.g., `EMAIL`, `SMS`) maps directly to an implementation of the `NotificationProvider` interface. The `NotificationRouterImpl` dynamically discovers all provider beans and forms an injection map during startup. This design allows new notification channels (e.g., WhatsApp, Slack) to be added simply by implementing a new `NotificationProvider` class without editing the router logic (complying with the Open-Closed Principle).

### Fault Tolerance & Isolation
The routing loop processes channels sequentially:
* An exception thrown by one provider (e.g., an SMTP timeout) will **not** halt routing for the remaining channels.
* Individual failures are registered, logged in MongoDB as `FAILED` with details on the failure reason, and reported in the API response.

---

## 🛠️ Technology Stack
* **Java 21**
* **Spring Boot 3.5.x**
* **Spring Data MongoDB**
* **Jakarta Bean Validation**
* **Lombok**
* **JUnit 5 & Mockito** (Unit & Controller Testing)
* **Docker & Docker Compose**

---

## 📂 Folder Structure

The project has been refactored to align with a strict Clean Architecture layout:

```text
src/main/java/com/developerprashant/notificationrouter
├── config/
│   └── DatabaseSeeder.java            # Seeds mock data on startup
├── controller/
│   └── NotificationController.java    # REST API endpoints
├── dto/
│   ├── NotificationRequest.java       # Input payload constraints validation
│   └── NotificationResponse.java      # Output routing statistics DTO
├── entity/
│   ├── NotificationChannel.java       # EMAIL, SMS, PUSH, IN_APP
│   ├── NotificationStatus.java        # SUCCESS, FAILED, SKIPPED
│   ├── NotificationHistory.java       # Document mapping delivery history logs
│   ├── User.java                      # Document mapping user profiles
│   └── UserPreference.java            # Document mapping user preferences
├── exception/
│   ├── GlobalExceptionHandler.java    # Central REST response mapping
│   └── UserNotFoundException.java     # Thrown when userId is missing
├── mapper/
│   └── NotificationMapper.java        # Mapping helper methods
├── notification/
│   ├── provider/
│   │   ├── NotificationProvider.java  # Strategy pattern interface
│   │   ├── EmailNotificationProvider.java
│   │   ├── SmsNotificationProvider.java
│   │   ├── PushNotificationProvider.java
│   │   └── InAppNotificationProvider.java
│   └── router/
│       ├── NotificationRouter.java    # Routing interface
│       └── NotificationRouterImpl.java# Preference validation and strategy router
├── repository/
│   ├── UserRepository.java
│   ├── UserPreferenceRepository.java
│   └── NotificationHistoryRepository.java
├── service/
│   ├── UserService.java
│   ├── UserPreferenceService.java
│   ├── NotificationHistoryService.java
│   ├── NotificationService.java
│   └── impl/ (Contains all implementation classes)
└── util/
    └── NotificationConstants.java
```

---

## 💾 Database Schema (ER Diagram)

The MongoDB schema maps three primary collections: `users`, `user_preferences`, and `notification_histories`.

```mermaid
erDiagram
    users ||--o| user_preferences : "defines preferences for"
    users ||--o{ notification_histories : "receives"
    
    users {
        string id PK
        string name
        string email
        string phoneNumber
        string deviceToken
    }
    
    user_preferences {
        string id PK
        string userId FK
        boolean emailEnabled
        boolean smsEnabled
        boolean pushEnabled
        boolean inAppEnabled
    }
    
    notification_histories {
        string id PK
        string userId FK
        string title
        string body
        string channel
        string status
        string failureReason
        timestamp timestamp
    }
```

---

## 🚀 Seed Data (Automatic Startup)

For ease of testing, the system automatically clears collections and seeds the following three user profiles on application startup (defined in `DatabaseSeeder.java`):

1. **User 1 (`id: "1"`)**:
   * Email, Push, and In-App enabled; **SMS is disabled**.
2. **User 2 (`id: "2"`)**:
   * **All channels enabled** (Email, SMS, Push, In-App).
3. **User 3 (`id: "3"`)**:
   * **Only Email enabled**; SMS, Push, and In-App disabled.

---

## 📡 REST API Documentation

### Send Notification
* **Endpoint:** `POST /api/notifications`
* **Content-Type:** `application/json`

#### Validation Rules
* `userId`: Required (Cannot be blank)
* `title`: Required (Cannot be blank)
* `body`: Required (Cannot be blank)
* `channels`: Required (Cannot be empty; must specify at least one of `EMAIL`, `SMS`, `PUSH`, `IN_APP`)

#### Example Request
```json
{
  "userId": "1",
  "title": "Order Shipped",
  "body": "Your order is ready",
  "channels": [
    "EMAIL",
    "SMS"
  ]
}
```

#### Example Responses

##### Success (HTTP 200 OK)
```json
{
  "message": "Notification routing process completed. Successful: [EMAIL], Failed: [], Skipped: [SMS]",
  "successfulChannels": [
    "EMAIL"
  ],
  "failedChannels": [],
  "skippedChannels": [
    "SMS"
  ],
  "timestamp": "2026-07-07T17:20:00"
}
```

##### Validation Error (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation constraints were violated",
  "fieldErrors": {
    "userId": "User ID is required",
    "title": "Message title is required",
    "body": "Message body is required",
    "channels": "At least one target notification channel must be specified"
  },
  "timestamp": "2026-07-07T17:21:00"
}
```

##### User Not Found (HTTP 404 Not Found)
```json
{
  "status": 404,
  "error": "User Not Found",
  "message": "User not found with ID: 999",
  "timestamp": "2026-07-07T17:22:00"
}
```

---

## 🧪 cURL Command Examples

### 1. User 1: Partial Opt-In (SMS is Disabled)
User 1 has opted out of SMS. When requesting all four channels, SMS will be skipped and logged as `SKIPPED`, while the other three channels complete successfully.

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "1",
    "title": "Deal Alert!",
    "body": "Get 20% off gold coins today.",
    "channels": ["EMAIL", "SMS", "PUSH", "IN_APP"]
  }'
```

#### Expected JSON Response
```json
{
  "message": "Notification routing process completed. Successful: [EMAIL, PUSH, IN_APP], Failed: [], Skipped: [SMS]",
  "successfulChannels": ["EMAIL", "PUSH", "IN_APP"],
  "failedChannels": [],
  "skippedChannels": ["SMS"],
  "timestamp": "2026-07-07T16:45:00"
}
```

---

### 2. User 2: Full Opt-In (All Channels Pass)
User 2 has all channels enabled. All requested channels will complete successfully.

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "2",
    "title": "Welcome Pack",
    "body": "Thank you for registering at IndiaGold.",
    "channels": ["EMAIL", "SMS", "PUSH", "IN_APP"]
  }'
```

#### Expected JSON Response
```json
{
  "message": "Notification routing process completed. Successful: [EMAIL, SMS, PUSH, IN_APP], Failed: [], Skipped: []",
  "successfulChannels": ["EMAIL", "SMS", "PUSH", "IN_APP"],
  "failedChannels": [],
  "skippedChannels": [],
  "timestamp": "2026-07-07T16:46:00"
}
```

---

### 3. Error Case: Input Validation Failure (HTTP 400)
Submitting an empty request body or missing fields returns structured field errors.

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "",
    "title": "",
    "body": "",
    "channels": []
  }'
```

#### Expected JSON Response
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation constraints were violated",
  "fieldErrors": {
    "userId": "User ID is required",
    "title": "Message title is required",
    "body": "Message body is required",
    "channels": "At least one target notification channel must be specified"
  },
  "timestamp": "2026-07-07T16:47:00"
}
```

---

### 4. Error Case: User Not Found (HTTP 404)
Providing a user ID that does not exist in the database.

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "999",
    "title": "Alert",
    "body": "Body text",
    "channels": ["EMAIL"]
  }'
```

#### Expected JSON Response
```json
{
  "status": 404,
  "error": "User Not Found",
  "message": "User not found with ID: 999",
  "timestamp": "2026-07-07T16:48:00"
}
```

---

## 🏃 How to Build and Run

### Prerequisites
* Java 21 JDK
* Maven 3.x
* MongoDB (running on `localhost:27017`) **OR** Docker

---

### Run with Docker Compose (Recommended)
This runs both MongoDB and the application inside Docker containers. The application connects automatically over the internal Docker network.

1. Ensure Docker is running.
2. In the root directory, execute:
   ```bash
   docker-compose up --build
   ```
3. The server will start and bind to `http://localhost:8080`.

---

### Run Locally (Manual Setup)

1. Start a local MongoDB instance. If you have Docker installed, you can spin up MongoDB with:
   ```bash
   docker run -d -p 27017:27017 --name local-mongo mongo:latest
   ```
2. Run the application using Maven:
   ```bash
   mvn spring-boot:run
   ```
   *(Alternatively, you can build and run the jar package directly)*:
   ```bash
   ./mvnw clean package
   java -jar target/notification-router-0.0.1-SNAPSHOT.jar
   ```

---

## 🧪 Unit and Integration Testing

Comprehensive test coverage has been implemented using **JUnit 5** and **Mockito** to verify preference rules, strategy selection, exception mappings, and input validations.

### Run Tests
```bash
mvn test
```
*(Or use `./mvnw test` if maven is not installed globally)*

### Test Suite Coverage

* **`NotificationControllerTest`**: Focuses on the API entry layer and exception response serialization. It tests:
  - Successful API requests return HTTP 200 OK.
  - Empty or invalid input fields trigger bean validation errors and return HTTP 400 Bad Request.
  - Requests for missing user IDs trigger `UserNotFoundException` and map to HTTP 404 Not Found.
* **`NotificationRouterImplTest`**: Focuses on core notification routing rules. It tests:
  - **Successful routing**: When all requested channels are enabled in the user's preference record, all strategy providers are invoked once and success history is saved.
  - **User preference skipping**: When a channel is opted-out (e.g., SMS disabled), the provider is skipped and history is saved as `SKIPPED`.
  - **Provider failure handling**: When a provider throws an exception, the router logs a `FAILED` history record and continues processing other channels.
* **`NotificationServiceTest`**: Focuses on the service delegation layer. It tests:
  - Coordinate routing calls to the router.
  - **User validation**: Throws `UserNotFoundException` when lookup repository returns empty.
* **`UserPreferenceServiceTest`**: Focuses on preference configurations retrieval logic. It tests:
  - Returns database-defined user opt-in flags for existing configurations.
  - Gracefully handles missing user preference profiles.
* **`NotificationHistoryServiceTest`**: Focuses on auditing log creations. It tests:
  - Creation and saving of history logs for `SUCCESS`, `FAILED` (with reason details), and `SKIPPED` statuses.
* **Provider Tests (`EmailNotificationProviderTest`, `SmsNotificationProviderTest`, `PushNotificationProviderTest`, `InAppNotificationProviderTest`)**: Focuses on delivery simulation channels. They test:
  - Successful dispatch runs.
  - Param validation exceptions (e.g., throws `IllegalArgumentException` if email is blank).


---

## 💭 Design Decisions & Assumptions

1. **MongoDB Configuration:** Used Spring Data MongoDB configuration with environment variables. By default, it looks for MongoDB on `localhost` (port `27017`). If run via Docker, it reads environmental properties mapping host to the `mongodb` service container.
2. **Preference Fallback:** If a lookup fails to retrieve `UserPreference` for an existing user (a profile gap), the system assumes a secure fallback of enabling all notification channels instead of dropping the message.
3. **Database Seeding Baseline:** The seeder wipes the database on every start (`deleteAll()`). This provides a completely predictable and repeatable state for testing endpoints without manual cleanup commands.
4. **String IDs:** `String` was preferred over `Long` for user IDs. This allows MongoDB to easily generate string ObjectIds or handle simple custom alphanumeric string keys.

---

## 🔮 Future Improvements

1. **Async Routing Execution:** Transition the routing queue inside `NotificationRouterImpl` to run concurrently using a thread pool (`ExecutorService` or Spring `@Async`). This speeds up response times for endpoints by performing external provider requests in parallel.
2. **Channel-specific Retry Mechanisms:** Implement retry systems (using libraries like Resilience4j) so that network errors during provider delivery don't result in immediate `FAILED` markers but retry with exponential backoffs.
3. **Template Engine Integration:** Add a template engine (like Thymeleaf or Freemarker) to compose formatted, HTML-based email bodies or tailored SMS messages based on metadata keys instead of routing static raw text fields.
4. **Pagination for Audit History:** Expose an administrative GET endpoint `/api/notifications/history` with support for page indexes and filters (by user, status, or date range) for dashboard monitoring.
