# Test Application

Spring Boot application with authentication, guessing game, and payment integration.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- SQL Server
- Redis (via Docker)
- Git

## Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd test
```

### 2. Run Redis By Docker Desktop

```bash
docker run -d --name redis -p 6379:6379 redis:latest
```

### 3. Configure Environment Variables

Add the following environment variables to your system or set them before running the application:

```bash
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
# e.g. http://localhost:3000/api/auth/google/callback
GOOGLE_REDIRECT_URI=your_google_redirect_uri

VNPAY_SECRET_KEY=your_vnpay_secret_key
# e.g. http://localhost:3000/api/payment/callback
VNPAY_RETURN_URL=your_vnpay_return_url
VNPAY_TMN_CODE=your_vnpay_tmn_code
```

These are referenced in `src/main/resources/application.yaml`:

```yaml
google:
  client-id: ${GOOGLE_CLIENT_ID}
  secret-key: ${GOOGLE_CLIENT_SECRET}
  redirect-uri: ${GOOGLE_REDIRECT_URI}

vnpay:
  secret-key: ${VNPAY_SECRET_KEY}
  return-url: ${VNPAY_RETURN_URL}
  tmn-code: ${VNPAY_TMN_CODE}
```

### 4. Setup Database

Run the SQL script to create the database schema:

```bash
# Execute the script located at: ./script.sql
```

Make sure your SQL Server is running on `localhost:1433` with the following credentials:

- **Database**: inmobi
- **Username**: sa
- **Password**: 123456

(You can modify these in `application.yaml` if needed)

### 5. Run the Backend Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 6. Run the Frontend Application

Follow the instructions in your frontend repository to start the FE application.

---

## API Endpoints

### Authentication

#### Register New User

**POST** `/register`

**Request Body:**

```json
{
  "email": "test1@gmail.com",
  "password": "123456"
}
```

**Response:**

```json
{
  "email": "test1@gmail.com"
}
```

**Example:**

```bash
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test1@gmail.com","password":"123456"}'
```

---

#### Login

**POST** `/login`

**Request Body:**

```json
{
  "email": "test1@gmail.com",
  "password": "123456"
}
```

**Response:**

```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxIiwiZXhwIjoxNzQwNTg1NjAwLCJpYXQiOjE3NDA1ODIwMDAsImVtYWlsIjoidGVzdDFAZ21haWwuY29tIn0...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxIiwiZXhwIjoxNzcyMTE4MDAwLCJpYXQiOjE3NDA1ODIwMDAsImp0aSI6ImRlZGFhNjIyLWNiNTEtNGMxNC1iMjQ1LTRhZTNhMzEzZThhZSIsImVtYWlsIjoidGVzdDFAZ21haWwuY29tIn0...",
  ....
}
```

**Note:** Save the `accessToken` from the response to use in subsequent API calls that require authentication.

**Example:**

```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test1@gmail.com","password":"123456"}'
```

**How to use the access token:**

1. Copy the `accessToken` from the response
2. Add it to the `Authorization` header as: `Bearer {accessToken}`
3. Example:

```bash
curl -X GET http://localhost:8080/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxIi..."
```

---

#### Google OAuth Login

**GET** `/login-google?code={code}`

**Note:** Requires FE to test. This endpoint handles the Google OAuth callback.

**Example:**

```
http://localhost:8080/login-google?code=your_google_auth_code
```

---

#### Refresh Token

**POST** `/refresh-token`

**Request Body:**

```json
{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIyIiwiZXhwIjoxNzcyNTYyOTk0LCJpYXQiOjE3NzE5NTgxOTQsImp0aSI6ImRlZGFhNjIyLWNiNTEtNGMxNC1iMjQ1LTRhZTNhMzEzZThhZSIsImVtYWlsIjoidGVzdDFAZ21haWwuY29tIn0.1OISGjgioVDUs84wOyKE0bq_wAaXWQvxcL14B32ucuqPqht6zv4u9kjfTan15hZM-_fM3koJy2Ta3-_GAaqIew"
}
```

**Example:**

```bash
curl -X POST http://localhost:8080/refresh-token \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"your_refresh_token_here"}'
```

---

### User

#### Get Current User Info

**GET** `/me`

**Authentication:** Required (Bearer Token)

**Example:**

```bash
curl -X GET http://localhost:8080/me \
  -H "Authorization: Bearer your_access_token_here"
```

---

### Game

#### Submit Guess Number

**POST** `/guess`

**Authentication:** Required (Bearer Token)

**Request Body:**

```json
{
  "userNumber": "5"
}
```

**Example:**

```bash
curl -X POST http://localhost:8080/guess \
  -H "Authorization: Bearer your_access_token_here" \
  -H "Content-Type: application/json" \
  -d '{"userNumber":"5"}'
```

---

#### Get Leaderboard

**GET** `/leaderboard`

**Authentication:** Required (Bearer Token)

**Example:**

```bash
curl -X GET http://localhost:8080/leaderboard \
  -H "Authorization: Bearer your_access_token_here"
```

---

### Payment

#### Buy More Turns

**POST** `/buy-turns`

**Authentication:** Required (Bearer Token)

**Note:** Returns payment URL. Requires FE to test.

**Example:**

```bash
curl -X POST http://localhost:8080/buy-turns \
  -H "Authorization: Bearer your_access_token_here"
```

---

#### Verify Payment Transaction

**GET** `/transaction`

**Authentication:** Required (Bearer Token)

**Note:** Requires FE to test.

**Example:**

```bash
curl -X GET http://localhost:8080/transaction \
  -H "Authorization: Bearer your_access_token_here"
```

#### TEST VNPay

- so the: 9704198526191432198
- chu tk: NGUYEN VAN A
- date: 07/15

**OTP**
123456

---

## Configuration

The application configuration can be found in `src/main/resources/application.yaml`:

- **Database Connection**: SQL Server configuration
- **JWT Secret**: Used for token generation and validation
- **Google OAuth**: Client ID and Secret for Google authentication
- **Redis**: Host and port for Redis connection (default: `localhost:6379`)
- **Server Port**: Default is 8080

---

## Technologies Used

- **Spring Boot** - Backend framework
- **Spring Security** - Authentication and authorization
- **JWT** - Token-based authentication
- **SQL Server** - Database
- **Redis** - Caching and session storage
- **Google OAuth 2.0** - Social login
- **VNPay** - Payment gateway
- **Maven** - Build tool

---

## License

[Add your license information here]
