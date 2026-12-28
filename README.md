# FoodLog Backend

Backend application for **FoodLog**, a food diary that helps users track
meals, calories, and macronutrients.

The application can recognize food from meal photos, retrieve
nutritional information, and calculate daily nutrition targets based on
a user's profile.

## Features

-   User registration and authentication with JWT access tokens and
    refresh tokens.
-   Meal creation with two photos.
-   AI-powered food recognition and concise meal-name generation through Groq.
-   Manual meal-name updates.
-   Food nutrition lookup through USDA FoodData Central and C0R.
-   Cohere-assisted ranking of nutrition search results.
-   Manual food item addition by name and weight.
-   Asynchronous meal processing with individual item statuses.
-   Meal calorie and macronutrient totals.
-   Nutrition profiles with physical characteristics, activity level,
    and weight goal.
-   Recommended daily nutrition targets calculated using the Mifflin-St
    Jeor formula.
-   Custom daily nutrition targets.
-   Persistent photo storage.

## Tech Stack

-   **Java 21**
-   **Spring Boot 4.1.2**
-   **Spring Security** and OAuth2 Resource Server
-   **JWT** access tokens and refresh token rotation
-   **PostgreSQL 17**
-   **Flyway** database migrations
-   **Cloudinary** for photo storage and direct browser uploads
-   **Groq API** for food recognition
-   **USDA FoodData Central** and **C0R API** for nutritional information
-   **Cohere API** for ranking food search results
-   **MapStruct** for object mapping
-   **Lombok**
-   **Maven**
-   **Docker** and **Docker Compose**
-   **Testcontainers** for PostgreSQL-based tests
-   **Springdoc OpenAPI** for API documentation

## Prerequisites

-   Java 21
-   Docker Engine
-   Docker Compose v2
-   Cloudinary cloud name, API key, and API secret
-   Groq API key
-   USDA FoodData Central API key
-   C0R API key
-   Cohere API key

For local Maven development, the project includes the Maven Wrapper, so
a separate Maven installation is not required.

## Getting Started

### 1. Clone the repository

``` bash
git clone https://github.com/FoodLog-Team/foodlog-backend.git
cd foodlog-backend
```

### 2. Configure environment variables

Copy the provided environment template:

``` bash
cp .env.example .env
```

Fill in the database credentials, API keys, and JWT secret in `.env`. The values below
are a local-development example; replace the sample credentials with strong values
outside local development. For local HTTP, set `REFRESH_TOKEN_COOKIE_SECURE=false`;
use `true` when running behind HTTPS. Docker Compose uses the `dev` profile by default.

``` dotenv
# Runtime profile (`dev` is the default)
SPRING_PROFILE=dev

# PostgreSQL
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_DB=foodlog
POSTGRES_LOCAL_PORT=5432
POSTGRES_DOCKER_PORT=5432

# Application
SPRING_LOCAL_PORT=8080
SPRING_DOCKER_PORT=8080

# Groq
GROQ_API_KEY=your-groq-api-key
GROQ_MODEL=qwen/qwen3.8-27b
GROQ_REASONING_EFFORT=medium
GROQ_MAX_COMPLETION_TOKENS=3072
GROQ_TEMPERATURE=0.7
GROQ_TOP_P=0.90

# USDA FoodData Central
USDA_API_KEY=your-usda-api-key

# C0R food database
C0R_API_KEY=your-c0r-api-key

# Cohere food search result ranking
COHERE_API_KEY=your-cohere-api-key

# Cloudinary
PHOTO_STORAGE_PROVIDER=CLOUDINARY
CLOUDINARY_CLOUD_NAME=your-cloud-name
CLOUDINARY_API_KEY=your-api-key
CLOUDINARY_API_SECRET=your-api-secret

# JWT
JWT_SECRET=your-base64-encoded-secret
JWT_EXPIRATION=900000

# Refresh tokens
REFRESH_TOKEN_COOKIE_PATH=/api/auth
REFRESH_TOKEN_EXPIRATION=30d
REFRESH_TOKEN_COOKIE_SECURE=false
REFRESH_TOKEN_MAX_AMOUNT=5
REFRESH_TOKEN_MAX_AGE=30d

```

