/**
 * ============================================================
 * dashboard-actions.js — Page-level user actions
 * Owner: Member 4 — Creator Dashboard
 *
 * Handles View / Edit / Duplicate / Publish / Unpublish / Delete.
 * All operations go through DashboardApi (mock in Phase 1 —
 * nothing is persisted on any server).
 * ============================================================
 */
(function (global) {
  'use strict';

  function $(sel) { return document.querySelector(sel); }

  var OCCASION_TYPES = ['Birthday', 'Wedding', 'Farewell', 'Graduation', 'Corporate', 'Celebration'];
  var THEMES = ['birthday', 'wedding', 'farewell', 'graduation', 'corporate'];

  function esc(value) {
    return String(value == null ? '' : value).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }

  /* ---------------------------------------------------------
   * Confirmation modal (Promise-based)
   * ------------------------------------------------------- */
  function confirmDialog(title, message, okLabel) {
    return new Promise(function (resolve) {
      var modal = $('#confirmModal');
      var okBtn = $('#confirmOkBtn');
      var cancelBtn = $('#confirmCancelBtn');
      var titleEl = $('#confirmModalTitle');
      var msgEl = $('#confirmModalMessage');

      titleEl.textContent = title;
      msgEl.textContent = message;
      okBtn.textContent = okLabel || 'Confirm';

      modal.hidden = false;
      okBtn.focus();

      function close(result) {
        modal.hidden = true;
        okBtn.removeEventListener('click', onOk);
        cancelBtn.removeEventListener('click', onCancel);
        modal.querySelectorAll('[data-modal-close]').forEach(function (el) {
          el.removeEventListener('click', onCancel);
        });
        document.removeEventListener('keydown', onKey);
        resolve(result);
      }
      function onOk() { close(true); }
      function onCancel() { close(false); }
      function onKey(e) { if (e.key === 'Escape') close(false); }

      okBtn.addEventListener('click', onOk);
      cancelBtn.addEventListener('click', onCancel);
      modal.querySelectorAll('[data-modal-close]').forEach(function (el) {
        el.addEventListener('click', onCancel);
      });
      document.addEventListener('keydown', onKey);
    });
  }

  /* ---------------------------------------------------------
   * Edit modal (temporary MOCK editing — Phase 1)
   * ------------------------------------------------------- */
  function fillSelect(select, options, selected) {
    select.innerHTML = options.map(function (o) {
      var isSel = o === selected ? ' selected' : '';
      return '<option value="' + esc(o) + '"' + isSel + '>' + esc(o) + '</option>';
    }).join('');
  }

  function openEditModal(page) {
    var modal = $('#editModal');
    var form = $('#editForm');
    var titleInput = $('#editTitle');
    var typeSelect = $('#editType');
    var themeSelect = $('#editTheme');

    fillSelect(typeSelect, OCCASION_TYPES, page.type);
    fillSelect(themeSelect, THEMES, page.theme);
    titleInput.value = page.title;

    modal.hidden = false;
    titleInput.focus();

    function close() {
      modal.hidden = true;
      form.reset();
      form.removeEventListener('submit', onSubmit);
      modal.querySelectorAll('[data-edit-close]').forEach(function (el) {
        el.removeEventListener('click', close);
      });
      document.removeEventListener('keydown', onKey);
    }
    function onKey(e) { if (e.key === 'Escape') close(); }
    function onSubmit(e) {
      e.preventDefault();
      var changes = {
        title: titleInput.value.trim(),
        type: typeSelect.value,
        theme: themeSelect.value
      };
      if (!changes.title) {
        Notifications.error('Title cannot be empty.');
        titleInput.focus();
        return;
      }
      DashboardApi.updatePage(page.id, changes)
        .then(function () {
          close();
          Notifications.success('"' + changes.title + '" updated. ' +
            'Mock mode: saved to this browser session only.');
          DashboardActions._refresh();
        })
        .catch(function (err) {
          Notifications.error('Update failed: ' + err.message);
        });
    }

    form.addEventListener('submit', onSubmit);
    modal.querySelectorAll('[data-edit-close]').forEach(function (el) {
      el.addEventListener('click', close);
    });
    document.addEventListener('keydown', onKey);
  }

  /* ---------------------------------------------------------
   * Mock public-page preview (Member 3's route not integrated)
   * ------------------------------------------------------- */
  function openMockPublicPage(page) {
    var html =
      '<!DOCTYPE html><html><head><meta charset="utf-8">' +
      '<title>' + esc(page.title) + ' — Mock Preview</title>' +
      '<style>body{font-family:Segoe UI,system-ui,sans-serif;background:#f3f5f9;' +
      'display:flex;min-height:100vh;align-items:center;justify-content:center;margin:0}' +
      '.card{background:#fff;border:1px solid #e2e8f0;border-radius:12px;padding:40px 48px;' +
      'max-width:420px;text-align:center;box-shadow:0 8px 24px rgba(15,23,42,.12)}' +
      'h1{margin:0 0 6px;font-size:22px;color:#1e293b}' +
      '.muted{color:#64748b;font-size:14px;margin:2px 0}' +
      '.badge{display:inline-block;margin-top:18px;padding:4px 12px;background:#fffbeb;' +
      'border:1px solid #d97706;color:#92400e;font-size:11px;font-weight:700;' +
      'letter-spacing:1px;border-radius:6px}</style></head><body>' +
      '<div class="card">' +
        '<h1>' + esc(page.title) + '</h1>' +
        '<p class="muted">' + esc(page.type) + ' &middot; theme: ' + esc(page.theme) + '</p>' +
        '<p class="muted">/' + esc(page.slug) + '</p>' +
        '<p class="muted">Status: ' + esc(page.status) + '</p>' +
        '<span class="badge">MOCK PREVIEW — MEMBER 3 PUBLIC PAGE NOT INTEGRATED</span>' +
      '</div></body></html>';

    var win = window.open('', '_blank');
    if (win) {
      win.document.write(html);
      win.document.close();
    } else {
      Notifications.info(
        'The pop-up preview was blocked by the browser. The real public page ' +
        '"/p/' + page.slug + '" will be available once Member 3\'s public-page ' +
        'route is integrated (not available in the Phase 1 mock version).');
    }
  }

  /* ---------------------------------------------------------
   * Actions
   * ------------------------------------------------------- */
  var DashboardActions = {

    confirm: confirmDialog,

    init: function (callbacks) {
      // callbacks: { refresh(), getPage(id) }
      this._refresh = callbacks.refresh;
      this._getPage = callbacks.getPage;
    },

    findById: function (id) {
      return this._getPage(Number(id));
    },

    /** View: open the mock public-page preview. */
    view: function (id) {
      var page = this.findById(id);
      if (!page) return;
      openMockPublicPage(page);
    },

    /** Edit: temporary mock editing modal (Phase 1). */
    edit: function (id) {
      var page = this.findById(id);
      if (!page) return;
      openEditModal(page);
    },

    /** Duplicate: mock in-memory operation. */
    duplicate: function (id) {
      var page = this.findById(id);
      if (!page) return;
      DashboardApi.duplicatePage(page.id)
        .then(function () {
          Notifications.success('Duplicated "' + page.title + '" as a new draft. ' +
            'Mock mode: change exists in this browser session only.');
          DashboardActions._refresh();
        })
        .catch(function (err) { Notifications.error(err.message); });
    },

    /** Publish (no confirmation needed — non-destructive). */
    publish: function (id) {
      var page = this.findById(id);
      if (!page) return;
      DashboardApi.publishPage(page.id)
        .then(function () {
          Notifications.success('"' + page.title + '" is now published. ' +
            'Mock mode: status changed in this browser session only.');
          DashboardActions._refresh();
        })
        .catch(function (err) { Notifications.error('Publish failed: ' + err.message); });
    },

    /** Unpublish with confirmation. */
    unpublish: function (id) {
      var page = this.findById(id);
      if (!page) return;
      confirmDialog(
        'Unpublish "' + page.title + '"?',
        'The page will be removed from its public URL (/p/' + page.slug +
        ') and returned to draft status. Existing recipients with the link will ' +
        'no longer see it.\n\nMock mode: in-browser change only.',
        'Unpublish'
      ).then(function (ok) {
        if (!ok) return;
        DashboardApi.unpublishPage(page.id)
          .then(function () {
            Notifications.success('"' + page.title + '" is back to draft. ' +
              'Mock mode: session-only change.');
            DashboardActions._refresh();
          })
          .catch(function (err) { Notifications.error('Unpublish failed: ' + err.message); });
      });
    },

    /** Delete with confirmation. */
    remove: function (id) {
      var page = this.findById(id);
      if (!page) return;
      confirmDialog(
        'Delete "' + page.title + '"?',
        'This permanently removes the occasion page (/p/' + page.slug +
        ') and its unique URL. This action cannot be undone.\n\n' +
        'Mock mode: the page is removed from this browser session only — ' +
        'no data is deleted from any database.',
        'Delete page'
      ).then(function (ok) {
        if (!ok) return;
        DashboardApi.deletePage(page.id)
          .then(function () {
            Notifications.success('"' + page.title + '" deleted. ' +
              'Mock mode: session-only change.');
            DashboardActions._refresh();
          })
          .catch(function (err) { Notifications.error('Delete failed: ' + err.message); });
      });
    }
  };

  global.DashboardActions = DashboardActions;
})(window);
