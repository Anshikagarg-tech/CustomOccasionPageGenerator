/**
 * ============================================================
 * api-service.js — Dashboard API service layer
 * Owner: Member 4 — Creator Dashboard
 *
 * CURRENT MODE: MOCK_MODE = true
 * The backend REST layer is now fully verified on origin/backend:
 *   PageApiController at /api/pages (GET/POST/PUT/DELETE + publish/
 *   unpublish/duplicate/media endpoints)
 *   PublicPageController at /p/{slug}
 *   TemplateApiController at /api/templates
 * … but origin/backend is NOT yet merged into this branch and the
 * application has no main class / properties, so the app cannot run.
 * When the team merges and the app starts, set MOCK_MODE = false
 * and the real fetch() branches take over. No other file changes.
 *
 * NOTE: No authentication exists in the backend yet.
 * Creator identity is passed as creatorEmail query param (dev-only).
 * See INTEGRATION_NOTES.md for details.
 * ============================================================
 */
(function (global) {
  'use strict';

  /* ---- master switch ---- */
  var MOCK_MODE = true;

  /* ---- Verified endpoints (from origin/backend PageApiController) ---- */
  var BASE_URL = '';   // empty = same origin; set 'http://localhost:8080' if separate

  var API = {
    PAGES:          BASE_URL + '/api/pages',
    PAGE:           function (id) { return BASE_URL + '/api/pages/' + id; },
    PUBLISH:        function (id) { return BASE_URL + '/api/pages/' + id + '/publish'; },
    UNPUBLISH:      function (id) { return BASE_URL + '/api/pages/' + id + '/unpublish'; },
    DUPLICATE:      function (id) { return BASE_URL + '/api/pages/' + id + '/duplicate'; },
    PUBLIC_PAGE:    function (slug) { return BASE_URL + '/p/' + slug; },
    TEMPLATES:      BASE_URL + '/api/templates'
  };

  var SIMULATE_ERROR_ON = null;

  /* ---- Helpers ---- */
  function delay(ms) {
    return new Promise(function (resolve) { setTimeout(resolve, ms); });
  }

  function mockPreflight(operation) {
    if (SIMULATE_ERROR_ON === operation) {
      return Promise.reject(new Error(
        'Simulated failure for "' + operation + '" — no server call attempted.'));
    }
    return null;
  }

  function mockRespond(operation, data) {
    return delay(MockData.LATENCY).then(function () {
      if (SIMULATE_ERROR_ON === operation) {
        throw new Error('Simulated failure for "' + operation + '" — no server call attempted.');
      }
      return data;
    });
  }

  /**
   * Wraps a fetch() call: applies JSON body, parses response,
   * and throws a readable error on non-2xx.
   */
  function apiFetch(url, options) {
    var opts = Object.assign({ headers: { 'Content-Type': 'application/json' } }, options);
    if (opts.body && typeof opts.body === 'object') {
      opts.body = JSON.stringify(opts.body);
    }
    return fetch(url, opts).then(function (res) {
      if (res.status === 204) return null;
      return res.json().then(function (json) {
        if (!res.ok) {
          var msg = (json && json.message) ? json.message : 'Request failed (' + res.status + ')';
          throw new Error(msg);
        }
        return json;
      });
    });
  }

  /* ---- Public API service ---- */
  var DashboardApi = {

    isMockMode: function () { return MOCK_MODE; },
    endpoints: API,
    setSimulatedError: function (op) { SIMULATE_ERROR_ON = op; },

    /** URL to open the public page in a new tab. */
    publicPageUrl: function (page) {
      return page.shareUrl || (BASE_URL + '/p/' + page.slug);
    },

    /** Creator profile — no /api/creator/me exists yet; use mock in both modes. */
    getCreatorProfile: function () {
      return mockRespond('profile', MockData.getCreatorProfile());
    },

    /**
     * List pages for a creator.
     * Real: GET /api/pages?creatorEmail={email}
     * No auth: email passed as query param (dev-only workaround).
     */
    listPages: function (creatorEmail) {
      if (MOCK_MODE) {
        return mockRespond('list', MockData.snapshot());
      }
      var email = creatorEmail || MockData.getCreatorProfile().email;
      return apiFetch(API.PAGES + '?creatorEmail=' + encodeURIComponent(email));
    },

    /** GET /api/pages/{id} */
    getPage: function (id) {
      if (MOCK_MODE) {
        var found = MockData.find(id);
        return found
          ? mockRespond('get', JSON.parse(JSON.stringify(found)))
          : Promise.reject(new Error('Page ' + id + ' not found.'));
      }
      return apiFetch(API.PAGE(id));
    },

    /**
     * PUT /api/pages/{id}
     * Body: UpdatePageRequest { title, occasionType, recipientName, senderName,
     *                           message, eventDate, language, templateCode }
     * occasionType must be BIRTHDAY or ANNIVERSARY.
     */
    updatePage: function (id, changes) {
      if (MOCK_MODE) {
        var pre = mockPreflight('update'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        Object.keys(changes).forEach(function (k) { page[k] = changes[k]; });
        page.updatedAt = new Date().toISOString();
        return mockRespond('update', JSON.parse(JSON.stringify(page)));
      }
      return apiFetch(API.PAGE(id), { method: 'PUT', body: changes });
    },

    /** POST /api/pages/{id}/duplicate → 201 PageResponse */
    duplicatePage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('duplicate'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        var copy = JSON.parse(JSON.stringify(page));
        copy.id = MockData.nextId();
        copy.title = page.title + ' (Copy)';
        copy.slug = page.slug + '-copy';
        copy.status = 'DRAFT';
        copy.viewCount = 0;
        copy.qrCodeUrl = null;
        copy.publishedAt = null;
        copy.createdAt = new Date().toISOString();
        copy.updatedAt = new Date().toISOString();
        MockData.add(copy);
        return mockRespond('duplicate', copy);
      }
      return apiFetch(API.DUPLICATE(id), { method: 'POST' });
    },

    /** POST /api/pages/{id}/publish → PageResponse with status PUBLISHED */
    publishPage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('publish'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        page.status = 'PUBLISHED';
        page.publishedAt = new Date().toISOString();
        page.qrCodeUrl = '/uploads/qr/' + page.slug + '.png'; // matches QrCodeService path
        return mockRespond('publish', JSON.parse(JSON.stringify(page)));
      }
      return apiFetch(API.PUBLISH(id), { method: 'POST' });
    },

    /** POST /api/pages/{id}/unpublish → PageResponse with status DRAFT */
    unpublishPage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('unpublish'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        page.status = 'DRAFT';
        return mockRespond('unpublish', JSON.parse(JSON.stringify(page)));
      }
      return apiFetch(API.UNPUBLISH(id), { method: 'POST' });
    },

    /** DELETE /api/pages/{id} → 204 No Content */
    deletePage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('delete'); if (pre) return pre;
        var ok = MockData.remove(id);
        return ok
          ? mockRespond('delete', { id: id })
          : Promise.reject(new Error('Page ' + id + ' not found.'));
      }
      return apiFetch(API.PAGE(id), { method: 'DELETE' });
    },

    /** GET /api/templates — returns active templates */
    listTemplates: function () {
      if (MOCK_MODE) {
        return mockRespond('templates', [
          { code: 'classic-celebration', name: 'Classic Celebration', occasionType: 'ALL' },
          { code: 'polaroid-memories', name: 'Polaroid Memories', occasionType: 'ALL' },
          { code: 'minimal-elegance', name: 'Minimal Elegance', occasionType: 'ALL' }
        ]);
      }
      return apiFetch(API.TEMPLATES);
    }
  };

  global.DashboardApi = DashboardApi;
})(window);