`JWT_SECRET` must contain a sufficiently long, randomly generated
Base64-encoded secret.

Set `REFRESH_TOKEN_COOKIE_SECURE=true` when running behind HTTPS. For
local development over HTTP, set it to `false` so browsers send the refresh-token cookie.
Generate a strong Base64-encoded `JWT_SECRET` (for example, with
`openssl rand -base64 32`).

### 3. Start the application

Build and start the application with Docker Compose:

``` bash
docker compose up --build
```

The command starts PostgreSQL and the application. Flyway applies
database migrations automatically during application startup.

The API is available at:

``` text
http://localhost:8080/api
```

To run the services in the background:

``` bash
docker compose up --build -d
```

To stop the services:

``` bash
docker compose down
```

To stop the services and remove the database volume:

``` bash
docker compose down -v
```

## API Documentation

Interactive API documentation is available through Swagger UI:

``` text
http://localhost:8080/api/swagger-ui/index.html
```

Swagger UI is enabled by the default `dev` profile and disabled in the `prod` profile.

The OpenAPI specification is available at:

``` text
http://localhost:8080/api/v3/api-docs
```

All endpoints use the `/api` context path.

## API Overview

### Authentication

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/auth/register` | Register and authenticate a user. |
| `POST` | `/auth/login` | Authenticate a user. |
| `POST` | `/auth/refresh` | Rotate the refresh token and issue a new token pair. |
| `POST` | `/auth/logout` | Revoke the refresh token from the current session. |
| `POST` | `/auth/logout-all` | Revoke all refresh tokens for the authenticated user. |
| `GET` | `/auth/email-availability?email=...` | Check whether an email address is available; no authentication is required. |

Registration and login return the access and refresh tokens in the response body;
the refresh token is also set in an HttpOnly cookie. The refresh endpoint reads that
cookie, rotates the token, and sets the new cookie.

Registration requires a `timezone` field containing a time-zone ID supported by Java,
such as the region ID `Europe/Moscow` or the fixed offset `+03:00`.

### User

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/users/me` | Get the authenticated user's email, nutrition profile, and current nutrition target. |
| `PUT` | `/users/me/timezone` | Update the authenticated user's time zone. |
| `DELETE` | `/users/me/delete-account` | Permanently delete the authenticated user's account and associated data. |

`GET /users/me` returns an overview with `email`, `userNutritionProfile`, and
`nutritionTarget`. The profile contains the user's date of birth, height, weight, sex,
activity level, weight goal, and `isDefault` flag. The target contains daily calories,
carbohydrates, protein, and fats, along with the active target mode and calculation
metadata.

`PUT /users/me/timezone` accepts the new time zone as a query parameter:

``` http
PUT /api/users/me/timezone?timezone=Europe%2FMoscow
```

The user's time zone is used to determine calendar-day ranges for meal and nutrition
queries.

Use the access token in the `Authorization` header for protected endpoints, including
the user endpoints above:

``` http
Authorization: Bearer <access-token>
```

