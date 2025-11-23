# Banking System Simulator (Spring Boot Monolith)

This project is a Spring Boot monolithic application that simulates core banking operations via a RESTful API. It uses Spring Data MongoDB for persistence and follows a clean Controller-Service-Repository architecture.

## Technical Stack

* **Framework:** Spring Boot 3
* **Database:** MongoDB
* **Language:** Java 17
* **Build Tool:** Maven
* **APIs:** REST (Spring Web)
* **Testing:** JUnit 5 & Mockito
* **Validation:** Jakarta Bean Validation

## Architecture

The application is built using a layered architecture:

* `com.bankingsystem.controller`: Handles all incoming HTTP requests, validates input DTOs, and returns JSON responses.
* `com.bankingsystem.service`: Contains all business logic (account creation, transactions). This is the core of the application.
* `com.bankingsystem.repository`: Spring Data MongoDB interfaces for database operations.
* `com.bankingsystem.model`: Contains `@Document` entities (Account, Transaction) and DTOs (Data Transfer Objects) for API requests.
* `com.bankingsystem.exception`: Custom runtime exceptions and a `@ControllerAdvice` global exception handler for standardized error responses.
* `com.bankingsystem.config`: Configuration for enabling MongoDB transactions (`@Transactional`).

## API Endpoints

### 1. Account Management

**Create Account**
* **Method:** `POST`
* **Endpoint:** `/api/accounts`
* **Body (JSON):**
    ```json
    {
      "holderName": "John Doe"
    }
    ```
* **Success Response (201 Created):**
    ```json
    {
      "id": "674ff37dca123e48f9b2d5ab",
      "accountNumber": "JD2871",
      "holderName": "John Doe",
      "balance": 0.0,
      "status": "ACTIVE",
      "createdAt": "2025-11-07T09:30:00Z"
    }
    ```

**Get Account Details**
* **Method:** `GET`
* **Endpoint:** `/api/accounts/{accountNumber}`
* **Example:** `/api/accounts/JD2871`
* **Success Response (200 OK):** (Same as above)
* **Error Response (404 Not Found):**
    ```json
    {
      "statusCode": 404,
      "timestamp": "2025-11-07T09:31:00Z",
      "message": "Account not found with number: JD2871",
      "description": "uri=/api/accounts/JD2871"
    }
    ```

---

### 2. Transaction Operations

**Deposit Funds**
* **Method:** `PUT`
* **Endpoint:** `/api/accounts/{accountNumber}/deposit`
* **Example:** `/api/accounts/JD2871/deposit`
* **Body (JSON):**
    ```json
    {
      "amount": 500
    }
    ```
* **Success Response (200 OK):** The updated Account object.

**Withdraw Funds**
* **Method:** `PUT`
* **Endpoint:** `/api/accounts/{accountNumber}/withdraw`
* **Example:** `/api/accounts/JD2871/withdraw`
* **Body (JSON):**
    ```json
    {
      "amount": 100
    }
    ```
* **Success Response (200 OK):** The updated Account object.
* **Error Response (400 Bad Request):**
    ```json
    {
      "statusCode": 400,
      "timestamp": "2025-11-07T09:33:00Z",
      "message": "Insufficient funds. Available balance: 500.0",
      "description": "uri=/api/accounts/JD2871/withdraw"
    }
    ```

**Transfer Funds**
* **Method:** `POST`
* **Endpoint:** `/api/accounts/transfer`
* **Body (JSON):**
    ```json
    {
      "sourceAccount": "JD2871",
      "destinationAccount": "AS5678",
      "amount": 200
    }
    ```
* **Success Response (200 OK):**
    ```json
    {
      "message": "Transfer of 200.0 successful."
    }
    ```

**Get All Transactions for an Account**
* **Method:** `GET`
* **Endpoint:** `/api/accounts/{accountNumber}/transactions`
* **Example:** `/api/accounts/JD2871/transactions`
* **Success Response (200 OK):** A list of `Transaction` objects.

## How to Run

1.  **Prerequisites:**
    * Java 17+
    * Apache Maven 3.8+
    * MongoDB running locally (e.g., on `mongodb://localhost:27017`)

2.  **Clone the repository:**
    ```sh
    git clone <your-repo-url>
    cd banking-system
    ```

3.  **Build the project:**
    ```sh
    mvn clean install
    ```

4.  **Run the application:**
    ```sh
    java -jar target/banking-system-0.0.1-SNAPSHOT.jar
    ```

The application will start on `http://localhost:8080`.