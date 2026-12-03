# 💌 Frontend: momento.

React + Vite landing page and page-creation modal for the Custom Occasion Page Generator.

> Location: `frontend/`.

## Tech Stack

- React
- Vite
- lucide-react (icons)
- Plain CSS (`src/styles/global.css`)

## Run

```bash
cd frontend
npm install
npm run dev
```

Open the URL Vite prints (usually `http://localhost:5173`).

| Command | What it does |
|---------|--------------|
| `npm run dev` | Start the dev server |
| `npm run build` | Production build into `dist/` |
| `npm run preview` | Preview the production build |

## Structure

```
frontend/
├── index.html
├── package.json
└── src/
    ├── main.jsx            # App entry
    ├── App.jsx             # Landing page, occasion cards, creator modal
    └── styles/global.css   # All styling
```

## What It Does Today

- Responsive landing page: hero with a live-looking preview card, "how it works" steps and a closing call to action
- Six occasion cards: Birthday, Anniversary, Just because, Thank you, Congratulations, Friendship
- Create-page modal: recipient name, message and one of four themes (Peachy glow, Midnight love, Garden party, Minimal muse)
- Instant preview of the page inside the browser

## What It Does Not Do Yet

The modal is **client-side only**. Nothing is saved, no link or QR code is generated, and no photos are uploaded. State lives in React and is lost on refresh.

## Connecting to the Backend

Start the [backend](../backend/README.md) first (port 8080). Its API allows cross-origin requests on `/api/**`.

Suggested wiring:

1. Add `src/api.js` with a base URL such as `http://localhost:8080`.
2. Load themes from `GET /api/templates` instead of the hardcoded list.
3. On submit, call `POST /api/pages`, then `POST /api/pages/{id}/publish`.
4. Show the returned page URL (`/p/{slug}`) and QR image after publishing.
5. Upload photos with `POST /api/pages/{id}/media`.

Note that the backend expects fields such as `creatorEmail`, `occasionType`, `recipientName` and `templateCode`, so the modal needs a few more inputs, and its theme names must map to backend template codes.

## Dependencies Note

`package.json` currently uses `latest` for every dependency. Pin exact versions before sharing or deploying so builds stay reproducible.