### Meals

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/photos/upload-signatures` | Get upload signatures for two meal photos. |
| `POST` | `/meals` | Create a meal entry and start asynchronous photo recognition. |
| `GET` | `/meals/{mealEntryId}` | Get a meal entry, name, processing state, items, and nutrition totals. |
| `GET` | `/meals?date=YYYY-MM-DD` | Get the authenticated user's meal entries, including names, for a date, oldest first. |
| `GET` | `/meals/{mealEntryId}/photos/{photoId}` | Get photo metadata and its storage URL. |
| `PUT` | `/meals/{mealEntryId}` | Update a meal name using the `name` query parameter. |
| `DELETE` | `/meals/{mealEntryId}` | Delete a meal entry and its photos/items. |
| `POST` | `/meals/{mealEntryId}/products` | Add a product manually and start nutrition lookup. |
| `PUT` | `/meals/{mealEntryId}/products/{productId}/name` | Update a product name and restart nutrition lookup. |
| `PUT` | `/meals/{mealEntryId}/products/{productId}/weight` | Update a product's weight. |
| `PATCH` | `/meals/{mealEntryId}/products/{productId}/nutrition` | Update one or more nutrition values per 100 g. |
| `DELETE` | `/meals/{mealEntryId}/products/{productId}` | Delete a product. |

`GET /meals?date=YYYY-MM-DD` requires an ISO date query parameter and returns an array
of meal entries for that calendar day in the authenticated user's time zone. If no entries
exist for the date, the endpoint returns an empty array.

Example: `GET /meals?date=2026-12-10`.

After photo recognition, the meal entry receives a concise name based on the foods
identified by the AI. The `name` field is included in meal-entry responses. If recognition
does not provide a usable title, the meal keeps its default name, `Not available`.

Update a meal name with the required, non-blank `name` query parameter:

``` http
PUT /api/meals/123?name=Chicken%20and%20rice
Authorization: Bearer <access-token>
```

The endpoint returns `200 OK` with the updated meal entry, including its current name,
processing state, items, and nutrition totals. If you rename a meal while photo
recognition is still running, its eventual result may replace your name; rename it again
after processing if you want to keep a custom name.

Photo bytes are uploaded directly from the client to Cloudinary; they are not sent through the backend. First call the authenticated `POST /photos/upload-signatures` endpoint. It returns the Cloudinary `cloudName`, public `apiKey`, and two upload parameter sets. Each `publicId` is unique and scoped to the authenticated user; the backend signs `publicId`, `timestamp`, and `overwrite=false`. Never expose or send the Cloudinary API secret to the client.

For each photo, upload to `https://api.cloudinary.com/v1_1/{cloudName}/image/upload` as `multipart/form-data`, with the image in `file` and the matching `api_key`, `public_id`, `timestamp`, `overwrite=false`, and `signature` from the backend response. Use the Cloudinary upload response's `public_id`, `version`, and `signature` in `POST /meals`; send `version` as a string and assign one photo to each slot.

Example response from `POST /photos/upload-signatures` (signature values are illustrative):

``` json
{
  "cloudName": "example-cloud",
  "apiKey": "123456789012345",
  "photos": [
    {
      "publicId": "foodlog/users/42/meal-photos/6d8a6e29-499f-421f-92e3-f3ab113f5a1a",
      "timestamp": 1797430001,
      "signature": "upload-signature-1"
    },
    {
      "publicId": "foodlog/users/42/meal-photos/2a104963-dc97-4bf1-9e72-3d02203cc2cc",
      "timestamp": 1797430001,
      "signature": "upload-signature-2"
    }
  ]
}
```

`POST /meals` accepts `application/json`:

``` json
{
  "photos": [
    {
      "publicId": "foodlog/users/42/meal-photos/6d8a6e29-499f-421f-92e3-f3ab113f5a1a",
      "version": "1797430001",
      "signature": "cloudinary-response-signature-1",
      "slot": "PRIMARY"
    },
    {
      "publicId": "foodlog/users/42/meal-photos/2a104963-dc97-4bf1-9e72-3d02203cc2cc",
      "version": "1797430002",
      "signature": "cloudinary-response-signature-2",
      "slot": "SECONDARY"
    }
  ],
  "plateSize": "MEDIUM",
  "plateType": "DINNER_PLATE"
}
```

Exactly one `PRIMARY` and one `SECONDARY` photo are required, and they must refer to different uploads. For each photo, the backend checks that its `publicId` belongs to the authenticated user, verifies the Cloudinary upload response signature, and fetches Cloudinary resource metadata to confirm its type, ID, version, format, and size. JPEG, PNG, and WEBP images up to 10 MB each are accepted; the size is checked by the backend when `POST /meals` is submitted.

