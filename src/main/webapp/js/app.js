(function () {
  'use strict';
  var loader = document.getElementById('loader');
  function showLoader() { if (loader) loader.classList.remove('d-none'); }
  window.addEventListener('pageshow', function () { if (loader) loader.classList.add('d-none'); });

  // ---- Bootstrap client-side validation (+ password confirmation) ----
  document.querySelectorAll('form.needs-validation').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      var pw = form.querySelector('[name=password]');
      var cf = form.querySelector('[name=confirmPassword]');
      if (pw && cf) { cf.setCustomValidity(pw.value !== cf.value ? 'Passwords do not match' : ''); }
      if (!form.checkValidity()) {
        e.preventDefault();
        e.stopPropagation();
        form.classList.add('was-validated');
      }
    });
  });

  // ---- Confirmation dialog for destructive actions ----
  var modalEl = document.getElementById('confirmModal');
  var modal = modalEl && window.bootstrap ? new bootstrap.Modal(modalEl) : null;
  var pending = null;
  document.querySelectorAll('form.js-confirm').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      e.preventDefault();
      pending = form;
      var msg = document.getElementById('confirmMessage');
      if (msg) msg.textContent = form.getAttribute('data-message') || 'Are you sure?';
      if (modal) { modal.show(); } else if (window.confirm(form.getAttribute('data-message') || 'Are you sure?')) { form.submit(); }
    });
  });
  var yes = document.getElementById('confirmYes');
  if (yes) yes.addEventListener('click', function () {
    if (pending) { if (modal) modal.hide(); showLoader(); pending.submit(); pending = null; }
  });

  // ---- Loading indicator on any submitted form ----
  document.addEventListener('submit', function (e) { if (!e.defaultPrevented) showLoader(); });

  // ---- Booking: live amount estimate ----
  var rateEl = document.getElementById('hourlyRate');
  var durEl = document.getElementById('duration');
  var amtEl = document.getElementById('amountPreview');
  function calc() {
    if (!rateEl || !durEl || !amtEl) return;
    var r = parseFloat(rateEl.getAttribute('data-rate'));
    var d = parseInt(durEl.value, 10);
    amtEl.textContent = (isNaN(r) || isNaN(d)) ? '-' : '\u20B9' + (r * d / 60).toFixed(2);
  }
  if (durEl) { durEl.addEventListener('change', calc); calc(); }

  // ---- Availability form: end must be after start ----
  var s = document.getElementById('slotStart'), en = document.getElementById('slotEnd');
  function checkSlot() { if (s && en) en.setCustomValidity(en.value && s.value && en.value <= s.value ? 'End time must be after start time' : ''); }
  if (s && en) { s.addEventListener('change', checkSlot); en.addEventListener('change', checkSlot); }

  // ---- Sidebar toggle (mobile) ----
  var toggle = document.getElementById('sidebarToggle');
  if (toggle) toggle.addEventListener('click', function () { document.getElementById('sidebar').classList.toggle('open'); });

  // ---- Auto-dismiss alerts ----
  setTimeout(function () {
    if (!window.bootstrap) return;
    document.querySelectorAll('.alert-dismissible').forEach(function (a) { bootstrap.Alert.getOrCreateInstance(a).close(); });
  }, 6000);
})();
