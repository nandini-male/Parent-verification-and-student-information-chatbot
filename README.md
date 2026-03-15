# Parent Portal Chatbot - WhatsApp Integration

This Spring Boot service integrates with the WhatsApp Business Cloud API.

## Features implemented

- Webhook verification using verify token (`GET /webhook`)
- Incoming message webhook endpoint (`POST /webhook`)
- Incoming payload parsing for text messages
- Outbound reply messages through Meta Graph API
- Stateful chatbot flow:
  - User: `Hi`
  - Bot: `Welcome to University Parent Portal. Please enter Student ID.`
  - Parent enters Student ID
  - System verifies Student ID and registered parent phone
  - System sends OTP and verifies OTP
  - Parent gets authenticated session menu
- Academic command support:
  - `ATTENDANCE`
  - `STATUS`
  - `PERFORMANCE`
  - `NOTIFICATIONS`
  - `FEES`
  - `CONTACTS`
  - `INSIGHTS`
  - `HELP`
  - `LOGOUT`

## Tech stack

- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT
- Maven
- WhatsApp Business Cloud API
- MySQL

## Configure environment variables

Set these before running:

- `WHATSAPP_VERIFY_TOKEN` (must match token configured in Meta App webhook)
- `WHATSAPP_ACCESS_TOKEN` (Cloud API access token)
- `WHATSAPP_PHONE_NUMBER_ID` (sender phone number id)
- `WHATSAPP_GRAPH_API_VERSION` (optional, default `v22.0`)

Database:

- `MYSQL_URL` (default: `jdbc:mysql://localhost:3306/parent_portal?...`)
- `MYSQL_USERNAME` (default: `root`)
- `MYSQL_PASSWORD` (default: `root`)

Security:

- `JWT_SECRET` (set a strong secret in production)
- `JWT_EXP_MINUTES` (default: `120`)
- `OTP_EXP_MINUTES` (default: `5`)

## Run locally

```bash
mvn spring-boot:run
```

## Seed data (for first test)

The app auto-seeds one demo student if the `students` table is empty:

- Student ID: `STU2026001`
- Parent WhatsApp number: `919876543210`

Use that phone number as sender in your WhatsApp test to pass parent phone verification.

## Public webhook URL

Meta requires a public HTTPS URL. During local development, you can use ngrok:

```bash
ngrok http 8080
```

Use the generated HTTPS URL in Meta App webhook configuration:

- Callback URL: `https://<your-ngrok-domain>/webhook`
- Verify token: same value as `WHATSAPP_VERIFY_TOKEN`

## Test webhook verification

```bash
GET /webhook?hub.mode=subscribe&hub.verify_token=<token>&hub.challenge=12345
```

Expected response body: `12345`
