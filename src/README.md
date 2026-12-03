# 🖼️ Media, Templates, QR & Public Pages

The root-level Spring Boot app (`src/`). It owns the parts a *visitor* sees: image uploads, the three page themes, QR codes and the public `/p/{slug}` page with view tracking.

> Location: repo root (`pom.xml` + `src/`). Package: `occasion_generator`.

## Tech Stack

- Java 21, Spring Boot 3.5.7 (Web, Data JPA, Validation, Thymeleaf)
- MySQL 8
- ZXing 3.5.3 (QR codes)

## Run

```bash
export DB_PASSWORD=your_password        # DB_URL, DB_USERNAME, UPLOAD_DIR, PUBLIC_BASE_URL are optional
mvn spring-boot:run
```

| Variable | Default |
|----------|---------|
| `DB_URL` | `jdbc:mysql://localhost:3306/occasion_db?createDatabaseIfNotExist=true&...` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | empty |
| `UPLOAD_DIR` | `uploads` |
| `PUBLIC_BASE_URL` | `http://localhost:8080` |

The database is created if missing, tables are created by Hibernate (`ddl-auto=update`), and templates are seeded on startup.

## Responsibilities

### 1. Public pages
`GET /p/{slug}` renders the Thymeleaf theme for a **published** page and records a `PageView`. Unpublished or unknown slugs currently return a 400 JSON error (`Published occasion page not found.`), not a 404 page.
`GET /api/public/pages/{slug}` returns the same page as JSON.

### 2. Templates
Three themes in `templates/occasion/`, styled by `static/css/occasion.css`:

| Key | Look |
|-----|------|
| `romantic` | Soft rose tones, hearts, intimate layout |
| `premium` | Dark with gold accents |
| `colorful` | Bright, playful shapes |

`GET /api/templates` lists them with preview images (`static/images/*-preview.svg`). Pages support English, Hindi and Hinglish copy. Themes do not autoplay or force motion.

### 3. Media uploads
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/media` | Upload an image (multipart) |
| `POST` | `/api/pages/{pageId}/media` | Upload and attach to a page |
| `GET` | `/api/media/{id}` | Serve an image |

Validation: file must be non-empty, **JPEG or PNG only, 5 MB max**, and the file's actual bytes must match a real JPEG or PNG (not just the declared type). Paths are checked to prevent writing outside the upload folder. Files are saved outside the classpath in `uploads/`.

### 4. QR codes
`GET /api/pages/{id}/qr` returns a 360×360 PNG that links to the page's public URL.

## Related Page API

Page create, update, publish and unpublish also live in this module under `/api/pages`:

| Method | Endpoint |
|--------|----------|
| `POST` | `/api/pages` |
| `PUT` | `/api/pages/{id}` |
| `POST` | `/api/pages/{id}/publish` |
| `POST` | `/api/pages/{id}/unpublish` |

Create requests need a slug (lowercase letters, numbers, hyphens; max 80), title, message (max 5000), `templateKey` and optionally `language` and `creatorName`. A duplicate slug returns 400/409.

## Structure

```
src/main/java/occasion_generator/
├── controller/   page · media · qr · template · publicpage
├── service/      page · media · qr · template
├── entity/       OccasionPage · Media · Template · PageView · CopyLanguage · PageStatus
├── repository/
├── dto/
└── config/ApiExceptionHandler.java
src/main/resources/
├── templates/occasion/   romantic.html · premium.html · colorful.html
└── static/               css/occasion.css · images/
```

## Tests

```bash
mvn test
```

`MediaServiceTest` covers rejection of empty files, unsupported types, files over 5 MB and files whose content is not a real image.

## Known Gaps

- No authentication or ownership checks on any endpoint.
- Only JPEG and PNG uploads here, while the `backend/` module also accepts WebP and GIF.
- Overlaps with the `backend/` module (pages, templates, public view). The two need merging into one app.
