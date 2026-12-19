/* ==========================================================================
   Aurora Wave — 3D Flowing Topographic Ribbon Mesh & Bokeh Engine
   Pure HTML5 Canvas + Vanilla JS + jQuery (zero external 3D dependencies)
   ========================================================================== */

(function () {
  var THEME_KEY = 'darshan_aurora_theme_v4';

  function getSavedTheme() {
    try {
      return localStorage.getItem(THEME_KEY) || 'dark';
    } catch (e) {
      return 'dark';
    }
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    var btns = document.querySelectorAll('.theme-btn');
    for (var i = 0; i < btns.length; i++) {
      btns[i].textContent = theme === 'dark' ? '☀' : '☾';
      btns[i].setAttribute('aria-label', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode');
    }
  }

  applyTheme(getSavedTheme());

  /* ===== 3D Flowing Aurora Ribbon Wave Mesh + Depth-of-Field Bokeh Orbs ===== */
  function init3DAuroraWave() {
    var canvas = document.createElement('canvas');
    canvas.id = 'bg-3d';
    canvas.setAttribute('aria-hidden', 'true');
    document.body.insertBefore(canvas, document.body.firstChild);

    var ctx = canvas.getContext('2d');
    if (!ctx) return;

    var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var isMobile = window.innerWidth < 768;

    var w = 0, h = 0;
    function resize() {
      var dpr = Math.min(window.devicePixelRatio || 1, 2);
      w = window.innerWidth;
      h = window.innerHeight;
      canvas.width = Math.floor(w * dpr);
      canvas.height = Math.floor(h * dpr);
      canvas.style.width = w + 'px';
      canvas.style.height = h + 'px';
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      isMobile = w < 768;
    }
    resize();
    window.addEventListener('resize', resize);

    var pointer = { x: 0, y: 0, tx: 0, ty: 0 };
    window.addEventListener('mousemove', function (e) {
      pointer.tx = (e.clientX / Math.max(w, 1) - 0.5) * 2;
      pointer.ty = (e.clientY / Math.max(h, 1) - 0.5) * 2;
    }, { passive: true });

    // Ambient floating depth-of-field bokeh spheres
    var bokehCount = isMobile ? 7 : 12;
    var bokehOrbs = [];
    for (var b = 0; b < bokehCount; b++) {
      bokehOrbs.push({
        x: Math.random(),
        y: Math.random() * 0.72,
        r: 26 + Math.random() * 68,
        vx: (Math.random() - 0.5) * 0.00018,
        vy: (Math.random() - 0.5) * 0.00012,
        hue: b % 3 === 0 ? 'teal' : (b % 3 === 1 ? 'sapphire' : 'lavender'),
        phase: Math.random() * Math.PI * 2
      });
    }

    var t = 0;

    function projectWavePoint(gx, gz, cols, rows, time, px, py) {
      // Normalized grid centered on X, sweeping away in Z
      var nx = (gx / (cols - 1) - 0.5) * 2;
      var nz = gz / (rows - 1); // 0 = near camera, 1 = horizon

      // Layered silky harmonic terrain waves
      var wave1 = Math.sin(nx * 3.4 + time * 0.95 + nz * 2.2) * 0.42;
      var wave2 = Math.cos(nx * 2.1 - time * 0.65 - nz * 4.4) * 0.34;
      var wave3 = Math.sin((nx + nz) * 4.8 + time * 1.15) * 0.14;
      var yHeight = (wave1 + wave2 + wave3) * (0.55 + nz * 0.65);

      var worldX = nx * 6.8 + px * 0.85 * (1 - nz * 0.4);
      var worldZ = 1.6 + nz * 10.2;
      var worldY = 1.65 - yHeight + py * 0.45 * (1 - nz * 0.5);

      var fov = 4.6;
      var scale = fov / (fov + worldZ);

      return {
        x: w * 0.5 + worldX * (Math.min(w, h) * 0.27) * scale,
        y: h * 0.44 + worldY * (Math.min(w, h) * 0.27) * scale,
        scale: scale,
        crest: yHeight,
        nz: nz
      };
    }

    function drawFrame() {
      var dark = document.documentElement.getAttribute('data-theme') !== 'light';

      // 1. Clean atmospheric gradient sky
      var bgGrad = ctx.createLinearGradient(0, 0, 0, h);
      if (dark) {
        bgGrad.addColorStop(0, '#040712');
        bgGrad.addColorStop(0.52, '#071126');
        bgGrad.addColorStop(1, '#09182e');
      } else {
        bgGrad.addColorStop(0, '#f8fafc');
        bgGrad.addColorStop(0.55, '#eef3fb');
        bgGrad.addColorStop(1, '#e4eef9');
      }
      ctx.fillStyle = bgGrad;
      ctx.fillRect(0, 0, w, h);

      // 2. Smooth aurora glow clouds near the horizon
      var g1 = ctx.createRadialGradient(w * 0.28 + pointer.x * 36, h * 0.34, 10, w * 0.28, h * 0.34, Math.max(w, h) * 0.52);
      g1.addColorStop(0, dark ? 'rgba(59, 130, 246, 0.22)' : 'rgba(37, 99, 235, 0.11)');
      g1.addColorStop(1, 'transparent');
      ctx.fillStyle = g1;
      ctx.fillRect(0, 0, w, h);

      var g2 = ctx.createRadialGradient(w * 0.74 - pointer.x * 28, h * 0.52, 10, w * 0.74, h * 0.52, Math.max(w, h) * 0.48);
      g2.addColorStop(0, dark ? 'rgba(45, 212, 191, 0.2)' : 'rgba(13, 148, 136, 0.1)');
      g2.addColorStop(1, 'transparent');
      ctx.fillStyle = g2;
      ctx.fillRect(0, 0, w, h);

      var g3 = ctx.createRadialGradient(w * 0.52, h * 0.22 + pointer.y * 22, 10, w * 0.52, h * 0.22, Math.max(w, h) * 0.42);
      g3.addColorStop(0, dark ? 'rgba(167, 139, 250, 0.14)' : 'rgba(124, 58, 237, 0.07)');
      g3.addColorStop(1, 'transparent');
      ctx.fillStyle = g3;
      ctx.fillRect(0, 0, w, h);

      // 3. Soft floating depth-of-field Bokeh Glass Orbs
      for (var bi = 0; bi < bokehOrbs.length; bi++) {
        var o = bokehOrbs[bi];
        if (!reduceMotion) {
          o.x += o.vx;
          o.y += o.vy;
          if (o.x < -0.1) o.x = 1.1;
          if (o.x > 1.1) o.x = -0.1;
          if (o.y < -0.05) o.y = 0.75;
          if (o.y > 0.75) o.y = -0.05;
        }
        var ox = o.x * w + pointer.x * (18 + (bi % 4) * 8);
        var oy = o.y * h + Math.sin(t * 0.7 + o.phase) * 10 + pointer.y * 12;
        var col = o.hue === 'teal'
          ? (dark ? '45, 212, 191' : '13, 148, 136')
          : (o.hue === 'sapphire'
            ? (dark ? '96, 165, 250' : '37, 99, 235')
            : (dark ? '196, 181, 253' : '124, 58, 237'));

        var orbGrad = ctx.createRadialGradient(ox - o.r * 0.25, oy - o.r * 0.25, 2, ox, oy, o.r);
        orbGrad.addColorStop(0, 'rgba(' + col + ', ' + (dark ? 0.16 : 0.1) + ')');
        orbGrad.addColorStop(0.65, 'rgba(' + col + ', ' + (dark ? 0.05 : 0.03) + ')');
        orbGrad.addColorStop(1, 'transparent');
        ctx.fillStyle = orbGrad;
        ctx.beginPath();
        ctx.arc(ox, oy, o.r, 0, Math.PI * 2);
        ctx.fill();
      }

      // 4. 3D Flowing Aurora Ribbon Wave Mesh (back-to-front rows)
      var cols = isMobile ? 28 : 44;
      var rows = isMobile ? 18 : 26;
      var grid = [];
      for (var rz = 0; rz < rows; rz++) {
        var rowArr = [];
        for (var cx = 0; cx < cols; cx++) {
          rowArr.push(projectWavePoint(cx, rz, cols, rows, t, pointer.x, pointer.y));
        }
        grid.push(rowArr);
      }

      ctx.lineCap = 'round';
      for (var z = rows - 1; z >= 0; z--) {
        var fade = (1 - z / rows);
        var rowAlpha = (dark ? 0.16 : 0.12) + fade * (dark ? 0.56 : 0.38);

        // Glowing longitudinal ribbon line
        ctx.beginPath();
        for (var x = 0; x < cols; x++) {
          var p = grid[z][x];
          if (x === 0) ctx.moveTo(p.x, p.y);
          else ctx.lineTo(p.x, p.y);
        }

        var lineGrad = ctx.createLinearGradient(w * 0.1, 0, w * 0.9, 0);
        if (dark) {
          lineGrad.addColorStop(0, 'rgba(59, 130, 246, ' + rowAlpha.toFixed(3) + ')');
          lineGrad.addColorStop(0.5, 'rgba(45, 212, 191, ' + rowAlpha.toFixed(3) + ')');
          lineGrad.addColorStop(1, 'rgba(167, 139, 250, ' + rowAlpha.toFixed(3) + ')');
        } else {
          lineGrad.addColorStop(0, 'rgba(37, 99, 235, ' + rowAlpha.toFixed(3) + ')');
          lineGrad.addColorStop(0.5, 'rgba(13, 148, 136, ' + rowAlpha.toFixed(3) + ')');
          lineGrad.addColorStop(1, 'rgba(109, 40, 217, ' + rowAlpha.toFixed(3) + ')');
        }
        ctx.strokeStyle = lineGrad;
        ctx.lineWidth = 0.8 + fade * 1.45;
        ctx.stroke();

        // Cross-mesh perspective ribs (every 2nd column for calm clean look)
        if (z < rows - 1) {
          ctx.lineWidth = 0.55 + fade * 0.5;
          ctx.strokeStyle = dark
            ? 'rgba(148, 163, 184, ' + (fade * 0.18).toFixed(3) + ')'
            : 'rgba(30, 64, 175, ' + (fade * 0.1).toFixed(3) + ')';
          for (var c2 = 0; c2 < cols; c2 += 2) {
            var a = grid[z][c2];
            var bPt = grid[z + 1][c2];
            ctx.beginPath();
            ctx.moveTo(a.x, a.y);
            ctx.lineTo(bPt.x, bPt.y);
            ctx.stroke();
          }
        }

        // Luminous crest sparkle nodes
        for (var nx = 0; nx < cols; nx += 2) {
          var np = grid[z][nx];
          if (np.crest > 0.12) {
            var glowAlpha = Math.min(1, (np.crest - 0.1) * 1.2) * (0.28 + fade * 0.68);
            var radius = (1.1 + fade * 1.9);
            ctx.fillStyle = dark
              ? 'rgba(224, 242, 254, ' + glowAlpha.toFixed(3) + ')'
              : 'rgba(37, 99, 235, ' + (glowAlpha * 0.65).toFixed(3) + ')';
            ctx.beginPath();
            ctx.arc(np.x, np.y, radius, 0, Math.PI * 2);
            ctx.fill();
          }
        }
      }
    }

    function animate() {
      pointer.x += (pointer.tx - pointer.x) * 0.045;
      pointer.y += (pointer.ty - pointer.y) * 0.045;
      t += 0.015;
      drawFrame();
      if (!reduceMotion) requestAnimationFrame(animate);
    }

    if (reduceMotion) drawFrame();
    else animate();
  }

  /* ===== Typewriter Role Cycle ===== */
  function initTypewriter() {
    var els = document.querySelectorAll('[data-typewriter]');
    for (var i = 0; i < els.length; i++) {
      (function (el) {
        var raw = el.getAttribute('data-typewriter') || '';
        var words = raw.split('|').map(function (s) { return s.trim(); }).filter(Boolean);
        if (!words.length) return;
        var wi = 0, ci = 0, deleting = false;
        function tick() {
          var word = words[wi];
          el.textContent = deleting ? word.slice(0, ci--) : word.slice(0, ++ci);
          var delay = deleting ? 34 : 62;
          if (!deleting && ci === word.length) {
            deleting = true;
            delay = 1800;
          } else if (deleting && ci < 0) {
            deleting = false;
            wi = (wi + 1) % words.length;
            ci = 0;
            delay = 280;
          }
          setTimeout(tick, delay);
        }
        tick();
      })(els[i]);
    }
  }

  /* ===== Shared Interactive Behaviors (works with jQuery or offline JS) ===== */
  function initUI() {
    // Theme toggle
    var themeBtns = document.querySelectorAll('.theme-btn');
    for (var ti = 0; ti < themeBtns.length; ti++) {
      themeBtns[ti].addEventListener('click', function () {
        var cur = document.documentElement.getAttribute('data-theme') || 'dark';
        var next = cur === 'dark' ? 'light' : 'dark';
        try { localStorage.setItem(THEME_KEY, next); } catch (e) {}
        applyTheme(next);
      });
    }

    // Mobile drawer
    var menuToggle = document.getElementById('menu-toggle');
    var mobileDrawer = document.getElementById('mobile-drawer');
    if (menuToggle && mobileDrawer) {
      menuToggle.addEventListener('click', function () {
        var open = mobileDrawer.classList.toggle('open');
        menuToggle.setAttribute('aria-expanded', open ? 'true' : 'false');
        menuToggle.textContent = open ? '✕' : '☰';
      });
    }

    // Animate skill bars
    var fills = document.querySelectorAll('.progress-fill');
    if (fills.length) {
      setTimeout(function () {
        for (var fi = 0; fi < fills.length; fi++) {
          var pct = fills[fi].getAttribute('data-progress') || '0';
          fills[fi].style.width = pct + '%';
        }
      }, 140);
    }

    // Smooth page fade transitions
    var links = document.querySelectorAll('a[href$=".html"]');
    for (var li = 0; li < links.length; li++) {
      links[li].addEventListener('click', function (e) {
        var href = this.getAttribute('href');
        if (!href || e.metaKey || e.ctrlKey || e.shiftKey) return;
        e.preventDefault();
        document.body.classList.add('page-exit');
        setTimeout(function () { window.location.href = href; }, 160);
      });
    }

    // Scroll to top button
    var scrollBtn = document.getElementById('scroll-top-btn');
    if (scrollBtn) {
      window.addEventListener('scroll', function () {
        if (window.scrollY > 240) scrollBtn.classList.add('show');
        else scrollBtn.classList.remove('show');
      }, { passive: true });
      scrollBtn.addEventListener('click', function () {
        window.scrollTo({ top: 0, behavior: 'smooth' });
      });
    }

    // Filter buttons (Skills & Projects)
    var filterBtns = document.querySelectorAll('.filter-btn');
    for (var fb = 0; fb < filterBtns.length; fb++) {
      filterBtns[fb].addEventListener('click', function () {
        var group = this.closest('.filter-bar');
        var siblings = group ? group.querySelectorAll('.filter-btn') : [];
        for (var s = 0; s < siblings.length; s++) siblings[s].classList.remove('active');
        this.classList.add('active');

        var cat = this.getAttribute('data-filter') || 'all';
        var targets = document.querySelectorAll('[data-category]');
        for (var k = 0; k < targets.length; k++) {
          var itemCat = targets[k].getAttribute('data-category');
          targets[k].style.display = (cat === 'all' || itemCat === cat) ? '' : 'none';
        }
      });
    }

    // Project details modal
    var modal = document.getElementById('project-modal');
    var modalClose = document.getElementById('modal-close');
    var detailBtns = document.querySelectorAll('.open-project-modal');
    for (var db = 0; db < detailBtns.length; db++) {
      detailBtns[db].addEventListener('click', function () {
        if (!modal) return;
        var card = this.closest('.project-card');
        if (!card) return;
        var titleEl = document.getElementById('modal-title');
        var descEl = document.getElementById('modal-desc');
        var techEl = document.getElementById('modal-tech');
        var featEl = document.getElementById('modal-features');
        if (titleEl) titleEl.textContent = card.getAttribute('data-title') || '';
        if (descEl) descEl.textContent = card.getAttribute('data-desc') || '';
        if (techEl) techEl.textContent = card.getAttribute('data-tech') || '';
        if (featEl) {
          var items = (card.getAttribute('data-features') || '').split('|').filter(Boolean);
          featEl.innerHTML = items.map(function (item) {
            return '<li>' + item.replace(/</g, '&lt;') + '</li>';
          }).join('');
        }
        modal.classList.add('open');
      });
    }
    if (modalClose && modal) {
      modalClose.addEventListener('click', function () { modal.classList.remove('open'); });
      modal.addEventListener('click', function (e) { if (e.target === modal) modal.classList.remove('open'); });
    }

    // Auto-print support (?print=1)
    if (window.location.search.indexOf('print=1') !== -1) {
      setTimeout(function () { window.print(); }, 450);
    }

    // Validated Contact Form (client-side only)
    var form = document.getElementById('contact-form');
    if (form) {
      form.addEventListener('submit', function (e) {
        e.preventDefault();
        var name = (document.getElementById('name') || {}).value || '';
        var email = (document.getElementById('email') || {}).value || '';
        var subject = (document.getElementById('subject') || {}).value || '';
        var message = (document.getElementById('message') || {}).value || '';

        var ok = true;
        function setErr(id, cond) {
          var input = document.getElementById(id);
          var msg = document.getElementById(id + '-error');
          if (input) input.classList.toggle('error', cond);
          if (msg) msg.classList.toggle('show', cond);
          if (cond) ok = false;
        }

        setErr('name', name.trim().length < 2);
        setErr('email', !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim()));
        setErr('subject', subject.trim().length < 3);
        setErr('message', message.trim().length < 10);

        var success = document.getElementById('form-success');
        if (ok && success) {
          success.classList.add('show');
          success.textContent = 'Thank you, ' + name.trim() + '! Your message passed client-side validation. (Demo mode — no backend email server is connected.)';
          form.reset();
        } else if (success) {
          success.classList.remove('show');
        }
      });
    }
  }

  function start() {
    init3DAuroraWave();
    initTypewriter();
    initUI();
  }

  if (window.jQuery) {
    window.jQuery(document).ready(start);
  } else if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', start);
  } else {
    start();
  }
})();
