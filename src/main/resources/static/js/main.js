// Gentle reveal-on-scroll animation (fade/slide; images included).
// Robust version: content must NEVER stay invisible — e.g. when the page is
// opened directly at /#service, when layout shifts as images load, or
// if IntersectionObserver misses an element. Reduced-motion users see
// everything immediately, with no animation.
(function () {
  var revealEls = Array.prototype.slice.call(document.querySelectorAll('.reveal'));

  function show(el) { el.classList.add('visible'); }
  function showAll() { revealEls.forEach(function (el) { show(el); el.classList.add('in-view'); }); }

  // Reveal everything inside the section named by the URL hash (#service etc.)
  function showHashTarget() {
    if (!location.hash) return;
    var target = null;
    try { target = document.querySelector(location.hash); } catch (e) { /* bad hash */ }
    if (!target) return;
    revealEls.forEach(function (el) {
      if (el === target || target.contains(el)) show(el);
    });
  }

  // Reveal anything already at/above the bottom of the viewport.
  function showInViewport() {
    var limit = window.innerHeight * 1.05;
    revealEls.forEach(function (el) {
      if (!el.classList.contains('visible') && el.getBoundingClientRect().top < limit) show(el);
    });
  }

  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches ||
      !('IntersectionObserver' in window)) {
    showAll();
    return;
  }

  var observer = new IntersectionObserver(function (entries) {
    entries.forEach(function (e) {
      if (e.isIntersecting) show(e.target);
      // Ken Burns runs only while the image is on screen (mobile friendly).
      e.target.classList.toggle('in-view', e.isIntersecting);
    });
  }, { threshold: 0.01, rootMargin: '0px 0px 12% 0px' });
  revealEls.forEach(function (el) { observer.observe(el); });

  // Direct load at /#service (or any hash): show that section at once, and
  // re-align the scroll position after images finish loading and
  // stop shifting the layout (scroll-margin-top in CSS clears the sticky nav).
  function alignHash() {
    if (!location.hash) return;
    var target = null;
    try { target = document.querySelector(location.hash); } catch (e) { /* bad hash */ }
    if (target) target.scrollIntoView({ behavior: 'auto', block: 'start' });
  }
  showHashTarget();
  showInViewport();
  window.addEventListener('load', function () { showHashTarget(); showInViewport(); alignHash(); });
  window.addEventListener('hashchange', function () { showHashTarget(); showInViewport(); });
  // Safety net: nothing may remain hidden for long, whatever happens.
  setTimeout(function () { showHashTarget(); showInViewport(); }, 800);
  setTimeout(showAll, 3500);
})();

// ---------- 3 tap-to-change themes (exact Space behaviour) ----------
// Small "Change Look" button above WhatsApp Us; each tap cycles
// 1 Blue-Violet Glass -> 2 Vaporwave Pastel -> 3 Cyan Teal -> 1 ...
// Like the Space website, the theme is NOT saved: reload resets to Blue-Violet.
(function () {
  var THEMES = ['blueviolet', 'vaporwave', 'cyan'];
  var NAMES = { 'blueviolet': 'Blue-Violet Glass', 'vaporwave': 'Vaporwave Pastel', 'cyan': 'Cyan Teal' };
  var current = 'blueviolet';
  function applyTheme(name) {
    if (THEMES.indexOf(name) === -1) name = 'blueviolet';
    document.documentElement.setAttribute('data-theme', name);
    var idx = THEMES.indexOf(name);
    document.querySelectorAll('.theme-dots .dot').forEach(function (d, i) {
      d.classList.toggle('on', i === idx);
    });
    var btn = document.getElementById('themeBtn');
    if (btn) btn.setAttribute('aria-label', 'Change Look — current theme ' + NAMES[name] + ', tap to change');
    return name;
  }
  current = applyTheme('blueviolet');
  var themeBtn = document.getElementById('themeBtn');
  if (!themeBtn) return;
  themeBtn.addEventListener('click', function () {
    current = applyTheme(THEMES[(THEMES.indexOf(current) + 1) % THEMES.length]);
  });
})();

// ---------- service category filter (matches Space) ----------
(function () {
  var pills = document.querySelectorAll('.filter-pill');
  if (!pills.length) return;
  pills.forEach(function (pill) {
    pill.addEventListener('click', function () {
      pills.forEach(function (p) { p.classList.remove('active'); p.setAttribute('aria-pressed', 'false'); });
      pill.classList.add('active'); pill.setAttribute('aria-pressed', 'true');
      var f = pill.getAttribute('data-filter');
      document.querySelectorAll('.grid .card[data-category]').forEach(function (card) {
        var show = f === 'all' || card.getAttribute('data-category') === f;
        card.classList.toggle('hide', !show);
        if (show) card.classList.add('visible');
      });
    });
  });
})();

