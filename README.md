# Architecture Through Time

**Live website:** [www.architecturethroughtime.com](https://www.architecturethroughtime.com)

Architecture Through Time is an interactive platform for exploring buildings and architectural history through a 3D globe, a timeline, and architectural style filters.

Visitors can discover buildings and read about their history. Registered users can save buildings, contribute photos and comments, manage their profiles, and submit new buildings for review.

<img src="docs/images/home-map.png"
alt="Home page showing the globe, timeline, and style filters"
width="850">

## Features

- **Explore architecture:** Browse buildings on a 3D globe and filter them by year range and architectural style.
- **Learn about buildings:** Open building details, historical context, related buildings, and photo galleries.
- **Contribute to the community:** Save buildings, like photos, upload photos, and join discussions.
- **Manage an account:** Create an account with email verification, sign in with a password or email code, and manage profile information and activity.
- **Submit a building:** Suggest a new building and track whether the submission is pending, approved, or rejected.
- **Personalize the map:** Toggle map rings from the home page or account preferences.

<img src="docs/images/building-detail.png"
alt="Building detail card with historical information and photos"
width="850">

<img src="docs/images/submit-building.png"
alt="Submit a Building form"
width="850">

## Tech stack

| Layer | Technologies |
| --- | --- |
| Frontend | Vue 3, Vite, Vue Router, Pinia, Three.js, Element Plus, Axios |
| Backend | Java 17, Spring Boot, MyBatis, MySQL |
| Image storage | Alibaba Cloud Object Storage Service (OSS) |
| Email | Gmail SMTP for local development; Brevo HTTP API for cloud deployment |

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

A MySQL schema is provided in `database/schema.sql`. It creates the
application's tables in a new, empty MySQL 8 or later database.

The schema does not include building records, architectural styles, user
accounts, or other application data. Existing data must be imported
separately.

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
| `ARCHMAP_MAIL_PROVIDER` | Email provider: `smtp` for local Gmail SMTP or `brevo` for the Brevo API |
| `BREVO_API_KEY` | Brevo API key; required when `ARCHMAP_MAIL_PROVIDER=brevo` |
| `ARCHMAP_MAIL_FROM` | Sender email address; use a verified Brevo sender in Brevo mode |
| `ARCHMAP_GATEWAY_SECRET` | Shared gateway secret used by Vercel and the deployed backend; required when the `local` profile is not active |

The default email sender and OSS endpoint, bucket, and region are configured
in `back-end/src/main/resources/application.yml`. Use environment variables 
to override the settings for your deployment.

For local development, the application uses SMTP by default. Configure
`ARCHMAP_GMAIL_APP_PASSWORD` and the sender address for your Gmail account.

For a cloud environment that uses Brevo, set `ARCHMAP_MAIL_PROVIDER=brevo`,
`BREVO_API_KEY`, and `ARCHMAP_MAIL_FROM`. The sender must be verified with
Brevo. Keep API keys and passwords outside the repository.

Environment variables must be configured in the shell, IDE, or hosting
platform. Spring Boot does not automatically load the `.env` file.

For local development, activate the `local` Spring profile when starting the
backend. This disables the gateway filter for local requests.

In IntelliJ IDEA, set **Active profiles** to `local` in the backend run
configuration. Alternatively, set the environment variable
`SPRING_PROFILES_ACTIVE=local` for the local backend process.

Do not activate the `local` profile on Railway or another public deployment.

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

The deployed backend checks the `X-Archmap-Gateway-Key` request header.
Vercel adds this header when forwarding `/api` requests. Configure the same
`ARCHMAP_GATEWAY_SECRET` value in Railway and Vercel.

Keep the secret outside the repository and browser code. If the secret is
missing or does not match, the backend returns HTTP 403.

## Current status

The application code and a database schema are included in this repository.
Versioned database migrations and deployment configuration are not included
yet. No initial application data is distributed with the project.

The backend is configured to accept image uploads up to 8 MB. Browser-side file checks do not replace backend validation.

## License and assets

The source code in this repository is licensed under the
[MIT License](LICENSE).

Third-party photographs, maps, geographic data, textures, icons, and other
assets may be subject to separate licenses or usage restrictions. The MIT
License does not override their applicable terms.