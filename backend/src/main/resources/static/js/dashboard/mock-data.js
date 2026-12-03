/**
 * ============================================================
 * mock-data.js — TEMPORARY MOCK DATA (Phase 1)
 * Owner: Member 4 — Creator Dashboard
 *
 * !! MOCK MODE !!
 * This dataset exists ONLY because the backend occasion-page
 * APIs are not yet implemented. It is never sent to, or
 * persisted in, any database. All operations performed on it
 * (publish, unpublish, duplicate, delete, edit) mutate this
 * in-browser array ONLY and are lost on page reload.
 *
 * This file is the single source of mock data. When real APIs
 * arrive (Phase 3), api-service.js switches to fetch() and
 * this file can be deleted.
 * ============================================================
 */
(function (global) {
  'use strict';

  /** Simulated network latency (ms) so loading states are visible. */
  const MOCK_LATENCY_MS = 350;

  /**
   * Simulated creator profile (no real authentication exists yet —
   * see INTEGRATION_NOTES.md, security section).
   */
  const CREATOR_PROFILE = {
    id: 1,
    name: 'Asha Perera',
    email: 'asha.perera@example.com',
    // Matches the shape of Member 2's Creator entity fields we know
    // exist today (name, email, createdAt); additional fields TBD.
    createdAt: '2025-01-12T09:30:00'
  };

  /**
   * Simulated occasion pages.
   * Field shape is our PROPOSED API contract for Member 2 —
   * see INTEGRATION_NOTES.md for the exact contract requests.
   * Real responses may differ; only api-service.js maps them.
   */
  let MOCK_OCCASIONS = [
    {
      id: 101,
      title: "Nuwan's 30th Birthday",
      type: 'Birthday',
      theme: 'birthday',
      status: 'published',           // 'published' | 'draft'
      slug: 'nuwan-30th-birthday',
      createdAt: '2025-02-03',
      views: 412
    },
    {
      id: 102,
      title: 'Sandal & Malith Wedding',
      type: 'Wedding',
      theme: 'wedding',
      status: 'published',
      slug: 'sandal-malith-wedding',
      createdAt: '2025-02-10',
      views: 1284
    },
    {
      id: 103,
      title: 'Farewell Party — Team Delta',
      type: 'Farewell',
      theme: 'farewell',
      status: 'draft',
      slug: 'team-delta-farewell',
      createdAt: '2025-02-18',
      views: 0
    },
    {
      id: 104,
      title: 'CS Batch of 2025 Graduation',
      type: 'Graduation',
      theme: 'graduation',
      status: 'draft',
      slug: 'cs-batch-2025-graduation',
      createdAt: '2025-02-25',
      views: 0
    },
    {
      id: 105,
      title: 'Annual Corporate Gala',
      type: 'Corporate',
      theme: 'corporate',
      status: 'published',
      slug: 'annual-corporate-gala',
      createdAt: '2025-03-01',
      views: 377
    },
    {
      id: 106,
      title: "Thari's Baby Shower",
      type: 'Celebration',
      theme: 'birthday',
      status: 'draft',
      slug: 'tharis-baby-shower',
      createdAt: '2025-03-05',
      views: 0
    }
  ];

  const MockData = {
    LATENCY: MOCK_LATENCY_MS,

    getCreatorProfile() {
      return CREATOR_PROFILE;
    },

    /** Returns the live (mutable) mock collection. */
    all() {
      return MOCK_OCCASIONS;
    },

    /** Deep snapshot, as a real GET list would return. */
    snapshot() {
      return JSON.parse(JSON.stringify(MOCK_OCCASIONS));
    },

    find(id) {
      return MOCK_OCCASIONS.find(function (o) { return o.id === id; });
    },

    nextId() {
      return MOCK_OCCASIONS.reduce(function (m, o) { return Math.max(m, o.id); }, 100) + 1;
    },

    add(occasion) {
      MOCK_OCCASIONS.push(occasion);
      return occasion;
    },

    remove(id) {
      const before = MOCK_OCCASIONS.length;
      MOCK_OCCASIONS = MOCK_OCCASIONS.filter(function (o) { return o.id !== id; });
      return MOCK_OCCASIONS.length < before;
    }
  };

  global.MockData = MockData;
})(window);
