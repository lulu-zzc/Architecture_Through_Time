# Architecture Through Time

Architecture Through Time is an interactive platform for exploring buildings and architectural history through a 3D globe, a timeline, and architectural style filters.

Visitors can discover buildings and read about their history. Registered users can save buildings, contribute photos and comments, manage their profiles, and submit new buildings for review.

<!-- IMAGE 1 — Place a screenshot of the home page here.
Capture the 3D globe, timeline, and architectural style selector together.
After adding the image to docs/images/home-map.webp, replace this comment with:
![Architecture Through Time home page showing the 3D globe, timeline, and style filters](docs/images/home-map.webp)
-->

## Features

- **Explore architecture:** Browse buildings on a 3D globe and filter them by year range and architectural style.
- **Learn about buildings:** Open building details, historical context, related buildings, and photo galleries.
- **Contribute to the community:** Save buildings, like photos, upload photos, and join discussions.
- **Manage an account:** Create an account with email verification, sign in with a password or email code, and manage profile information and activity.
- **Submit a building:** Suggest a new building and track whether the submission is pending, approved, or rejected.
- **Personalize the map:** Toggle map rings from the home page or account preferences.

<!-- IMAGE 2 — Place a screenshot of an open building detail card here.
After adding the image to docs/images/building-detail.webp, replace this comment with:
![Building detail card with historical information and photos](docs/images/building-detail.webp)
-->

<!-- IMAGE 3 — Place a screenshot of the Submit a Building page here.
After adding the image to docs/images/submit-building.webp, replace this comment with:
![Submit a Building form](docs/images/submit-building.webp)
-->

## Tech stack

| Layer | Technologies |
| --- | --- |
| Frontend | Vue 3, Vite, Vue Router, Pinia, Three.js, Element Plus, Axios |
| Backend | Java 17, Spring Boot, MyBatis, MySQL |
| Image storage | Alibaba Cloud Object Storage Service (OSS) |
| Email | SMTP for account verification and email codes |

## Project structure

```text
front-end/   Vue application, components, and API client
back-end/    Spring Boot controllers, services, and MyBatis mappers
```

The frontend sends API requests to `/api`. During local development, Vite forwards those requests to the Spring Boot application.

## Run locally

### Requirements

- Java 17
- Maven
- Node.js `^20.19.0` or `>=22.12.0`, and npm
- MySQL
- A Gmail account with an app password, or an equivalent Spring Mail configuration, for verification emails
- An Alibaba Cloud OSS bucket and credentials for image uploads

### 1. Prepare the database

The current backend configuration connects to a MySQL database named `architecture-history-map` at `localhost:3306`. Set `SPRING_DATASOURCE_URL` if your database is elsewhere.

**Database schema and migration files are not included in the repository yet.** Until they are added, the backend requires an existing database with tables compatible with its MyBatis mappers.

This repository does not provide user accounts, building records, uploaded images, or other initial application data. A new database will therefore have no buildings to show. Architectural styles are loaded from the backend `style` table; if that table has no records, the style selector will also be empty.

Country names used by the frontend are defined in `front-end/src/constants/country.js`. Keep their numeric IDs consistent with any country records used by the backend.

### 2. Configure the backend

Set the following environment variables in the shell or IDE that starts the backend. The application does **not** automatically load a `.env` file.

| Variable | Purpose |
| --- | --- |
| `MYSQL_ARCHMAP_USERNAME` | MySQL username |
| `MYSQL_ARCHMAP_PASSWORD` | MySQL password |
| `ARCHMAP_GMAIL_APP_PASSWORD` | App password for the configured Gmail SMTP sender |
| `ARCHMAP_SIGNUP_CODE_HMAC_KEY` | Base64-encoded random key containing at least 32 bytes for email verification codes |
| `ARCHMAP_JWT_SECRETKEY` | Random JWT signing secret of at least 32 bytes; retain the same value across restarts |
| `OSS_ACCESS_KEY_ID` | Alibaba Cloud OSS access key ID |
| `OSS_ACCESS_KEY_SECRET` | Alibaba Cloud OSS access key secret |

The SMTP sender address and OSS endpoint, bucket, and region are currently set in `back-end/src/main/resources/application.yml`. Override the Spring Mail and OSS settings if you use your own services. Never commit real credentials to Git.

### 3. Start the backend

From the repository root:

```bash
cd back-end
mvn spring-boot:run
```

By default, Spring Boot serves the API on `http://localhost:8080`.

### 4. Start the frontend

Open another terminal at the repository root:

```bash
cd front-end
npm ci
npm run dev
```

Vite normally serves the site on `http://localhost:5173`. Its development proxy forwards `/api` requests to the backend and removes the `/api` prefix.

## Build

Build the frontend:

```bash
cd front-end
npm ci
npm run build
```

The output is written to `front-end/dist/`.

Build the backend from `back-end/`:

```bash
mvn package
```

## Deployment notes

The Vite proxy is only used during development. In production, your web server must:

1. Serve the files from the frontend build.
2. Forward `/api/*` to the Spring Boot API, removing the `/api` prefix.
3. Return `index.html` for frontend routes such as `/privacy` and `/userProfile` when they are opened directly or refreshed.

Keep database, email, JWT, verification-code, and OSS credentials outside the repository. Uploaded images require an OSS configuration that points to a bucket you control.

## Current status

The application code is in this repository. Database migrations, deployment configuration, and an automated test suite are not included yet. No initial application data is distributed with the project.

The backend is configured to accept image uploads up to 8 MB. Browser-side file checks do not replace backend validation.

## License and assets

A source-code license has not been added yet. Do not assume that the code or the images can be reused without permission. Photographs, map-related materials, icons, and other third-party assets may have separate ownership and attribution requirements.