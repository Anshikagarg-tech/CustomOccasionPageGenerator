# 🎉 Custom Occasion Page Generator

Create personalized, shareable web pages for birthdays, anniversaries, thank-yous and other special moments. Write a message, upload photos, pick a theme, publish, and share the page by link or QR code.

Built as a team project with a **Spring Boot** backend, a **React + Vite** landing/creator UI (branded *momento.*), and a **creator dashboard** for managing pages.

---

## ✨ Features

- **Page creation**: title, personal message, unique URL slug, and creator name
- **Themes**: Romantic, Premium (dark with gold accents) and Colorful, rendered server-side with Thymeleaf
- **Multilingual copy**: English, Hindi and Hinglish
- **Photo uploads**: attach images to a page (multipart upload, served back by the API)
- **Publish workflow**: Draft → Published → Unpublished; only published pages are publicly visible
- **Public pages** at `/p/{slug}`, with view tracking
- **QR codes** for each page (ZXing)
- **Creator dashboard**: search, filter by status, duplicate, publish, unpublish and delete pages
- **Accessible, responsive design** with no forced autoplay or motion

---

## 🧱 Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java, Spring Boot (Web, Data JPA, Validation, Thymeleaf) |
| Database | MySQL (root module) / H2 in-memory (`backend/` module) |
| QR codes | ZXing |
| Frontend | React, Vite, lucide-react |
| Dashboard | Vanilla HTML / CSS / JavaScript |

---

## 📂 Repository Layout

```
CustomOccasionPageGenerator/
├── pom.xml                 # Spring Boot app: pages, media, templates, QR, public pages (MySQL)
├── src/main/
│   ├── java/occasion_generator/
│   │   ├── controller/     # page, media, qr, template, publicpage
│   │   ├── service/        # business logic (page, media, qr, template)
│   │   ├── entity/         # OccasionPage, Media, Template, PageView, enums
│   │   ├── repository/     # Spring Data JPA repositories
│   │   └── dto/            # request/response objects
│   └── resources/
│       ├── templates/occasion/   # romantic.html, premium.html, colorful.html
│       └── static/               # occasion.css, template preview images
├── backend/                # Spring Boot app: REST API + creator dashboard (H2)
│   └── src/main/resources/static/dashboard.html
├── frontend/               # React + Vite landing page and creator modal
├── DEMO.md                 # Dashboard demo walkthrough
└── INTEGRATION_NOTES.md    # API contract and integration status
```

> The repo currently contains two Spring Boot modules (root `pom.xml` and `backend/pom.xml`) that were developed in parallel. They expose overlapping APIs and are not yet merged into one app.

---

## 🚀 Getting Started

### Prerequisites

- JDK 21 (root module) or JDK 17 (`backend/` module)
- Maven 3.9+
- Node.js (LTS) for the frontend
- MySQL 8 for the root module only

### 1. Root app (pages, media, QR, public themed pages)

```bash
git clone https://github.com/Anshikagarg-tech/CustomOccasionPageGenerator.git
cd CustomOccasionPageGenerator

# Optional: override defaults (shown with their default values)
export DB_URL="jdbc:mysql://localhost:3306/occasion_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME=root
export DB_PASSWORD=your_password
export UPLOAD_DIR=uploads
export PUBLIC_BASE_URL=http://localhost:8080

mvn spring-boot:run
```

The app runs at `http://localhost:8080`. Tables are created automatically, and the three templates are seeded on startup.

### 2. Backend module and dashboard (no database setup)

```bash
cd backend
mvn spring-boot:run
```

- Dashboard: `http://localhost:8080/dashboard.html`
- H2 console: `http://localhost:8080/h2-console`

Both Spring Boot apps use port 8080, so run one at a time or change `server.port`.

You can also open `backend/src/main/resources/static/dashboard.html` directly in a browser. It runs on mock data (see [DEMO.md](DEMO.md)).

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Open the URL Vite prints (usually `http://localhost:5173`).

---

## 🔌 API Overview

### Pages: `/api/pages`

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/pages` | Create a page |
| `GET` | `/api/pages` | List pages (`?creatorEmail=`) |
| `GET` | `/api/pages/{id}` | Get one page |
| `PUT` | `/api/pages/{id}` | Update a page |
| `DELETE` | `/api/pages/{id}` | Delete a page |
| `POST` | `/api/pages/{id}/publish` | Publish |
| `POST` | `/api/pages/{id}/unpublish` | Unpublish |
| `POST` | `/api/pages/{id}/duplicate` | Duplicate as a draft |
| `GET` | `/api/pages/{id}/qr` | QR code (PNG) |

### Media

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/pages/{id}/media` | Upload an image (multipart) |
| `GET` | `/api/pages/{id}/media` | List a page's media |
| `DELETE` | `/api/pages/{id}/media/{mediaId}` | Remove an image |
| `GET` | `/api/media/{id}` | Serve an uploaded file |

### Templates and public pages

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/templates` | List available templates |
| `GET` | `/p/{slug}` | Public themed page (published only) |
| `GET` | `/api/public/pages/{slug}` | Public page data as JSON |

Endpoint availability differs slightly between the two modules. See [INTEGRATION_NOTES.md](INTEGRATION_NOTES.md) for the contract.

---

## 🚧 Project Status

- ✅ Page, media, template, QR and public-page logic implemented
- ✅ Creator dashboard UI complete (runs in `MOCK_MODE` by default; set `MOCK_MODE = false` in `static/js/dashboard/api-service.js` to use the real API)
- ✅ React landing page and creation modal
- ⏳ Frontend creation modal is client-side only; it is not yet connected to the REST API
- ⏳ No authentication: creators are identified by a plain email query parameter, so this is **not production-safe**
- ⏳ The two Spring Boot modules still need to be merged into one app

---

## 🧪 Tests

```bash
mvn test              # root module
cd backend && mvn test
```

---

## 🤝 Contributing

1. Fork the repo
2. Create a branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "Add your feature"`
4. Push and open a Pull Request

---

## 👥 Authors

Built by a four-member team. Maintained at [@Anshikagarg-tech](https://github.com/Anshikagarg-tech).

## 📄 License

No license file is included yet. Add one (for example MIT) before reuse.
