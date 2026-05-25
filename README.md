# MediExplain Spring

Spring Boot + PostgreSQL rebuild of the original MediExplain project, now expanded with seeded demo content and a report-aware chatbot.

## What changed

- Replaced the Next.js app with a Spring Boot architecture
- Moved persistence to PostgreSQL with Spring Data JPA
- Added Spring Security login/logout and protected report pages
- Kept the original product flow:
  - register
  - login
  - create a medical report
  - generate an easy-to-read interpretation
  - browse report history
  - open or delete a saved report
- Added a richer server-rendered UI with Thymeleaf and custom CSS
- Added a persistent chatbot that stores conversations per user
- Added seeded dummy reports and a ready-made demo login

## Stack

- Java 17
- Spring Boot 3.3
- Spring Web
- Spring Security
- Spring Data JPA
- Thymeleaf
- PostgreSQL

## Database setup

Create a PostgreSQL database named `mediexp`.

Recommended local connection:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mediexp
spring.datasource.username=postgres
spring.datasource.password=sathish1108
```

You can override them with environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

## OpenAI setup

If you want live AI interpretations and chatbot replies, set:

```properties
OPENAI_API_KEY=your-api-key
OPENAI_MODEL=gpt-4o-mini
```

If no API key is configured, the app still works and generates local fallback explanations and chatbot responses.

## Demo content

The app automatically seeds this demo account on startup:

- Email: `demo@mediexp.local`
- Password: `Demo@12345`

It also provides a `Load Dummy Reports` button inside the dashboard so any user can import sample reports into their own account.

## Run

This repository contains a Maven Spring Boot app rooted at `pom.xml`.

```bash
mvn spring-boot:run
```

Then open:

`http://localhost:8080`

## Important note about API keys

I cannot fetch or generate a real OpenAI API key for you. You need to create one in your own OpenAI account and place it in `OPENAI_API_KEY` before the app can use live AI responses.

## Main paths

- `/`
- `/register`
- `/login`
- `/dashboard`
- `/reports/new`
- `/reports/{id}`
- `/assistant`
