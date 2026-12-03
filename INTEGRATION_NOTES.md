# INTEGRATION NOTES — Member 4 (Phase 2 API Contract Requests)

> **UPDATE (verified against origin/backend, commit cf1e4c7):**
> Member 2 has implemented the full REST layer. Verified endpoints:
>
> | Endpoint | Method | Status |
> |---|---|---|
> | `/api/pages?creatorEmail=` | GET | ✅ implemented (PageApiController) |
> | `/api/pages/{id}` | GET / PUT / DELETE | ✅ implemented |
> | `/api/pages` | POST (create) | ✅ implemented |
> | `/api/pages/{id}/publish` | POST | ✅ implemented |
> | `/api/pages/{id}/unpublish` | POST | ✅ implemented |
> | `/api/pages/{id}/duplicate` | POST | ✅ implemented |
> | `/api/pages/{id}/media`, `/media/{mediaId}` | GET / POST / DELETE | ✅ implemented |
> | `/api/templates` | GET | ✅ implemented (TemplateApiController) |
> | `/p/{slug}` | GET (public, tracks view) | ✅ implemented (PublicPageController) |
>
> The dashboard's `api-service.js` now contains real `fetch()` calls for all
> of the above (kept off: `MOCK_MODE = true`) because origin/backend is not
> merged into `feature/member4-dashboard` and the app still has **no main
> class and no application.properties**, so it cannot start. After merge +
> startup, set `MOCK_MODE = false` — no other dashboard file changes needed.
>
> **Still missing:** authentication/creator identity (email is a plain query
> parameter — any email lists any creator's pages), application entry point,
> application.properties, and the public-page Thymeleaf view templates
> (PublicPageController returns the template *code* as the view name, but no
> view files exist yet — Member 3 dependency).

These are the contracts the Creator Dashboard needs from the rest of the
team. **None of these endpoints exist yet.** The dashboard's
`api-service.js` runs fully on mock data until they do.

Status legend: MISSING (not implemented) / PARTIAL / READY.

---

## A. Requests to Member 2 (Backend & Page Management)

### A1. List creator's occasion pages — MISSING
- **Method/URL:** `GET /api/creator/occasions`
- **Params:** creator identifier (via session/auth, or `?creatorId=` during development)
- **Expected response:** JSON array, each item:
  ```json
  {
    "id": 101,
    "title": "Nuwan's 30th Birthday",
    "type": "Birthday",
    "theme": "birthday",
    "status": "published",        // "published" | "draft"
    "slug": "nuwan-30th-birthday",
    "createdAt": "2025-02-03",
    "views": 412
  }
  ```
- **Notes:** pagination optional; `views` may come from Member 3's tracking.

### A2. Get one occasion page — MISSING
- `GET /api/creator/occasions/{id}` → single object as above.

### A3. Update occasion page — MISSING
- `PUT /api/creator/occasions/{id}` — body: editable fields (title, type, theme, content/message data, media ids).
- Response: updated object.

### A4. Duplicate occasion page — MISSING
- `POST /api/creator/occasions/{id}/duplicate`
- Response: the new draft object (new id, slug with `-copy` suffix or server-chosen, status `draft`).

### A5. Delete occasion page — MISSING
- `DELETE /api/creator/occasions/{id}` → `204 No Content` or `{ "deleted": true }`.

### A6. Publish occasion page — MISSING
- `POST /api/creator/occasions/{id}/publish` → updated object with `status: "published"`.

### A7. Unpublish occasion page — MISSING
- `POST /api/creator/occasions/{id}/unpublish` → updated object with `status: "draft"`.

### A8. Creator profile — MISSING
- `GET /api/creator/me` → `{ "id", "name", "email", "createdAt" }`.
- The `Creator` entity already has these fields.

### A9. Page statistics — OPTIONAL / MISSING
- If implemented: view counts per page, ideally included in A1 or as
  `GET /api/creator/occasions/{id}/stats`.

---

## B. Requests to Member 3 (Media, Templates & QR)

### B1. Public occasion page URL — MISSING
- Needed pattern: `/p/{slug}` (or whatever Member 3 chooses).
- Dashboard "View" action opens this in a new tab.

### B2. Media upload endpoint — MISSING
- Needed for: displaying a thumbnail/cover per occasion card, if supported.
- Suggested: `POST /api/media` (multipart), response `{ "mediaId", "url" }`.

### B3. QR code generation — MISSING
- Needed pattern: `GET /api/qr/{slug}` (returns image) or a public URL like `/qr/{slug}.png`.
- Dashboard will show a QR button/link per published page.

### B4. Page view tracking — MISSING / OPTIONAL
- If implemented, the dashboard's "Total Views" stat and per-card view
  counts become real; until then they are mock values.

---

## C. Requests to Member 1 (Frontend)

### C1. Occasion creation wizard — MISSING (not merged to this branch)
- The dashboard's "New Occasion" / "Edit" actions should navigate to the
- wizard (create: `create-page.html` route; edit: same page pre-filled via
  `?id={occasionId}`). Exact route/s to be agreed.

---

## D. Security / authentication — OPEN ISSUE

There is currently **no authentication** in the backend (no Spring Security
dependency, no session handling). The dashboard therefore cannot:
- know which creator is logged in,
- prevent one creator from viewing/deleting another creator's pages.

Per project rules, I will not invent a fake security mechanism. Options for
the team lead to decide:
1. Spring Security with a login page (recommended for the final product),
2. A minimal dev-only `?creatorId=` parameter, clearly marked as insecure.

Until decided, `getCreatorProfile` in `api-service.js` stays mocked.

---

## E. Phase 3 integration checklist (for me, when members deliver)

1. Pull the latest master; inspect actual controller mappings and DTOs.
2. Fill `ENDPOINTS` in `api-service.js`; set `MOCK_MODE = false`.
3. Map real response shapes in the fetch branches (UI expects the A1 shape;
   add a mapping function if the backend differs).
4. Wire "View" to B1, QR display to B3, wizard navigation to C1.
5. Replace mock stats with real statistics (A9/B4) where available.
6. Create `DashboardIntegrationTest.java` (MockMvc) covering the checklist
   in section 6 of the project plan.
7. Delete `mock-data.js` once nothing references it.

**Integration contact points:** any change needed in another member's code
to make the above work will be reported to them — never patched directly by me.
