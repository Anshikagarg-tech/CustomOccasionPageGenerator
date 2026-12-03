# ⚙️ Backend: Page Management API

Spring Boot REST API that powers the creator dashboard. It handles creators, occasion pages, templates, media uploads, publishing, QR codes and page-view tracking.

> Location: `backend/`. Run it on its own; it does not depend on the root-level app.

## Tech Stack

- Java 17, Spring Boot 3.3.5 (Web, Data JPA, Validation, Thymeleaf)
- H2 in-memory database by default (PostgreSQL driver included for later)
- Lombok
- ZXing for QR codes

## Run

```bash
cd backend
mvn spring-boot:run
```

| URL | What |
|-----|------|
| `http://localhost:8080/dashboard.html` | Creator dashboard |
| `http://localhost:8080/h2-console` | H2 console (JDBC URL `jdbc:h2:mem:occasiondb`, user `sa`, empty password) |

The H2 database is in memory, so data resets on every restart.

## Configuration (`application.properties`)

| Property | Default | Purpose |
|----------|---------|---------|
| `server.port` | `8080` | HTTP port |
| `spring.servlet.multipart.max-file-size` | `10MB` | Max upload size |
| `spring.servlet.multipart.max-request-size` | `15MB` | Max request size |
| `app.upload.dir` | `uploads` | Where images and QR codes are stored |
| `app.base-url` | `http://localhost:8080` | Base URL encoded into QR codes |

## API

### Pages: `/api/pages`

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/pages` | Create a draft page (creator is found or created by email) |
| `GET` | `/api/pages?creatorEmail=` | List a creator's pages |
| `GET` | `/api/pages/{id}` | Get one page |
| `PUT` | `/api/pages/{id}` | Update a page |
| `DELETE` | `/api/pages/{id}` | Delete a page |
| `POST` | `/api/pages/{id}/publish` | Publish and generate the QR code |
| `POST` | `/api/pages/{id}/unpublish` | Back to draft |
| `POST` | `/api/pages/{id}/duplicate` | Copy as a new draft with a new slug |

### Media

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/pages/{id}/media` | List a page's images |
| `POST` | `/api/pages/{id}/media` | Upload an image (multipart) |
| `DELETE` | `/api/pages/{id}/media/{mediaId}` | Delete an image |

Rules: JPEG, PNG, WebP or GIF, up to 10 MB each, max 10 images per page. Files are stored under a random UUID filename and served from `/uploads/**`.

### Templates and public page

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/templates` | List active templates |
| `GET` | `/p/{slug}` | Public page (published only, records a view) |

Seeded templates (`DataInitializer`): `classic-celebration`, `polaroid-memories`, `minimal-elegance`.

### Create page example

```json
POST /api/pages
{
  "creatorName": "Asha",
  "creatorEmail": "asha@example.com",
  "title": "Riya's 25th Birthday",
  "occasionType": "Birthday",
  "recipientName": "Riya",
  "senderName": "Asha",
  "message": "Happy birthday! 🎉",
  "eventDate": "2026-12-20",
  "language": "EN",
  "templateCode": "classic-celebration"
}
```

The slug is generated automatically from the title and recipient name.

## Data Model

`Creator` 1 → N `OccasionPage` → N `Media`, N `PageView`; each page references one `Template`.

A page's `status` is `DRAFT` or `PUBLISHED`. Each view stores the viewer IP, user agent and referrer.

## Error Handling

`GlobalExceptionHandler` returns JSON errors: field-level messages for validation failures, 400 for bad input, 413 for oversized uploads and a generic fallback.

## Known Gaps

- **No authentication.** Creators are identified by email in a query parameter, so any email lists that creator's pages. Do not deploy as is.
- **No public page views.** `/p/{slug}` returns the template code as the view name, but there is no `templates/` folder in this module yet, so it will fail to render until the views are added or merged from the root app.
- **No QR endpoint.** A PNG is written to `uploads/qr/{slug}.png` on publish and exposed as `qrCodeUrl`.
- **CORS is open** (`*`) on `/api/**` for development.

## Tests

```bash
mvn test
```
