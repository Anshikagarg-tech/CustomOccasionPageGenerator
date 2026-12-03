  # Custom Occasion Page Generator

A web-based application designed to help users create personalized occasion pages for celebrations and special events.

## 1. Project Overview

The **Custom Occasion Page Generator** aims to simplify the process of creating and sharing personalized digital occasion pages. Users can customize page content, select templates, and generate shareable pages for special moments.

The project is developed as a collaborative team effort using Java-based backend technologies and web development tools.

## 2. Key Features

- **Occasion Page Creation:** Create personalized pages for special occasions.
- **Template Selection:** Choose from available page designs.
- **Page Customization:** Update titles, messages, and other page details.
- **Media Management:** Support for uploading and managing occasion-related media.
- **QR Code Generation:** Generate QR codes for sharing occasion pages.
- **Public Page Rendering:** Display published occasion pages through shareable links.
- **Creator Dashboard:** View and manage occasion pages through a dashboard interface.

## 3. Creator Dashboard — Member 4

The Creator Dashboard provides an interface for managing created occasion pages.

Implemented features include:

- Dashboard statistics and summary cards.
- Page listing with search and filtering.
- Create, edit, duplicate, publish and unpublish interactions.
- Notification messages and confirmation dialogs.
- Loading, empty and error states.
- Responsive dashboard layout.

**Development note:** The current Creator Dashboard demonstration uses mock data. Changes made in mock mode are simulated and are not persisted to the backend database.

## 4. Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Database | MySQL / H2, depending on the configured backend |
| Build Tool | Maven |
| Version Control | Git and GitHub |

## 5. Project Structure

The repository contains separate contributions for backend development, frontend development, and the Creator Dashboard.

Main areas include:

- `backend/` — Spring Boot backend module.
- `frontend/` — Frontend application, where included in the integrated branch.
- `DEMO.md` — Dashboard demonstration instructions.
- `INTEGRATION_NOTES.md` — Integration details and development notes.

## 6. Running the Project

The backend can be run using the Maven project configuration and its required database settings.

The frontend can be run independently using its package configuration when included in the selected branch.

Refer to the respective module configuration and documentation for environment-specific setup instructions.

## 7. Team Contributions

The project is developed collaboratively, with responsibilities divided across:

- **Member 1:** Frontend development.
- **Member 2:** Backend development and page management.
- **Member 3:** Media upload, templates, public-page rendering and QR functionality.
- **Member 4:** Creator Dashboard, integration support, testing and documentation.

## 8. Current Limitations

- The Creator Dashboard currently demonstrates interactions using mock data.
- Full end-to-end integration of all team contributions is subject to final branch integration and testing.
- Database persistence and live dashboard API operations are not claimed for the mock dashboard.

## 9. Future Scope

- Complete frontend and backend integration.
- Add creator authentication and authorization.
- Enable persistent dashboard operations.
- Improve analytics and page-view tracking.
- Enhance customization options and user experience.

## 10. Repository

**GitHub:** [Custom Occasion Page Generator](https://github.com/Anshikagarg-tech/CustomOccasionPageGenerator)

---

*Developed as a collaborative academic software engineering project.*
 the feature works perfectly on the above endpoints
