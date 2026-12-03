# Momento — Custom Occasion Page Generator (Frontend)

React + Vite starter UI for the Custom Occasion Page Generator.

## Run locally
1. Install Node.js (LTS).
2. Open a terminal in this `frontend` folder.
3. Run `npm install`
4. Run `npm run dev`
5. Open the local URL printed by Vite (usually http://localhost:5173).

## Current functionality
- Responsive landing page and occasion cards
- Create-page modal with recipient, message, and theme inputs
- Client-side preview state

## Backend integration
This starter currently previews the page in the browser. Persistent save, generated page IDs, and shareable URLs require REST endpoints from the Spring Boot backend. Add API calls in `src/App.jsx` (or a dedicated API module) once controller routes are finalized.