// ---------- Get A Quote via WhatsApp (like Space; DB enquiry form unchanged) ----------
(function () {
  var btn = document.getElementById('whatsappQuote');
  if (!btn) return;
  btn.addEventListener('click', function () {
    function v(id) { var el = document.getElementById(id); return el ? el.value.trim() : ''; }
    var lines = ['Hello The Digital India, I want a quote.'];
    if (v('name')) lines.push('Name: ' + v('name'));
    if (v('phone')) lines.push('Phone: ' + v('phone'));
    if (v('email')) lines.push('Email: ' + v('email'));
    if (v('service')) lines.push('Service: ' + v('service'));
    if (v('message')) lines.push('Message: ' + v('message'));
    window.open('https://wa.me/917066660010?text=' + encodeURIComponent(lines.join('\n')), '_blank', 'noopener');
  });
})();

// ---------- glossy glass mouse cursor ----------
// Decorative frosted-glass orb + dot + trailing glow following the mouse.
// Native cursor stays visible. Public site only (floating actions present);
// disabled for touch / coarse pointers and reduced-motion users.
(function () {
  if (!document.querySelector('.floating-actions')) return; // skip admin
  if (window.matchMedia('(hover: none), (pointer: coarse)').matches) return;
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

  var glow = document.createElement('div'); glow.className = 'glossy-cursor-glow';
  var ring = document.createElement('div'); ring.className = 'glossy-cursor';
  var dot = document.createElement('div'); dot.className = 'glossy-cursor-dot';
  var arc = document.createElement('div'); arc.className = 'glossy-cursor-arc';
  arc.setAttribute('aria-hidden', 'true'); ring.appendChild(arc);
  [glow, ring, dot].forEach(function (el) {
    el.setAttribute('aria-hidden', 'true');
    document.body.appendChild(el);
  });

  var mx = -100, my = -100;          // mouse position
  var rx = -100, ry = -100;          // ring (lerped)
  var gx = -100, gy = -100;          // glow (slower lerp = trail)
  var shown = false, raf = null;

  function frame() {
    rx += (mx - rx) * 0.22;
    ry += (my - ry) * 0.22;
    gx += (mx - gx) * 0.08;
    gy += (my - gy) * 0.08;
    ring.style.transform = 'translate3d(' + rx + 'px,' + ry + 'px,0)';
    glow.style.transform = 'translate3d(' + gx + 'px,' + gy + 'px,0)';
    dot.style.transform = 'translate3d(' + mx + 'px,' + my + 'px,0)';
    if (Math.abs(mx - rx) > 0.1 || Math.abs(my - ry) > 0.1 ||
        Math.abs(mx - gx) > 0.1 || Math.abs(my - gy) > 0.1) {
      raf = requestAnimationFrame(frame);
    } else { raf = null; }
  }
  function kick() { if (!raf) raf = requestAnimationFrame(frame); }
  function show(on) {
    if (shown === on) return; shown = on;
    [glow, ring, dot].forEach(function (el) { el.classList.toggle('is-visible', on); });
  }

  document.addEventListener('mousemove', function (e) {
    mx = e.clientX; my = e.clientY;
    if (!shown) { rx = gx = mx; ry = gy = my; show(true); }
    kick();
  }, { passive: true });
  document.addEventListener('mouseleave', function () { show(false); });
  document.addEventListener('mousedown', function () {
    ring.classList.add('is-down'); dot.classList.add('is-down');
  });
  document.addEventListener('mouseup', function () {
    ring.classList.remove('is-down'); dot.classList.remove('is-down');
  });

  var HOVER = 'a,button,.card,.stat,.theme-option,.theme-btn,.whatsapp-btn,label,[role="button"],input[type="submit"],input[type="checkbox"],input[type="radio"],select';
  var TEXT = 'input:not([type="submit"]):not([type="checkbox"]):not([type="radio"]),textarea,[contenteditable="true"]';
  document.addEventListener('mouseover', function (e) {
    ring.classList.toggle('is-hover', !!e.target.closest(HOVER));
    ring.classList.toggle('is-text', !!e.target.closest(TEXT));
  }, { passive: true });
})();

// ---------- box shine: highlight follows mouse inside boxes ----------
(function () {
  if (window.matchMedia('(hover: none), (pointer: coarse)').matches) return;
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  document.querySelectorAll('.card,.stat,.panel,form.enquiry,.info-line').forEach(function (box) {
    box.addEventListener('pointermove', function (e) {
      var r = box.getBoundingClientRect();
      box.style.setProperty('--mx', ((e.clientX - r.left) / r.width * 100) + '%');
      box.style.setProperty('--my', ((e.clientY - r.top) / r.height * 100) + '%');
    }, { passive: true });
    box.addEventListener('pointerleave', function () {
      box.style.setProperty('--mx', '50%');
      box.style.setProperty('--my', '50%');
    }, { passive: true });
  });
})();
