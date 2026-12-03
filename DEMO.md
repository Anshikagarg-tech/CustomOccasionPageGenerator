# DEMO — Creator Dashboard (Phase 1, Mock Mode)

Owner: Member 4 (Integration, Testing & Creator Dashboard)

**Status: Phase 1 complete. Dashboard UI runs entirely on in-browser mock data.
No backend APIs are called and no database is touched.**

---

## 1. How to open the dashboard

### Option A — Standalone (no server required)

Open this file directly in a browser:

```
backend/src/main/resources/static/dashboard.html
```

Double-click it, or drag it into a browser window. Everything works except
features that would require another member's module (noted below).

### Option B — Served by Spring Boot (once the app can start)

When the application entry point and view controller exist (pending team
coordination, see INTEGRATION_NOTES.md), start the backend and open:

```
http://localhost:8080/dashboard.html
```

Spring Boot serves static resources from `src/main/resources/static/` without
any controller, so the dashboard works the moment the application runs.

> Note: The backend currently has no `*Application.java` main class and no
> `application.properties`. Until those are added (by whichever member owns
> them), use Option A.

---

## 2. What the demo shows

| Element | What to show |
|---|---|
| **MOCK MODE badge** | Sidebar bottom — amber badge. Always point this out in the demo. |
| **Profile & welcome** | Creator name, email, avatar initials in the top bar. |
| **Stats cards** | Total Pages (6), Published (3), Drafts (3), Total Views (2,073) from the mock dataset. |
| **Search** | Type `wedding` — only the wedding card remains. Clear the box. |
| **Status filter** | Click "Drafts" — three draft cards. Click "All" to restore. |
| **Empty state (filter)** | Search for `xyz` — "No occasion pages match your search or filter." |
| **Responsive layout** | Narrow the window below 900px: sidebar collapses, hamburger menu appears. Below 560px: single-column cards. |
| **Duplicate** | Click Duplicate on any card → toast, new draft "(Copy)" card appears. Mock: session only. |
| **Publish** | Click Publish on a draft → status pill flips to Published, stats update. |
| **Unpublish** | Click Unpublish → confirmation modal → status returns to Draft. |
| **Delete** | Click Delete → confirmation modal → card removed. Delete all cards to see the true empty state. |
| **Notifications** | Green success / red error toasts, bottom-right, auto-dismiss after 4s. |
| **Error handling demo** | In the browser console: `DashboardApi.setSimulatedError('publish')`, then click Publish → red toast; reset with `DashboardApi.setSimulatedError(null)`. |

## 3. What is intentionally NOT in the demo (dependencies)

- **View page** — needs Member 3's public page route (`/p/{slug}`). Shows a notice instead.
- **Edit page / New occasion** — needs Member 1's creation wizard, not yet merged. Shows a notice.
- **QR code** — needs Member 3's QR endpoint. Not displayed yet.
- **Real data, real persistence** — everything shown is mock. Reload the page and the original six mock pages return.

## 4. Testing checklist (Phase 1)

- [ ] Dashboard opens with no console errors
- [ ] Mock badge visible
- [ ] Profile and welcome render
- [ ] All four stat cards show correct numbers
- [ ] Search filters by title, type, theme and slug
- [ ] Filter chips: All / Published / Drafts
- [ ] Search-with-no-match shows the filtered empty state message
- [ ] Deleting all pages shows the true empty state with "create your first page"
- [ ] Duplicate creates a draft copy and updates stats
- [ ] Publish flips status and stats
- [ ] Unpublish shows a confirmation modal first
- [ ] Delete shows a confirmation modal first
- [ ] Toasts appear for every action; error toast works via `setSimulatedError`
- [ ] Loading spinner visible during the initial ~350ms mock load
- [ ] Hamburger menu opens/closes the sidebar below 900px
- [ ] Layout remains usable at 560px and below
- [ ] All buttons reachable and operable by keyboard (Tab / Enter / Esc in modal)

## 5. Expected outcomes

After this demo, the audience should understand: the full dashboard UI is
built and independently testable; all that remains for Phase 3 is replacing
`api-service.js`'s mock responses with real endpoints, once Members 1, 2 and
3 deliver them.
