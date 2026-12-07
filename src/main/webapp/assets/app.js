// Faculty Portal: the little JavaScript the pages need. Everything works without it,
// apart from adding more class-cover rows on the leave form.
(function () {
  'use strict';

  // "Add another class" on the leave form copies the hidden template row.
  var add = document.getElementById('add-slot');
  var list = document.getElementById('slots');
  var template = document.getElementById('slot-template');
  if (add && list && template) {
    add.hidden = false;
    add.addEventListener('click', function () {
      list.appendChild(template.content.cloneNode(true));
      var rows = list.querySelectorAll('.slot');
      var last = rows[rows.length - 1];
      var first = last && last.querySelector('input, select');
      if (first) { first.focus(); }
    });
    list.addEventListener('click', function (event) {
      var button = event.target.closest('[data-remove-slot]');
      if (button) { button.closest('.slot').remove(); }
    });
  }

  // Half-day leave is one date, so hide "last day" for it.
  var kind = document.getElementById('kind');
  var end = document.getElementById('end-field');
  function syncEnd() {
    if (kind && end) {
      var half = kind.value === 'HALF_CASUAL';
      end.hidden = half;
      end.querySelector('input').required = !half;
    }
  }
  if (kind) { kind.addEventListener('change', syncEnd); syncEnd(); }

  // Ask before something that can't be undone.
  document.addEventListener('submit', function (event) {
    var message = event.target.getAttribute('data-confirm');
    if (message && !window.confirm(message)) { event.preventDefault(); }
  });

  // Live count of picked subjects.
  var counter = document.getElementById('picked-count');
  if (counter) {
    var boxes = document.querySelectorAll('input[name="subject"]');
    var update = function () {
      var n = 0;
      boxes.forEach(function (b) { if (b.checked) { n++; } });
      counter.textContent = n;
    };
    boxes.forEach(function (b) { b.addEventListener('change', update); });
    update();
  }
})();
document.addEventListener('click', function (event) {
  if (event.target.closest('[data-print]')) { window.print(); }
});
