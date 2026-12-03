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
      var isPub = function (p) { return String(p.status).toUpperCase() === 'PUBLISHED'; };
      var published = pages.filter(isPub).length;
      var drafts = pages.filter(function (p) { return !isPub(p); }).length;
      var views = pages.reduce(function (sum, p) { return sum + (p.viewCount || 0); }, 0);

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
          var text = $('#emptyStateText');
          if (text) {
            text.textContent = hasActiveFilter
                ? 'No occasion pages match your search or filter. Try different keywords or clear the filter.'
                : 'Create your first occasion page and it will appear here.';
          }
          empty.hidden = false;
        }
        return;
      }
      if (empty) empty.hidden = true;

      grid.innerHTML = pages.map(function (p) {
        // Real backend uses DRAFT / PUBLISHED (uppercase); mock mirrors it.
        var isPublished = String(p.status).toUpperCase() === 'PUBLISHED';
        var statusClass = isPublished ? 'published' : 'draft';
        var statusLabel = isPublished ? 'Published' : 'Draft';
        var created = (p.createdAt || '').slice(0, 10);
        var accent = String(p.templateCode || 'default').replace(/[^a-z0-9-]/gi, '');
        return '' +
        '<article class="occasion-card" data-id="' + esc(p.id) + '">' +
          '<div class="occasion-card__accent occasion-card__accent--' + esc(accent) + '"></div>' +
          '<div class="occasion-card__body">' +
            '<div class="occasion-card__header">' +
              '<h3 class="occasion-card__title">' + esc(p.title) + '</h3>' +
              '<span class="status-pill status-pill--' + statusClass + '">' + statusLabel + '</span>' +
            '</div>' +
            '<div class="occasion-card__meta">' +
              '<div class="meta-row">Type: <strong>' + esc(p.occasionType) + '</strong></div>' +
              '<div class="meta-row">Template: <strong>' + esc(p.templateName || p.templateCode || '—') + '</strong></div>' +
              '<div class="meta-row">Recipient: <strong>' + esc(p.recipientName || '—') + '</strong></div>' +
              '<div class="meta-row">Event date: <strong>' + esc(p.eventDate || 'TBD') + '</strong></div>' +
              '<div class="meta-row">Created: <strong>' + esc(created) + '</strong></div>' +
              '<div class="meta-row">URL: <span class="occasion-card__slug">/p/' + esc(p.slug) + '</span></div>' +
            '</div>' +
            '<div class="occasion-card__views">&#128065; ' + esc(p.viewCount || 0) + ' views</div>' +
          '</div>' +
          '<div class="occasion-card__actions">' +
            '<button class="card-action" data-action="view" data-id="' + esc(p.id) + '">View</button>' +
            '<button class="card-action" data-action="edit" data-id="' + esc(p.id) + '">Edit</button>' +
            '<button class="card-action" data-action="duplicate" data-id="' + esc(p.id) + '">Duplicate</button>' +
            (isPublished
              ? '<button class="card-action card-action--unpublish" data-action="unpublish" data-id="' + esc(p.id) + '">Unpublish</button>'
              : '<button class="card-action card-action--publish" data-action="publish" data-id="' + esc(p.id) + '">Publish</button>') +
            (isPublished && p.qrCodeUrl
              ? '<a class="card-action" href="' + esc(p.qrCodeUrl) + '" download>QR code</a>'
              : '') +
            '<button class="card-action card-action--danger" data-action="delete" data-id="' + esc(p.id) + '">Delete</button>' +
          '</div>' +
        '</article>';
      }).join('');
    }
  };

  global.DashboardRender = DashboardRender;
  global.DashboardRenderEsc = esc; // internal use
})(window);
