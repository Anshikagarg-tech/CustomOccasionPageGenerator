/**
 * ============================================================
 * notifications.js — Toast notifications
 * Owner: Member 4 — Creator Dashboard
 *
 * Notifications.notify(message, 'success' | 'error')
 * Toasts auto-dismiss after 4s and are closable.
 * ============================================================
 */
(function (global) {
  'use strict';

  var TOAST_MS = 4000;

  function region() { return document.getElementById('toastRegion'); }

  function create(message, type) {
    var host = region();
    if (!host) { console.log('[notify]', type, message); return; }

    var toast = document.createElement('div');
    toast.className = 'toast toast--' + (type || 'success');
    toast.setAttribute('role', 'status');

    var msg = document.createElement('span');
    msg.className = 'toast__msg';
    msg.innerHTML = message; // callers pass trusted strings

    var close = document.createElement('button');
    close.className = 'toast__close';
    close.setAttribute('aria-label', 'Dismiss notification');
    close.innerHTML = '&times;';

    var timer = setTimeout(dismiss, TOAST_MS);

    close.addEventListener('click', function () {
      clearTimeout(timer);
      dismiss();
    });

    function dismiss() {
      toast.classList.add('is-hiding');
      setTimeout(function () { toast.remove(); }, 220);
    }

    toast.appendChild(msg);
    toast.appendChild(close);
    host.appendChild(toast);
  }

  global.Notifications = {
    show: create,
    success: function (m) { create(m, 'success'); },
    error: function (m) { create(m, 'error'); },
    info: function (m) { create(m, 'info'); }
  };
})(window);
