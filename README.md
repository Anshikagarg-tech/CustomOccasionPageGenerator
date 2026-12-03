# 🎉 Custom Occasion Page Generator

Create beautiful, personalized occasion pages for the people who matter most.

**Custom Occasion Page Generator** is a web application designed to help users create, customize, and share digital occasion pages for birthdays and anniversaries. Users can personalize their pages with messages, templates, and media, then publish them as shareable experiences.

---

## ✨ Features

- 🎂 **Personalized Occasion Pages** — Create pages for birthdays and anniversaries.
- 🎨 **Template Selection** — Choose from available occasion templates.
- 💌 **Custom Messages** — Add recipient details, sender information, and personal wishes.
- 🖼️ **Media Management** — Upload and manage images or other page media.
- ✏️ **Page Editing** — Update page details after creation.
- 🚀 **Publish & Share** — Publish pages and share them through generated links.
- 📱 **QR Code Support** — Access sharing through QR code functionality.
- 📊 **Page Management** — View, duplicate, unpublish, or delete pages.
- 🌐 **Multilingual Support** — Supports English, Hindi, and Hinglish.

---

## 🛠️ Tech Stack

### Frontend
- React
- JavaScript
- CSS

### Backend
- Java
- Spring Boot
- Maven
- REST APIs

### Data & Supporting Technologies
- Database integration through the backend
- QR code generation
- File upload and media handling

---
## 📁 Project Structure

```text
CustomOccasionPageGenerator/
│
├── src/
│   ├── main/
│   │   ├── java/occasion_generator/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   │   ├── media/
│   │   │   │   ├── page/
│   │   │   │   ├── publicpage/
│   │   │   │   ├── qr/
│   │   │   │   └── template/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── images/
│   │       ├── templates/occasion/
│   │       └── application.properties
│   │
│   └── test/java/
│
├── pom.xml
├── .gitignore
└── README.md
```

## 👨‍💻 Member 3 — Contributions

- **Media Management:** Image upload and media handling.
- **Template Management:** Romantic, Premium and Colorful occasion templates.
- **Public Page Rendering:** Display published occasion pages.
- **QR Code Generation:** Generate QR codes for sharing occasion pages.

### Backend Modules

- MediaController and MediaService
- TemplateController and TemplateService
- PublicPageController and PublicPageService
- QRController and QRService
## 🚀 Getting Started

### Prerequisites

Make sure you have the following installed:

- Node.js and npm
- Java JDK
- Maven

### 1. Clone the Repository

```bash
git clone https://github.com/Anshikagarg-tech/CustomOccasionPageGenerator.git
```

```bash
cd CustomOccasionPageGenerator
```

### 2. Run the Backend

Navigate to the backend directory:

```bash
cd backend
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

The backend will start on the configured application port.

### 3. Run the Frontend

Open a new terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open the local URL displayed in your terminal to access the application.

---

## 🔗 Backend API Overview

The application provides REST APIs for managing occasion pages and templates.

### Pages

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/pages` | Create a page |
| GET | `/api/pages` | Retrieve pages |
| GET | `/api/pages/{id}` | Retrieve a page |
| PUT | `/api/pages/{id}` | Update a page |
| POST | `/api/pages/{id}/publish` | Publish a page |
| POST | `/api/pages/{id}/unpublish` | Unpublish a page |
| POST | `/api/pages/{id}/duplicate` | Duplicate a page |
| DELETE | `/api/pages/{id}` | Delete a page |

### Templates

## 📊 Creator Dashboard

The Creator Dashboard provides a centralized interface for managing personalized occasion pages.

### Dashboard Highlights

- **Overview Statistics:** Displays page counts and publishing activity.
- **Page Management:** View and organize created occasion pages.
- **Search & Filters:** Quickly find pages using search and filtering options.
- **Page Actions:** Access options to edit, duplicate, publish, unpublish, and delete pages.
- **Interactive Feedback:** Provides notifications, confirmation dialogs, and loading states.
- **Responsive Design:** Offers a user-friendly experience across desktop and mobile screens.

### Dashboard Implementation
The dashboard is developed using HTML, CSS, and JavaScript. It currently uses mock data to demonstrate page management workflows and interactive functionality independently of backend API integration.




| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/templates` | Retrieve active templates |

Templates can also be filtered by occasion type.

### Media

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/pages/{id}/media` | Retrieve page media |
| POST | `/api/pages/{id}/media` | Upload media |
| DELETE | `/api/pages/{id}/media/{mediaId}` | Delete media |

---

## 🎯 Project Goal

The goal of this project is to make digital celebrations more personal, creative, and accessible by allowing users to create meaningful occasion pages without needing technical or design expertise.

---

## 👥 Contributors

Developed collaboratively by the project team.

---

<p align="center">
  Made with ❤️ to make special moments memorable.
</p>
