/**
 * ============================================================
 * api-service.js — Dashboard API service layer
 * Owner: Member 4 — Creator Dashboard
 *
 * Every dashboard data access goes through this module. The rest
 * of the UI never touches fetch() or mock data directly.
 *
 * CURRENT MODE: MOCK.
 *   All calls resolve from mock-data.js after simulated latency.
 *   No HTTP requests are made and nothing is persisted.
 *
 * PHASE 3 MODE (when backend APIs exist):
 *   1. Set MOCK_MODE to false.
 *   2. Fill in the ENDPOINTS map with the real URLs agreed with
 *      Member 2 / Member 3 (see INTEGRATION_NOTES.md).
 *   3. Adjust response mapping in the fetch branch of each method.
 * No UI code should need to change.
 * ============================================================
 */
(function (global) {
  'use strict';

  /** Master switch. true = mock data, false = real backend. */
  var MOCK_MODE = true;

  /**
   * Proposed endpoint map — LEFT EMPTY ON PURPOSE.
   * Member 2's controller does not exist yet, so no real URLs are
   * assumed. Phase 3 fills these in from the actual mappings.
   */
  var ENDPOINTS = {
    // listPages:       'GET  /api/creator/occasions',
    // getPage:         'GET  /api/creator/occasions/{id}',
    // updatePage:      'PUT  /api/creator/occasions/{id}',
    // duplicatePage:   'POST /api/creator/occasions/{id}/duplicate',
    // deletePage:      'DELETE /api/creator/occasions/{id}',
    // publishPage:     'POST /api/creator/occasions/{id}/publish',
    // unpublishPage:   'POST /api/creator/occasions/{id}/unpublish',
    // creatorProfile:  'GET  /api/creator/me',
    // pageStats:       'GET  /api/creator/occasions/{id}/stats',
    // publicPageUrl:   'GET  /p/{slug}'  (Member 3)
    // qrCodeUrl:       'GET  /api/qr/{slug}'  (Member 3)
  };

  function delay(ms) {
    return new Promise(function (resolve) { setTimeout(resolve, ms); });
  }

  /** Simulated failure rate used by tests/demo to show error toasts. */
  var SIMULATE_ERROR_ON = null; // e.g. 'delete' to demo error handling.

  function mockRespond(operation, data) {
    return delay(MockData.LATENCY).then(function () {
      if (SIMULATE_ERROR_ON === operation) {
        throw new Error('Simulated failure for "' + operation +
          '" (mock layer only — nothing was attempted on the server).');
      }
      return data;
    });
  }

  /** Rejects BEFORE any mutation if an error is being simulated. */
  function mockPreflight(operation) {
    if (SIMULATE_ERROR_ON === operation) {
      return Promise.reject(new Error('Simulated failure for "' + operation +
        '" (mock layer only — nothing was attempted on the server).'));
    }
    return null;
  }

  var DashboardApi = {

    isMockMode: function () { return MOCK_MODE; },
    endpoints: ENDPOINTS,
    setSimulatedError: function (operation) { SIMULATE_ERROR_ON = operation; },

    /** Public URL of an occasion page (Member 3). Mock: derived from slug. */
    publicPageUrl: function (occasion) {
      return MOCK_MODE
        ? '/p/' + occasion.slug + '  (mock — real URL from Member 3)'
        : ENDPOINTS.publicPageUrl.replace('{slug}', occasion.slug);
    },

    /** Creator profile. */
    getCreatorProfile: function () {
      if (MOCK_MODE) {
        return mockRespond('profile', MockData.getCreatorProfile());
      }
      return Promise.reject(new Error('Real creator profile API not yet wired (Phase 3).'));
    },

    /** List of the creator's occasion pages. */
    listPages: function () {
      if (MOCK_MODE) {
        return mockRespond('list', MockData.snapshot());
      }
      return Promise.reject(new Error('Real list API not yet wired (Phase 3).'));
    },

    /** Single occasion page. */
    getPage: function (id) {
      if (MOCK_MODE) {
        var found = MockData.find(id);
        return found
          ? mockRespond('get', JSON.parse(JSON.stringify(found)))
          : mockRespond('get').then(function () { throw new Error('Page ' + id + ' not found.'); });
      }
      return Promise.reject(new Error('Real get API not yet wired (Phase 3).'));
    },

    /** Update (edit) a page — title, type, theme, etc. */
    updatePage: function (id, changes) {
      if (MOCK_MODE) {
        var pre = mockPreflight('update'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        Object.keys(changes).forEach(function (k) { page[k] = changes[k]; });
        return mockRespond('update', JSON.parse(JSON.stringify(page)));
      }
      return Promise.reject(new Error('Real update API not yet wired (Phase 3).'));
    },

    /** Duplicate a page (new draft copy). */
    duplicatePage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('duplicate'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        var copy = JSON.parse(JSON.stringify(page));
        copy.id = MockData.nextId();
        copy.title = page.title + ' (Copy)';
        copy.slug = page.slug + '-copy';
        copy.status = 'draft';
        copy.views = 0;
        copy.createdAt = new Date().toISOString().slice(0, 10);
        MockData.add(copy);
        return mockRespond('duplicate', copy);
      }
      return Promise.reject(new Error('Real duplicate API not yet wired (Phase 3).'));
    },

    /** Publish a page. */
    publishPage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('publish'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        page.status = 'published';
        return mockRespond('publish', JSON.parse(JSON.stringify(page)));
      }
      return Promise.reject(new Error('Real publish API not yet wired (Phase 3).'));
    },

    /** Unpublish a page (back to draft). */
    unpublishPage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('unpublish'); if (pre) return pre;
        var page = MockData.find(id);
        if (!page) return Promise.reject(new Error('Page ' + id + ' not found.'));
        page.status = 'draft';
        return mockRespond('unpublish', JSON.parse(JSON.stringify(page)));
      }
      return Promise.reject(new Error('Real unpublish API not yet wired (Phase 3).'));
    },

    /** Delete a page. */
    deletePage: function (id) {
      if (MOCK_MODE) {
        var pre = mockPreflight('delete'); if (pre) return pre;
        var ok = MockData.remove(id);
        return ok
          ? mockRespond('delete', { id: id })
          : Promise.reject(new Error('Page ' + id + ' not found.'));
      }
      return Promise.reject(new Error('Real delete API not yet wired (Phase 3).'));
    }
  };

  global.DashboardApi = DashboardApi;
})(window);
