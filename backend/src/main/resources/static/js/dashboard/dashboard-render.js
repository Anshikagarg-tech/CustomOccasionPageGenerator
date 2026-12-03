/**
 * ============================================================
 * dashboard-render.js — DOM rendering for the Creator Dashboard
 * Owner: Member 4
 *
 * Pure rendering: takes state, draws it. No API calls, no
 * business logic (that lives in dashboard.js / api-service.js).
 * All dynamic strings are escaped to keep it XSS-safe.
 * ============================================================
 */
(function (global) {
  'use strict';

  function esc(value) {
    return String(value == null ? '' : value).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }

  function $(sel) { return document.querySelector(sel); }

  var DashboardRender = {

    /** Render the creator profile chip in the topbar. */
    creatorProfile: function (profile) {
      var host = $('#creatorProfile');
      if (!host) return;
      var initials = (profile.name || '?')
        .split(/\s+/)
        .map(function (w) { return w.charAt(0); })
        .slice(0, 2)
        .join('')
        .toUpperCase();
      host.innerHTML =
        '<div>' +
          '<div class="profile-name">' + esc(profile.name) + '</div>' +
          '<div class="profile-email">' + esc(profile.email) + '</div>' +
        '</div>' +
        '<span class="profile-avatar" aria-hidden="true">' + esc(initials) + '</span>';
    },

    /** Render the welcome name. */
    creatorName: function (name) {
      var el = $('#creatorName');
      if (el) el.textContent = name || 'Creator';
    },

    /** Render the four stat cards. */
    stats: function (pages) {
      var host = $('#statsGrid');
      if (!host) return;
      var published = pages.filter(function (p) { return p.status === 'published'; }).length;
      var drafts = pages.filter(function (p) { return p.status === 'draft'; }).length;
      var views = pages.reduce(function (sum, p) { return sum + (p.views || 0); }, 0);

      var cards = [
        { label: 'Total Pages', value: pages.length, cls: '' },
        { label: 'Published', value: published, cls: 'stat-card--success' },
        { label: 'Drafts', value: drafts, cls: 'stat-card--warning' },
        { label: 'Total Views', value: views, cls: 'stat-card--primary' }
      ];

      host.innerHTML = cards.map(function (c) {
        return '<div class="stat-card ' + c.cls + '">' +
                 '<div class="stat-card__label">' + esc(c.label) + '</div>' +
                 '<div class="stat-card__value">' + esc(c.value) + '</div>' +
               '</div>';
      }).join('');
    },

    /** Show / hide the loading indicator. */
    loading: function (visible) {
      var el = $('#loadingIndicator');
      if (el) el.hidden = !visible;
    },

    /**
     * Render the collection of occasion page cards.
     * `pages` is the already-filtered list.
     * `hasActiveFilter` (bool) selects the empty-state message.
     */
    cards: function (pages, hasActiveFilter) {
      var grid = $('#cardsGrid');
      var empty = $('#emptyState');
      var count = $('#resultCount');
      if (!grid) return;

      if (count) count.textContent = pages.length + (pages.length === 1 ? ' page' : ' pages');

      if (!pages.length) {
        grid.innerHTML = '';
        if (empty) {
          var searching = hasActiveFilter;
          var text = $('#emptyStateText');
          if (text) {
            text.textContent = searching
                ? 'No occasion pages match your search or filter. Try different keywords or clear the filter.'
                : 'Create your first occasion page and it will appear here.';
          }
          empty.hidden = false;
        }
        return;
      }
      if (empty) empty.hidden = true;

      grid.innerHTML = pages.map(function (p) {
        var statusLabel = p.status === 'published' ? 'Published' : 'Draft';
        return '' +
        '<article class="occasion-card" data-id="' + esc(p.id) + '">' +
          '<div class="occasion-card__accent occasion-card__accent--theme-' + esc(p.theme) + '"></div>' +
          '<div class="occasion-card__body">' +
            '<div class="occasion-card__header">' +
              '<h3 class="occasion-card__title">' + esc(p.title) + '</h3>' +
              '<span class="status-pill status-pill--' + esc(p.status) + '">' + statusLabel + '</span>' +
            '</div>' +
            '<div class="occasion-card__meta">' +
              '<div class="meta-row">Type: <strong>' + esc(p.type) + '</strong></div>' +
              '<div class="meta-row">Theme: <strong>' + esc(p.theme) + '</strong></div>' +
              '<div class="meta-row">Created: <strong>' + esc(p.createdAt) + '</strong></div>' +
              '<div class="meta-row">URL: <span class="occasion-card__slug">/' + esc(p.slug) + '</span></div>' +
            '</div>' +
            '<div class="occasion-card__views">&#128065; ' + esc(p.views || 0) + ' views</div>' +
          '</div>' +
          '<div class="occasion-card__actions">' +
            '<button class="card-action" data-action="view" data-id="' + esc(p.id) + '">View</button>' +
            '<button class="card-action" data-action="edit" data-id="' + esc(p.id) + '">Edit</button>' +
            '<button class="card-action" data-action="duplicate" data-id="' + esc(p.id) + '">Duplicate</button>' +
            (p.status === 'draft'
              ? '<button class="card-action card-action--publish" data-action="publish" data-id="' + esc(p.id) + '">Publish</button>'
              : '<button class="card-action card-action--unpublish" data-action="unpublish" data-id="' + esc(p.id) + '">Unpublish</button>') +
            '<button class="card-action card-action--danger" data-action="delete" data-id="' + esc(p.id) + '">Delete</button>' +
          '</div>' +
        '</article>';
      }).join('');
    }
  };

  global.DashboardRender = DashboardRender;
  global.DashboardRenderEsc = esc; // internal use
})(window);