The endpoint returns `202 Accepted` with the meal ID, initial `analysisStatus` (`PENDING`),
registered photo details, and creation timestamp:

``` json
{
  "id": 123,
  "analysisStatus": "PENDING",
  "photos": [
    {
      "id": 456,
      "url": "https://res.cloudinary.com/example-cloud/image/upload/foodlog/users/42/meal-photos/6d8a6e29-499f-421f-92e3-f3ab113f5a1a",
      "format": "JPEG",
      "slot": "PRIMARY"
    },
    {
      "id": 457,
      "url": "https://res.cloudinary.com/example-cloud/image/upload/foodlog/users/42/meal-photos/2a104963-dc97-4bf1-9e72-3d02203cc2cc",
      "format": "JPEG",
      "slot": "SECONDARY"
    }
  ],
  "createdAt": "2026-12-19T17:23:00Z"
}
```

The database stores each photo's Cloudinary storage key and metadata (`slot`, `format`, and
size), not its bytes. The returned photo `url` is generated by the backend from the stored
key. Recognition begins asynchronously after the meal and photo metadata transaction commits.
Deleting the meal entry also deletes its Cloudinary photos after the database transaction
commits.

`POST /meals/{mealEntryId}/products` accepts a JSON body:

``` json
{
  "name": "Whole wheat bread",
  "weight": 100
}
```

The item is processed asynchronously. Use `GET /meals/{mealEntryId}` to
retrieve the current processing status and results.

### Nutrition Profile

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/nutrition-profile` | Get the authenticated user's profile. |
| `PATCH` | `/nutrition-profile` | Partially update the authenticated user's profile. |

The profile contains:

-   Date of birth
-   Height in centimeters
-   Weight in kilograms
-   Biological sex
-   Activity level
-   Weight goal
-   `isDefault`, indicating whether the profile is still the automatically created default

A profile is created automatically during registration, together with the initial
recommended nutrition target. Use the access token in the `Authorization` header to
read or update it. For `PATCH`, only supplied fields are changed; omitted fields retain
their existing values. Date of birth must represent an adult (18 or older), height must
be 120–230 cm, and weight must be 30–300 kg. Updating the profile synchronizes the
recommended target while the target mode is `RECOMMENDED`. The response to `GET` and
`PATCH /nutrition-profile` includes `isDefault`: it is `true` for the automatically
created profile and becomes `false` after any successful profile update.

Example partial update:

``` json
{
  "weight": 68.0,
  "activityLevel": "VERY_ACTIVE"
}
```

### Nutrition Target

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/nutrition-target/recommendations` | Calculate and save recommended daily targets. |
| `GET` | `/nutrition-target` | Get the currently saved target. |
| `PUT` | `/nutrition-target/custom` | Save custom daily nutrition targets. |

Recommended targets use the selected BMR formula and calculation
strategy. The currently supported options are:

-   Formula: `MIFFLIN_ST_JEOR`
-   Calculation strategy: `BASIC`

When the active mode is `RECOMMENDED`, changes to the nutrition profile
synchronize the saved targets. In `CUSTOM` mode, profile changes do not
overwrite custom targets.

`GET /nutrition-target` returns the currently saved target
configuration.

Custom targets are provided in grams:

``` json
{
  "carbs": 250,
  "protein": 150,
  "fats": 80
}
```

The calorie target is calculated from the macronutrient values using 4
kcal per gram of carbohydrates, 4 kcal per gram of protein, and 9 kcal
per gram of fat.

