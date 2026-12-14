# HpOtE Backend

HpOtE is a Spring Boot API for connecting people who need a service with local
professionals. The marketplace flow is request → professional quotes → customer
selects a quote → work starts → work completes.

## Requirements

- Java 17
- MySQL or MariaDB for local development
- PostgreSQL for the Render profile
- Maven (or the included `./mvnw`)

Configure these environment variables before starting the application:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL; local default is `jdbc:mysql://127.0.0.1:3306/hpote_db` |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Random signing secret of at least 32 UTF-8 bytes |
| `MAIL_HOST` | SMTP server |
| `MAIL_PORT` | SMTP port |
| `MAIL_USERNAME` | SMTP account |
| `MAIL_PASSWORD` | SMTP account password |
| `PORT` | Optional HTTP port; defaults to `8080` |
| `APP_CORS_ALLOWED_ORIGINS` | Optional comma-separated browser origins; defaults to local portal and Flutter web URLs |
| `ROUTING_API_BASE_URL` | Optional URL for a Valhalla routing service; defaults to the public OpenStreetMap Germany Valhalla instance |
| `LIBRETRANSLATE_URL` | Optional local LibreTranslate `/translate` endpoint; defaults to `http://localhost:5001/translate` |
| `LIBRETRANSLATE_API_KEY` | Optional key if the local LibreTranslate instance is configured to require one |
| `GEMINI_API_KEY` | Optional Google AI Studio key for authenticated, fixed-topic help and static UI-label translation |
| `GEMINI_MODEL` | Optional Gemini model name; defaults to `gemini-3.5-flash-lite` |

Start locally with `./mvnw spring-boot:run` and run tests with `./mvnw test`.
The application initializes the default roles, professions, and service states
on startup. Hibernate updates the MySQL/MariaDB schema automatically for local
development; local Flyway migrations are disabled because the checked-in
migrations target PostgreSQL. The Render profile runs versioned Flyway migrations from
`src/main/resources/db/migration` before the application starts. Existing
non-empty databases are baselined at version 0 so new migrations can run
without dropping existing data.

## Free hosting on Render

The repository includes a Render Blueprint (`render.yaml`) and a `render`
Spring profile for deploying the Dockerized API against PostgreSQL. A simple
free setup is:

1. Create a Supabase Free project and copy its PostgreSQL connection details.
   Set `DB_URL` to a JDBC URL such as
   `jdbc:postgresql://<host>:5432/postgres?sslmode=require`, and set
   `DB_USERNAME` and `DB_PASSWORD` from the connection details. Use Supabase's
   session pooler connection if the direct database host is unreachable from
   Render.
2. In Render, create a Blueprint from this repository and provide the prompted
   environment values. Set `JWT_SECRET` to a new random value with at least 32
   UTF-8 bytes, and set `APP_CORS_ALLOWED_ORIGINS` to the exact HTTPS origins
   of the deployed portal and any browser-based app.
3. Wait for the service deployment to finish, then use the generated
   `https://<service-name>.onrender.com` base URL as the backend URL in the
   portal and app.

Each Render deploy runs any unapplied Flyway migrations before starting the API.
For example, `V1__add_shared_to_community.sql` adds the missing
`shared_to_community` column to existing `service_requests` tables; existing
rows default to not shared. Do not edit an already-applied migration. Add a new
versioned SQL file for future schema changes.

Do not commit database passwords, JWT secrets, or other credentials. Enter
them only in the hosting provider's environment settings. Render's free web
service sleeps after 15 minutes without traffic and can take about a minute to
wake. Its local filesystem is temporary, so uploaded images are stored in the
configured PostgreSQL database and survive service restarts and redeploys.
Database storage is limited; monitor usage as image uploads accumulate.
Supabase Free projects may pause after one week of inactivity and have limited
database storage. Render's free services also cannot send outbound SMTP on
ports 25, 465, or 587, so email-based features need a mail provider/API
approach that works within that restriction.

### Optional initial administrator bootstrap

To create the initial administrator on startup, configure all four environment
variables on the backend service:

| Variable | Example |
| --- | --- |
| `BOOTSTRAP_ADMIN_NAME` | `Emmanuel Roidy` |
| `BOOTSTRAP_ADMIN_EMAIL` | `admin@example.com` |
| `BOOTSTRAP_ADMIN_PHONE` | A unique phone number |
| `BOOTSTRAP_ADMIN_PASSWORD` | A new 16–72 byte password |

Set the password only in the provider's secret environment settings. Do not
reuse a password shared in chat or commit a password to source control. The
bootstrap runs only when all four values are present. It hashes the password
and creates the account only if the email is unused; it never changes an
existing account or password. If the email belongs to a non-admin account, or
the phone is already in use, bootstrap logs an error and makes no account
changes; resolve the conflict explicitly in the admin portal. Once the account
exists, these variables can be removed.

For the Postman collection and request-by-request walkthrough, see the
[Postman API guide](./docs/POSTMAN-API-GUIDE.md) and import
[HpOtE.postman_collection.json](./postman/HpOtE.postman_collection.json).

## Authentication and onboarding

