/**
 * ============================================================
 * dashboard.js — Application bootstrap and state
 * Owner: Member 4 — Creator Dashboard
 *
 * Owns the state (pages list, search term, status filter), the
 * filter pipeline, and all top-level event wiring. Rendering is
 * delegated to dashboard-render.js, actions to
 * dashboard-actions.js, data access to api-service.js.
 * ============================================================
 */
(function (global) {
  'use strict';

  function $(sel) { return document.querySelector(sel); }
  function $all(sel) { return Array.prototype.slice.call(document.querySelectorAll(sel)); }

  var state = {
    pages: [],           // all pages for this creator (mock in Phase 1)
    searchTerm: '',
    statusFilter: 'all'  // 'all' | 'published' | 'draft'
  };

  /* ---- Filter pipeline ---- */

  function applyFilters() {
    var term = state.searchTerm.trim().toLowerCase();
    var normalizedFilter =
      state.statusFilter === 'all' ? null : state.statusFilter.toUpperCase();
    var filtered = state.pages.filter(function (p) {
      var status = String(p.status || '').toUpperCase();
      var matchesStatus =
        !normalizedFilter || status === normalizedFilter;
      var haystack = (p.title + ' ' + (p.occasionType || '') + ' ' +
        (p.templateName || '') + ' ' + (p.templateCode || '') + ' ' +
        (p.recipientName || '') + ' ' + p.slug).toLowerCase();
      return matchesStatus && (!term || haystack.indexOf(term) !== -1);
    });
    var hasFilter = !!term || state.statusFilter !== 'all';
    DashboardRender.cards(filtered, hasFilter);
  }

  /* ---- Full refresh from API (or mock) ---- */

  function refresh() {
    DashboardApi.listPages()
      .then(function (pages) {
        state.pages = pages;
        DashboardRender.stats(pages);
        applyFilters();
      })
      .catch(function (err) {
        Notifications.error('Could not reload pages: ' + err.message);
      });
  }

  function getPage(id) {
    return state.pages.find(function (p) { return p.id === id; });
  }

  /* ---- Event wiring ---- */

  function wireSearch() {
    var searchEl = $('#searchInput');
    if (!searchEl) return;
    var debounce;
    searchEl.addEventListener('input', function () {
      clearTimeout(debounce);
      debounce = setTimeout(function () {
        state.searchTerm = searchEl.value;
        applyFilters();
      }, 200);
    });
  }

  function wireFilters() {
    $all('.filter-chip').forEach(function (chip) {
      chip.addEventListener('click', function () {
        state.statusFilter = chip.getAttribute('data-filter');
        $all('.filter-chip').forEach(function (c) {
          var active = c === chip;
          c.classList.toggle('is-active', active);
          c.setAttribute('aria-pressed', active ? 'true' : 'false');
        });
        applyFilters();
      });
    });
  }

  function wireCardActions() {
    var grid = $('#cardsGrid');
    if (!grid) return;
    grid.addEventListener('click', function (e) {
      var btn = e.target.closest('[data-action]');
      if (!btn) return;
      var id = btn.getAttribute('data-id');
      var action = btn.getAttribute('data-action');
      switch (action) {
        case 'view':      DashboardActions.view(id); break;
        case 'edit':      DashboardActions.edit(id); break;
        case 'duplicate': DashboardActions.duplicate(id); break;
        case 'publish':   DashboardActions.publish(id); break;
        case 'unpublish': DashboardActions.unpublish(id); break;
        case 'delete':    DashboardActions.remove(id); break;
      }
    });
  }

  function wireNewPageButtons() {
    var msg =
      'The occasion creation wizard (Member 1) is not yet integrated into this ' +
      'branch. This feature is not available in the Phase 1 mock version.';
    [$('#newPageBtn'), $('#emptyNewPageBtn')].forEach(function (btn) {
      if (!btn) return;
      btn.addEventListener('click', function () { Notifications.info(msg); });
    });
  }

  function wireSidebarNavPlaceholders() {
    $all('[data-action="nav-placeholder"]').forEach(function (link) {
      link.addEventListener('click', function (e) {
        e.preventDefault();
        Notifications.info(
          'This section belongs to another member\'s module and is not available ' +
          'in the Phase 1 mock version.');
      });
    });
  }

  function wireResponsiveSidebar() {
    var menuToggle = $('#menuToggle');
    var sidebar = $('#sidebar');
    var overlay = $('#sidebarOverlay');
    if (!menuToggle || !sidebar || !overlay) return;

    function closeSidebar() {
      sidebar.classList.remove('is-open');
      overlay.hidden = true;
      menuToggle.setAttribute('aria-expanded', 'false');
    }
    menuToggle.addEventListener('click', function () {
      var open = sidebar.classList.toggle('is-open');
      overlay.hidden = !open;
      menuToggle.setAttribute('aria-expanded', open ? 'true' : 'false');
    });
    overlay.addEventListener('click', closeSidebar);
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && sidebar.classList.contains('is-open')) closeSidebar();
    });
  }

  /* ---- Boot ---- */

  function boot() {
    if (DashboardApi.isMockMode()) {
      var badge = document.getElementById('mockModeBadge');
      if (badge) {
        badge.setAttribute('title',
          'MOCK MODE active. All data is temporary browser-session mock data. ' +
          'No database operations are performed. See INTEGRATION_NOTES.md.');
      }
      console.info(
        '[Dashboard] MOCK MODE active. No backend calls are made. ' +
        'Reload to reset all mock state.'
      );
    }

    DashboardActions.init({ refresh: refresh, getPage: getPage });
    wireSearch();
    wireFilters();
    wireCardActions();
    wireNewPageButtons();
    wireSidebarNavPlaceholders();
    wireResponsiveSidebar();

    // Show spinner BEFORE the async calls
    DashboardRender.loading(true);

    var profileDone = DashboardApi.getCreatorProfile()
      .then(function (profile) {
        DashboardRender.creatorProfile(profile);
        DashboardRender.creatorName(profile.name);
      })
      .catch(function (err) {
        console.warn('[Dashboard] Profile load failed:', err.message);
      });

    var pagesDone = DashboardApi.listPages()
      .then(function (pages) {
        state.pages = pages;
      })
      .catch(function (err) {
        Notifications.error('Failed to load your pages: ' + err.message);
        state.pages = [];
      });

    // Hide spinner only when BOTH calls have settled
    Promise.all([profileDone, pagesDone]).then(function () {
      DashboardRender.loading(false);
      DashboardRender.stats(state.pages);
      applyFilters();
    });
  }

  document.addEventListener('DOMContentLoaded', boot);

  // Expose for browser-console testing during Phase 1
  global.DashboardApp = { state: state, refresh: refresh, applyFilters: applyFilters };
})(window);