### Daily Nutrition

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/nutrition/daily?date=YYYY-MM-DD` | Get the authenticated user's daily nutrition totals. |

The `date` query parameter must use ISO format (`YYYY-MM-DD`). The date is evaluated
in the authenticated user's time zone. The response includes the date and totals for
`kcal`, `carbs`, `protein`, and `fat`.

## Meal Processing

Meal processing is asynchronous and begins after `POST /meals` commits the meal and photo
metadata:

1.  The client uploads both image files directly to Cloudinary using signed parameters
    from `POST /photos/upload-signatures`, then sends the Cloudinary IDs, versions, response
    signatures, and `PRIMARY`/`SECONDARY` slots to `POST /meals`.
2.  The backend verifies ownership, signatures, and Cloudinary resource metadata, then saves
    the storage keys and photo metadata in the database. The image bytes remain in Cloudinary.
3.  After commit, Groq analyzes the two photos together as complementary views of the same
    meal, using `plateSize` and `plateType` as visual references, estimates food names and
    weights without counting portions twice, and generates a concise name for the meal.
4.  A separate asynchronous step looks up nutrition information, calculates values based on
    the estimated weights, and updates the meal entry. USDA FoodData Central is searched first;
    C0R is tried if USDA returns no valid matching food. Cohere reranks each provider's search
    candidates, with local fuzzy matching used when Cohere returns no sufficiently relevant match
    or its request fails.

Meal entries expose the following analysis statuses:

-   `PENDING`
-   `PROCESSING`
-   `COMPLETED`
-   `FAILED`

Individual meal items expose their own fetching statuses:

-   `PENDING`
-   `COMPLETED`
-   `FAILED`

Users can also add food items manually by providing a name and weight.
Manual items use the same nutrition lookup flow. Updating an item's name restarts its asynchronous
nutrition lookup, sets the item back to `PENDING`, and marks its meal entry as `PROCESSING` until
the lookup completes.

## Nutrition Calculations

The recommended daily calorie target is based on the Mifflin-St Jeor
formula, which estimates Basal Metabolic Rate (BMR) using the user's
age, height, weight, and biological sex.

The calculation strategy also considers:

-   Physical activity level
-   Weight goal
-   Macronutrient distribution

Nutrition values for meal items are retrieved from USDA FoodData Central, with C0R used when USDA
does not return a valid match, and are scaled according to the item's weight. An HTTP or network
failure from a nutrition data provider can fail the lookup without trying the next provider; the
C0R fallback handles missing or unmatched USDA results.

## Database Migrations

Flyway manages the database schema. Migrations are located in:

``` text
src/main/resources/db/migration/
```

  ---------------------------------------------------------------------------------------
  Migration                                        Description
  ------------------------------------------------ --------------------------------------
  `V1__create_users_table.sql`                     Creates the users table

  `V2__create_refresh_tokens_table.sql`            Creates the refresh tokens table

  `V3__create_user_nutrition_profiles_table.sql`   Creates user nutrition profiles

  `V4__create_nutrition_targets_table.sql`         Creates nutrition targets

  `V5__create_meal_entries_table.sql`              Creates meal entries

  `V6__create_meal_entry_photos_table.sql`         Creates meal entry photos

  `V7__create_meal_entry_items_table.sql`          Creates meal entry items
  ---------------------------------------------------------------------------------------

Migrations are applied automatically when the application starts.

## Running Tests

Run the test suite with:

``` bash
./mvnw test
```

The project uses Spring Boot Test, JUnit, and Testcontainers with PostgreSQL 17. Docker must be
running before you execute the tests. The current suite includes a Spring application-context
smoke test.

## Project Structure

``` text
├── .env.example
├── Dockerfile
├── docker-compose.yaml
├── mvnw
├── pom.xml
├── checkstyle.xml
├── lombok.config
├── README.md
└── src
    ├── main
    │   ├── java
    │   │   └── team/foodlog/backend
    │   │       ├── config
    │   │       ├── controller
    │   │       ├── dto
    │   │       ├── exception
    │   │       ├── mapper
    │   │       ├── model
    │   │       ├── properties
    │   │       ├── repository
    │   │       ├── security
    │   │       └── service
    │   └── resources
    │       ├── application.yaml
    │       ├── application-dev.yaml
    │       ├── application-prod.yaml
    │       └── db/migration
    └── test
        ├── java/team/foodlog/backend
        └── resources/application-test.yaml
```