Register at `POST /api/users/register`, then authenticate at
`POST /api/users/login`. Send the returned JWT on authenticated requests as
`Authorization: Bearer <token>`.

A professional registers with role `PROFESSIONAL` and one or more `professionIds`
(public registration does not allow the `ADMIN` role). Then configure their
service location and availability using
`PUT /api/professionals/profile`:

```json
{
  "professionId": "primary-profession-uuid",
  "latitude": -6.8,
  "longitude": 39.2,
  "serviceRadiusKm": 25,
  "isAvailable": true
}
```

Accounts retain their registration role while additional commerce workspaces
are activated through their setup flows: create a business to add business-owner
access, register a transport profile to add transport-provider access, and
register a professional profile to add service-provider access. The login and
profile responses expose both the legacy primary `role` and the full `roles`
set. Business invitations use the employee's registered email; staff and
viewers must be assigned one or more branches, and the invitee accepts from the
app's Invitations workspace before gaining access.

The profile's coordinates and radius are used for nearby matching; professionals
can receive requests for any profession attached to their account.

## Service marketplace API

All routes below require a JWT.

| Method | Route | Purpose |
| --- | --- | --- |
| `POST` | `/api/assistant/help` | Get a short app-use guide for a predefined topic and language; requires a JWT |
| `POST` | `/api/service-requests` | Customer creates a request |
| `GET` | `/api/service-requests/mine` | List the caller's requests |
| `GET` | `/api/service-requests/available` | Professional finds open matching requests within their radius |
| `GET` | `/api/service-requests/assigned` | Professional lists jobs assigned to them |
| `GET` | `/api/service-requests/my-responses` | Professional tracks submitted quotes |
| `POST` | `/api/service-requests/{id}/responses` | Professional submits a quote |
| `GET` | `/api/service-requests/{id}/responses` | Request owner views quotes |
| `POST` | `/api/service-requests/{id}/responses/{responseId}/accept` | Request owner chooses a professional |
| `GET` | `/api/service-requests/{id}/navigation` | Customer or assigned professional gets their saved start coordinates and the other party's destination after acceptance |
| `GET` | `/api/service-requests/{id}/route` | Get a Valhalla route for an accepted request; query parameters: `fromLatitude`, `fromLongitude`, `profile` (`car`, `bike`, `foot`), and optional `weighting` (`recommended`, `fastest`, `shortest`) |
| `POST` | `/api/service-requests/{id}/start` | Assigned professional starts the job |
| `POST` | `/api/service-requests/{id}/complete` | Assigned professional marks the job complete |
| `POST` | `/api/service-requests/{id}/cancel` | Request owner cancels an open request |
| `GET` | `/api/service-requests/{id}/messages` | Read the latest 100 messages for an assigned job |
| `POST` | `/api/service-requests/{id}/messages` | Send a message to the other party after a professional is selected |

Messages are limited to the customer and the selected professional, and are
available while a request is accepted, in progress, or completed. Send a
message as `{"content":"I will arrive at 10."}`. The mobile app refreshes the
open conversation periodically; this is in-app messaging, not push delivery.

## Notifications API

All routes below require a JWT. Notifications are private to the authenticated
recipient and are generated for matching new nearby requests, new quotes, quote
acceptance, job start and completion, and new service messages. When a customer
creates a request, available professionals registered for that profession and
inside their configured service radius receive an in-app notification. The
request also appears in their available-requests feed; this is database-backed
in-app delivery, not operating-system push or guaranteed instant delivery.
Clients poll for updates while active. Push delivery can be added later without
changing the request/quote workflow.

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/api/notifications` | List the caller's latest 50 notifications |
| `GET` | `/api/notifications/unread-count` | Count unread notifications |
| `POST` | `/api/notifications/{id}/read` | Mark one notification as read |
| `POST` | `/api/notifications/read-all` | Mark all of the caller's notifications as read |

Requests accept either the legacy `pictureUrl` string or a `pictureUrls` array
with up to five authenticated image URLs. Responses include both fields so
older clients continue to work; `pictureUrl` remains the first photo.

Create a service request with a profession ID and location:

```json
{
  "professionId": "profession-uuid",
  "description": "Repair a leaking kitchen tap",
  "pictureUrl": "https://example.com/tap.jpg",
  "latitude": -6.8,
  "longitude": 39.2
}
```

Professionals respond with a quote; currency is a three-letter ISO code:

```json
{
  "quoteAmount": 45000,
  "currencyCode": "TZS",
  "message": "I can inspect and repair the tap this afternoon.",
  "estimatedDays": 1
}
```

The navigation response includes `startLatitude`/`startLongitude` for the
authenticated party and `endLatitude`/`endLongitude` for the destination.
For the customer, the start is the request location and the end is the
professional's saved profile location; for the assigned professional, those
locations are reversed. The existing `destinationLatitude` and
`destinationLongitude` fields remain available and match the end coordinates.

Requests move through `OPEN`, `ACCEPTED`, `IN_PROGRESS`, and `COMPLETED`, or
from `OPEN` to `CANCELLED`. Once an owner accepts a response, other responses
are closed and only that professional can advance the job.

Route requests are proxied through the authenticated backend to a Valhalla
service. The default public Valhalla instance does not require an API key and
supports driving, cycling, and walking routes. It is a shared service, so
availability and request limits are controlled by its operator; route
coordinates are sent to that service. For production traffic or stricter
location privacy, run your own Valhalla instance and set `ROUTING_API_BASE_URL`
on the backend.

## Administration API

All `/api/admin/**` routes require a JWT for a user with role `ADMIN`. Responses
use the standard envelope (`success`, `statusCode`, `message`, `data`). User
objects are safe DTOs and include `enabled`, `professionIds`, and profession
names, plus `createdAt` as the account's join date (never the password or reset
credentials). IDs must be UUIDs.

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/api/admin/overview` | Exact user, role, enabled/blocked, profession, and service-request counts |
| `GET` | `/api/admin/service-requests` | List all marketplace requests, newest first, with requester, status, and photo URLs |
| `POST` | `/api/admin/service-requests/{id}/cancel` | Cancel an open request during moderation |
| `GET` | `/api/admin/users` | List users |
| `GET` | `/api/admin/users/{id}` | Get a user |
| `PATCH` | `/api/admin/users/{id}/status` | Enable or block with `{"enabled":false}` |
| `PUT` | `/api/admin/users/{id}/role` | Assign `NORMAL`, `PROFESSIONAL`, or `ADMIN` with `{"role":"PROFESSIONAL","professionIds":["<uuid>"]}` |
| `PUT` | `/api/admin/users/{id}/professions` | Set a professional's professions with `{"professionIds":["<uuid>"]}` |
| `GET` | `/api/admin/professions` | List all professions, including inactive ones |
| `POST` | `/api/admin/professions` | Create with `{"name":"Painter","description":"...","isActive":true}` |
| `PUT` | `/api/admin/professions/{id}` | Replace name/description, optionally set `isActive` |
| `PATCH` | `/api/admin/professions/{id}/status` | Set activation with `{"isActive":false}` |
| `DELETE` | `/api/admin/professions/{id}` | Deactivate (soft delete; preserves historical references) |

Duplicate profession assignments and duplicate profession names are rejected;
only active professions can be assigned. A professional must retain at least
one profession. Supply `professionIds` when changing a user to `PROFESSIONAL`
if they do not already have an assignment. The API prevents self-blocking/self-demotion and blocking or
demoting the last administrator. Changing a user away from `PROFESSIONAL`
clears their profession assignments. The public `GET /api/professions` only
returns active professions.

## App translations

The app supports English and Swahili and can select other language tags as
translation dictionaries are added. Admins manage dictionary entries in the
operations portal under **Translations**. Dictionary entries take precedence.
For authenticated app sessions, missing app-authored interface labels are sent
to Gemini first and fall back to the configured LibreTranslate service if
Gemini is unavailable. Before sign-in,
the app uses LibreTranslate directly. Generated translations are saved as
editable automatic entries. User-generated content such as messages, requests,
reviews, names, and locations must not be submitted for automatic translation.

To run the free, open-source translator locally, start LibreTranslate on host
port `5001` with English and Swahili models enabled:

```sh
docker run --rm -p 5001:5000 libretranslate/libretranslate --load-only en,sw
```

Set `LIBRETRANSLATE_URL` if the service uses a different address. The dictionary
API is public under `/api/public/translations`. Its resolution endpoint uses
LibreTranslate only. The authenticated Gemini resolver for app-authored labels
is `/api/assistant/translations/resolve`; it accepts up to 20 labels, each at
most 200 characters. Dictionary editing endpoints under
`/api/admin/translations` require an administrator JWT.

## In-app AI help

The authenticated `POST /api/assistant/help` endpoint accepts only a predefined
help-topic code and a language tag. It does not accept request descriptions,
messages, names, or location. Configure `GEMINI_API_KEY` in local environment
settings or Render's secret settings to enable the guide; without a key, the API
returns a clear unavailable response. The app sends a request only after the
user taps a help topic. Gemini's free-tier quotas and data-use terms may change;
check the provider's current terms before enabling it in production.

## Request-photo upload

`POST /api/media/images` accepts authenticated multipart form data with the
field name `file`. JPEG and PNG images up to 5 MB are accepted; file content
and image dimensions are validated. The response is an API envelope with
`data.url`, ready to store as the service request's `pictureUrl`:

```json
{"success":true,"statusCode":200,"message":"Image uploaded","data":{"url":"/api/media/images/<uuid>"}}
```

By default this URL is relative to the API origin, so clients should resolve
it against their configured backend base URL. Set `APP_MEDIA_PUBLIC_BASE_URL`
to the externally reachable API origin to receive an absolute URL instead.
New uploads are stored in the PostgreSQL `media_images` table so they remain
available across Render restarts and redeploys.
`GET /api/media/images/{uuid}` serves the image and requires a valid bearer
token as request photos may contain personal information; app and portal image
requests must include the signed-in user's token. Existing files in
`APP_MEDIA_UPLOAD_DIR` remain readable as a legacy fallback.
